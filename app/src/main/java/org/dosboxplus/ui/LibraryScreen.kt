package org.dosboxplus.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.dosboxplus.data.GameRepository
import org.dosboxplus.domain.GameEntry

@Composable fun LibraryScreen(repo: GameRepository, section: Int, onSection: (Int) -> Unit, launch: (GameEntry) -> Unit, editGlobal: () -> Unit, editGame: (GameEntry) -> Unit) {
    var games by remember { mutableStateOf(repo.games()) }
    var addingGame by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = section != 0 && !addingGame) { onSection(0) }
    if (addingGame) {
        ImportGameScreen(repo, onClose = { games = repo.games(); addingGame = false; onSection(0) },
            onLaunch = { addingGame = false; onSection(0); launch(it) }, onEditControls = { addingGame = false; onSection(0); editGame(it) })
        return
    }
    Scaffold(
        modifier = Modifier.appBackground(),
        containerColor = Color.Transparent,
        topBar = {
            Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                BrandTitle(Modifier.weight(1f))
            }
        },
        floatingActionButton = {
            if (section == 0 && games.isNotEmpty()) ExtendedFloatingActionButton(
                onClick = { addingGame = true }, icon = { Icon(Icons.Default.Add, null) }, text = { Text("Aggiungi gioco") },
                containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary
            )
        },
        bottomBar = {
            Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow, tonalElevation = 0.dp) {
                    listOf("Giochi", "Controlli", "Guida").forEachIndexed { index, label ->
                        NavigationBarItem(selected = section == index, onClick = { onSection(index) },
                            icon = { Icon(when (index) { 0 -> Icons.AutoMirrored.Filled.List; 1 -> Icons.Default.Settings; else -> Icons.Default.Info }, contentDescription = null) },
                            label = { Text(label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer, selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant, unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ))
                    }
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(Modifier.widthIn(max = 760.dp).fillMaxWidth(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = if (section == 0 && games.isNotEmpty()) 96.dp else 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)) {
                when (section) {
                    0 -> {
                        if (games.isEmpty()) {
                            item { WelcomeArtwork() }
                            item { SectionHeading("Bentornato nel mondo DOS", "Porta qui i giochi che hai già e gioca con i comandi sullo schermo.") }
                            item {
                                Button(onClick = { addingGame = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                                    Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("Aggiungi il primo gioco")
                                }
                                Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.Info, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                    Text("I giochi non sono inclusi nell'app.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            item {
                                PanelCard(Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(20.dp)) {
                                        GuideStep("1", "Scegli la cartella", "Usa una cartella già estratta con i file del gioco.", connector = true)
                                        GuideStep("2", "Scegli il file di avvio", "Ti mostreremo i file .exe, .bat e .com disponibili.", connector = true)
                                        GuideStep("3", "Inizia a giocare", "Potrai personalizzare i pulsanti anche in seguito.")
                                    }
                                }
                            }
                        } else {
                            item { SectionHeading("La tua sala giochi", if (games.size == 1) tr("Un gioco pronto. Scegli da dove ripartire.") else tr("Giochi pronti: %d. Scegli da dove ripartire.").format(games.size), eyebrow = "Libreria") }
                            items(games, key = { it.id }) { game -> GameCard(game, { launch(game) }, { editGame(game) }) }
                        }
                    }
                    1 -> {
                        item { SectionHeading("Gioca a modo tuo", "I controlli sono i pulsanti che tocchi sullo schermo durante il gioco.", eyebrow = "Controlli") }
                        item {
                            Surface(shape = MaterialTheme.shapes.large, color = Color.Transparent, modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.secondaryContainer)))
                                    .padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                    IconTile(Icons.Default.Settings, size = 48.dp, container = MaterialTheme.colorScheme.primary.copy(alpha = .18f))
                                    Text("Una base per tutti i giochi", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                    Text("Crea una disposizione predefinita. Verrà usata dai giochi che non hanno controlli personalizzati.", color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .85f))
                                    Button(onClick = editGlobal, modifier = Modifier.heightIn(min = 48.dp)) {
                                        Icon(Icons.Default.Edit, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Personalizza i controlli")
                                    }
                                }
                            }
                        }
                        item {
                            PanelCard(Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(20.dp)) {
                                    GuideStep("1", "Parti da un gioco famoso", "Nell'editor tocca Preset: trovi The Lords of Midnight, The Citadel, DOOM, Wolfenstein 3D, Prince of Persia e Commander Keen 4.", connector = true)
                                    GuideStep("2", "Dagli un posto e un nome", "Trascina il pulsante e scegli la scritta da mostrare.", connector = true)
                                    GuideStep("3", "Salva o condividi", "Salva la disposizione. Dal menu File puoi importarla o esportarla.")
                                }
                            }
                        }
                        item {
                            PanelCard(Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surfaceContainerLowest) {
                                Row(Modifier.padding(20.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    IconTile(Icons.Default.Star, container = MaterialTheme.colorScheme.tertiaryContainer, tint = MaterialTheme.colorScheme.tertiary)
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("Ti serve una disposizione diversa?", style = MaterialTheme.typography.titleMedium)
                                        Text("Apri Giochi e scegli Controlli sotto il gioco interessato. Le modifiche saranno solo per quel gioco.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        TextButton(onClick = { onSection(0) }, contentPadding = PaddingValues(horizontal = 0.dp)) { Text("Vai ai giochi") }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        item { SectionHeading("Ti diamo una mano", "I passaggi essenziali, sempre a portata di mano.", eyebrow = "Guida") }
                        item { HelpCard(Icons.Default.Info, "Cosa serve per iniziare?", "La cartella di un gioco DOS che hai già. Se hai un archivio ZIP, estrailo prima con il gestore file del telefono. Tieni insieme tutti i file del gioco.") }
                        item { HelpCard(Icons.Default.Search, "Quale file devo scegliere?", "Il file che avvia il gioco, spesso con estensione .exe, .bat o .com. Il nome cambia da gioco a gioco: consulta le sue istruzioni se trovi più opzioni. SETUP e INSTALL di solito servono alla configurazione.") }
                        item { HelpCard(Icons.Default.Settings, "Come funzionano i pulsanti?", "I controlli sullo schermo simulano i tasti della tastiera. In Controlli puoi scegliere il tasto, cambiarne il nome e trascinarlo. Le disposizioni verticale e orizzontale si salvano separatamente.") }
                        item { HelpCard(Icons.Default.Share, "Ho già una configurazione", "Apri l'editor dei controlli, tocca File e poi Importa configurazione. Scegli il JSON e premi Salva. Con Esporta configurazione puoi condividere entrambi gli orientamenti.") }
                        item { HelpCard(Icons.Default.Star, "Ci sono controlli già pronti?", "Sì. Puoi sceglierli mentre aggiungi un gioco oppure aprire Controlli → Preset. The Lords of Midnight classico e The Citadel hanno due configurazioni distinte. Ogni scelta include entrambi gli orientamenti e rimane modificabile.") }
                        item {
                            Button(onClick = { addingGame = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                                Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("Aggiungi un gioco")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun GameCard(game: GameEntry, launch: () -> Unit, edit: () -> Unit) {
    PanelCard(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                GameCover(game.title)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    androidx.compose.material3.Text(game.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    androidx.compose.material3.Text("C:\\> ${game.command}", style = MonoLabel, letterSpacing = MonoLabel.letterSpacing * .3f,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (game.profileId == null) StatusPill("Controlli predefiniti", Icons.Default.Settings, MaterialTheme.colorScheme.secondary)
                    else StatusPill("Controlli personalizzati", Icons.Default.Star, MaterialTheme.colorScheme.tertiary)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilledTonalButton(onClick = edit, modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest, contentColor = MaterialTheme.colorScheme.onSurface)) {
                    Icon(Icons.Default.Settings, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Controlli")
                }
                Button(onClick = launch, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Icon(Icons.Default.PlayArrow, null); Spacer(Modifier.width(6.dp)); Text("Gioca") }
            }
        }
    }
}

@Composable private fun HelpCard(icon: ImageVector, title: String, body: String) {
    PanelCard(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(20.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            IconTile(icon)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(body, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

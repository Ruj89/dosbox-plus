#pragma once

#include "libretro.h"
#include <string>
#include <unordered_map>
#include <utility>

class LibretroOptions {
public:
    void set_defaults(const retro_core_option_definition *definitions) {
        values.clear();
        for (auto option = definitions; option->key; ++option) {
            std::string key = option->key;
            const char *value = option->default_value;
            // The frontend runs at 60 Hz and supplies its own touch mappings.
            if (key == "dosbox_core_core_timing") value = "internal";
            if (key == "dosbox_core_auto_mapping" || key == "dosbox_core_cpu_cycles_by_year") value = "false";
            values.emplace(std::move(key), value);
        }
    }

    bool get(retro_variable &variable) const {
        const auto value = values.find(variable.key);
        variable.value = value == values.end() ? nullptr : value->second.c_str();
        return value != values.end();
    }

private:
    std::unordered_map<std::string, std::string> values;
};

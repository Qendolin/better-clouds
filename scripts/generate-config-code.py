"""
wut da hail
"""

from pathlib import Path
import re

config_dir = (
    Path(
        __file__,
    ).parent.parent / "common" / "src" / "main" / "java" / "com" / "qendolin" / "betterclouds" / "config"
)

preset_paths = [config_dir / "preset" / "AbstractPresetConfig.java", config_dir / "preset" / "CloudPreset.java"]
config_gen_path = config_dir / "ConfigTransition.java"
reg = re.compile(r".*public (\S+) (\w+) = .*")

lines = ""
for path in preset_paths:
    for line in open(path):
        match = reg.search(line)
        if match is None:
            continue

        type, name = match.groups()
        if name == "applyCondition":
            continue
        if type in ("int", "float", "double"):
            lines += f"        current.{name} = CloudPreset.approach{type.capitalize()}(current.{name}, target.{name}, transitionTime);"
        else:
            lines += f"        current.{name} = target.{name};"
        lines += "\n"

with open(config_gen_path, "w") as out:
    out.write("""package com.qendolin.betterclouds.config;

import com.qendolin.betterclouds.config.preset.CloudPreset;

// generated from scripts/generate-config-code.py    
public class ConfigTransition {
    public static void approach(CloudPreset current, CloudPreset target, int transitionTime) {
[lerpers]
    }
}
""".replace("[lerpers]", lines[:-1]))

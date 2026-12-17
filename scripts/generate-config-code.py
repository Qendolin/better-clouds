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

config_path = config_dir / "preset" / "CloudPreset.java"
config_gen_path = config_dir / "ConfigTransition.java"
reg = re.compile(r".*public (\w+) (\w+) = .*")

lines = ""
for line in open(config_path):
    match = reg.search(line)
    if match is None:
        continue

    type, name = match.groups()
    if type == "int":
        lines += f"        to.{name} += (int) (Math.floor(1 - Math.pow(to.{name} - from.{name}, 1 / transitionTime) * (to.{name} - from.{name})) + Math.signum(to.{name} - from.{name}));"
    elif type == "float" or type == "double":
        lines += f"        to.{name} += (float) (1 - Math.pow(to.{name} - from.{name}, 1 / transitionTime) * (to.{name} - from.{name}));"
    else:
        lines += f"        to.{name} = from.{name};"
    lines += "\n"

with open(config_gen_path, "w") as out:
    out.write("""package com.qendolin.betterclouds.config;
    
import com.qendolin.betterclouds.config.preset.CloudPreset;
import net.minecraft.util.Mth;
    
// generated from scripts/generate-config-code.py    
public class ConfigTransition {
    public static void approach(CloudPreset from, CloudPreset to, float transitionTime) {
[lerpers]
    }
}
""".replace("[lerpers]", lines[:-1]))

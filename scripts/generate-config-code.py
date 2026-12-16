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
config_gen_path = config_dir / "ConfigInterpolator.java"
reg = re.compile(r".*public (\w+) (\w+) = .*")

lines = ""
for line in open(config_path):
    match = reg.search(line)
    if match is None:
        continue

    type, name = match.groups()
    if type == "int":
        lines += f"        out.{name} = Mth.lerpInt(progress, from.{name}, to.{name});"
    elif type == "float":
        lines += f"        out.{name} = Mth.lerp(progress, from.{name}, to.{name});"
    else:
        lines += f"        out.{name} = to.{name};"
    lines += "\n"

with open(config_gen_path, "w") as out:
    out.write("""package com.qendolin.betterclouds.config;
    
import com.qendolin.betterclouds.config.preset.CloudPreset;
import net.minecraft.util.Mth;
    
class ConfigInterpolator {
    public static void interpolate(CloudPreset from, CloudPreset to, float progress, CloudPreset out) {
[lerpers]
    }
}
""".replace("[lerpers]", lines[:-1]))

# /// script
# dependencies = ["pillow"]
# ///

import os
from concurrent.futures import ProcessPoolExecutor
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont
from itertools import product

WIDTH = 800
LABEL_SIZE = 48
LABEL_MARGIN = 11
LABEL_STROKE = 2
FRAME_MS = 1000
PAD_MS = 1
QUALITY = 82

ROOT = Path(__file__).resolve().parent.parent
WIKI = ROOT.parent / "better-clouds.wiki/assets/config_screenshots"
OUT = ROOT / "common/src/main/resources/assets/betterclouds/textures/config/options"

FONTS = [
    # mc font from https://www.fontspace.com/minecraft-font-f28180
    Path.home() / "Library/Fonts/MinecraftRegular-Bmg3.otf",
    Path("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"),
    Path("/System/Library/Fonts/Helvetica.ttc"),
]

SHOWCASES = {
    "color_variation": [("0%", "config_color_variation_0"), ("100%", "config_default")],
    "fuzziness": [("0%", "config_fizziness_0"), ("70%", "config_fizziness_70"), ("100%", "config_default")],
    "opacity": [("5%", "config_opacity_5"), ("33%", "config_opacity_33"), ("66%", "config_opacity_66")],
    "opacity_exponent": [
        ("5% exp 0.5", "config_opacity_5-exponent_0.5"),
        ("33% exp 0.5", "config_opacity_33-exponent_0.5"),
        ("66% exp 0.5", "config_opacity_66-exponent_0.5"),
        ("5% exp 1.0", "config_opacity_5-exponent_1"),
        ("33% exp 1.0", "config_opacity_33-exponent_1"),
        ("66% exp 1.0", "config_opacity_66-exponent_1"),
        ("5% exp 2.0", "config_opacity_5-exponent_2"),
        ("33% exp 2.0", "config_opacity_33-exponent_2"),
        ("66% exp 2.0", "config_opacity_66-exponent_2"),
    ],
    "opacity_factor": [
        ("20%", "config_opacity_66-factor_20"),
        ("50%", "config_opacity_66-factor_50"),
        ("80%", "config_opacity_66-factor_80"),
    ],
    "random_placement": [("0%", "config_fuzziness_0-random_placement_0"), ("100%", "config_fizziness_0")],
    "sampling_scale": [
        ("25%", "config_sampling_scale_0.25"),
        ("50%", "config_sampling_scale_0.5"),
        ("100%", "config_default"),
        ("200%", "config_sampling_scale_2"),
        ("400%", "config_sampling_scale_4"),
    ],
    "saturation": [("0%", "config_saturation_0"), ("100%", "config_saturation_100"), ("200%", "config_saturation_200")],
    "scale_falloff": [("0%", "config_scale_falloff_0"), ("100%", "config_scale_falloff_100")],
    "size_xz": [
        ("16", "config_default"),
        ("24", "config_size_xz_24"),
        ("32", "config_size_xz_32"),
        ("64", "config_size_xz_64"),
    ],
    "size_y": [("8", "config_default"), ("16", "config_size_y_16"), ("32", "config_size_y_32")],
    "halo": [("ON", "halo_on"), ("OFF", "halo_off")],
    "depth_test": [("ON", "depth_test_on"), ("OFF", "depth_test_off")],
    "day_brightness": [("100%", "day_brightness_100"), ("200%", "day_brightness_200")],
    "night_brightness": [("100%", "night_brightness_100"), ("200%", "night_brightness_200")],
    "spacing": [("2", "config_spacing_2"), ("8", "config_spacing_8"), ("16", "config_spacing_16")],
    "sparsity": [("0%", "config_default"), ("50%", "config_sparsity_50"), ("80%", "config_sparsity_80")],
    "wind_effect": [("0%", "config_wind_factor_0"), ("100%", "config_default")],
    "y_offset": [("-64", "config_y_offset_-64"), ("0", "config_default"), ("64", "config_y_offset_64")],
    "y_range": [("0", "config_y_range_0"), ("64", "config_default"), ("128", "config_y_range_128")],
}


def font_path():
    for path in FONTS:
        if path.exists():
            return path
    raise SystemExit("no usable label font found")


def label_font():
    return ImageFont.truetype(str(font_path()), LABEL_SIZE)


def render_frame(label, stem, font):
    path = next((
        p for [size, extension] in product(["-lg", "-md", ""], ["webp", "png"])
        if (p := WIKI / f"{stem}{size}.{extension}").exists()
    ))
    image = Image.open(path).convert("RGB")
    height = round(image.height * WIDTH / image.width)
    frame = image.resize((WIDTH, height), Image.Resampling.BICUBIC)

    draw = ImageDraw.Draw(frame)
    _, top, _, bottom = draw.textbbox((0, 0), label, font=font, anchor="ls")
    position = (LABEL_MARGIN, height - LABEL_MARGIN - bottom)
    draw.text(
        position,
        label,
        font=font,
        fill="white",
        anchor="ls",
        stroke_width=LABEL_STROKE,
        stroke_fill="gray",
    )
    return frame


def build(name, items):
    out = OUT / f"{name}.webp"
    font = label_font()
    frames = [render_frame(label, stem, font) for label, stem in items]

    pad = frames[-1].copy()
    pad.putpixel((0, 0), (0xFE, 0xFE, 0xFE))

    frames.append(pad)
    durations = [FRAME_MS] * len(items) + [PAD_MS]
    frames[0].save(
        out,
        save_all=True,
        append_images=frames[1:],
        duration=durations,
        loop=0,
        quality=QUALITY,
        method=6,
    )
    return name, len(items)


def main():
    for old in OUT.glob("*.webp"):
        old.unlink()
    OUT.mkdir(parents=True, exist_ok=True)

    with ProcessPoolExecutor(max_workers=os.cpu_count()) as pool:
        for name, count in pool.map(build, SHOWCASES, SHOWCASES.values()):
            print(f"{name}.webp ({count} frames)")

    print(f"generated {len(SHOWCASES)} showcases in {OUT}")


if __name__ == "__main__":
    main()

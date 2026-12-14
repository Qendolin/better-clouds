#!/usr/bin/env bash
set -euo pipefail

root=$(cd "$(dirname "$0")/.." && pwd)
s="$root/scripts/make-option-showcase.sh"
w="$root/../better-clouds.wiki/assets/config_screenshots"
o="$root/common/src/main/resources/assets/betterclouds/textures/config/options"
export WIDTH=${WIDTH:-800}

rm -f "$o"/*.webp
mkdir -p "$o"

"$s" "$o/color_variation.webp" "0%=$w/config_color_variation_0-lg.webp" "100%=$w/config_default-lg.webp"
"$s" "$o/fuzziness.webp" "0%=$w/config_fizziness_0-lg.webp" "70%=$w/config_fizziness_70-lg.webp" "100%=$w/config_default-lg.webp"
"$s" "$o/opacity.webp" "5%=$w/config_opacity_5-lg.webp" "33%=$w/config_opacity_33-lg.webp" "66%=$w/config_opacity_66-lg.webp"
"$s" "$o/opacity_exponent.webp" \
    "5% · exp 0.5=$w/config_opacity_5-exponent_0.5-lg.webp" \
    "33% · exp 0.5=$w/config_opacity_33-exponent_0.5-lg.webp" \
    "66% · exp 0.5=$w/config_opacity_66-exponent_0.5-lg.webp" \
    "5% · exp 1.0=$w/config_opacity_5-exponent_1-lg.webp" \
    "33% · exp 1.0=$w/config_opacity_33-exponent_1-lg.webp" \
    "66% · exp 1.0=$w/config_opacity_66-exponent_1-lg.webp" \
    "5% · exp 2.0=$w/config_opacity_5-exponent_2-lg.webp" \
    "33% · exp 2.0=$w/config_opacity_33-exponent_2-lg.webp" \
    "66% · exp 2.0=$w/config_opacity_66-exponent_2-lg.webp"
"$s" "$o/opacity_factor.webp" "20%=$w/config_opacity_66-factor_20-lg.webp" "50%=$w/config_opacity_66-factor_50-lg.webp" "80%=$w/config_opacity_66-factor_80-lg.webp"
"$s" "$o/random_placement.webp" "0%=$w/config_fuzziness_0-random_placement_0-lg.webp" "100%=$w/config_fizziness_0-lg.webp"
"$s" "$o/sampling_scale.webp" "25%=$w/config_sampling_scale_0.25-lg.webp" "50%=$w/config_sampling_scale_0.5-lg.webp" "100%=$w/config_default-lg.webp" "200%=$w/config_sampling_scale_2-lg.webp" "400%=$w/config_sampling_scale_4-lg.webp"
"$s" "$o/saturation.webp" "0%=$w/config_saturation_0-lg.webp" "100%=$w/config_saturation_100-lg.webp" "200%=$w/config_saturation_200-lg.webp"
"$s" "$o/scale_falloff.webp" "0%=$w/config_scale_falloff_0-lg.webp" "100%=$w/config_scale_falloff_100-lg.webp"
"$s" "$o/size_xz.webp" "16=$w/config_default-lg.webp" "24=$w/config_size_xz_24-lg.webp" "32=$w/config_size_xz_32-lg.webp" "64=$w/config_size_xz_64-lg.webp"
"$s" "$o/size_y.webp" "8=$w/config_default-lg.webp" "16=$w/config_size_y_16-lg.webp" "32=$w/config_size_y_32-lg.webp"
"$s" "$o/spacing.webp" "2=$w/config_spacing_2-lg.webp" "8=$w/config_spacing_8-lg.webp" "16=$w/config_spacing_16-lg.webp"
"$s" "$o/sparsity.webp" "0%=$w/config_default-lg.webp" "50%=$w/config_sparsity_50-lg.webp" "80%=$w/config_sparsity_80-lg.webp"
"$s" "$o/wind_effect.webp" "0%=$w/config_wind_factor_0-lg.webp" "100%=$w/config_default-lg.webp"
"$s" "$o/y_offset.webp" "-64=$w/config_y_offset_-64-lg.webp" "0=$w/config_default-lg.webp" "64=$w/config_y_offset_64-lg.webp"
"$s" "$o/y_range.webp" "0=$w/config_y_range_0-lg.webp" "64=$w/config_default-lg.webp" "128=$w/config_y_range_128-lg.webp"

echo "generated $(ls "$o"/*.webp | wc -l | tr -d ' ') showcases in $o"

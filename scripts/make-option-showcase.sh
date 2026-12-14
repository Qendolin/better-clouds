#!/usr/bin/env bash
set -euo pipefail

if [ "$#" -lt 2 ]; then
    echo "usage: ${0##*/} OUTPUT.webp LABEL=IMAGE..." >&2
    exit 2
fi

out=$1
shift
tmp=$(mktemp -d)
trap 'rm -r "$tmp"' EXIT
width=${WIDTH:-800}
font=${FONT:-$HOME/Library/Fonts/MinecraftRegular-Bmg3.otf}
label_size=${LABEL_SIZE:-48}
duration=${DURATION_MS:-1000}

mkdir "$tmp/frames"
i=0
for spec in "$@"; do
    label=${spec%%=*}
    image=${spec#*=}
    frame="$tmp/frames/$(printf %03d "$i").png"
    ffmpeg -loglevel error -y -i "$image" -vf "scale=$width:-1" -frames:v 1 "$tmp/body.png"
    magick "$tmp/body.png" -font "$font" -pointsize "$label_size" \
        -stroke gray -gravity southwest -annotate +10+6 "$label" \
        -stroke none -fill white -gravity southwest -annotate +10+6 "$label" "$frame"
    i=$((i + 1))
done

magick "$frame" -fill "#fefefe" -draw "point 0,0" "$tmp/frames/pad.png"
args=()
for f in "$tmp"/frames/[0-9]*.png; do
    args+=(-d "$duration" "$f")
done
args+=(-d 1 "$tmp/frames/pad.png")
img2webp -loop 0 -lossy -q "${QUALITY:-82}" -m 6 -kmin 1 -kmax 1 "${args[@]}" -o "$out"
echo "$out ($i frames)"

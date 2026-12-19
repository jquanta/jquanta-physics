#!/bin/sh
# Creates the .html version of every exercise, guide and page in docs from its .md version. Run this after changing one.
# Needs pandoc (https://pandoc.org). Images and styling end up inside the .html, so each page is a single file.
set -e
cd "$(dirname "$0")"

for md in *.md [0-9]*/*.md ../../docs/*.md; do
    html="${md%.md}.html"
    title=$(sed -n '1s/^# //p' "$md")
    # Links between the exercises should lead to the .html version
    sed 's/\(([^)]*\)\.md)/\1.html)/g' "$md" |
        pandoc --from gfm --to html5 --standalone --embed-resources --resource-path "$(dirname "$md")" \
               --css exercise.css --variable lang=en --metadata pagetitle="$title" --output "$html"
    echo "$html"
done

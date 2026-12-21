#!/bin/sh
# Creates the .html version of every exercise, guide and page in docs from its .md version. Run this after changing one.
# Needs pandoc (https://pandoc.org). Images and styling end up inside the .html, so each page is a single file.
set -e
cd "$(dirname "$0")"

# A button to the homepage, above and below every page
button=$(mktemp)
theme=$(mktemp)
trap 'rm -f "$button" "$theme"' EXIT

# Every page gets the colors that you chose on the homepage
cat > "$theme" <<'END'
<script>
  // Light or dark, if you have chosen one on the homepage
  try { document.documentElement.dataset.theme = document.cookie.match(/\btheme=(\w*)/)?.[1] ?? localStorage.getItem('theme') ?? ''; } catch { /* then the computer decides */ }
</script>
END

for md in *.md level-*/*/*.md ../../docs/*.md; do
    html="${md%.md}.html"
    title=$(sed -n '1s/^# //p' "$md")
    case "$md" in
        ../../docs/*) home=../index.html ;;
        level-*) home=../../../../index.html ;;
        *) home=../../index.html ;;
    esac
    echo "<nav><a class=\"home\" href=\"$home\">← JQuanta Physics</a></nav>" > "$button"
    # Links between the exercises should lead to the .html version
    sed 's/\(([^)#]*\)\.md\([)#]\)/\1.html\2/g' "$md" |
        pandoc --from gfm --to html5 --standalone --embed-resources --resource-path "$(dirname "$md")" \
               --include-in-header "$theme" --include-before-body "$button" --include-after-body "$button" \
               --css exercise.css --variable lang=en --metadata pagetitle="$title" --output "$html"
    echo "$html"
done

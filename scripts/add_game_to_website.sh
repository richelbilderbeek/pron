#!/bin/bash
#
# Adds the game to the website, so that it can be played from 'docs/play.md'.
# Creates 'docs/game/pron.html', which runs 'pron.pde'
# in the browser using Processing.js.
#
# Usage, from the project root:
#
#   ./scripts/add_game_to_website.sh

set -e

if [ ! -f pron.pde ]; then
  echo "FATAL ERROR: run this script from the project root, e.g.:"
  echo " "
  echo "  ./scripts/add_game_to_website.sh"
  exit 42
fi

mkdir -p docs/game
cp pron.pde docs/game/

# Processing.js runs the sketch in the browser
if [ ! -e docs/game/processing.min.js ]; then
  tmp_folder=$(mktemp -d)
  (cd "$tmp_folder" && npm pack --silent processing-js@1.6.6 > /dev/null && tar xzf processing-js-1.6.6.tgz package/processing.min.js)
  mv "$tmp_folder/package/processing.min.js" docs/game/
  rm -rf "$tmp_folder"
fi

cat > docs/game/pron.html <<'EOF'
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <title>Pron</title>
  <script src="processing.min.js"></script>
  <style>
    html, body { margin: 0; background: black; overflow: hidden; }
    canvas { display: block; width: 100vw; height: 100vh; object-fit: contain; outline: none; }
  </style>
</head>
<body>
  <canvas data-processing-sources="pron.pde" tabindex="0"></canvas>
</body>
</html>
EOF

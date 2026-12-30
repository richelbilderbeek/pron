#!/bin/bash
#
# Download Processing 4.3 for Linux, to the folder 'processing-4.3'
#
# Usage, from the project root:
#
#   ./download_processing.sh
set -e

if [ ! -e processing-4.3 ]
then
  curl --fail --silent --show-error --location --output processing.tgz \
    https://github.com/processing/processing4/releases/download/processing-1293-4.3/processing-4.3-linux-x64.tgz
  tar xzf processing.tgz
  rm processing.tgz
fi

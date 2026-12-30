#!/bin/bash
#
# Build and test the game and measure the code coverage.
# Fails if a test fails, or if the code coverage is below 100%.
#
# Needs, on Debian and Ubuntu:
#
#   sudo apt install default-jdk junit4 libjacoco-java xauth xvfb
#   ./download_processing.sh
#
# Usage, from the project root:
#
#   ./test.sh
set -e

./build.sh

jars=/usr/share/java
libraries="build/core.jar:${jars}/junit4.jar:${jars}/hamcrest.jar"
jacoco="${jars}/org.jacoco.core.jar:${jars}/asm.jar:${jars}/asm-commons.jar:${jars}/asm-tree.jar"

mkdir -p build/tests
javac -Xlint:all -d build/tests -cp "build/classes:${libraries}:${jacoco}" tests/*.java

# The agent measures which code is run
(cd build && jar --extract --file "${jars}/org.jacoco.agent.jar" jacocoagent.jar)
xvfb-run --auto-servernum --server-args="-screen 0 1280x1024x24" \
  java "-javaagent:build/jacocoagent.jar=destfile=build/jacoco.exec,includes=pron" \
  -cp "build/tests:build/pron.jar:${libraries}:${jacoco}" \
  org.junit.runner.JUnitCore pron_test

java -cp "build/tests:${jacoco}" coverage_report \
  build/jacoco.exec build/classes/pron.class \
  build/classes/source/pron.java pron.pde build/lcov.info

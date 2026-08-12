#!/usr/bin/env bash
# Compiles and launches the BST & AVL Tree Visualizer.
# Requires a JDK (javac + java) on your PATH -- JDK 8 or newer.
set -e
cd "$(dirname "$0")"
mkdir -p bin
echo "Compiling..."
javac -d bin $(find src -name "*.java")
echo "Launching..."
java -cp bin Main

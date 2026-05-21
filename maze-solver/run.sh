#!/bin/bash
mkdir -p out
find src -name "*.java" | xargs javac -encoding UTF-8 -d out 2>/dev/null || \
  javac -encoding UTF-8 -d out src/maze/*.java src/solver/*.java src/ui/*.java src/ui/gui/*.java src/ui/gui/theme/*.java src/Main.java
java -cp out Main

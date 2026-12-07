#!/bin/sh
mkdir -p out
javac --release 8 -encoding UTF-8 -d out $(find src -name "*.java") && java -cp out cuttherope.Main

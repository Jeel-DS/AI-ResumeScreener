#!/bin/bash
# ─────────────────────────────────────────────
#  AI Resume Screener — Compile Script
#  Requires: JDK 11+ (javac)
# ─────────────────────────────────────────────

echo "Compiling AI Resume Screener..."
mkdir -p out

find src/main/java -name "*.java" > sources.txt

javac -d out -sourcepath src/main/java @sources.txt

if [ $? -eq 0 ]; then
    echo ""
    echo "  Compilation successful!"
    echo "  Run:  ./run.sh"
    echo ""
else
    echo ""
    echo "  Compilation FAILED. Check errors above."
    echo ""
fi

rm -f sources.txt

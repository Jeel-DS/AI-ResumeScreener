#!/bin/bash
# ─────────────────────────────────────────────
#  AI Resume Screener — Run Script
# ─────────────────────────────────────────────

if [ ! -d "out" ]; then
    echo "Project not compiled yet. Running compile first..."
    bash compile.sh
fi

java -cp out com.resumescreener.Main

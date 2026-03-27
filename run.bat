@echo off
REM ─────────────────────────────────────────────
REM  AI Resume Screener — Run Script (Windows)
REM ─────────────────────────────────────────────

IF NOT EXIST out (
    echo Project not compiled. Running compile.bat first...
    call compile.bat
)

java -cp out com.resumescreener.Main


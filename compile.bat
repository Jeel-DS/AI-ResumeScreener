@echo off
REM ─────────────────────────────────────────────
REM  AI Resume Screener — Compile Script (Windows)
REM  Requires: JDK 11+
REM ─────────────────────────────────────────────

echo Compiling AI Resume Screener...
if not exist out mkdir out

REM Compile Main.java — javac resolves all dependencies via sourcepath
javac -d out -sourcepath src\main\java src\main\java\com\resumescreener\Main.java

IF %ERRORLEVEL% EQU 0 (
    echo.
    echo   Compilation successful^^!
    echo   Run:  run.bat
    echo.
) ELSE (
    echo.
    echo   Compilation FAILED. Check errors above.
    echo.
)

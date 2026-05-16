@echo off
REM ============================================================
REM HintForge - Windows Environment Setup
REM ============================================================
REM Run this file to set your OpenRouter API key
REM Usage: Double-click or run from Command Prompt

echo ============================================
echo   HintForge Environment Setup (Windows)
echo ============================================
echo.
echo Step 1: Enter your OpenRouter API key.
echo Get one free at: https://openrouter.ai/keys
echo.

set /p api_key="Paste your OPENROUTER_API_KEY: "

if "%api_key%"=="" (
    echo ERROR: API key cannot be empty.
    pause
    exit /b 1
)

REM Set for current session
set OPENROUTER_API_KEY=%api_key%

echo.
echo API key set for this session!
echo.
echo ============================================
echo   Ready to Run HintForge
echo ============================================
echo.
echo Run: mvn spring-boot:run
echo.
echo API available at:
echo   POST http://localhost:8080/api/hints/generate
echo   GET  http://localhost:8080/api/hints/health
echo.
echo NOTE: For permanent setup, add to System
echo       Environment Variables in Windows Settings.
echo ============================================
echo.
pause

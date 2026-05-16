#!/bin/bash
# ============================================================
# HintForge - Environment Setup Script
# ============================================================
# Run this script to set up your environment variables.
# Usage: source setup-env.sh
# (Use 'source' so variables persist in your current shell)

echo "============================================"
echo "  HintForge Environment Setup"
echo "============================================"

# Prompt user for their OpenRouter API key
echo ""
echo "Step 1: Enter your OpenRouter API key."
echo "Get one free at: https://openrouter.ai/keys"
echo ""
read -p "Paste your OPENROUTER_API_KEY: " api_key

if [ -z "$api_key" ]; then
    echo "ERROR: API key cannot be empty."
    return 1 2>/dev/null || exit 1
fi

# Export the environment variable
export OPENROUTER_API_KEY="$api_key"

echo ""
echo "✅ OPENROUTER_API_KEY has been set for this session."
echo ""
echo "============================================"
echo "  Starting HintForge..."
echo "============================================"
echo ""
echo "Run: mvn spring-boot:run"
echo ""
echo "API will be available at:"
echo "  http://localhost:8080/api/hints/generate"
echo "  http://localhost:8080/api/hints/health"
echo ""
echo "NOTE: This variable is only set for your"
echo "      current terminal session."
echo "      For permanent setup, add to ~/.bashrc:"
echo "      export OPENROUTER_API_KEY=your_key_here"
echo "============================================"

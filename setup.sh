#!/bin/bash

# CodeMigrator Setup Script
# Sets up virtual environment and installs all dependencies

set -e  # Exit on error

echo "======================================"
echo "   CodeMigrator Setup"
echo "======================================"
echo ""

# Check Python version
echo "📋 Checking Python version..."
python_version=$(python3 --version 2>&1 | awk '{print $2}')
required_version="3.11"

if python3 -c "import sys; exit(0 if sys.version_info >= (3, 11) else 1)"; then
    echo "✅ Python $python_version detected (required: $required_version+)"
else
    echo "❌ ERROR: Python $required_version or higher is required"
    echo "   Current version: $python_version"
    echo "   Please install Python $required_version+ from https://www.python.org/downloads/"
    exit 1
fi

echo ""

# Create virtual environment
echo "🔧 Creating virtual environment..."
if [ -d ".venv" ]; then
    echo "⚠️  Virtual environment already exists. Removing old one..."
    rm -rf .venv
fi

python3 -m venv .venv
echo "✅ Virtual environment created"

echo ""

# Activate virtual environment
echo "🔌 Activating virtual environment..."
source .venv/bin/activate
echo "✅ Virtual environment activated"

echo ""

# Upgrade pip
echo "📦 Upgrading pip..."
pip install --upgrade pip > /dev/null 2>&1
echo "✅ pip upgraded"

echo ""

# Install dependencies
echo "📥 Installing dependencies from requirements.txt..."
pip install -r requirements.txt
echo "✅ All dependencies installed"

echo ""

# Create .env file if it doesn't exist
if [ ! -f ".env" ]; then
    echo "📝 Creating .env file..."
    cat > .env << 'EOF'
# Anthropic API Key (required)
# Get your key from: https://console.anthropic.com/settings/keys
ANTHROPIC_API_KEY=your_api_key_here

# Optional: Override default model
# DEFAULT_MODEL=sonnet

# Optional: Override max turns
# MAX_TURNS=100
EOF
    echo "✅ .env file created"
    echo ""
    echo "⚠️  IMPORTANT: Edit .env file and add your Anthropic API key!"
else
    echo "ℹ️  .env file already exists (not overwritten)"
fi

echo ""

# Create necessary directories
echo "📁 Creating necessary directories..."
mkdir -p input_repos
mkdir -p migrated_output
mkdir -p reports
mkdir -p guidelines
echo "✅ Directories created"

echo ""
echo "======================================"
echo "   ✅ Setup Complete!"
echo "======================================"
echo ""
echo "📖 Next steps:"
echo ""
echo "1. Activate the virtual environment:"
echo "   source .venv/bin/activate"
echo ""
echo "2. Add your Anthropic API key to .env file:"
echo "   ANTHROPIC_API_KEY=your_key_here"
echo "   Get your key from: https://console.anthropic.com/settings/keys"
echo ""
echo "3. Run setup to create config.json:"
echo "   ./codemigrator.sh setup"
echo ""
echo "4. Read the README.md for detailed usage instructions:"
echo "   cat README.md | less"
echo ""
echo "5. Try a quick command:"
echo "   ./codemigrator.sh info"
echo ""
echo "======================================"
echo ""

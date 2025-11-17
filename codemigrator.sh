#!/bin/bash
# CodeMigrator wrapper script
# Sets PYTHONPATH and runs the CLI

# Get the directory where this script is located
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"

# Set PYTHONPATH to include src directory
export PYTHONPATH="${SCRIPT_DIR}/src:${PYTHONPATH}"

# Use -u flag for unbuffered output (fixes output buffering issues)
# Use the activated venv's python if available, otherwise use system python3
if [ -n "$VIRTUAL_ENV" ]; then
    exec python -u -m codemigrator.cli "$@"
else
    exec "${SCRIPT_DIR}/.venv/bin/python" -u -m codemigrator.cli "$@"
fi

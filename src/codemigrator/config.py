"""Configuration management for CodeMigrator."""

import json
import os
from pathlib import Path
from typing import Any, Dict, Optional

from dotenv import load_dotenv
from pydantic import BaseModel, Field


class DirectoryConfig(BaseModel):
    """Directory configuration."""

    input_codebase: str = "./input_repos"
    output_migration: str = "./migrated_output"
    guidelines: str = "./guidelines"
    reports: str = "./reports"
    temp: str = "./.codemigrator_temp"


class ModelConfig(BaseModel):
    """Model configuration."""

    default: str = "sonnet"
    main_agent: str = "sonnet"
    analyzer_agent: str = "sonnet"
    transformer_agent: str = "opus"
    available_models: list[str] = Field(default_factory=lambda: ["opus", "sonnet", "haiku"])
    model_aliases: Dict[str, str] = Field(
        default_factory=lambda: {
            "opus": "claude-opus-4-1-20250805",
            "sonnet": "claude-sonnet-4-5-20250929",
            "haiku": "claude-haiku-4-5-20251001",
        }
    )


class AgentConfig(BaseModel):
    """Agent configuration."""

    max_turns: int = 100
    permission_mode: str = "default"
    include_partial_messages: bool = False
    allowed_tools: list[str] = Field(
        default_factory=lambda: [
            "Read",
            "Grep",
            "Glob",
            "Edit",
            "Write",
            "Bash",
            "Task",
            "mcp__migration__parse_guideline",
            "mcp__migration__scan_repository",
            "mcp__migration__generate_report",
        ]
    )


class MigrationConfig(BaseModel):
    """Migration configuration."""

    default_mode: str = "advisory"
    create_backup: bool = True
    backup_suffix: str = ".backup"
    exclude_patterns: list[str] = Field(
        default_factory=lambda: [
            ".git",
            ".venv",
            "venv",
            "node_modules",
            "__pycache__",
            "*.pyc",
            ".DS_Store",
        ]
    )


class ReportingConfig(BaseModel):
    """Reporting configuration."""

    default_format: str = "markdown"
    include_json: bool = True
    report_filename_pattern: str = "migration_report_{timestamp}.md"
    json_filename_pattern: str = "migration_report_{timestamp}.json"


class MCPServerConfig(BaseModel):
    """MCP Server configuration."""

    name: str = "migration"
    version: str = "1.0.0"
    enabled: bool = True
    tools: list[str] = Field(
        default_factory=lambda: ["parse_guideline", "scan_repository", "generate_report"]
    )


class LoggingConfig(BaseModel):
    """Logging configuration."""

    level: str = "INFO"
    format: str = "%(asctime)s - %(name)s - %(levelname)s - %(message)s"
    file: Optional[str] = "./logs/codemigrator.log"
    console: bool = True


class Config(BaseModel):
    """Complete configuration for CodeMigrator."""

    directories: DirectoryConfig = Field(default_factory=DirectoryConfig)
    models: ModelConfig = Field(default_factory=ModelConfig)
    agent: AgentConfig = Field(default_factory=AgentConfig)
    migration: MigrationConfig = Field(default_factory=MigrationConfig)
    reporting: ReportingConfig = Field(default_factory=ReportingConfig)
    mcp_server: MCPServerConfig = Field(default_factory=MCPServerConfig)
    logging: LoggingConfig = Field(default_factory=LoggingConfig)

    # Environment variables (loaded from .env)
    anthropic_api_key: Optional[str] = None
    claude_code_cli_path: Optional[str] = None

    @classmethod
    def load(cls, config_path: Optional[Path] = None, env_path: Optional[Path] = None) -> "Config":
        """Load configuration from files and environment.

        Args:
            config_path: Path to config.json file
            env_path: Path to .env file

        Returns:
            Loaded configuration
        """
        # Load environment variables from .env file
        if env_path is None:
            env_path = Path(".env")

        if env_path.exists():
            load_dotenv(env_path)
            print(f"✅ Loaded environment from: {env_path}")
        else:
            print(f"ℹ️  No .env file found at {env_path} (using defaults)")

        # Load config.json
        if config_path is None:
            config_path = Path("config.json")

        config_data: Dict[str, Any] = {}

        if config_path.exists():
            with open(config_path) as f:
                file_data = json.load(f)
                # Remove project metadata (not part of Config model)
                file_data.pop("project", None)
                config_data = file_data
            print(f"✅ Loaded configuration from: {config_path}")
        else:
            print(f"ℹ️  No config.json found at {config_path} (using defaults)")

        # Get environment variables
        anthropic_api_key = os.getenv("ANTHROPIC_API_KEY")
        claude_code_cli_path = os.getenv("CLAUDE_CODE_CLI_PATH")

        # Override with environment variables
        if os.getenv("DEFAULT_MODEL"):
            config_data.setdefault("models", {})["default"] = os.getenv("DEFAULT_MODEL")
        if os.getenv("MAX_TURNS"):
            config_data.setdefault("agent", {})["max_turns"] = int(os.getenv("MAX_TURNS"))
        if os.getenv("PERMISSION_MODE"):
            config_data.setdefault("agent", {})["permission_mode"] = os.getenv("PERMISSION_MODE")
        if os.getenv("INPUT_CODEBASE_DIR"):
            config_data.setdefault("directories", {})["input_codebase"] = os.getenv(
                "INPUT_CODEBASE_DIR"
            )
        if os.getenv("OUTPUT_MIGRATION_DIR"):
            config_data.setdefault("directories", {})["output_migration"] = os.getenv(
                "OUTPUT_MIGRATION_DIR"
            )

        # Create config instance
        config = cls(**config_data)
        config.anthropic_api_key = anthropic_api_key
        config.claude_code_cli_path = claude_code_cli_path

        return config

    def get_model_name(self, model_alias: str) -> str:
        """Get full model name from alias.

        Args:
            model_alias: Model alias (e.g., 'sonnet', 'opus')

        Returns:
            Full model name
        """
        return self.models.model_aliases.get(model_alias, model_alias)

    def ensure_directories(self) -> None:
        """Create necessary directories if they don't exist."""
        for dir_name, dir_path in self.directories.model_dump().items():
            path = Path(dir_path)
            if not path.exists():
                path.mkdir(parents=True, exist_ok=True)
                print(f"📁 Created directory: {path}")

    def validate_api_key(self) -> bool:
        """Validate that API key is configured.

        Returns:
            True if API key is set
        """
        if not self.anthropic_api_key:
            return False
        if self.anthropic_api_key == "your_api_key_here":
            return False
        return True


# Global configuration instance
_config: Optional[Config] = None


def get_config(reload: bool = False) -> Config:
    """Get the global configuration instance.

    Args:
        reload: Force reload from files

    Returns:
        Configuration instance
    """
    global _config

    if _config is None or reload:
        _config = Config.load()

    return _config


def set_config(config: Config) -> None:
    """Set the global configuration instance.

    Args:
        config: Configuration to use
    """
    global _config
    _config = config

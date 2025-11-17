"""Command-line interface for CodeMigrator."""

import asyncio
import shutil
from pathlib import Path

import click
from rich.console import Console
from rich.panel import Panel
from rich.table import Table

from .config import get_config

console = Console()


@click.group()
@click.version_option(version="0.1.0")
def cli():
    """CodeMigrator - Guideline-driven, language-agnostic code migration.

    Built on Claude Code Agent SDK for intelligent, autonomous migrations.
    """
    pass


@cli.command()
@click.argument("guideline_path", type=click.Path(exists=True))
def validate(guideline_path: str):
    """Validate a migration guideline file.

    GUIDELINE_PATH: Path to the guideline markdown file to validate

    Examples:

        codemigrator validate guidelines/python_3.8_to_3.11.md
    """
    path = Path(guideline_path)
    asyncio.run(_validate_async(path))


async def _validate_async(path: Path):
    """Async validation logic."""
    console.print(f"\n[bold]Validating guideline:[/bold] {path}\n")

    try:
        # Simple validation: check if file exists and is readable
        if not path.exists():
            console.print("❌ [red]File not found[/red]")
            return

        content = path.read_text()

        if len(content) < 100:
            console.print("⚠️  [yellow]Warning: Guideline seems very short (< 100 chars)[/yellow]")

        # Basic checks
        has_title = "# " in content or "## " in content
        has_rules = "rule" in content.lower() or "pattern" in content.lower()

        console.print("✅ [green]Guideline is valid![/green]\n")
        console.print(Panel(
            f"[bold]File:[/bold] {path.name}\n"
            f"[bold]Size:[/bold] {len(content):,} characters\n"
            f"[bold]Has Headers:[/bold] {'✓' if has_title else '✗'}\n"
            f"[bold]Has Rules/Patterns:[/bold] {'✓' if has_rules else '✗'}",
            title="Guideline Info",
            border_style="green"
        ))

        console.print("\n[dim]Tip: Run 'migrate' command to analyze the guideline in detail.[/dim]\n")

    except Exception as e:
        console.print(f"❌ [red]Guideline validation failed: {e}[/red]")

    console.print()


@cli.command()
def setup():
    """Setup CodeMigrator (create .env and directories)."""
    console.print("\n[bold cyan]CodeMigrator Setup[/bold cyan]\n")

    # Check if .env exists
    env_path = Path(".env")
    if env_path.exists():
        console.print("✅ .env file already exists")
    else:
        # Copy .env.example to .env
        example_path = Path(".env.example")
        if example_path.exists():
            shutil.copy(example_path, env_path)
            console.print(f"✅ Created .env from .env.example")
            console.print(f"   [yellow]⚠️  Please edit .env and add your ANTHROPIC_API_KEY[/yellow]")
        else:
            console.print(f"[yellow]⚠️  .env.example not found, creating basic .env[/yellow]")
            env_path.write_text("ANTHROPIC_API_KEY=your_api_key_here\n")

    # Load config
    config = get_config(reload=True)

    # Create directories
    console.print("\n[bold]Creating directories...[/bold]")
    config.ensure_directories()

    # Show configuration
    console.print("\n[bold]Configuration loaded:[/bold]")

    table = Table()
    table.add_column("Setting", style="cyan")
    table.add_column("Value", style="green")

    table.add_row("API Key Set", "✅ Yes" if config.validate_api_key() else "❌ No")
    table.add_row("Default Model", config.models.default)
    table.add_row("Max Turns", str(config.agent.max_turns))
    table.add_row("Input Directory", config.directories.input_codebase)
    table.add_row("Output Directory", config.directories.output_migration)

    console.print(table)

    if not config.validate_api_key():
        console.print(
            "\n[yellow]⚠️  Next step: Add your Anthropic API key to .env file[/yellow]"
        )
        console.print("   Get your key from: https://console.anthropic.com/settings/keys\n")
    else:
        console.print("\n[green]✅ Setup complete! CodeMigrator is ready to use.[/green]\n")


@cli.command()
def config_show():
    """Show current configuration."""
    config = get_config(reload=True)

    console.print("\n[bold cyan]CodeMigrator Configuration[/bold cyan]\n")

    # API Key
    api_key_status = "✅ Configured" if config.validate_api_key() else "❌ Not set"
    console.print(f"[bold]API Key:[/bold] {api_key_status}\n")

    # Architecture
    console.print("[bold]Architecture:[/bold]")
    console.print(f"  Type: Two-Agent System")
    console.print(f"  Model: {config.models.main_agent}")
    console.print(f"  Workflow: Plan Generation → Plan Execution (3-Phase)\n")

    # Directories
    console.print("[bold]Directories:[/bold]")
    for name, path in config.directories.model_dump().items():
        exists = "✅" if Path(path).exists() else "❌"
        console.print(f"  {name}: {path} {exists}")

    console.print()

    # Agent settings
    console.print("[bold]Agent Settings:[/bold]")
    console.print(f"  Max Turns: {config.agent.max_turns}")
    console.print(f"  Permission Mode: {config.agent.permission_mode}")
    console.print(f"  Allowed Tools ({len(config.agent.allowed_tools)}):")
    for tool in config.agent.allowed_tools:
        console.print(f"    • {tool}")

    console.print()


@cli.command("generate-plan")
@click.option(
    "--input",
    "-i",
    type=click.Path(exists=True),
    required=True,
    help="Path to initial rules file (e.g., SSMS324_rules.md)"
)
@click.option(
    "--source-repo",
    "-s",
    type=click.Path(exists=True),
    required=True,
    help="Path to source repository for BEFORE examples"
)
@click.option(
    "--output-dir",
    "-o",
    type=click.Path(),
    default="guidelines",
    help="Output directory for enhanced guideline (default: guidelines)"
)
@click.option(
    "--rules",
    "-r",
    type=str,
    help="Comma-separated list of rule numbers to process (e.g., '1,2,8,15')"
)
def generate_plan(input: str, source_repo: str, output_dir: str, rules: str):
    """Generate comprehensive migration plan with BEFORE/AFTER code examples.

    Two-phase approach:
    - Phase 1: Splits guideline into individual rule files
    - Phase 2: Processes each rule separately with deep web search

    Examples:

        # Generate plan for all rules
        codemigrator generate-plan -i SSMS324_guideline.md -s input_repos/SSMS324

        # Process only specific rules (e.g., rules 1, 2, and 8)
        codemigrator generate-plan -i rules.md -s repo/ --rules 1,2,8

        # Custom output directory
        codemigrator generate-plan -i rules.md -s repo/ -o output/
    """
    from .plan_generator import generate_enhanced_guideline

    # Parse rule numbers if provided
    process_rules = None
    if rules:
        try:
            process_rules = [int(r.strip()) for r in rules.split(',')]
        except ValueError:
            console.print("❌ [red]Invalid --rules format. Use comma-separated numbers like: 1,2,8[/red]")
            return

    console.print(Panel.fit(
        f"[bold cyan]Migration Plan Generator[/bold cyan]\n\n"
        f"[bold]Phase 1:[/bold] Split guideline into individual rules\n"
        f"[bold]Phase 2:[/bold] Process each rule with deep web search\n\n"
        f"[bold]Input:[/bold] {input}\n"
        f"[bold]Source Repo:[/bold] {source_repo}\n"
        f"[bold]Output Dir:[/bold] {output_dir}\n"
        f"[bold]Process Rules:[/bold] {rules if rules else 'All'}",
        border_style="cyan",
        title="Migration Plan Generation"
    ))

    result = asyncio.run(generate_enhanced_guideline(
        initial_rules_path=Path(input),
        source_repo_path=Path(source_repo),
        output_dir=Path(output_dir),
        process_rules=process_rules
    ))

    if result:
        console.print(f"\n✅ [green]Complete migration plan saved to:[/green] {result}")
    else:
        console.print(f"\n❌ [red]Failed to generate migration plan[/red]")


@cli.command("execute-plan")
@click.option(
    "--rules",
    "-r",
    type=click.Path(exists=True),
    required=True,
    help="Path to rules directory containing rule_NN_name.md files"
)
@click.option(
    "--repo",
    type=click.Path(exists=True),
    required=True,
    help="Path to repository to migrate"
)
@click.option(
    "--output",
    "-o",
    type=click.Path(),
    help="Output path for migration report"
)
@click.option(
    "--check-syntax",
    "-s",
    is_flag=True,
    default=False,
    help="Enable real-time syntax checking for Java files (shows syntax errors after each edit)"
)
def execute_plan(rules: str, repo: str, output: str | None, check_syntax: bool):
    """Execute migration plan by applying all rules sequentially.

    This command processes all rule files from rules_split/ directory
    and applies transformations to the source code.

    Examples:

        # Execute all rules on SSMS324 repository
        codemigrator execute-plan --repo input_repos/SSMS324

        # Use custom rules directory
        codemigrator execute-plan -r custom_rules/ --repo /path/to/repo

        # Enable syntax checking (Java files)
        codemigrator execute-plan --repo input_repos/SSMS324 --check-syntax
    """
    from .plan_executer import execute_migration_plan

    console.print(Panel.fit(
        f"[bold cyan]Plan Executer[/bold cyan]\n\n"
        f"[bold]Rules Directory:[/bold] {rules}\n"
        f"[bold]Repository:[/bold] {repo}\n"
        f"[bold]Syntax Checking:[/bold] {'Enabled' if check_syntax else 'Disabled'}\n"
        f"{'[bold]Output:[/bold] ' + output if output else ''}",
        border_style="cyan",
        title="Migration Execution"
    ))

    result = asyncio.run(execute_migration_plan(
        rules_dir=Path(rules),
        repo_path=Path(repo),
        enable_syntax_check=check_syntax,
        output_path=Path(output) if output else None
    ))

    if result:
        console.print(f"\n[green]✅ Success! Migration completed[/green]\n")
    else:
        console.print(f"\n[red]❌ Migration failed[/red]\n")


@cli.command()
def info():
    """Display information about CodeMigrator."""
    console.print(Panel(
        "[bold cyan]CodeMigrator v0.1.0[/bold cyan]\n\n"
        "[bold]Description:[/bold]\n"
        "Autonomous code migration system powered by Claude AI.\n"
        "Zero hardcoded migration logic - all intelligence from Sonnet 4.5.\n\n"
        "[bold]Key Features:[/bold]\n"
        "• Two-Agent Architecture: Plan Generator + Plan Executor\n"
        "• 3-Phase Execution: Detection → Transformation → Summary\n"
        "• Bulk Operation Optimization: sed/awk for 10+ files\n"
        "• Language-agnostic: Works with any text-based language\n"
        "• Guideline-driven: All migration logic in markdown files\n"
        "• Optional Java syntax checking\n\n"
        "[bold]Two-Agent Workflow:[/bold]\n"
        "• generate-plan: Transform rules → enhanced guideline → split rules\n"
        "• execute-plan: Apply all rules sequentially with 3-phase execution\n\n"
        "[bold]Documentation:[/bold]\n"
        "• README.md - Quick start and usage guide\n"
        "• CLAUDE.md - Architecture details for Claude Code\n\n"
        "[bold]Commands:[/bold]\n"
        "• setup - Initial setup (create .env, directories)\n"
        "• config-show - Show current configuration\n"
        "• generate-plan - Generate enhanced guideline (step 1)\n"
        "• execute-plan - Execute migration plan (step 2)\n"
        "• validate - Validate guideline files\n"
        "• info - Show this information\n\n"
        "[bold]Model:[/bold] Claude Sonnet 4.5\n"
        "[bold]Cost:[/bold] ~$0.25-0.35 per migration\n"
        "[bold]Max Turns:[/bold] 500 (configurable)",
        title="About CodeMigrator",
        border_style="cyan"
    ))


if __name__ == "__main__":
    cli()

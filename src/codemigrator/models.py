"""Data models for CodeMigrator."""

from datetime import datetime
from enum import Enum
from pathlib import Path
from typing import Any, Dict, List, Optional

from pydantic import BaseModel, Field


class Severity(str, Enum):
    """Severity level for migration rules."""

    LOW = "low"
    MEDIUM = "medium"
    HIGH = "high"
    CRITICAL = "critical"


class RiskLevel(str, Enum):
    """Risk level for migrations."""

    LOW = "low"
    MEDIUM = "medium"
    HIGH = "high"


class TaskType(str, Enum):
    """Type of migration task."""

    AUTOMATED = "automated"
    MANUAL = "manual"
    REVIEW = "review"


class MigrationRule(BaseModel):
    """A single migration rule from the guideline."""

    title: str
    pattern: str
    replacement: str
    severity: Severity
    description: Optional[str] = None
    examples: List[Dict[str, str]] = Field(default_factory=list)
    notes: Optional[str] = None

    def to_dict(self) -> Dict[str, Any]:
        """Convert to dictionary."""
        return self.model_dump()


class MigrationGuideline(BaseModel):
    """Complete migration guideline specification."""

    title: str
    language: str
    source_version: str
    target_version: str
    description: Optional[str] = None

    rules: List[MigrationRule] = Field(default_factory=list)
    dependencies: List[Dict[str, str]] = Field(default_factory=list)
    breaking_changes: List[str] = Field(default_factory=list)
    manual_steps: List[str] = Field(default_factory=list)

    metadata: Dict[str, Any] = Field(default_factory=dict)

    def to_dict(self) -> Dict[str, Any]:
        """Convert to dictionary."""
        return self.model_dump()


class MigrationTask(BaseModel):
    """A migration task to be performed."""

    id: str
    type: TaskType
    description: str
    file_path: Optional[str] = None
    line_number: Optional[int] = None
    rule: Optional[str] = None
    severity: Severity = Severity.MEDIUM
    completed: bool = False
    notes: Optional[str] = None

    def to_dict(self) -> Dict[str, Any]:
        """Convert to dictionary."""
        return self.model_dump()


class MigrationSummary(BaseModel):
    """Summary of migration analysis."""

    complexity_score: int = Field(ge=0, le=100)
    risk_level: RiskLevel
    automated_tasks: int = 0
    manual_tasks: int = 0
    total_tasks: int = 0

    def to_dict(self) -> Dict[str, Any]:
        """Convert to dictionary."""
        return self.model_dump()


class ScanResult(BaseModel):
    """Results from repository scanning (enhanced with deep analysis)."""

    path: str
    total_files: int
    languages: Dict[str, int] = Field(default_factory=dict)

    # Framework detection (legacy + new)
    frameworks: List[str] = Field(default_factory=list)  # Legacy field
    frameworks_detected: List[str] = Field(default_factory=list)  # New: actual frameworks found in code

    # Dependency analysis
    dependency_files: List[str] = Field(default_factory=list)
    dependency_versions: Dict[str, str] = Field(default_factory=dict)  # New: package: version mapping

    # Code analysis
    key_files_analyzed: List[str] = Field(default_factory=list)  # New: files read during scan
    code_patterns: Dict[str, Any] = Field(default_factory=dict)  # New: patterns detected (async, type hints, etc.)

    structure: Dict[str, Any] = Field(default_factory=dict)

    def to_dict(self) -> Dict[str, Any]:
        """Convert to dictionary."""
        return self.model_dump()


class MigrationReport(BaseModel):
    """Complete migration report."""

    metadata: Dict[str, Any]
    guideline: Dict[str, Any]
    scan_result: Dict[str, Any]
    summary: MigrationSummary
    patterns: List[Dict[str, Any]] = Field(default_factory=list)
    tasks: List[Dict[str, Any]] = Field(default_factory=list)
    dependency_updates: List[Dict[str, Any]] = Field(default_factory=list)
    recommendations: Dict[str, List[str]] = Field(default_factory=dict)
    generated_at: datetime = Field(default_factory=datetime.now)

    def to_dict(self) -> Dict[str, Any]:
        """Convert to dictionary."""
        data = self.model_dump()
        data["generated_at"] = self.generated_at.isoformat()
        return data

    def to_json(self) -> str:
        """Convert to JSON string."""
        import json
        return json.dumps(self.to_dict(), indent=2)

    def to_markdown(self) -> str:
        """Convert to markdown report."""
        lines = []

        # Header
        lines.append(f"# Migration Report")
        lines.append(f"")
        lines.append(f"Generated: {self.generated_at.strftime('%Y-%m-%d %H:%M:%S')}")
        lines.append(f"")

        # Summary
        lines.append(f"## Summary")
        lines.append(f"")
        lines.append(f"- **Complexity Score**: {self.summary.complexity_score}/100")
        lines.append(f"- **Risk Level**: {self.summary.risk_level.value.upper()}")
        lines.append(f"- **Total Tasks**: {self.summary.total_tasks}")
        lines.append(f"  - Automated: {self.summary.automated_tasks}")
        lines.append(f"  - Manual: {self.summary.manual_tasks}")
        lines.append(f"")

        # Guideline info
        guideline = self.guideline
        lines.append(f"## Migration")
        lines.append(f"")
        lines.append(f"**{guideline.get('language')}** {guideline.get('source_version')} → {guideline.get('target_version')}")
        lines.append(f"")

        # Patterns found
        if self.patterns:
            lines.append(f"## Patterns Found ({len(self.patterns)})")
            lines.append(f"")
            for pattern in self.patterns:
                severity = pattern.get('severity', 'medium').upper()
                lines.append(f"- **{pattern.get('title')}** [{severity}]")
                lines.append(f"  - Occurrences: {pattern.get('count', 0)}")
            lines.append(f"")

        # Tasks
        if self.tasks:
            lines.append(f"## Migration Tasks")
            lines.append(f"")

            auto_tasks = [t for t in self.tasks if t.get('type') == 'automated']
            manual_tasks = [t for t in self.tasks if t.get('type') == 'manual']

            if auto_tasks:
                lines.append(f"### Automated Tasks ({len(auto_tasks)})")
                lines.append(f"")
                for i, task in enumerate(auto_tasks, 1):
                    lines.append(f"{i}. {task.get('description')}")
                    if task.get('file_path'):
                        lines.append(f"   - File: `{task.get('file_path')}`")
                lines.append(f"")

            if manual_tasks:
                lines.append(f"### Manual Tasks ({len(manual_tasks)})")
                lines.append(f"")
                for i, task in enumerate(manual_tasks, 1):
                    lines.append(f"{i}. {task.get('description')}")
                    if task.get('file_path'):
                        lines.append(f"   - File: `{task.get('file_path')}`")
                lines.append(f"")

        # Recommendations
        if self.recommendations:
            lines.append(f"## Recommendations")
            lines.append(f"")

            for category, items in self.recommendations.items():
                if items:
                    lines.append(f"### {category.replace('_', ' ').title()}")
                    lines.append(f"")
                    for item in items:
                        lines.append(f"- {item}")
                    lines.append(f"")

        return "\n".join(lines)

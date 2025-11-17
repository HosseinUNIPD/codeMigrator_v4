"""Simple Java syntax checker without requiring classpath.

This module provides basic Java syntax validation by checking:
1. Balanced braces, brackets, parentheses
2. Valid statement terminators (semicolons)
3. Basic keyword usage
4. String/comment parsing

It does NOT check:
- Import resolution (requires classpath)
- Type checking (requires dependencies)
- Method signatures (requires type info)
"""

from pathlib import Path
from typing import Tuple, List
import re


class JavaSyntaxChecker:
    """Basic Java syntax validator."""

    def __init__(self):
        self.errors = []

    def check_file(self, file_path: Path) -> Tuple[bool, List[str]]:
        """Check basic syntax of a Java file.

        Args:
            file_path: Path to Java file

        Returns:
            Tuple of (is_valid, list_of_errors)
        """
        self.errors = []

        try:
            content = file_path.read_text(encoding='utf-8')
        except Exception as e:
            return False, [f"Cannot read file: {e}"]

        # Remove comments and strings to avoid false positives
        cleaned = self._remove_comments_and_strings(content)

        # Check balanced delimiters
        self._check_balanced_delimiters(cleaned)

        # Check basic syntax patterns
        self._check_basic_patterns(cleaned)

        return len(self.errors) == 0, self.errors

    def _remove_comments_and_strings(self, content: str) -> str:
        """Remove comments and string literals from Java code.

        This prevents false positives from unbalanced braces in strings/comments.
        """
        # Remove single-line comments
        content = re.sub(r'//.*?$', '', content, flags=re.MULTILINE)

        # Remove multi-line comments
        content = re.sub(r'/\*.*?\*/', '', content, flags=re.DOTALL)

        # Remove string literals
        content = re.sub(r'"(?:[^"\\]|\\.)*"', '""', content)

        # Remove char literals
        content = re.sub(r"'(?:[^'\\]|\\.)*'", "''", content)

        return content

    def _check_balanced_delimiters(self, content: str):
        """Check if braces, brackets, and parentheses are balanced."""
        stack = []
        line_num = 1
        pairs = {'(': ')', '[': ']', '{': '}'}

        for i, char in enumerate(content):
            if char == '\n':
                line_num += 1

            if char in '({[':
                stack.append((char, line_num))
            elif char in ')}]':
                if not stack:
                    self.errors.append(f"Line {line_num}: Unmatched closing '{char}'")
                else:
                    opening, open_line = stack.pop()
                    if pairs[opening] != char:
                        self.errors.append(
                            f"Line {line_num}: Expected '{pairs[opening]}' but found '{char}' "
                            f"(opening at line {open_line})"
                        )

        # Check for unclosed delimiters
        while stack:
            opening, open_line = stack.pop()
            self.errors.append(f"Line {open_line}: Unclosed '{opening}'")

    def _check_basic_patterns(self, content: str):
        """Check for basic syntax issues."""
        lines = content.split('\n')

        for i, line in enumerate(lines, 1):
            line = line.strip()

            # Skip empty lines
            if not line:
                continue

            # Check for statements that should end with semicolon
            # (but not class/method declarations or control structures)
            if line and not any(line.endswith(x) for x in ['{', '}', ';', ',']):
                # Check if it's likely a statement (not declaration/structure)
                if not any(keyword in line for keyword in [
                    'class ', 'interface ', 'enum ',
                    'if ', 'else', 'for ', 'while ', 'do ',
                    'switch ', 'case ', 'default:',
                    'try', 'catch', 'finally',
                    'public ', 'private ', 'protected ',
                    'static ', 'final ', 'abstract ',
                    '@Override', '@', 'package ', 'import '
                ]):
                    # Likely missing semicolon
                    if '=' in line or 'return' in line or 'new ' in line:
                        self.errors.append(f"Line {i}: Possible missing semicolon")


def check_modified_java_files(repo_path: Path, file_limit: int = None, edited_files: set = None) -> Tuple[bool, str, str]:
    """Check recently modified Java files for basic syntax errors.

    Args:
        repo_path: Repository path
        file_limit: Max number of files to check (None = check all modified files)
        edited_files: Set of file paths that were edited (if None, uses git diff)

    Returns:
        Tuple of (success, summary_message, detailed_errors)
    """
    import subprocess
    import os

    # Change to repo directory
    original_cwd = os.getcwd()
    os.chdir(repo_path)

    try:
        # Always use git status to find ALL modified files (includes sed/awk changes)
        # The edited_files set only tracks Edit tool calls, not bash sed operations
        try:
            # Use git status --porcelain to find all modified files (staged or unstaged)
            result = subprocess.run(
                ['git', 'status', '--porcelain'],
                capture_output=True,
                text=True,
                timeout=5
            )

            if result.returncode == 0:
                modified_files = []
                for line in result.stdout.split('\n'):
                    if line.strip():
                        # Format: "XY filename" where X=index status, Y=working tree status
                        # M = modified, A = added, etc.
                        parts = line.strip().split(None, 1)
                        if len(parts) == 2:
                            status, filepath = parts
                            # Check if file is modified (M or AM or MM)
                            if 'M' in status or 'A' in status:
                                if filepath.endswith('.java'):
                                    modified_files.append(Path(repo_path) / filepath)
            else:
                # Git not available, fallback to provided edited_files
                if edited_files:
                    modified_files = [
                        Path(repo_path) / f if not Path(f).is_absolute() else Path(f)
                        for f in edited_files
                        if f.endswith('.java')
                    ]
                else:
                    modified_files = []
        except Exception:
            # Git command failed, fallback to provided edited_files
            if edited_files:
                modified_files = [
                    Path(repo_path) / f if not Path(f).is_absolute() else Path(f)
                    for f in edited_files
                    if f.endswith('.java')
                ]
            else:
                modified_files = []

        # Track total modified files count
        total_modified = len(modified_files)

        # If no modified files, skip checking
        if not modified_files:
            return True, "ℹ️  No Java files modified by this rule", ""

        # Apply file limit if specified (None = check all)
        if file_limit is not None:
            files_to_check = modified_files[:file_limit]
        else:
            files_to_check = modified_files

        # Check each file
        checker = JavaSyntaxChecker()
        failed_files = []
        all_errors = []

        print(f"   📊 Total modified files: {total_modified}")
        print(f"   🔍 Checking syntax: {len(files_to_check)} files...")

        for java_file in files_to_check:
            if not java_file.exists():
                continue

            is_valid, errors = checker.check_file(java_file)

            if not is_valid:
                failed_files.append(java_file.name)
                all_errors.append(f"\n{java_file.name}:")
                all_errors.extend([f"  {err}" for err in errors])

        # Summary
        if failed_files:
            summary = f"❌ {len(failed_files)}/{len(files_to_check)} files have syntax issues: {', '.join(failed_files[:3])}"
            if len(failed_files) > 3:
                summary += f" (+{len(failed_files) - 3} more)"
            detailed = '\n'.join(all_errors)
            return False, summary, detailed
        else:
            return True, f"✅ All {len(files_to_check)} modified files passed basic syntax validation", ""

    finally:
        os.chdir(original_cwd)

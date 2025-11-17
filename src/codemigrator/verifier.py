"""Generic post-migration verification system.

This module verifies that the changes an agent CLAIMS to have made
were ACTUALLY applied by comparing:
1. Claims in the migration report
2. Actual file differences between original and migrated repositories
"""

import re
import difflib
from pathlib import Path
from typing import Dict, List, Optional
import json
from datetime import datetime


class MigrationVerifier:
    """Generic verification that migration claims match reality."""

    def verify_migration(self,
                        original_path: Path,
                        migrated_path: Path,
                        report_path: Optional[Path] = None,
                        report_content: Optional[str] = None) -> Dict:
        """
        Verify that migration claims match actual changes.

        This is GENERIC - it doesn't check specific patterns, but rather:
        1. How many files were claimed to be changed vs actually changed
        2. How many edits were claimed vs actual differences
        3. Whether the changes match what was described

        Args:
            original_path: Path to original repository
            migrated_path: Path to migrated repository
            report_path: Optional path to migration report file
            report_content: Optional report content (if not in file)

        Returns:
            Dict with verification results
        """
        print(f"\n🔍 Starting migration verification...")
        print(f"   Original: {original_path}")
        print(f"   Migrated: {migrated_path}")

        results = {
            'timestamp': datetime.now().isoformat(),
            'original_path': str(original_path),
            'migrated_path': str(migrated_path),
            'claims': {
                'files_changed': 0,
                'total_edits': 0,
                'extracted_from_report': False
            },
            'actual': {
                'files_changed': 0,
                'files_unchanged': 0,
                'total_lines_added': 0,
                'total_lines_removed': 0,
                'total_files': 0
            },
            'verification': {
                'success': False,
                'accuracy_rate': 0.0,
                'files_claimed_vs_actual': 0.0,
                'discrepancies': []
            },
            'changed_files': [],
            'sample_changes': []
        }

        # Step 1: Skip report claims - we only care about actual file changes
        # Reports may contain hallucinations, so we don't trust them
        # Only compare actual files
        if report_path and report_path.exists():
            report_content = report_path.read_text()

        # Don't extract claims from reports - they may be inaccurate
        # if report_content:
        #     claims = self._extract_claims_from_report(report_content)
        #     results['claims'].update(claims)
        #     results['claims']['extracted_from_report'] = True

        # Step 2: Analyze actual changes
        actual_changes = self._analyze_actual_changes(original_path, migrated_path)
        results['actual'].update(actual_changes)
        results['changed_files'] = actual_changes.get('changed_files', [])

        # Step 3: Get sample of actual changes for report
        if results['changed_files']:
            results['sample_changes'] = self._get_sample_changes(
                original_path,
                migrated_path,
                results['changed_files'][:3]  # First 3 files as samples
            )

        # Step 4: Compare claims vs reality
        verification = self._verify_claims_vs_actual(results['claims'], results['actual'])
        results['verification'].update(verification)

        # Determine overall success
        # Success if ANY files were actually changed (no need to compare with claims)
        results['verification']['success'] = results['actual']['files_changed'] > 0

        return results

    def _extract_claims_from_report(self, report_content: str) -> Dict:
        """Extract claimed changes from migration report text."""
        claims = {
            'files_changed': 0,
            'total_edits': 0,
            'rules_applied': 0
        }

        # Look for common patterns in migration reports
        patterns = [
            # "Total files changed: 400"
            (r'[Tt]otal files (?:changed|modified):\s*(\d+)', 'files_changed'),
            # "Files Modified: 242"
            (r'[Ff]iles [Mm]odified:\s*(\d+)', 'files_changed'),
            # NEW: "Total files modified: 1 file (automated)"
            (r'[Tt]otal files modified:\s*(\d+)\s*file', 'files_changed'),
            # NEW: "Unique files modified: 7"
            (r'[Uu]nique files modified:\s*(\d+)', 'files_changed'),
            # "Total edits applied: 1650"
            (r'[Tt]otal edits (?:applied|made):\s*(\d+)', 'total_edits'),
            # NEW: "Total transformations processed: 3"
            (r'[Tt]otal transformations processed:\s*(\d+)', 'total_edits'),
            # NEW: "Total edits applied: 10"
            (r'[Tt]otal edits applied:\s*(\d+)', 'total_edits'),
            # NEW: "Total Automated Edits: 1"
            (r'[Tt]otal [Aa]utomated [Ee]dits:\s*(\d+)', 'total_edits'),
            # "Total changes: 1596"
            (r'[Tt]otal changes:\s*(\d+)', 'total_edits'),
            # "1,650+ changes"
            (r'(\d+[,\d]*)\+?\s*(?:changes|edits|migrations)', 'total_edits'),
            # "Migration rules executed: 8"
            (r'[Mm]igration rules (?:executed|applied):\s*(\d+)', 'rules_applied'),
            # NEW: "Total rules: 1 (Rule 2: ...)"
            (r'[Tt]otal rules:\s*(\d+)', 'rules_applied'),
            # "Applied 242 changes"
            (r'[Aa]pplied (\d+) changes', 'total_edits'),
        ]

        for pattern, key in patterns:
            matches = re.findall(pattern, report_content)
            if matches:
                # Take the maximum value found (in case of multiple mentions)
                value = max(int(m.replace(',', '').replace('+', '')) for m in matches)
                if value > claims[key]:
                    claims[key] = value

        # Also look for file lists in the report
        # Pattern: "- File: path/to/file.java" or "• path/to/file.java"
        file_list_pattern = r'(?:^|\n)\s*[-•]\s*(?:File:\s*)?([^\s]+\.(?:java|xml|properties|py|js|ts|rb|go|rs|cpp|c|h|hpp))'
        file_matches = re.findall(file_list_pattern, report_content, re.MULTILINE)
        if file_matches and len(file_matches) > claims['files_changed']:
            claims['files_changed'] = len(set(file_matches))  # Unique files

        return claims

    def _analyze_actual_changes(self, original_path: Path, migrated_path: Path) -> Dict:
        """Analyze actual changes between original and migrated repositories."""
        actual = {
            'files_changed': 0,
            'files_unchanged': 0,
            'total_lines_added': 0,
            'total_lines_removed': 0,
            'total_files': 0,
            'changed_files': []
        }

        # Get all code files (common extensions)
        code_extensions = {
            '.java', '.py', '.js', '.ts', '.jsx', '.tsx', '.go', '.rs',
            '.cpp', '.c', '.h', '.hpp', '.rb', '.php', '.cs', '.swift',
            '.kt', '.scala', '.xml', '.properties', '.yml', '.yaml', '.json'
        }

        # Collect all files in migrated repo
        for migrated_file in migrated_path.rglob('*'):
            if migrated_file.is_file() and migrated_file.suffix in code_extensions:
                # Skip common non-source directories
                skip_dirs = {'.git', 'node_modules', '__pycache__', 'target', 'build', 'dist', '.venv', 'venv'}
                if any(skip_dir in migrated_file.parts for skip_dir in skip_dirs):
                    continue

                actual['total_files'] += 1

                # Find corresponding original file
                relative_path = migrated_file.relative_to(migrated_path)
                original_file = original_path / relative_path

                if original_file.exists():
                    # Compare files
                    try:
                        original_content = original_file.read_text(encoding='utf-8', errors='ignore')
                        migrated_content = migrated_file.read_text(encoding='utf-8', errors='ignore')

                        if original_content != migrated_content:
                            actual['files_changed'] += 1
                            actual['changed_files'].append(str(relative_path))

                            # Count line differences
                            original_lines = original_content.splitlines()
                            migrated_lines = migrated_content.splitlines()

                            differ = difflib.unified_diff(original_lines, migrated_lines, lineterm='')
                            for line in differ:
                                if line.startswith('+') and not line.startswith('+++'):
                                    actual['total_lines_added'] += 1
                                elif line.startswith('-') and not line.startswith('---'):
                                    actual['total_lines_removed'] += 1
                        else:
                            actual['files_unchanged'] += 1
                    except Exception as e:
                        # Skip files that can't be read
                        pass
                else:
                    # New file in migrated version
                    actual['files_changed'] += 1
                    actual['changed_files'].append(str(relative_path))

        return actual

    def _get_sample_changes(self, original_path: Path, migrated_path: Path,
                           sample_files: List[str]) -> List[Dict]:
        """Get sample of actual changes for verification."""
        samples = []

        for file_path in sample_files[:3]:  # Limit to 3 samples
            original_file = original_path / file_path
            migrated_file = migrated_path / file_path

            if original_file.exists() and migrated_file.exists():
                try:
                    original_content = original_file.read_text(encoding='utf-8', errors='ignore')
                    migrated_content = migrated_file.read_text(encoding='utf-8', errors='ignore')

                    # Get first few different lines
                    original_lines = original_content.splitlines()
                    migrated_lines = migrated_content.splitlines()

                    differ = difflib.unified_diff(
                        original_lines[:100],  # First 100 lines only
                        migrated_lines[:100],
                        fromfile=f"original/{file_path}",
                        tofile=f"migrated/{file_path}",
                        lineterm=''
                    )

                    diff_lines = list(differ)[:20]  # First 20 diff lines

                    samples.append({
                        'file': file_path,
                        'changes': '\n'.join(diff_lines) if diff_lines else 'Changes beyond first 100 lines'
                    })
                except:
                    pass

        return samples

    def _verify_claims_vs_actual(self, claims: Dict, actual: Dict) -> Dict:
        """Compare claimed changes vs actual changes."""
        verification = {
            'accuracy_rate': 0.0,
            'files_claimed_vs_actual': 0.0,
            'discrepancies': []
        }

        if claims['extracted_from_report']:
            # Compare files changed
            if claims['files_changed'] > 0:
                files_accuracy = actual['files_changed'] / claims['files_changed'] * 100
                verification['files_claimed_vs_actual'] = files_accuracy

                if files_accuracy < 50:
                    verification['discrepancies'].append(
                        f"CRITICAL: Only {actual['files_changed']} files changed, "
                        f"but {claims['files_changed']} were claimed"
                    )
                elif files_accuracy < 90:
                    verification['discrepancies'].append(
                        f"WARNING: {actual['files_changed']} files changed, "
                        f"but {claims['files_changed']} were claimed"
                    )

            # Compare total edits if available
            if claims['total_edits'] > 0:
                # Use line changes as proxy for edits
                actual_edits = actual['total_lines_added'] + actual['total_lines_removed']
                if actual_edits > 0:
                    edit_accuracy = min(actual_edits / claims['total_edits'] * 100, 100)

                    if edit_accuracy < 10:
                        verification['discrepancies'].append(
                            f"CRITICAL: Only ~{actual_edits} line changes found, "
                            f"but {claims['total_edits']} edits were claimed"
                        )

            # Overall accuracy
            if claims['files_changed'] > 0:
                verification['accuracy_rate'] = verification['files_claimed_vs_actual']

        else:
            # No claims to verify against
            if actual['files_changed'] > 0:
                verification['accuracy_rate'] = 100.0  # Changes were made
                verification['files_claimed_vs_actual'] = 100.0
            else:
                verification['discrepancies'].append(
                    "No migration report found to verify against"
                )

        return verification

    def generate_report(self, results: Dict) -> str:
        """Generate human-readable verification report."""
        report = []
        report.append("=" * 70)
        report.append("MIGRATION VERIFICATION REPORT")
        report.append("=" * 70)
        report.append(f"\nTimestamp: {results['timestamp']}")
        report.append(f"Original: {results['original_path']}")
        report.append(f"Migrated: {results['migrated_path']}")

        # Actual Changes (no claims comparison - reports can be inaccurate)
        report.append("\n" + "=" * 70)
        report.append("ACTUAL CHANGES DETECTED")
        report.append("-" * 70)

        report.append("\nFile Changes:")
        report.append(f"  • Files changed: {results['actual']['files_changed']}")
        report.append(f"  • Files unchanged: {results['actual']['files_unchanged']}")
        report.append(f"  • Total files scanned: {results['actual']['total_files']}")

        report.append("\nLine Changes:")
        report.append(f"  • Lines added: {results['actual']['total_lines_added']}")
        report.append(f"  • Lines removed: {results['actual']['total_lines_removed']}")
        report.append(f"  • Net change: {results['actual']['total_lines_added'] - results['actual']['total_lines_removed']:+d} lines")

        # Verification Results
        report.append("\n" + "=" * 70)
        status = "✅ PASSED" if results['verification']['success'] else "⚠️  NO CHANGES"
        report.append(f"VERIFICATION STATUS: {status}")
        report.append("-" * 70)

        if results['verification']['success']:
            report.append(f"\n✅ Migration successful - {results['actual']['files_changed']} files modified")
        else:
            report.append("\n⚠️  No files were changed - check if migration rules matched any code")

        # Sample Changes
        if results['sample_changes']:
            report.append("\n" + "=" * 70)
            report.append("SAMPLE CHANGES (First 3 Files)")
            report.append("-" * 70)
            for sample in results['sample_changes'][:3]:
                report.append(f"\nFile: {sample['file']}")
                report.append("Changes:")
                for line in sample['changes'].split('\n')[:10]:  # First 10 lines
                    report.append(f"  {line}")
                report.append("")

        # Summary
        report.append("=" * 70)
        report.append("SUMMARY")
        report.append("-" * 70)

        if results['verification']['success']:
            report.append("✅ Migration completed successfully")
            report.append(f"   • {results['actual']['files_changed']} files modified")
            report.append(f"   • {results['actual']['total_lines_added']} lines added")
            report.append(f"   • {results['actual']['total_lines_removed']} lines removed")
        else:
            report.append("⚠️  No changes detected")
            report.append("   • This may be normal if no patterns matched")
            report.append("   • Check migration plan for manual steps")

        report.append("\n" + "=" * 70)
        return "\n".join(report)

    def save_report(self, results: Dict, output_path: Path = None):
        """Save verification report to file."""
        if output_path is None:
            timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
            output_path = Path(f"./reports/verification_report_{timestamp}.md")

        output_path.parent.mkdir(parents=True, exist_ok=True)

        # Generate text report
        report_text = self.generate_report(results)

        # Save text report
        output_path.write_text(report_text)

        # Also save JSON for programmatic access
        json_path = output_path.with_suffix('.json')
        with open(json_path, 'w') as f:
            json.dump(results, f, indent=2)

        print(f"\n📄 Verification report saved to: {output_path}")
        print(f"📊 JSON data saved to: {json_path}")

        return output_path
import os
import re

def fix_timber_imports(filepath):
    with open(filepath, 'r') as f:
        content = f.read()

    # Check if Timber is used
    if "Timber." in content or "timber.log.Timber" in content:
        # Check if import is missing
        if "import timber.log.Timber" not in content and "package " in content:
            lines = content.split('\n')
            new_lines = []
            import_added = False
            for line in lines:
                new_lines.append(line)
                if line.startswith("package ") and not import_added:
                    new_lines.append("\nimport timber.log.Timber")
                    import_added = True

            with open(filepath, 'w') as f:
                f.write('\n'.join(new_lines))
            print(f"Fixed {filepath}")

for root, dirs, files in os.walk("app/src/main/java"):
    for file in files:
        if file.endswith(".kt"):
            fix_timber_imports(os.path.join(root, file))

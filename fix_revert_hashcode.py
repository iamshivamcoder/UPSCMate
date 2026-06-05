import re

files_to_fix = {
    "app/src/main/java/com/example/upscmate/ui/components/study/flashcards/AIFlashcardSuggestions.kt": [
        ("items(suggestions, key = { it.hashCode() }) { suggestion ->", "items(suggestions) { suggestion ->")
    ],
    "app/src/main/java/com/example/upscmate/ui/screens/profile/security/LoginHistoryScreen.kt": [
        ("items(loginHistory, key = { it.hashCode() }) { entry ->", "items(loginHistory) { entry ->")
    ],
    "app/src/main/java/com/example/upscmate/ui/screens/study/pyq/PYQScreen.kt": [
        ("items(papers, key = { it.hashCode() }) { paper ->", "items(papers) { paper ->")
    ],
    "app/src/main/java/com/example/upscmate/ui/components/common/content/ContentSection.kt": [
        ("items(contentBlocks, key = { it.hashCode() }) { contentBlock ->", "items(contentBlocks) { contentBlock ->")
    ]
}

for filepath, replacements in files_to_fix.items():
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()
    for old, new in replacements:
        content = content.replace(old, new)
    with open(filepath, 'w', encoding='utf-8') as f:
        f.write(content)
    print(f"Fixed {filepath}")

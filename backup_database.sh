#!/bin/bash

# Create backup directory
mkdir -p app/src/main/java/com/example/upscmate/data/.database_backup

# Move database-related files to backup
mv app/src/main/java/com/example/upscmate/data/dao app/src/main/java/com/example/upscmate/data/.database_backup/
mv app/src/main/java/com/example/upscmate/data/database app/src/main/java/com/example/upscmate/data/.database_backup/
mv app/src/main/java/com/example/upscmate/data/utils/DatabaseCleaner.kt app/src/main/java/com/example/upscmate/data/.database_backup/
mv app/src/main/java/com/example/upscmate/data/utils/Converters.kt app/src/main/java/com/example/upscmate/data/.database_backup/

# Keep model classes but remove Room annotations
# We'll handle this manually to preserve the data classes

echo "Database implementation moved to backup. You can now focus on UI development."
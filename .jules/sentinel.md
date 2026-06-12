## 2025-02-20 - Unsafe Room Database Migration Strategy
**Vulnerability:** Room database is configured with `.fallbackToDestructiveMigration()` in both `AppDatabase.kt` and `DatabaseModule.kt`. This will cause the entire database to be dropped and recreated upon any schema change where a migration path isn't explicitly provided, potentially leading to irreversible user data loss, which is a critical security and reliability risk.
**Learning:** Fallback to destructive migration should be strictly avoided in production to protect user data.
**Prevention:** Remove `.fallbackToDestructiveMigration()` and always provide explicit `.addMigrations()` for schema upgrades, even if it's an empty array or a simple identity migration.

## 2025-02-20 - Exposing Sensitive SharedPreferences via Auto Backup
**Vulnerability:** The application stores authentication tokens in `secure_auth_prefs.xml` using `EncryptedSharedPreferences`. However, `AndroidManifest.xml` has `android:allowBackup="true"` and `android:dataExtractionRules` and `android:fullBackupContent` are not configured to exclude this file. This allows Android's auto-backup feature to potentially back up this file to a user's Google Drive or transfer it to another device, which could expose sensitive tokens.
**Learning:** Sensitive files, particularly those storing auth tokens, must explicitly be excluded from Android's auto-backup and device-to-device transfer.
**Prevention:** Explicitly exclude `secure_auth_prefs.xml` in `backup_rules.xml` and `data_extraction_rules.xml`, and link these rule files in `AndroidManifest.xml`.

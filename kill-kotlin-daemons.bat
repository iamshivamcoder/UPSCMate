@echo off
echo Stopping all Kotlin daemon processes...
taskkill /F /IM "kotlin-daemon.exe" /T
taskkill /F /IM "java.exe" /FI "WINDOWTITLE eq kotlin-daemon*" /T
echo.
echo Cleaning Kotlin daemon cache...
if exist "%USERPROFILE%\.kotlin\daemon" (
    rmdir /S /Q "%USERPROFILE%\.kotlin\daemon"
    mkdir "%USERPROFILE%\.kotlin\daemon"
)
echo.
echo Cleaning Gradle cache...
if exist "%USERPROFILE%\.gradle\caches\jars-3" (
    rmdir /S /Q "%USERPROFILE%\.gradle\caches\jars-3"
)
if exist "%USERPROFILE%\.gradle\caches\transforms-3" (
    rmdir /S /Q "%USERPROFILE%\.gradle\caches\transforms-3"
)
echo.
echo All Kotlin daemon processes stopped and cache cleaned.
echo Please restart Android Studio and try building again.
pause
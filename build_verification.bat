@echo off
echo ================================
echo Unutma Bana - Build Verification
echo ================================
echo.

echo Checking Gradle wrapper...
if exist gradlew.bat (
    echo ✓ Gradle wrapper found
) else (
    echo ✗ Gradle wrapper not found
    goto :error
)

echo.
echo Checking required files...

if exist app\google-services.json (
    echo ✓ google-services.json found
) else (
    echo ✗ google-services.json missing
    goto :error
)

if exist app\src\main\res\values\secrets.xml (
    echo ✓ secrets.xml found
) else (
    echo ✗ secrets.xml missing
    goto :error
)

if exist keystore.properties (
    echo ✓ keystore.properties found
) else (
    echo ✗ keystore.properties missing
    goto :error
)

if exist app\proguard-rules.pro (
    echo ✓ proguard-rules.pro found
) else (
    echo ✗ proguard-rules.pro missing
    goto :error
)

echo.
echo Running clean build...
call gradlew clean

echo.
echo Building debug APK...
call gradlew assembleDebug
if %ERRORLEVEL% neq 0 (
    echo ✗ Debug build failed
    goto :error
)
echo ✓ Debug build successful

echo.
echo Building release APK...
call gradlew assembleRelease
if %ERRORLEVEL% neq 0 (
    echo ✗ Release build failed
    goto :error
)
echo ✓ Release build successful

echo.
echo Building release bundle...
call gradlew bundleRelease
if %ERRORLEVEL% neq 0 (
    echo ✗ Bundle build failed
    goto :error
)
echo ✓ Bundle build successful

echo.
echo ================================
echo ✓ All builds completed successfully!
echo ================================
echo.
echo Output files:
echo - Debug APK: app\build\outputs\apk\debug\app-debug.apk
echo - Release APK: app\build\outputs\apk\release\app-release.apk
echo - Release Bundle: app\build\outputs\bundle\release\app-release.aab
echo.
goto :end

:error
echo.
echo ================================
echo ✗ Build verification failed!
echo ================================
echo Please check the errors above and fix them before proceeding.
exit /b 1

:end
echo Build verification completed.
pause

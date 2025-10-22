@echo off
echo ========================================
echo Google Sign-In Configuration Helper
echo ========================================
echo.
echo OPTION 1: Using Android Studio (EASIEST)
echo ========================================
echo 1. Open Android Studio
echo 2. Click on "Gradle" tab on the right side
echo 3. Navigate to: NearByCart ^> app ^> Tasks ^> android ^> signingReport
echo 4. Double-click "signingReport"
echo 5. Look for "SHA1:" in the Run window at the bottom
echo 6. Copy the SHA-1 fingerprint (format: XX:XX:XX:XX:...)
echo.
echo OPTION 2: Using Command Line
echo ========================================
cd /d "%~dp0"
echo Running: gradlew.bat signingReport
echo.
call gradlew.bat signingReport
echo.
echo If the above failed, use OPTION 1 in Android Studio
echo.
echo.
echo ========================================
echo NEXT STEPS - Add to Firebase Console:
echo ========================================
echo 1. Go to: https://console.firebase.google.com
echo 2. Select project: "fastlane-64285"
echo 3. Click the gear icon ^> Project Settings
echo 4. Scroll down to "Your apps" section
echo 5. Find "com.example.nearbycart" (Android icon)
echo 6. Click "Add fingerprint" button
echo 7. Paste your SHA-1 certificate
echo 8. Click "Save"
echo 9. Wait 5-10 minutes for changes to propagate
echo 10. Uninstall the app from your phone
echo 11. Rebuild and reinstall the app
echo 12. Test Google Sign-In again
echo.
echo ========================================
pause


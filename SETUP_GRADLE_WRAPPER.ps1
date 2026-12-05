# Run this in PowerShell from your project folder to create Gradle wrapper
cd "C:\Users\LENOVO\Desktop\iOS-Ui-Launcher Claude code folder\iOS-Ui-Launcher"

# Create gradle/wrapper directory
New-Item -ItemType Directory -Force -Path "gradle\wrapper"

# Create gradle-wrapper.properties
@"
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-8.5-bin.zip
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
"@ | Set-Content -Path "gradle\wrapper\gradle-wrapper.properties" -Encoding UTF8

# Download gradle-wrapper.jar
Invoke-WebRequest -Uri "https://github.com/gradle/gradle/raw/v8.5.0/gradle/wrapper/gradle-wrapper.jar" -OutFile "gradle\wrapper\gradle-wrapper.jar"

# Verify
ls gradle\wrapper\gradle-wrapper.jar, gradle\wrapper\gradle-wrapper.properties, gradlew, gradlew.bat
Write-Host "Gradle wrapper ready!"
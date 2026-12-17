@echo off
setlocal

set "APP_HOME=%~dp0"
set "WRAPPER_JAR=%APP_HOME%gradle\wrapper\gradle-wrapper.jar"

if defined JAVA_HOME (
    set "JAVACMD=%JAVA_HOME%\bin\java.exe"
) else (
    set "JAVACMD=java.exe"
)

if exist "%WRAPPER_JAR%" (
    "%JAVACMD%" -Xmx64m -Xms64m -classpath "%WRAPPER_JAR%" org.gradle.wrapper.GradleWrapperMain %*
    exit /b %ERRORLEVEL%
)

where gradle >nul 2>nul
if %ERRORLEVEL%==0 (
    echo gradle-wrapper.jar not found; using system gradle.
    gradle --project-dir "%APP_HOME%" %*
    exit /b %ERRORLEVEL%
)

echo Error: Neither gradle-wrapper.jar nor system 'gradle' was found.
echo Open this project in Android Studio or run 'gradle wrapper --gradle-version 8.10.2'.
exit /b 1

#!/bin/sh
# Gradle Wrapper startup script for Spatial Photo Studio
# Falls back to system `gradle` if gradle-wrapper.jar is not present.

APP_HOME="$(cd "$(dirname "$0")" && pwd)"
WRAPPER_JAR="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"

if [ -n "$JAVA_HOME" ]; then
    JAVACMD="$JAVA_HOME/bin/java"
else
    JAVACMD="java"
fi

if [ -f "$WRAPPER_JAR" ]; then
    exec "$JAVACMD" \
        -Xmx64m -Xms64m \
        -classpath "$WRAPPER_JAR" \
        org.gradle.wrapper.GradleWrapperMain \
        "$@"
elif command -v gradle >/dev/null 2>&1; then
    echo "gradle-wrapper.jar not found; using system gradle ($(command -v gradle))"
    exec gradle --project-dir "$APP_HOME" "$@"
else
    echo "Error: Neither gradle-wrapper.jar nor system 'gradle' was found." >&2
    echo "Open this project in Android Studio or run 'gradle wrapper --gradle-version 8.10.2'." >&2
    exit 1
fi

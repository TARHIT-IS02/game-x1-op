#!/bin/sh
set -e

APP_HOME="$(cd "$(dirname "$0")" && pwd)"
WRAPPER_JAR="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"

if [ -f "$WRAPPER_JAR" ]; then
    if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/java" ]; then
        JAVACMD="$JAVA_HOME/bin/java"
    else
        JAVACMD="java"
    fi
    exec "$JAVACMD" -Xmx64m -Xms64m -Dorg.gradle.appname="gradlew" -classpath "$WRAPPER_JAR" org.gradle.wrapper.GradleWrapperMain "$@"
elif command -v gradle >/dev/null 2>&1; then
    echo "gradle-wrapper.jar not found; using installed gradle binary: $(command -v gradle)" >&2
    exec gradle -p "$APP_HOME" "$@"
else
    echo "ERROR: Neither gradle/wrapper/gradle-wrapper.jar nor system 'gradle' was found." >&2
    echo "Open this project in Android Studio or install Gradle 8.7+." >&2
    exit 1
fi

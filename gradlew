#!/bin/sh
#
# Gradle start up script for UN*X
#
set -e

GRADLE_OPTS="${GRADLE_OPTS:-}"
APP_HOME="$(cd "$(dirname "$0")" && pwd)"
CLASSPATH="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"

exec java $GRADLE_OPTS \
     -classpath "$CLASSPATH" \
     org.gradle.wrapper.GradleWrapperMain \
     "$@"

#!/usr/bin/env sh
set -e
# Gradle wrapper script
DIR="$(cd "$(dirname "$0")" && pwd)"
exec java -jar "$DIR/gradle/wrapper/gradle-wrapper.jar" "$@"

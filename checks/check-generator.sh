#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."
classes="$(mktemp -d)"
trap 'rm -rf "$classes"' EXIT

"${JAVA_HOME:+$JAVA_HOME/bin/}javac" --release 17 -encoding UTF-8 -d "$classes" \
    app/src/main/java/ru/storylab/StoryGenerator.java checks/StoryGeneratorCheck.java
"${JAVA_HOME:+$JAVA_HOME/bin/}java" -cp "$classes" ru.storylab.StoryGeneratorCheck

#!/usr/bin/env bash
set -euo pipefail
GRADLE_VERSION="9.2.1"
GRADLE_ROOT="${HOME}/.theabyss-gradle"
GRADLE_HOME="${GRADLE_ROOT}/gradle-${GRADLE_VERSION}"
mkdir -p "${GRADLE_ROOT}"
if [[ ! -x "${GRADLE_HOME}/bin/gradle" ]]; then
  echo "Downloading Gradle ${GRADLE_VERSION}..."
  curl -fL "https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip" -o /tmp/theabyss-gradle.zip
  unzip -oq /tmp/theabyss-gradle.zip -d "${GRADLE_ROOT}"
  rm -f /tmp/theabyss-gradle.zip
fi
"${GRADLE_HOME}/bin/gradle" clean build
printf '
Built jar: build/libs/theabyss-1.1.0.jar
'

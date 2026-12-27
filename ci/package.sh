#!/usr/bin/env bash
set -euo pipefail
set -euo pipefail
export JAVA_HOME="$JAVA_HOME_17_X64"
export PATH="$JAVA_HOME/bin:$PATH"
"${ANDROID_HOME:?}/cmdline-tools/latest/bin/sdkmanager" 'platforms;android-36' 'build-tools;35.0.0'
cd "$RUNNER_TEMP"
curl -fsSL --retry 3 https://services.gradle.org/distributions/gradle-8.14.3-bin.zip -o gradle.zip
echo 'bd71102213493060956ec229d946beee57158dbd89d0e62b91bca0fa2c5f3531  gradle.zip' | sha256sum -c -
unzip -q gradle.zip
cd "$GITHUB_WORKSPACE"
"$RUNNER_TEMP/gradle-8.14.3/bin/gradle" --no-daemon clean testReleaseUnitTest assembleRelease
test -s build/outputs/aar/android-media-core-release.aar
cp build/outputs/aar/*.aar "$OUT/"

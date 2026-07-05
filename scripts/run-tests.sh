#!/usr/bin/env bash
set -euo pipefail

KOTLINC_BIN="$(command -v kotlinc)"
if [[ -z "${KOTLINC_BIN}" ]]; then
  echo "kotlinc is required. Install Kotlin or run ./gradlew test instead."
  exit 1
fi

KOTLIN_HOME_DIR="$(cd "$(dirname "$KOTLINC_BIN")/.." && pwd)"
KOTLIN_LIB_DIR="$KOTLIN_HOME_DIR/lib"
KOTLIN_TEST_CP="$KOTLIN_LIB_DIR/kotlin-test.jar:$KOTLIN_LIB_DIR/kotlin-test-junit5.jar"

mkdir -p build
kotlinc \
  src/main/kotlin/com/cloudpay/taxi/*.kt \
  src/test/kotlin/com/cloudpay/taxi/*.kt \
  -cp "$KOTLIN_TEST_CP" \
  -include-runtime \
  -d build/cloudpay-taxi-tests.jar

kotlin \
  -classpath "build/cloudpay-taxi-tests.jar:$KOTLIN_TEST_CP" \
  com.cloudpay.taxi.TestRunnerKt

#!/usr/bin/env bash
# Start a headless Android emulator for Jenkins (no USB phone).
# Requires ANDROID_HOME with emulator + system image (one-time on the agent).
set -euo pipefail

AVD_NAME="${AVD_NAME:-bynfor-ci}"
API="${ANDROID_API:-34}"
IMAGE="${ANDROID_IMAGE:-system-images;android-${API};google_apis;x86_64}"
BOOT_TIMEOUT="${EMULATOR_BOOT_TIMEOUT:-180}"

if [ -z "${ANDROID_HOME:-}" ] || [ ! -d "$ANDROID_HOME" ]; then
  echo "ANDROID_HOME is not set or not a directory. Install Android SDK on the Jenkins agent first."
  exit 1
fi
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export PATH="$ANDROID_HOME/emulator:$ANDROID_HOME/platform-tools:$ANDROID_HOME/cmdline-tools/latest/bin:$PATH"

SDKMANAGER="$(command -v sdkmanager || true)"
if [ -z "$SDKMANAGER" ]; then
  echo "sdkmanager not on PATH. Install Android cmdline-tools under ANDROID_HOME."
  exit 1
fi

echo "Ensuring emulator packages..."
yes | sdkmanager --licenses >/dev/null 2>&1 || true
sdkmanager --install "platform-tools" "emulator" "platforms;android-${API}" "$IMAGE"

if ! avdmanager list avd 2>/dev/null | grep -q "Name: ${AVD_NAME}"; then
  echo "Creating AVD ${AVD_NAME}..."
  echo "no" | avdmanager create avd -n "$AVD_NAME" -k "$IMAGE" -d pixel_6 --force
fi

EXISTING="$(adb devices | awk 'NR>1 && $2=="device"{print $1}' | head -1 || true)"
if [ -n "$EXISTING" ]; then
  echo "Using existing adb device: $EXISTING"
  echo "$EXISTING"
  exit 0
fi

echo "Starting emulator ${AVD_NAME} (headless)..."
nohup emulator -avd "$AVD_NAME" \
  -no-window -no-audio -no-boot-anim \
  -gpu swiftshader_indirect \
  -accel on \
  > emulator.log 2>&1 &

echo "Waiting for boot (timeout ${BOOT_TIMEOUT}s)..."
adb wait-for-device
elapsed=0
until [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ]; do
  sleep 5
  elapsed=$((elapsed + 5))
  if [ "$elapsed" -ge "$BOOT_TIMEOUT" ]; then
    echo "Emulator did not boot in ${BOOT_TIMEOUT}s — see emulator.log"
    tail -50 emulator.log || true
    exit 1
  fi
done

SERIAL="$(adb devices | awk 'NR>1 && $2=="device"{print $1}' | head -1)"
echo "Emulator ready: $SERIAL"
echo "$SERIAL"

#!/usr/bin/env bash
# Start a headless Android emulator for Jenkins (no USB phone).
set -euo pipefail

AVD_NAME="${AVD_NAME:-bynfor-ci}"
API="${ANDROID_API:-34}"
IMAGE="${ANDROID_IMAGE:-system-images;android-${API};google_apis;x86_64}"
BOOT_TIMEOUT="${EMULATOR_BOOT_TIMEOUT:-180}"

if [ -z "${ANDROID_HOME:-}" ] || [ ! -d "$ANDROID_HOME" ]; then
  echo "ANDROID_HOME is not set or not a directory."
  exit 1
fi
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export PATH="$ANDROID_HOME/emulator:$ANDROID_HOME/platform-tools:$ANDROID_HOME/cmdline-tools/latest/bin:$PATH"

if ! command -v sdkmanager >/dev/null; then
  echo "sdkmanager not on PATH."
  exit 1
fi

write_udid() {
  echo "ANDROID_UDID=$1" > emulator.env
  echo "Wrote emulator.env ANDROID_UDID=$1"
}

echo "Ensuring emulator packages (first run can take 10+ minutes)..."
yes | sdkmanager --licenses >/dev/null 2>&1 || true
sdkmanager --install "platform-tools" "emulator" "platforms;android-${API}" "$IMAGE"

echo "AVD list:"
avdmanager list avd || true
if ! avdmanager list avd 2>/dev/null | grep -q "Name: ${AVD_NAME}"; then
  echo "Creating AVD ${AVD_NAME}..."
  echo "no" | avdmanager create avd -n "$AVD_NAME" -k "$IMAGE" -d pixel_6 --force
else
  echo "AVD ${AVD_NAME} already exists."
fi

EXISTING="$(adb devices | awk 'NR>1 && $2=="device"{print $1}' | head -1 || true)"
if [ -n "$EXISTING" ]; then
  echo "Using existing adb device: $EXISTING"
  write_udid "$EXISTING"
  exit 0
fi

if [ -e /dev/kvm ]; then
  echo "/dev/kvm is present"
  ls -l /dev/kvm || true
else
  echo "WARNING: /dev/kvm missing — emulator may hang or fail. Need KVM on this host."
fi

echo "Starting emulator ${AVD_NAME} (headless)..."
# Do not use unbounded `adb wait-for-device` — it never hits BOOT_TIMEOUT if qemu dies.
nohup emulator -avd "$AVD_NAME" \
  -no-window -no-audio -no-boot-anim \
  -gpu swiftshader_indirect \
  -accel auto \
  > emulator.log 2>&1 &
EMU_PID=$!
echo "emulator pid=$EMU_PID"

elapsed=0
SERIAL=""
while [ "$elapsed" -lt "$BOOT_TIMEOUT" ]; do
  if ! kill -0 "$EMU_PID" 2>/dev/null; then
    echo "Emulator process exited. Last emulator.log:"
    tail -80 emulator.log || true
    exit 1
  fi
  SERIAL="$(adb devices 2>/dev/null | awk 'NR>1 && $2=="device"{print $1}' | head -1 || true)"
  BOOT="$(adb -s "${SERIAL:-none}" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r' || true)"
  echo "t=${elapsed}s adb_serial=${SERIAL:-none} boot_completed=${BOOT:-no} (pid $EMU_PID)"
  if [ -n "$SERIAL" ] && [ "$BOOT" = "1" ]; then
    echo "Emulator ready: $SERIAL"
    write_udid "$SERIAL"
    exit 0
  fi
  sleep 10
  elapsed=$((elapsed + 10))
done

echo "Emulator did not boot in ${BOOT_TIMEOUT}s. emulator.log:"
tail -80 emulator.log || true
echo "adb devices:"
adb devices -l || true
exit 1

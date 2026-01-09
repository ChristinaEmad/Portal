#!/bin/bash

# Start Android Emulator Script
# Usage: start-emulator.sh [emulator_name] [api_level]

set -e

# Default values
EMULATOR_NAME=${1:-test_emulator_api34}
API_LEVEL=${2:-34}

echo "🚀 Starting Android Emulator: $EMULATOR_NAME"
echo "API Level: $API_LEVEL"
echo "========================================"

# Start Xvfb for headless display
echo "📺 Starting virtual display..."
Xvfb :99 -ac -screen 0 1024x768x24 &
export DISPLAY=:99

# Wait for display to be ready
sleep 2

# Start emulator in background with optimized settings
echo "📱 Starting emulator..."
emulator \
  -avd $EMULATOR_NAME \
  -no-audio \
  -no-window \
  -no-snapshot \
  -no-snapstorage \
  -no-boot-anim \
  -camera-back none \
  -camera-front none \
  -qemu -m 2048 \
  -partition-size 4096 \
  -verbose &

EMULATOR_PID=$!
echo "Emulator PID: $EMULATOR_PID"

# Wait for emulator to be ready
echo "⏳ Waiting for emulator to boot..."
timeout 300 bash -c '
until adb shell getprop sys.boot_completed 2>/dev/null | grep -q "1"; do
  echo "Still waiting for emulator..."
  sleep 5
done
'

if [ $? -eq 0 ]; then
  echo "✅ Emulator is ready!"
  
  # Get emulator info
  echo "📋 Emulator Information:"
  adb devices -l
  adb shell getprop ro.build.version.release
  adb shell getprop ro.product.model
  
  # Unlock screen
  echo "🔓 Unlocking screen..."
  adb shell input keyevent 82
  adb shell input keyevent 4
  
  echo "🎉 Emulator setup complete!"
else
  echo "❌ Emulator failed to start within timeout"
  kill $EMULATOR_PID 2>/dev/null || true
  exit 1
fi 
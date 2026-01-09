#!/bin/bash

# Wait for Android Emulator to be Ready
# Usage: wait-for-emulator.sh [timeout_seconds]

set -e

TIMEOUT=${1:-300}
COUNTER=0

echo "⏳ Waiting for Android emulator to be ready..."
echo "Timeout: ${TIMEOUT} seconds"

# Check if ADB is available
if ! command -v adb &> /dev/null; then
    echo "❌ ADB not found in PATH"
    exit 1
fi

# Wait for device to be detected
echo "🔍 Waiting for device to be detected..."
while [ $COUNTER -lt $TIMEOUT ]; do
    if adb devices | grep -q "emulator"; then
        echo "📱 Emulator device detected"
        break
    fi
    sleep 2
    COUNTER=$((COUNTER + 2))
done

if [ $COUNTER -ge $TIMEOUT ]; then
    echo "❌ Emulator device not detected within timeout"
    exit 1
fi

# Reset counter for boot completion check
COUNTER=0

# Wait for emulator to complete boot
echo "🔄 Waiting for emulator to complete boot process..."
while [ $COUNTER -lt $TIMEOUT ]; do
    BOOT_COMPLETED=$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')
    if [ "$BOOT_COMPLETED" = "1" ]; then
        echo "✅ Emulator boot completed"
        break
    fi
    echo "Still booting... (${COUNTER}s elapsed)"
    sleep 5
    COUNTER=$((COUNTER + 5))
done

if [ $COUNTER -ge $TIMEOUT ]; then
    echo "❌ Emulator failed to boot within timeout"
    exit 1
fi

# Additional readiness checks
echo "🔍 Performing readiness checks..."

# Check if package manager is ready
COUNTER=0
while [ $COUNTER -lt 60 ]; do
    if adb shell pm list packages &>/dev/null; then
        echo "✅ Package manager is ready"
        break
    fi
    sleep 2
    COUNTER=$((COUNTER + 2))
done

# Check if input service is ready
COUNTER=0
while [ $COUNTER -lt 60 ]; do
    if adb shell input keyevent 0 &>/dev/null; then
        echo "✅ Input service is ready"
        break
    fi
    sleep 2
    COUNTER=$((COUNTER + 2))
done

# Unlock screen and dismiss any dialogs
echo "🔓 Unlocking screen and dismissing dialogs..."
adb shell input keyevent 82  # Menu key (unlock)
adb shell input keyevent 4   # Back key (dismiss dialogs)
sleep 1
adb shell input keyevent 3   # Home key

# Display emulator information
echo "📋 Emulator Information:"
echo "Device: $(adb shell getprop ro.product.model | tr -d '\r')"
echo "Android Version: $(adb shell getprop ro.build.version.release | tr -d '\r')"
echo "API Level: $(adb shell getprop ro.build.version.sdk | tr -d '\r')"
echo "Architecture: $(adb shell getprop ro.product.cpu.abi | tr -d '\r')"
echo "Screen Resolution: $(adb shell wm size | cut -d' ' -f3 | tr -d '\r')"

echo "🎉 Emulator is ready for testing!" 
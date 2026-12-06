#!/bin/bash
set -e

echo "ASTRA Scientific Android build starting..."
echo "Preparing build environment..."

chmod +x gradlew

./gradlew assembleDebug

echo "ASTRA Scientific APK build completed!"
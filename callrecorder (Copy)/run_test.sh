#!/bin/bash
set -e

# Automatically use the first connected USB/wired device
DEVICE=$(adb devices | grep -v "List of devices attached" | head -n 1 | awk '{print $1}')

if [ -z "$DEVICE" ]; then
    echo "ERROR: No adb devices detected! Connect a device over USB first."
    exit 1
fi

echo "Using device: $DEVICE"

# 1. Compile Java source to class files compatible with Java 8
echo "Compiling CallRecorderTest.java..."
javac -cp /usr/lib/android-sdk/platforms/android-34/android.jar -source 1.8 -target 1.8 CallRecorderTest.java

# 2. Dex the class files to a Jar using d8
echo "Converting class files to DEX..."
/usr/lib/android-sdk/cmdline-tools/latest/bin/d8 --output CallRecorderTest.jar *.class

# 3. Push to Android device
echo "Pushing CallRecorderTest.jar to device..."
adb -s "$DEVICE" push CallRecorderTest.jar /data/local/tmp/

# 4. Run using app_process
echo "Running CallRecorderTest on device as shell user..."
adb -s "$DEVICE" shell "CLASSPATH=/data/local/tmp/CallRecorderTest.jar app_process /data/local/tmp CallRecorderTest"

# Cleanup local build artifacts
rm -f *.class CallRecorderTest.jar
echo "Done!"

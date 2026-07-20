#!/system/bin/sh

PID_FILE="/data/local/tmp/recorder.pid"
JAR_FILE="/data/local/tmp/CallRecorderService.jar"
TEMP_PCM="/data/local/tmp/temp_call_record.pcm"

convert_pcm_to_wav() {
    PCM_PATH="$1"
    WAV_PATH="$2"
    SAMPLE_RATE=16000
    CHANNELS=1
    BIT_DEPTH=16

    if [ ! -f "$PCM_PATH" ]; then
        return 1
    fi

    FILE_SIZE=$(wc -c < "$PCM_PATH")
    DATA_SIZE=$FILE_SIZE
    RIFF_SIZE=$((DATA_SIZE + 36))
    BYTE_RATE=$((SAMPLE_RATE * CHANNELS * BIT_DEPTH / 8))
    BLOCK_ALIGN=$((CHANNELS * BIT_DEPTH / 8))

    # Create temporary WAV header file using od/printf logic
    HEADER_FILE="/data/local/tmp/wav_header.bin"
    rm -f "$HEADER_FILE"

    # Hex representation helper function
    write_intel_hex_32() {
        VAL=$1
        printf "\\x$(printf %02x $((VAL & 255)))\\x$(printf %02x $(((VAL >> 8) & 255)))\\x$(printf %02x $(((VAL >> 16) & 255)))\\x$(printf %02x $(((VAL >> 24) & 255)))"
    }

    write_intel_hex_16() {
        VAL=$1
        printf "\\x$(printf %02x $((VAL & 255)))\\x$(printf %02x $(((VAL >> 8) & 255)))"
    }

    # Write RIFF header
    printf "RIFF" > "$HEADER_FILE"
    write_intel_hex_32 $RIFF_SIZE >> "$HEADER_FILE"
    printf "WAVEfmt " >> "$HEADER_FILE"
    write_intel_hex_32 16 >> "$HEADER_FILE"
    write_intel_hex_16 1 >> "$HEADER_FILE" # Format (PCM = 1)
    write_intel_hex_16 $CHANNELS >> "$HEADER_FILE"
    write_intel_hex_32 $SAMPLE_RATE >> "$HEADER_FILE"
    write_intel_hex_32 $BYTE_RATE >> "$HEADER_FILE"
    write_intel_hex_16 $BLOCK_ALIGN >> "$HEADER_FILE"
    write_intel_hex_16 $BIT_DEPTH >> "$HEADER_FILE"
    printf "data" >> "$HEADER_FILE"
    write_intel_hex_32 $DATA_SIZE >> "$HEADER_FILE"

    # Concat header and raw PCM data
    cat "$HEADER_FILE" "$PCM_PATH" > "$WAV_PATH"
    rm -f "$HEADER_FILE"
}

start_recorder() {
    if [ -f "$PID_FILE" ]; then
        OLD_PID=$(cat "$PID_FILE")
        if kill -0 "$OLD_PID" 2>/dev/null; then
            echo "ERROR: Recorder is already running (PID: $OLD_PID)."
            exit 1
        fi
        rm -f "$PID_FILE"
    fi

    rm -f "$TEMP_PCM"
    echo "Starting CallRecorderService"
    CLASSPATH="$JAR_FILE" app_process /data/local/tmp CallRecorderService "$TEMP_PCM" > /data/local/tmp/recorder_run.log 2>&1 &
    
    for i in 1 2 3 4; do
        sleep 0.5
        if grep -q "RECORDING_STARTED" /data/local/tmp/recorder_run.log; then
            echo "SUCCESS: CallRecorderService started successfully."
            exit 0
        fi
    done
    echo "WARNING: Start check timed out."
}

stop_recorder() {
    TARGET_DIR="$2"
    FILE_NAME="$3"

    if [ -z "$TARGET_DIR" ] || [ -z "$FILE_NAME" ]; then
        echo "ERROR: Target directory and output file name are required."
        exit 1
    fi

    if [ ! -f "$PID_FILE" ]; then
        echo "ERROR: No active recording session found."
        exit 1
    fi

    PID=$(cat "$PID_FILE")
    echo "Stopping recorder process (PID: $PID)..."
    kill -SIGINT "$PID" 2>/dev/null || kill -15 "$PID" 2>/dev/null
    
    for i in 1 2 3 4 5; do
        sleep 0.3
        if [ ! -f "$PID_FILE" ]; then
            break
        fi
    done

    if [ -f "$PID_FILE" ]; then
        kill -9 "$PID" 2>/dev/null
        rm -f "$PID_FILE"
    fi

    # Create destination directory using Shell privileges
    mkdir -p "$TARGET_DIR"
    
    # Process conversion & moving to external storage
    WAV_OUTPUT_PATH="$TARGET_DIR/$FILE_NAME"
    if convert_pcm_to_wav "$TEMP_PCM" "$WAV_OUTPUT_PATH"; then
        echo "SUCCESS: Saved call recording to: $WAV_OUTPUT_PATH"
        rm -f "$TEMP_PCM"
    else
        echo "ERROR: Failed to convert raw PCM to WAV."
    fi
}

status_recorder() {
    if [ -f "$PID_FILE" ]; then
        PID=$(cat "$PID_FILE")
        if kill -0 "$PID" 2>/dev/null; then
            echo "STATUS: Recording in progress (PID: $PID)."
            exit 0
        fi
    fi
    echo "STATUS: Idle."
}

case "$1" in
    start)
        start_recorder
        ;;
    stop)
        stop_recorder "$@"
        ;;
    status)
        status_recorder
        ;;
    *)
        echo "Usage: run_recorder.sh {start|stop <target_dir> <file_name>|status}"
        exit 1
        ;;
esac

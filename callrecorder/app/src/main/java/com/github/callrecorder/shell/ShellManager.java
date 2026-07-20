package com.github.callrecorder.shell;

import android.content.pm.PackageManager;
import android.util.Log;

import java.io.BufferedReader;
import java.io.InputStreamReader;

import rikka.shizuku.Shizuku;
import rikka.shizuku.ShizukuRemoteProcess;

public class ShellManager {
    private static final String TAG = "ShellManager";

    public static String runCommand(String cmd) {
        StringBuilder output = new StringBuilder();
        try {
            if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                return "ERROR: Shizuku permission not granted";
            }
            ShizukuRemoteProcess process = Shizuku.newProcess(
                    new String[]{"/system/bin/sh", "-c", cmd}, null, null);
            
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }
            process.waitFor();
            
            try (BufferedReader errReader = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {
                String line;
                while ((line = errReader.readLine()) != null) {
                    output.append("[ERR] ").append(line).append("\n");
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error executing shell command: " + cmd, e);
            output.append("Execution error: ").append(e.getMessage());
        }
        return output.toString().trim();
    }

    public static String startRecording() {
        return runCommand("/data/local/tmp/run_recorder.sh start");
    }

    public static String stopRecording(String targetDir, String fileName) {
        return runCommand("/data/local/tmp/run_recorder.sh stop " + targetDir + " " + fileName);
    }

    public static String checkStatus() {
        return runCommand("/data/local/tmp/run_recorder.sh status");
    }
}

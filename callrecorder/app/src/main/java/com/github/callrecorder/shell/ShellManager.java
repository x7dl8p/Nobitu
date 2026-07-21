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
        runCommand("mkdir -p " + targetDir);
        return runCommand("/data/local/tmp/run_recorder.sh stop \"" + targetDir + "\" \"" + fileName + "\"");
    }

    public static String checkStatus() {
        return runCommand("/data/local/tmp/run_recorder.sh status");
    }

    public static java.util.List<String> listFiles(String targetDir) {
        java.util.List<String> fileList = new java.util.ArrayList<>();
        String cmd = "mkdir -p " + targetDir + " && for f in " + targetDir + "/*.wav; do [ -f \"$f\" ] && echo \"$f|$(stat -c %s \"$f\")|$(stat -c %Y \"$f\")\"; done";
        String result = runCommand(cmd);
        if (result != null && !result.trim().isEmpty() && !result.startsWith("ERROR") && !result.startsWith("Execution error")) {
            String[] lines = result.split("\n");
            for (String line : lines) {
                if (line.contains("|")) {
                    fileList.add(line.trim());
                }
            }
        }
        return fileList;
    }

    public static boolean copyFile(String src, String dst) {
        String result = runCommand("cp \"" + src + "\" \"" + dst + "\"");
        return result != null && !result.startsWith("ERROR") && !result.contains("No such file");
    }

    public static boolean deleteFile(String path) {
        String result = runCommand("rm \"" + path + "\"");
        return result != null && !result.startsWith("ERROR");
    }
}

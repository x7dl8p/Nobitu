package com.github.callrecorder.shell;

import android.content.pm.PackageManager;
import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;

import rikka.shizuku.Shizuku;
import rikka.shizuku.ShizukuRemoteProcess;

public class ShellManager {
    private static final String TAG = "ShellManager";

    public static boolean isShellAvailable() {
        try {
            return Shizuku.pingBinder()
                    && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED;
        } catch (Exception e) {
            return false;
        }
    }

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

    private static final java.util.regex.Pattern PID_PATTERN =
            java.util.regex.Pattern.compile("PID:\\s*(\\d+)");

    public static String startRecording() {
        String result = runCommand("/data/local/tmp/run_recorder.sh start");
        if (result != null && result.toLowerCase(java.util.Locale.US).contains("already running")) {
            clearStaleRecorder(result);
            result = runCommand("/data/local/tmp/run_recorder.sh start");
        }
        return result;
    }

    public static void clearStaleRecorder(String message) {
        if (message != null) {
            java.util.regex.Matcher matcher = PID_PATTERN.matcher(message);
            if (matcher.find()) {
                runCommand("kill -9 " + matcher.group(1));
            }
        }
        runCommand("pkill -9 -f CallRecorderService");
        runCommand("rm -f /data/local/tmp/recorder.pid /data/local/tmp/temp_call_record.pcm");
    }

    public static String stopRecording(String targetDir, String fileName) {
        runCommand("mkdir -p " + targetDir);
        return runCommand("/data/local/tmp/run_recorder.sh stop \"" + targetDir + "\" \"" + fileName + "\"");
    }

    public static String checkStatus() {
        return runCommand("/data/local/tmp/run_recorder.sh status");
    }

    public static java.util.List<String> listFiles(String targetDir) {
        if (isShellAvailable()) {
            java.util.List<String> viaShell = listFilesViaShell(targetDir);
            if (!viaShell.isEmpty()) return viaShell;
        }
        return listFilesDirect(targetDir);
    }

    private static java.util.List<String> listFilesViaShell(String targetDir) {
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

    private static java.util.List<String> listFilesDirect(String targetDir) {
        java.util.List<String> fileList = new java.util.ArrayList<>();
        try {
            File[] files = new File(targetDir).listFiles(
                    (dir, name) -> name.toLowerCase(java.util.Locale.US).endsWith(".wav"));
            if (files == null) return fileList;
            for (File file : files) {
                if (!file.isFile()) continue;
                fileList.add(file.getAbsolutePath() + "|" + file.length() + "|" + (file.lastModified() / 1000));
            }
        } catch (Exception e) {
            Log.w(TAG, "Direct listing failed for " + targetDir, e);
        }
        return fileList;
    }

    private static boolean succeeded(String result) {
        return result != null
                && !result.startsWith("ERROR")
                && !result.startsWith("Execution error")
                && !result.contains("[ERR]");
    }

    public static boolean pullFile(String src, File dst) {
        if (src == null || dst == null) return false;

        File source = new File(src);
        if (source.canRead()) {
            try (InputStream in = new java.io.FileInputStream(source);
                 OutputStream out = new FileOutputStream(dst)) {
                copyStream(in, out);
                return dst.length() > 0;
            } catch (Exception e) {
                Log.w(TAG, "Direct read failed, falling back to shell for " + src, e);
            }
        }

        try {
            if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                Log.e(TAG, "pullFile: Shizuku permission not granted");
                return false;
            }
            ShizukuRemoteProcess process = Shizuku.newProcess(
                    new String[]{"/system/bin/sh", "-c", "cat \"" + src + "\""}, null, null);

            long written;
            try (InputStream in = process.getInputStream();
                 OutputStream out = new FileOutputStream(dst)) {
                written = copyStream(in, out);
            }

            int exitCode = process.waitFor();
            if (exitCode != 0 || written == 0) {
                Log.e(TAG, "pullFile failed: exit=" + exitCode + " bytes=" + written + " src=" + src);
                dst.delete();
                return false;
            }
            return true;
        } catch (Exception e) {
            Log.e(TAG, "pullFile error for " + src, e);
            dst.delete();
            return false;
        }
    }

    private static long copyStream(InputStream in, OutputStream out) throws java.io.IOException {
        byte[] buffer = new byte[64 * 1024];
        long total = 0;
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
            total += read;
        }
        out.flush();
        return total;
    }

    public static boolean deleteFile(String path) {
        if (isShellAvailable() && succeeded(runCommand("rm \"" + path + "\""))) {
            return true;
        }
        try {
            return new File(path).delete();
        } catch (Exception e) {
            Log.w(TAG, "Direct delete failed for " + path, e);
            return false;
        }
    }
}

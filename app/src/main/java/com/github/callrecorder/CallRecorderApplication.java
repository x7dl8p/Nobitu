package com.github.callrecorder;

import android.app.Application;
import android.content.Context;
import android.os.Build;
import android.util.Log;

import org.lsposed.hiddenapibypass.HiddenApiBypass;

import com.github.callrecorder.util.ApplicationUtils;
import com.github.callrecorder.shell.ShellManager;
import com.github.callrecorder.util.LogStore;
import com.github.callrecorder.util.ThemeHelper;
import rikka.sui.Sui;

public class CallRecorderApplication extends Application {

    private static boolean isSui;

    public static boolean isSui() {
        return isSui;
    }

    static {
        isSui = Sui.init(BuildConfig.APPLICATION_ID);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        com.github.callrecorder.shell.ShellManager.init(this);
        LogStore.init(this);
        ThemeHelper.applyNightMode(ThemeHelper.isDarkMode(this));
        Log.d("CallRecorder", getClass().getSimpleName() + " onCreate | Process=" + ApplicationUtils.getProcessName());
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            HiddenApiBypass.addHiddenApiExemptions("L");
        }
        ApplicationUtils.setApplication(this);
        Log.d("CallRecorder", getClass().getSimpleName() + " attachBaseContext | Process=" + ApplicationUtils.getProcessName());
    }

    private void clearLeakedRecorder() {
        new Thread(() -> {
            if (!ShellManager.isShellAvailable()) {
                return;
            }
            String status = ShellManager.checkStatus();
            if (status != null && status.toLowerCase(java.util.Locale.US).contains("running")) {
                ShellManager.clearStaleRecorder(status);
                LogStore.append("Cleared a leaked recorder left by a previous session");
            }
        }).start();
    }
}

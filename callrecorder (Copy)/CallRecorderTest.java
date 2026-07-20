import android.media.MediaRecorder;
import android.media.AudioRecord;
import android.media.AudioFormat;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.AttributionSource;
import android.content.pm.ApplicationInfo;
import android.os.Looper;
import android.os.Process;
import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.lang.reflect.Constructor;

public class CallRecorderTest {
    
    static class MyContext extends ContextWrapper {
        private final AttributionSource attributionSource;

        public MyContext(Context base) {
            super(base);
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                this.attributionSource = new AttributionSource.Builder(Process.myUid())
                    .setPackageName("com.android.shell")
                    .setAttributionTag("default")
                    .build();
            } else {
                this.attributionSource = null;
            }
        }
        
        @Override
        public String getPackageName() {
            return "com.android.shell";
        }
        
        @Override
        public String getOpPackageName() {
            return "com.android.shell";
        }
        
        @Override
        public String getAttributionTag() {
            return "default";
        }

        @Override
        public AttributionSource getAttributionSource() {
            if (attributionSource != null) {
                return attributionSource;
            }
            return super.getAttributionSource();
        }
    }

    public static void main(String[] args) {
        System.out.println("=== CallRecorderTest Starting ===");
        try {
            System.out.println("Preparing Looper...");
            if (Looper.getMainLooper() == null) {
                Looper.prepareMainLooper();
            }
            
            System.out.println("Initializing system context via reflection...");
            Class<?> activityThreadClass = Class.forName("android.app.ActivityThread");
            Method systemMainMethod = activityThreadClass.getMethod("systemMain");
            Object at = systemMainMethod.invoke(null);
            
            System.out.println("Mocking ActivityThread package fields...");
            try {
                Class<?> appBindDataClass = Class.forName("android.app.ActivityThread$AppBindData");
                Constructor<?> appBindDataConst = appBindDataClass.getDeclaredConstructor();
                appBindDataConst.setAccessible(true);
                Object appBindData = appBindDataConst.newInstance();

                Field processNameField = appBindDataClass.getDeclaredField("processName");
                processNameField.setAccessible(true);
                processNameField.set(appBindData, "com.android.shell");

                ApplicationInfo appInfo = new ApplicationInfo();
                appInfo.packageName = "com.android.shell";
                Field appInfoField = appBindDataClass.getDeclaredField("appInfo");
                appInfoField.setAccessible(true);
                appInfoField.set(appBindData, appInfo);

                Field mBoundApplicationField = activityThreadClass.getDeclaredField("mBoundApplication");
                mBoundApplicationField.setAccessible(true);
                mBoundApplicationField.set(at, appBindData);
            } catch (Exception e) {
                System.out.println("Notice: ActivityThread mock field setup failed (running in limited context): " + e.getMessage());
            }

            // Set current package name in the system thread
            try {
                Field sCurrentPackageNameField = activityThreadClass.getDeclaredField("sCurrentPackageName");
                sCurrentPackageNameField.setAccessible(true);
                sCurrentPackageNameField.set(null, "com.android.shell");
            } catch (Exception ignored) {}

            Method getSystemContextMethod = activityThreadClass.getMethod("getSystemContext");
            Context baseContext = (Context) getSystemContextMethod.invoke(at);
            MyContext context = new MyContext(baseContext);

            // Attempt 1: Try low-level AudioRecord API (more robust on shell UID)
            System.out.println("--- Attempting AudioRecord (VOICE_CALL) ---");
            testAudioRecord(context);

            // Attempt 2: Try MediaRecorder API
            System.out.println("--- Attempting MediaRecorder (VOICE_CALL) ---");
            testMediaRecorder(context);
            
        } catch (Exception e) {
            System.err.println("CRITICAL FAULT: Initialization failed.");
            e.printStackTrace();
        }
        System.out.println("=== CallRecorderTest Finished ===");
    }

    private static void testAudioRecord(Context context) {
        AudioRecord record = null;
        FileOutputStream fos = null;
        try {
            int audioSource = 4; // VOICE_CALL
            int sampleRate = 16000;
            int channelConfig = AudioFormat.CHANNEL_IN_MONO;
            int audioFormat = AudioFormat.ENCODING_PCM_16BIT;
            int bufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat);
            
            System.out.println("Initializing AudioRecord...");
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                record = new AudioRecord.Builder()
                    .setAudioSource(audioSource)
                    .setContext(context)
                    .setAudioFormat(new AudioFormat.Builder()
                        .setEncoding(audioFormat)
                        .setSampleRate(sampleRate)
                        .setChannelMask(channelConfig)
                        .build())
                    .setBufferSizeInBytes(bufferSize)
                    .build();
            } else {
                record = new AudioRecord(audioSource, sampleRate, channelConfig, audioFormat, bufferSize);
            }
            
            System.out.println("AudioRecord initialized successfully. Starting recording...");
            record.startRecording();
            System.out.println("SUCCESS: AudioRecord is recording!");
            
            File pcmFile = new File("/data/local/tmp/test_call_record.pcm");
            fos = new FileOutputStream(pcmFile);
            byte[] data = new byte[bufferSize];
            
            System.out.println("Writing PCM voice stream to " + pcmFile.getAbsolutePath() + " for 5 seconds...");
            long startTime = System.currentTimeMillis();
            while (System.currentTimeMillis() - startTime < 5000) {
                int readBytes = record.read(data, 0, data.length);
                if (readBytes > 0) {
                    fos.write(data, 0, readBytes);
                }
            }
            System.out.println("SUCCESS: Recorded file size = " + pcmFile.length() + " bytes");
            
        } catch (Exception e) {
            System.err.println("AudioRecord failed: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (record != null) {
                try {
                    record.stop();
                    record.release();
                } catch (Exception ignored) {}
            }
            if (fos != null) {
                try { fos.close(); } catch (Exception ignored) {}
            }
        }
    }

    private static void testMediaRecorder(Context context) {
        MediaRecorder recorder = null;
        try {
            recorder = new MediaRecorder(context);
            System.out.println("MediaRecorder instantiated.");
            
            recorder.setAudioSource(4); // VOICE_CALL
            recorder.setOutputFormat(1); // THREE_GPP
            recorder.setAudioEncoder(1); // AMR_NB
            
            File file = new File("/data/local/tmp/test_call_record.3gp");
            recorder.setOutputFile(file.getAbsolutePath());
            
            recorder.prepare();
            System.out.println("MediaRecorder prepared. Starting...");
            recorder.start();
            System.out.println("SUCCESS: MediaRecorder started recording!");
            Thread.sleep(5000);
            recorder.stop();
            System.out.println("SUCCESS: Saved call file size = " + file.length() + " bytes");
        } catch (Exception e) {
            System.err.println("MediaRecorder failed: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (recorder != null) {
                try {
                    recorder.release();
                } catch (Exception ignored) {}
            }
        }
    }
}

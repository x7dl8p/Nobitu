import android.media.AudioRecord;
import android.media.AudioFormat;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.AttributionSource;
import android.os.Looper;
import android.os.Process;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.lang.reflect.Method;
import java.lang.reflect.Field;

public class CallRecorderService {

    private static volatile boolean isRecording = false;
    private static FileOutputStream fos = null;
    private static AudioRecord record = null;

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
        
        @Override public String getPackageName() { return "com.android.shell"; }
        @Override public String getOpPackageName() { return "com.android.shell"; }
        @Override public String getAttributionTag() { return "default"; }

        @Override
        public AttributionSource getAttributionSource() {
            return attributionSource != null ? attributionSource : super.getAttributionSource();
        }
    }

    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: CallRecorderService <output_file_path>");
            System.exit(1);
        }
        String outputPath = args[0];
        System.out.println("Starting recorder targeting: " + outputPath);

        // Simple PID file so controlling script can kill us
        try {
            FileWriter pidFile = new FileWriter("/data/local/tmp/recorder.pid");
            pidFile.write(String.valueOf(Process.myPid()));
            pidFile.close();
        } catch (Exception e) {
            System.err.println("Warning: Could not write PID file: " + e.getMessage());
        }

        try {
            if (Looper.getMainLooper() == null) {
                Looper.prepareMainLooper();
            }

            Class<?> activityThreadClass = Class.forName("android.app.ActivityThread");
            Object at = activityThreadClass.getMethod("systemMain").invoke(null);

            try {
                Field sCurrentPackageNameField = activityThreadClass.getDeclaredField("sCurrentPackageName");
                sCurrentPackageNameField.setAccessible(true);
                sCurrentPackageNameField.set(null, "com.android.shell");
            } catch (Exception ignored) {}

            Context baseContext = (Context) activityThreadClass.getMethod("getSystemContext").invoke(at);
            MyContext context = new MyContext(baseContext);

            int audioSource = 4; // VOICE_CALL
            int sampleRate = 16000;
            int channelConfig = AudioFormat.CHANNEL_IN_MONO;
            int audioFormat = AudioFormat.ENCODING_PCM_16BIT;
            int bufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat);
            if (bufferSize < 0) {
                bufferSize = 4096;
            }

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

            File pcmFile = new File(outputPath);
            File parent = pcmFile.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            fos = new FileOutputStream(pcmFile);

            record.startRecording();
            isRecording = true;
            System.out.println("RECORDING_STARTED");

            // Setup shutdown hook to close streams when killed
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("Shutting down recorder...");
                cleanup();
            }));

            byte[] data = new byte[bufferSize];
            while (isRecording) {
                int readBytes = record.read(data, 0, data.length);
                if (readBytes > 0 && fos != null) {
                    fos.write(data, 0, readBytes);
                }
            }

        } catch (Exception e) {
            System.err.println("Fatal Error in CallRecorderService: " + e.getMessage());
            e.printStackTrace();
            cleanup();
            System.exit(1);
        }
    }

    private static synchronized void cleanup() {
        isRecording = false;
        try {
            if (record != null) {
                record.stop();
                record.release();
            }
        } catch (Exception ignored) {}
        try {
            if (fos != null) {
                fos.close();
            }
        } catch (Exception ignored) {}
        new File("/data/local/tmp/recorder.pid").delete();
        System.out.println("CLEANUP_COMPLETED");
    }
}

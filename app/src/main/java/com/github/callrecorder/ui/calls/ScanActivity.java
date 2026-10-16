package com.github.callrecorder.ui.calls;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.core.content.ContextCompat;

import com.github.callrecorder.databinding.ActivityScanBinding;
import com.github.callrecorder.util.ThemeHelper;
import com.github.callrecorder.util.Toasts;
import com.google.common.util.concurrent.ListenableFuture;

import java.util.List;

/** Camera with a photo-picker shortcut; reads phone numbers from the picture and offers actions. */
public class ScanActivity extends AppCompatActivity {

    public static final String EXTRA_NUMBERS = "numbers";
    private static final int REQ_CAMERA = 1;

    private ActivityScanBinding binding;
    private ImageCapture imageCapture;
    private NumberScanner scanner;
    private boolean busy;

    private final ActivityResultLauncher<PickVisualMediaRequest> pickPhoto =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) scan(uri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivityScanBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        scanner = new NumberScanner();

        binding.btnClose.setOnClickListener(v -> finish());
        binding.btnGallery.setOnClickListener(v -> pickPhoto.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build()));
        binding.btnShutter.setOnClickListener(v -> capture());

        if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, REQ_CAMERA);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_CAMERA) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startCamera();
            } else {
                binding.textHint.setText("Camera off · pick a photo instead");
            }
        }
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> future = ProcessCameraProvider.getInstance(this);
        future.addListener(() -> {
            try {
                ProcessCameraProvider provider = future.get();
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(binding.preview.getSurfaceProvider());
                imageCapture = new ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                        .build();
                provider.unbindAll();
                provider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture);
            } catch (Exception e) {
                binding.textHint.setText("Camera unavailable · pick a photo instead");
            }
        }, ContextCompat.getMainExecutor(this));
    }

    /** Frame goes straight to ML Kit with its sensor rotation, so text is never read sideways. */
    @androidx.annotation.OptIn(markerClass = androidx.camera.core.ExperimentalGetImage.class)
    private void capture() {
        if (busy || imageCapture == null) return;
        setBusy(true);
        imageCapture.takePicture(ContextCompat.getMainExecutor(this),
                new ImageCapture.OnImageCapturedCallback() {
                    @Override
                    public void onCaptureSuccess(@NonNull androidx.camera.core.ImageProxy proxy) {
                        if (proxy.getImage() == null) {
                            proxy.close();
                            setBusy(false);
                            return;
                        }
                        com.google.mlkit.vision.common.InputImage image =
                                com.google.mlkit.vision.common.InputImage.fromMediaImage(
                                        proxy.getImage(), proxy.getImageInfo().getRotationDegrees());
                        scanner.scan(image, resultCallback(proxy));
                    }

                    @Override
                    public void onError(@NonNull ImageCaptureException e) {
                        setBusy(false);
                        Toasts.show(ScanActivity.this, "Capture failed");
                    }
                });
    }

    private void scan(Uri uri) {
        setBusy(true);
        scanner.scan(this, uri, resultCallback(null));
    }

    /** {@code frame} is closed once OCR is done with it. */
    private NumberScanner.Callback resultCallback(androidx.camera.core.ImageProxy frame) {
        return new NumberScanner.Callback() {
            @Override
            public void onNumbers(List<String> numbers) {
                if (frame != null) frame.close();
                setBusy(false);
                if (isFinishing() || isDestroyed()) return;
                if (numbers.isEmpty()) {
                    Toasts.show(ScanActivity.this, "No number found");
                } else {
                    // Hand the numbers back; the Calls tab shows the sheet.
                    setResult(RESULT_OK, new Intent().putStringArrayListExtra(
                            EXTRA_NUMBERS, new java.util.ArrayList<>(numbers)));
                    finish();
                }
            }

            @Override
            public void onError() {
                if (frame != null) frame.close();
                setBusy(false);
                Toasts.show(ScanActivity.this, "Scan failed");
            }
        };
    }

    private void setBusy(boolean value) {
        busy = value;
        binding.progressScan.setVisibility(value ? View.VISIBLE : View.GONE);
        binding.btnShutter.setEnabled(!value);
        binding.btnGallery.setEnabled(!value);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        scanner.close();
    }
}

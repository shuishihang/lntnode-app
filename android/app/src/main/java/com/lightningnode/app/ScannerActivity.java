package com.lightningnode.app;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.DecodeHintType;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.PlanarYUVLuminanceSource;
import com.google.zxing.Result;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeReader;

import java.nio.ByteBuffer;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Full-screen native QR scanner. ZXing also handles dense QR payloads reliably. */
@OptIn(markerClass = ExperimentalGetImage.class)
public class ScannerActivity extends AppCompatActivity {
    private static final int PERMISSION_REQUEST = 42;
    private PreviewView previewView;
    private ExecutorService executor;
    private volatile boolean found;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTheme(R.style.AppTheme_NoActionBar);
        buildLayout();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, PERMISSION_REQUEST);
        }
    }

    private void buildLayout() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        previewView = new PreviewView(this);
        previewView.setImplementationMode(PreviewView.ImplementationMode.COMPATIBLE);
        previewView.setScaleType(PreviewView.ScaleType.FILL_CENTER);
        root.addView(previewView, new FrameLayout.LayoutParams(-1, -1));

        View shadeTop = new View(this);
        shadeTop.setBackgroundColor(Color.argb(105, 0, 0, 0));
        root.addView(shadeTop, new FrameLayout.LayoutParams(-1, dp(150)));

        View shadeBottom = new View(this);
        shadeBottom.setBackgroundColor(Color.argb(105, 0, 0, 0));
        FrameLayout.LayoutParams bottom = new FrameLayout.LayoutParams(-1, dp(180));
        bottom.bottomMargin = 0;
        root.addView(shadeBottom, bottom);

        int side = Math.min(getResources().getDisplayMetrics().widthPixels,
                getResources().getDisplayMetrics().heightPixels - dp(200));
        FrameLayout.LayoutParams frameParams = new FrameLayout.LayoutParams(side, side);
        frameParams.gravity = Gravity.CENTER;
        FrameLayout scanFrame = createScanFrame(side);
        scanFrame.setLayoutParams(frameParams);
        root.addView(scanFrame);

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(dp(20), dp(35), dp(20), dp(8));
        ImageView close = new ImageView(this);
        close.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
        close.setColorFilter(Color.WHITE);
        close.setContentDescription("关闭扫码");
        close.setPadding(dp(8), dp(8), dp(8), dp(8));
        close.setOnClickListener(v -> finish());
        topBar.addView(close, new LinearLayout.LayoutParams(dp(44), dp(44)));
        TextView title = new TextView(this);
        title.setText("扫描设备绑定二维码");
        title.setTextColor(Color.WHITE);
        title.setTextSize(18);
        title.setGravity(Gravity.CENTER);
        topBar.addView(title, new LinearLayout.LayoutParams(0, -2, 1));

        TextView tip = new TextView(this);
        tip.setText("请将二维码完整放入框内，保持手机稳定");
        tip.setTextColor(Color.WHITE);
        tip.setTextSize(15);
        tip.setGravity(Gravity.CENTER);
        tip.setPadding(dp(25), dp(16), dp(25), dp(25));
        FrameLayout.LayoutParams topParams = new FrameLayout.LayoutParams(-1, -2, Gravity.TOP);
        root.addView(topBar, topParams);
        FrameLayout.LayoutParams tipParams = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
        root.addView(tip, tipParams);
        setContentView(root);
    }

    private FrameLayout createScanFrame(int size) {
        FrameLayout frame = new FrameLayout(this);
        frame.setBackgroundColor(Color.TRANSPARENT);
        // Four bright corners provide a clear target without covering QR data.
        int stroke = dp(4), corner = dp(28);
        for (int i = 0; i < 4; i++) {
            boolean top = i < 2;
            boolean left = i % 2 == 0;
            View horizontal = new View(this);
            horizontal.setBackgroundColor(Color.parseColor("#EE4E73"));
            FrameLayout.LayoutParams hp = new FrameLayout.LayoutParams(corner, stroke);
            if (top) hp.topMargin = 0; else hp.bottomMargin = 0;
            hp.leftMargin = left ? 0 : size - corner;
            frame.addView(horizontal, hp);
            View vertical = new View(this);
            vertical.setBackgroundColor(Color.parseColor("#EE4E73"));
            FrameLayout.LayoutParams vp = new FrameLayout.LayoutParams(stroke, corner);
            if (top) vp.topMargin = 0; else vp.bottomMargin = 0;
            vp.leftMargin = left ? 0 : size - stroke;
            frame.addView(vertical, vp);
        }
        return frame;
    }

    private void startCamera() {
        executor = Executors.newSingleThreadExecutor();
        ListenableFuture<ProcessCameraProvider> future = ProcessCameraProvider.getInstance(this);
        future.addListener(() -> {
            try {
                ProcessCameraProvider provider = future.get();
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());
                ImageAnalysis analysis = new ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();
                analysis.setAnalyzer(executor, this::analyze);
                provider.unbindAll();
                provider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis);
            } catch (Exception e) {
                android.util.Log.e("Scanner", "CameraX bind failed", e);
                runOnUiThread(() -> {
                    Toast.makeText(this, "摄像头异常: " + e.getClass().getSimpleName() + " " + e.getMessage(), Toast.LENGTH_LONG).show();
                    finish();
                });
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void analyze(ImageProxy image) {
        if (found) { image.close(); return; }
        try {
            ByteBuffer buffer = image.getPlanes()[0].getBuffer();
            int width = image.getWidth(), height = image.getHeight();
            int rowStride = image.getPlanes()[0].getRowStride();
            int pixelStride = image.getPlanes()[0].getPixelStride();
            byte[] packed = new byte[width * height];
            if (rowStride == width && pixelStride == 1) {
                buffer.get(packed);
            } else {
                byte[] raw = new byte[buffer.remaining()];
                buffer.get(raw);
                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        packed[y * width + x] = raw[y * rowStride + x * pixelStride];
                    }
                }
            }
            int rotation = image.getImageInfo().getRotationDegrees();
            if (rotation == 90 || rotation == 180 || rotation == 270) {
                byte[] rotated = new byte[width * height];
                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        int nx, ny;
                        if (rotation == 90) { nx = height - 1 - y; ny = x; }
                        else if (rotation == 180) { nx = width - 1 - x; ny = height - 1 - y; }
                        else { nx = y; ny = width - 1 - x; }
                        rotated[ny * height + nx] = packed[y * width + x];
                    }
                }
                packed = rotated;
                int swap = width; width = height; height = swap;
            }
            PlanarYUVLuminanceSource source = new PlanarYUVLuminanceSource(
                    packed, width, height, 0, 0, width, height, false);
            Map<DecodeHintType, Object> hints = new EnumMap<>(DecodeHintType.class);
            hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
            hints.put(DecodeHintType.POSSIBLE_FORMATS,
                    EnumSet.of(BarcodeFormat.QR_CODE, BarcodeFormat.DATA_MATRIX));
            hints.put(DecodeHintType.CHARACTER_SET, "UTF-8");
            Result result = new MultiFormatReader().decode(
                    new BinaryBitmap(new HybridBinarizer(source)), hints);
            if (result != null && result.getText() != null && !found) {
                found = true;
                runOnUiThread(() -> {
                    Intent data = new Intent();
                    data.putExtra("text", result.getText());
                    data.putExtra("format", result.getBarcodeFormat().name());
                    setResult(RESULT_OK, data);
                    finish();
                });
            }
        } catch (Exception ignored) {
            // Normal frame miss; the analyzer continuously tries the next frame.
        } finally {
            image.close();
        }
    }

    @Override
    public void onRequestPermissionsResult(int code, @NonNull String[] permissions, @NonNull int[] results) {
        super.onRequestPermissionsResult(code, permissions, results);
        if (code == PERMISSION_REQUEST) {
            if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) startCamera();
            else { Toast.makeText(this, "需要摄像头权限才能扫码", Toast.LENGTH_LONG).show(); finish(); }
        }
    }

    @Override
    protected void onDestroy() {
        if (executor != null) executor.shutdownNow();
        super.onDestroy();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}

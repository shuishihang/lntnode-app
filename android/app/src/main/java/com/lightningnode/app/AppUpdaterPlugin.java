package com.lightningnode.app;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.Settings;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@CapacitorPlugin(name = "AppUpdater")
public class AppUpdaterPlugin extends Plugin {
    private static final String UPDATE_URL = "http://162.14.106.50:18090/downloads/version.json";
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private int currentVersionCode() {
        try {
            return getContext().getPackageManager().getPackageInfo(getContext().getPackageName(), 0).versionCode;
        } catch (Exception e) { return 0; }
    }

    @PluginMethod
    public void checkUpdate(PluginCall call) {
        executor.execute(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(UPDATE_URL);
                conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.setRequestProperty("Cache-Control", "no-cache");
                if (conn.getResponseCode() != 200) throw new Exception("HTTP " + conn.getResponseCode());
                StringBuilder body = new StringBuilder();
                try (InputStream in = conn.getInputStream()) {
                    byte[] buf = new byte[4096];
                    int n;
                    while ((n = in.read(buf)) != -1) body.append(new String(buf, 0, n, "UTF-8"));
                }
                JSONObject root = new JSONObject(body.toString()).getJSONObject("data");
                JSObject ret = new JSObject();
                boolean nativeUpdate = root.getInt("versionCode") > currentVersionCode();
                JSObject info = new JSObject();
                info.put("versionCode", root.getInt("versionCode"));
                info.put("versionName", root.optString("versionName", ""));
                info.put("releaseNotes", root.optString("releaseNotes", ""));
                info.put("apkUrl", root.getString("apkUrl"));
                info.put("sha256", root.optString("sha256", ""));
                info.put("webVersion", root.optString("webVersion", ""));
                info.put("webUrl", root.optString("webUrl", ""));
                info.put("webSha256", root.optString("webSha256", ""));
                info.put("nativeUpdateAvailable", nativeUpdate);
                ret.put("update", info);
                call.resolve(ret);
            } catch (Exception e) {
                // Update checks must never block app startup.
                JSObject ret = new JSObject();
                ret.put("update", null);
                call.resolve(ret);
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    /**
     * Full APK update: download via plain HTTP (no DownloadManager, which is a
     * common crash source on vendor ROMs), verify SHA-256, then open the
     * system installer. Every failure path resolves into a toast + reject
     * instead of throwing, so the app can never crash while updating.
     */
    @PluginMethod
    public void installUpdate(PluginCall call) {
        String apkUrl = call.getString("apkUrl");
        String expectedHash = call.getString("sha256", "");
        if (apkUrl == null || !(apkUrl.startsWith("https://") || apkUrl.startsWith("http://162.14.106.50:18090/downloads/"))) {
            call.reject("Invalid update URL"); return;
        }
        Activity activity = getActivity();
        if (activity == null || activity.isFinishing()) {
            call.reject("NO_ACTIVITY"); return;
        }
        // Install permission must be granted BEFORE downloading; otherwise the
        // download would dead-end with no installer allowed to run.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !getContext().getPackageManager().canRequestPackageInstalls()) {
            toastOnUi("请允许「闪电节点」安装未知应用，授权后返回自动继续更新");
            openUnknownSourceSettings(activity);
            call.reject("INSTALL_PERMISSION_REQUIRED");
            return;
        }
        toastOnUi("开始下载更新，完成后自动安装");
        executor.execute(() -> {
            File apkFile = null;
            try {
                File dir = getContext().getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                if (dir == null) throw new Exception("No download directory");
                apkFile = new File(dir, "lightning-node-update.apk");
                if (apkFile.exists() && !apkFile.delete()) throw new Exception("Cannot replace old APK");

                HttpURLConnection conn = (HttpURLConnection) new URL(apkUrl).openConnection();
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(60000);
                conn.setRequestProperty("Cache-Control", "no-cache");
                if (conn.getResponseCode() != 200) throw new Exception("HTTP " + conn.getResponseCode());
                try (InputStream in = conn.getInputStream(); FileOutputStream out = new FileOutputStream(apkFile)) {
                    byte[] buf = new byte[8192];
                    long total = 0;
                    int n;
                    while ((n = in.read(buf)) != -1) { out.write(buf, 0, n); total += n; }
                    if (total < 1024) throw new Exception("Downloaded file too small");
                }
                conn.disconnect();

                if (!expectedHash.isEmpty()) {
                    String actual = sha256(apkFile);
                    if (!actual.equalsIgnoreCase(expectedHash)) throw new Exception("APK checksum mismatch");
                }
                Activity ui = getActivity();
                if (ui == null) return;
                final File apkFinal = apkFile;
                ui.runOnUiThread(() -> openInstaller(apkFinal, call));
            } catch (Exception e) {
                if (apkFile != null) apkFile.delete();
                toastOnUi("更新失败：" + e.getMessage());
                call.reject("UPDATE_FAILED", e);
            }
        });
    }

    private void openInstaller(File apk, PluginCall call) {
        Activity activity = getActivity();
        if (activity == null) return;
        try {
            Uri uri = FileProvider.getUriForFile(getContext(), getContext().getPackageName() + ".fileprovider", apk);
            Intent install = new Intent(Intent.ACTION_VIEW);
            install.setDataAndType(uri, "application/vnd.android.package-archive");
            install.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            activity.startActivity(install);
            call.resolve();
        } catch (Exception e) {
            apk.delete();
            toastOnUi("无法安装：" + e.getMessage());
            call.reject("INSTALL_FAILED", e);
        }
    }

    /** Best-effort jump to the "install unknown apps" settings page. */
    private void openUnknownSourceSettings(Activity activity) {
        try {
            Intent settings = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + getContext().getPackageName()));
            activity.startActivity(settings.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Exception e) {
            try {
                activity.startActivity(new Intent(Settings.ACTION_SECURITY_SETTINGS)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            } catch (Exception ignored) { }
        }
    }

    /** Toasts must always run on the UI thread; never let them crash the app. */
    private void toastOnUi(String msg) {
        Activity activity = getActivity();
        if (activity == null || activity.isFinishing()) return;
        activity.runOnUiThread(() -> {
            try { Toast.makeText(getContext(), msg, Toast.LENGTH_LONG).show(); } catch (Exception ignored) { }
        });
    }

    private static String sha256(File file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (FileInputStream in = new FileInputStream(file)) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) digest.update(buf, 0, n);
        }
        StringBuilder hex = new StringBuilder();
        for (byte b : digest.digest()) hex.append(String.format("%02x", b));
        return hex.toString();
    }

    /**
     * Hot update of the embedded web assets (no APK install needed).
     * Downloads a zip of the built dist/, verifies SHA-256, extracts to
     * filesDir/web/<version>/ and resolves with the extracted path. The JS
     * side then switches the WebView base path to that directory (Capacitor
     * built-in WebView plugin: setServerBasePath + persistServerBasePath).
     */
    @PluginMethod
    public void downloadWebBundle(PluginCall call) {
        String zipUrl = call.getString("url");
        final String expectedHash = call.getString("sha256", "");
        final String version = call.getString("version", "");
        if (zipUrl == null || !(zipUrl.startsWith("https://") || zipUrl.startsWith("http://162.14.106.50:18090/"))) {
            call.reject("INVALID_WEB_URL"); return;
        }
        executor.execute(() -> {
            File zip = null;
            try {
                File dir = new File(getContext().getFilesDir(), "web");
                if (!dir.exists() && !dir.mkdirs()) throw new Exception("Cannot create web dir");
                zip = File.createTempFile("web-", ".zip", dir);

                HttpURLConnection conn = (HttpURLConnection) new URL(zipUrl).openConnection();
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(30000);
                conn.setRequestProperty("Cache-Control", "no-cache");
                if (conn.getResponseCode() != 200) throw new Exception("HTTP " + conn.getResponseCode());
                try (InputStream in = conn.getInputStream(); FileOutputStream out = new FileOutputStream(zip)) {
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
                }
                conn.disconnect();

                if (!expectedHash.isEmpty()) {
                    String actual = sha256(zip);
                    if (!actual.equalsIgnoreCase(expectedHash)) throw new Exception("Bundle checksum mismatch");
                }

                File target = new File(dir, version.isEmpty() ? "hot" : version);
                unzip(zip, target);

                JSObject ret = new JSObject();
                ret.put("path", target.getAbsolutePath());
                call.resolve(ret);
            } catch (Exception e) {
                if (zip != null) zip.delete();
                call.reject("WEB_DOWNLOAD_FAILED", e);
            }
        });
    }

    /** Point the WebView back at the assets bundled in the APK and clear the persisted override. */
    @PluginMethod
    public void resetWebBasePath(PluginCall call) {
        getContext()
            .getSharedPreferences("CapWebViewSettings", android.content.Context.MODE_PRIVATE)
            .edit()
            .remove("serverBasePath")
            .apply();
        bridge.setServerAssetPath("public");
        call.resolve();
    }

    private static void unzip(File zip, File target) throws Exception {
        if (target.exists()) deleteRecursive(target);
        if (!target.mkdirs()) throw new Exception("Cannot create target dir");
        try (ZipInputStream zin = new ZipInputStream(new FileInputStream(zip))) {
            ZipEntry entry;
            while ((entry = zin.getNextEntry()) != null) {
                File out = new File(target, entry.getName());
                String canonical = target.getCanonicalPath() + File.separator;
                if (!out.getCanonicalPath().startsWith(canonical)) continue; // zip-slip guard
                if (entry.isDirectory()) {
                    out.mkdirs();
                    continue;
                }
                File parent = out.getParentFile();
                if (parent != null && !parent.exists()) parent.mkdirs();
                try (FileOutputStream fos = new FileOutputStream(out)) {
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = zin.read(buf)) != -1) fos.write(buf, 0, n);
                }
                zin.closeEntry();
            }
        }
        if (!new File(target, "index.html").exists()) throw new Exception("Bundle missing index.html");
    }

    private static void deleteRecursive(File f) {
        File[] children = f.listFiles();
        if (children != null) for (File c : children) deleteRecursive(c);
        f.delete();
    }

    @Override protected void handleOnDestroy() {
        // Do NOT shut down the executor here: an in-flight download callback
        // would hit RejectedExecutionException on the main thread and crash.
        // The plugin instance (and its executor) is garbage-collected with the
        // bridge anyway.
        super.handleOnDestroy();
    }
}

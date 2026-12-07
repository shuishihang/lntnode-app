package com.lightningnode.app;

import android.app.Activity;
import android.content.Intent;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/**
 * requestCodes MUST include 1001: Bridge.onActivityResult routes the scanner
 * activity's result back to this plugin only for request codes declared here.
 * Missing it made every successful scan hang forever (result dropped to the
 * Cordova shim) — the JS promise never resolved, so the bind form never filled.
 */
@CapacitorPlugin(name = "QrScanner", requestCodes = { 1001 })
public class QrScannerPlugin extends Plugin {
    private PluginCall pendingCall;

    @PluginMethod
    public void scan(PluginCall call) {
        if (pendingCall != null) {
            // A previous call was left dangling (e.g. the scanner activity was
            // killed by the system). Release it so scanning stays usable.
            pendingCall.reject("Scan superseded", "SCAN_CANCELLED");
            pendingCall = null;
        }
        pendingCall = call;
        Intent intent = new Intent(getContext(), ScannerActivity.class);
        startActivityForResult(call, intent, 1001);
    }

    @Override
    protected void handleOnActivityResult(int requestCode, int resultCode, Intent data) {
        super.handleOnActivityResult(requestCode, resultCode, data);
        if (requestCode != 1001 || pendingCall == null) return;
        PluginCall call = pendingCall;
        pendingCall = null;
        if (resultCode != Activity.RESULT_OK || data == null) {
            // reject(message, code) — the second arg is the machine-readable
            // code; passing only the message made the JS side treat every
            // cancel/failure as a camera error.
            call.reject("Scan cancelled", "SCAN_CANCELLED");
            return;
        }
        JSObject ret = new JSObject();
        ret.put("text", data.getStringExtra("text"));
        ret.put("format", data.getStringExtra("format"));
        call.resolve(ret);
    }
}

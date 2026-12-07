package com.lightningnode.app;

import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        // CRITICAL: register BEFORE super.onCreate(). BridgeActivity.onCreate
        // builds the bridge (calls load()), so plugins registered afterwards
        // are silently dropped — every scan/update call then rejects with
        // "unimplemented" (the v1.1~v1.6 camera/updater regression).
        registerPlugin(QrScannerPlugin.class);
        registerPlugin(AppUpdaterPlugin.class);
        super.onCreate(savedInstanceState);
    }
}

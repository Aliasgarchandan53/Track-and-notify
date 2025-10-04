package com.example.app;

import android.content.Intent;
import android.os.Build;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "Emergency")
public class EmergencyPlugin extends Plugin {
    
    private static final String TAG = "EmergencyPlugin";
    
    @Override
    public void load() {
        super.load();
        Log.d(TAG, "========== EmergencyPlugin LOADED ==========");
        
        // Inject JavaScript interface using WebView's addJavascriptInterface
        try {
            WebView webView = getBridge().getWebView();
            webView.post(() -> {
                webView.addJavascriptInterface(new AndroidEmergencyInterface(), "AndroidEmergency");
                Log.d(TAG, "✓ AndroidEmergency interface injected successfully");
            });
        } catch (Exception e) {
            Log.e(TAG, "Failed to inject AndroidEmergency interface", e);
        }
    }
    
    @PluginMethod
    public void startEmergency(PluginCall call) {
        Log.d(TAG, "========== startEmergency called ==========");
        startEmergencyService();
        
        JSObject ret = new JSObject();
        ret.put("success", true);
        call.resolve(ret);
    }
    
    @PluginMethod
    public void stopEmergency(PluginCall call) {
        Log.d(TAG, "========== stopEmergency called ==========");
        stopEmergencyService();
        
        JSObject ret = new JSObject();
        ret.put("success", true);
        call.resolve(ret);
    }
    
    private void startEmergencyService() {
        Log.d(TAG, "▶ Starting EmergencyService...");
        Intent intent = new Intent(getContext(), EmergencyService.class);
        intent.setAction("START_EMERGENCY");
        
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                getContext().startForegroundService(intent);
                Log.d(TAG, "✓ Foreground service started");
            } else {
                getContext().startService(intent);
                Log.d(TAG, "✓ Service started");
            }
        } catch (Exception e) {
            Log.e(TAG, "✗ ERROR starting service", e);
        }
    }
    
    private void stopEmergencyService() {
        Log.d(TAG, "■ Stopping EmergencyService...");
        Intent intent = new Intent(getContext(), EmergencyService.class);
        intent.setAction("STOP_EMERGENCY");
        
        try {
            getContext().startService(intent);
            Log.d(TAG, "✓ Stop command sent");
        } catch (Exception e) {
            Log.e(TAG, "✗ ERROR stopping service", e);
        }
    }
    
    // Inner class for JavaScript interface
    public class AndroidEmergencyInterface {
        
        @JavascriptInterface
        public void startEmergencyRing() {
            Log.d(TAG, "🚨 startEmergencyRing called from JavaScript");
            startEmergencyService();
        }
        
        @JavascriptInterface
        public void stopEmergencyRing() {
            Log.d(TAG, "🛑 stopEmergencyRing called from JavaScript");
            stopEmergencyService();
        }
    }
}
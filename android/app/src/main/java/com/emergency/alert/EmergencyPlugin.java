package com.emergency.alert;

import android.content.Intent;
import android.os.Build;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "Emergency")
public class EmergencyPlugin extends Plugin {
    
    @Override
    public void load() {
        super.load();
        
        // Inject JavaScript interface to listen for custom events
        WebView webView = bridge.getWebView();
        webView.addJavascriptInterface(new WebAppInterface(), "AndroidEmergency");
    }
    
    @PluginMethod
    public void startEmergency(PluginCall call) {
        Intent intent = new Intent(getContext(), EmergencyService.class);
        intent.setAction("START_EMERGENCY");
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getContext().startForegroundService(intent);
        } else {
            getContext().startService(intent);
        }
        
        call.resolve();
    }
    
    @PluginMethod
    public void stopEmergency(PluginCall call) {
        Intent intent = new Intent(getContext(), EmergencyService.class);
        intent.setAction("STOP_EMERGENCY");
        getContext().startService(intent);
        
        call.resolve();
    }
    
    // JavaScript interface to allow web layer to trigger native methods
    public class WebAppInterface {
        
        @JavascriptInterface
        public void startEmergencyRing() {
            Intent intent = new Intent(getContext(), EmergencyService.class);
            intent.setAction("START_EMERGENCY");
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                getContext().startForegroundService(intent);
            } else {
                getContext().startService(intent);
            }
        }
        
        @JavascriptInterface
        public void stopEmergencyRing() {
            Intent intent = new Intent(getContext(), EmergencyService.class);
            intent.setAction("STOP_EMERGENCY");
            getContext().startService(intent);
        }
    }
}
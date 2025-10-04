package com.example.app;

import android.content.Intent;
import android.os.Bundle;
import android.os.Build;
import android.util.Log;
import android.view.WindowManager;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    
    private static final String TAG = "MainActivity";
    
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        Log.d(TAG, "MainActivity onCreate called");
        
        // Register the EmergencyPlugin
        registerPlugin(EmergencyPlugin.class);
        Log.d(TAG, "EmergencyPlugin registered");
        
        // Allow app to show when locked and turn screen on
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON |
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            );
        }
    }
    
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        
        // Check if launched from emergency notification
        if (intent != null && intent.hasExtra("emergency")) {
            boolean isEmergency = intent.getBooleanExtra("emergency", false);
            if (isEmergency) {
                Log.d(TAG, "Launched from emergency notification");
                // Start emergency service
                Intent serviceIntent = new Intent(this, EmergencyService.class);
                serviceIntent.setAction("START_EMERGENCY");
                
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(serviceIntent);
                } else {
                    startService(serviceIntent);
                }
            }
        }
    }
}
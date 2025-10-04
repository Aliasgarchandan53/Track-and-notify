package com.example.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.PowerManager;
import android.os.Vibrator;
import android.util.Log;

import androidx.core.app.NotificationCompat;

public class EmergencyService extends Service {
    
    private static final String TAG = "EmergencyService";
    private static final String CHANNEL_ID = "emergency_channel";
    private static final int NOTIFICATION_ID = 9999;
    
    private MediaPlayer mediaPlayer;
    private PowerManager.WakeLock wakeLock;
    private Vibrator vibrator;
    
    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "========== EmergencyService CREATED ==========");
        
        // Create notification channel
        createNotificationChannel();
        
        // Acquire wake lock to keep screen on and device awake
        PowerManager powerManager = (PowerManager) getSystemService(Context.POWER_SERVICE);
        wakeLock = powerManager.newWakeLock(
            PowerManager.FULL_WAKE_LOCK | 
            PowerManager.ACQUIRE_CAUSES_WAKEUP | 
            PowerManager.ON_AFTER_RELEASE,
            "EmergencyAlert::WakeLock"
        );
        
        // Get vibrator
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        
        Log.d(TAG, "EmergencyService initialization complete");
    }
    
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "========== onStartCommand called ==========");
        
        if (intent != null) {
            String action = intent.getAction();
            Log.d(TAG, "Action received: " + action);
            
            if ("START_EMERGENCY".equals(action)) {
                startEmergency();
            } else if ("STOP_EMERGENCY".equals(action)) {
                stopEmergency();
            }
        } else {
            Log.w(TAG, "Intent is null in onStartCommand");
        }
        
        return START_STICKY;
    }
    
    private void startEmergency() {
        Log.d(TAG, "========== STARTING EMERGENCY ALERT ==========");
        
        // Acquire wake lock - device will stay awake
        if (!wakeLock.isHeld()) {
            wakeLock.acquire(10*60*1000L); // 10 minutes max for safety
            Log.d(TAG, "✓ Wake lock acquired - device will stay awake");
        }
        
        // Start foreground with notification
        startForeground(NOTIFICATION_ID, createNotification());
        Log.d(TAG, "✓ Foreground service started with notification");
        
        // Start alarm sound
        startAlarmSound();
        
        // Start vibration
        if (vibrator != null && vibrator.hasVibrator()) {
            long[] pattern = {0, 1000, 500}; // Vibrate 1s, pause 0.5s, repeat
            vibrator.vibrate(pattern, 0);
            Log.d(TAG, "✓ Vibration started");
        }
        
        Log.d(TAG, "========== EMERGENCY ALERT ACTIVE ==========");
    }
    
    private void stopEmergency() {
        Log.d(TAG, "========== STOPPING EMERGENCY ALERT ==========");
        
        // Stop alarm sound
        stopAlarmSound();
        
        // Stop vibration
        if (vibrator != null) {
            vibrator.cancel();
            Log.d(TAG, "✓ Vibration stopped");
        }
        
        // Release wake lock
        if (wakeLock != null && wakeLock.isHeld()) {
            wakeLock.release();
            Log.d(TAG, "✓ Wake lock released");
        }
        
        // Stop foreground and remove notification
        stopForeground(true);
        stopSelf();
        
        Log.d(TAG, "========== EMERGENCY ALERT STOPPED ==========");
    }
    
    private void startAlarmSound() {
        try {
            Log.d(TAG, "--- Starting alarm sound ---");
            
            if (mediaPlayer == null) {
                // Try to use custom siren from resources
                int resId = getResources().getIdentifier("siren", "raw", getPackageName());
                Log.d(TAG, "Resource ID for 'siren': " + resId);
                
                if (resId != 0) {
                    // Custom siren exists
                    Log.d(TAG, "Using custom siren.mp3 from resources");
                    mediaPlayer = MediaPlayer.create(this, resId);
                } else {
                    // Fallback to system alarm sound
                    Log.w(TAG, "Custom siren not found, using system alarm sound");
                    Uri alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
                    if (alarmUri == null) {
                        alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
                    }
                    Log.d(TAG, "System alarm URI: " + alarmUri);
                    
                    mediaPlayer = new MediaPlayer();
                    mediaPlayer.setDataSource(this, alarmUri);
                    mediaPlayer.prepare();
                }
                
                if (mediaPlayer == null) {
                    Log.e(TAG, "Failed to create MediaPlayer!");
                    return;
                }
                
                Log.d(TAG, "✓ MediaPlayer created successfully");
                
                // Set audio attributes for ALARM stream
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    AudioAttributes attributes = new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build();
                    mediaPlayer.setAudioAttributes(attributes);
                    Log.d(TAG, "✓ Audio attributes set to ALARM stream (Android 5+)");
                } else {
                    mediaPlayer.setAudioStreamType(AudioManager.STREAM_ALARM);
                    Log.d(TAG, "✓ Audio stream set to ALARM (legacy)");
                }
                
                // Set looping - will play indefinitely until stopped
                mediaPlayer.setLooping(true);
                Log.d(TAG, "✓ Looping enabled - will play until stopped");
                
                // Set volume to maximum
                AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
                if (audioManager != null) {
                    int maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM);
                    int currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_ALARM);
                    Log.d(TAG, "Current alarm volume: " + currentVolume + "/" + maxVolume);
                    
                    // Set to 80% of max to avoid distortion
                    int targetVolume = (int)(maxVolume * 0.8);
                    audioManager.setStreamVolume(AudioManager.STREAM_ALARM, targetVolume, 0);
                    Log.d(TAG, "✓ Alarm volume set to: " + targetVolume + "/" + maxVolume);
                }
                
                mediaPlayer.setVolume(1.0f, 1.0f);
                Log.d(TAG, "✓ MediaPlayer volume set to maximum");
            }
            
            if (!mediaPlayer.isPlaying()) {
                mediaPlayer.start();
                Log.d(TAG, "========== 🔊 ALARM SOUND PLAYING 🔊 ==========");
            } else {
                Log.d(TAG, "MediaPlayer already playing");
            }
            
        } catch (Exception e) {
            Log.e(TAG, "ERROR starting alarm sound: " + e.getMessage(), e);
            e.printStackTrace();
        }
    }
    
    private void stopAlarmSound() {
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                    Log.d(TAG, "✓ Alarm sound stopped");
                }
                mediaPlayer.release();
                mediaPlayer = null;
                Log.d(TAG, "✓ MediaPlayer released");
            } catch (Exception e) {
                Log.e(TAG, "Error stopping alarm sound", e);
            }
        }
    }
    
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Emergency Alerts",
                NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Critical emergency notifications");
            channel.enableVibration(true);
            channel.setSound(null, null); // We handle sound separately
            
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
    
    private Notification createNotification() {
        Intent stopIntent = new Intent(this, EmergencyService.class);
        stopIntent.setAction("STOP_EMERGENCY");
        PendingIntent stopPendingIntent = PendingIntent.getService(
            this, 
            0, 
            stopIntent, 
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        
        Intent openIntent = new Intent(this, MainActivity.class);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent openPendingIntent = PendingIntent.getActivity(
            this, 
            0, 
            openIntent, 
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("🚨 EMERGENCY ALERT")
            .setContentText("Tap STOP to silence alarm | Tap here to open app")
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setOngoing(true)
            .setAutoCancel(false)
            .setContentIntent(openPendingIntent)
            .addAction(
                android.R.drawable.ic_delete,
                "STOP ALARM",
                stopPendingIntent
            );
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            builder.setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE);
        }
        
        return builder.build();
    }
    
    @Override
    public void onDestroy() {
        Log.d(TAG, "========== EmergencyService DESTROYED ==========");
        stopAlarmSound();
        
        if (vibrator != null) {
            vibrator.cancel();
        }
        
        if (wakeLock != null && wakeLock.isHeld()) {
            wakeLock.release();
        }
        
        super.onDestroy();
    }
    
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
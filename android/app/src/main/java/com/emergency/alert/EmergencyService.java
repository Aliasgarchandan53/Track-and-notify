package com.emergency.alert;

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
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.PowerManager;
import android.os.Vibrator;
import androidx.core.app.NotificationCompat;
import android.util.Log;

public class EmergencyService extends Service {

    private static final String TAG = "EmergencyService";
    private static final String CHANNEL_ID = "emergency_channel";
    private static final int NOTIFICATION_ID = 9999;
    private static final long MAX_RING_DURATION = 120000; // 2 minutes

    private MediaPlayer mediaPlayer;
    private PowerManager.WakeLock wakeLock;
    private Vibrator vibrator;
    private Handler timeoutHandler;
    private Runnable timeoutRunnable;

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "EmergencyService created");

        // Create notification channel
        createNotificationChannel();

        // Acquire wake lock
        PowerManager powerManager = (PowerManager) getSystemService(Context.POWER_SERVICE);
        wakeLock = powerManager.newWakeLock(
                PowerManager.FULL_WAKE_LOCK |
                        PowerManager.ACQUIRE_CAUSES_WAKEUP |
                        PowerManager.ON_AFTER_RELEASE,
                "EmergencyAlert::WakeLock");

        // Get vibrator
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);

        // Setup timeout handler
        timeoutHandler = new Handler();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "onStartCommand called");

        if (intent != null) {
            String action = intent.getAction();

            if ("START_EMERGENCY".equals(action)) {
                startEmergency();
            } else if ("STOP_EMERGENCY".equals(action)) {
                stopEmergency();
            }
        }

        return START_STICKY;
    }

    private void startEmergency() {
        Log.d(TAG, "Starting emergency alert");

        // Acquire wake lock
        if (!wakeLock.isHeld()) {
            wakeLock.acquire(MAX_RING_DURATION);
        }

        // Start foreground with notification
        startForeground(NOTIFICATION_ID, createNotification());

        // Start alarm sound
        startAlarmSound();

        // Start vibration
        if (vibrator != null && vibrator.hasVibrator()) {
            long[] pattern = { 0, 500, 500 }; // Vibrate 500ms, pause 500ms, repeat
            vibrator.vibrate(pattern, 0);
        }

        // Set timeout to auto-stop after 2 minutes
        timeoutRunnable = () -> {
            Log.d(TAG, "Emergency timeout reached - auto stopping");
            stopEmergency();
        };
        timeoutHandler.postDelayed(timeoutRunnable, MAX_RING_DURATION);
    }

    private void stopEmergency() {
        Log.d(TAG, "Stopping emergency alert");

        // Stop alarm sound
        stopAlarmSound();

        // Stop vibration
        if (vibrator != null) {
            vibrator.cancel();
        }

        // Release wake lock
        if (wakeLock != null && wakeLock.isHeld()) {
            wakeLock.release();
        }

        // Cancel timeout
        if (timeoutHandler != null && timeoutRunnable != null) {
            timeoutHandler.removeCallbacks(timeoutRunnable);
        }

        // Stop foreground and remove notification
        stopForeground(true);
        stopSelf();
    }

    // private void startAlarmSound() {
    // try {
    // if (mediaPlayer == null) {
    // // Try to load siren from resources
    // int resId = getResources().getIdentifier("siren", "raw", getPackageName());

    // if (resId == 0) {
    // Log.e(TAG, "siren.mp3 not found in res/raw/ - skipping audio");
    // return;
    // }

    // mediaPlayer = MediaPlayer.create(this, resId);

    // if (mediaPlayer == null) {
    // Log.e(TAG, "Failed to create MediaPlayer - check if siren.mp3 exists in
    // res/raw/");
    // return;
    // }

    // // Set audio attributes for alarm
    // if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
    // AudioAttributes attributes = new AudioAttributes.Builder()
    // .setUsage(AudioAttributes.USAGE_ALARM)
    // .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
    // .build();
    // mediaPlayer.setAudioAttributes(attributes);
    // } else {
    // mediaPlayer.setAudioStreamType(AudioManager.STREAM_ALARM);
    // }

    // // Set looping
    // mediaPlayer.setLooping(true);

    // // Set volume to maximum
    // AudioManager audioManager = (AudioManager)
    // getSystemService(Context.AUDIO_SERVICE);
    // if (audioManager != null) {
    // int maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM);
    // audioManager.setStreamVolume(AudioManager.STREAM_ALARM, maxVolume, 0);
    // }

    // mediaPlayer.setVolume(1.0f, 1.0f);
    // }

    // if (!mediaPlayer.isPlaying()) {
    // mediaPlayer.start();
    // Log.d(TAG, "Alarm sound started");
    // }

    // } catch (Exception e) {
    // Log.e(TAG, "Error starting alarm sound", e);
    // }
    // }
    private void startAlarmSound() {
        try {
            Log.d(TAG, "startAlarmSound() called");

            if (mediaPlayer == null) {
                // Check if resource exists
                int resId = getResources().getIdentifier("siren", "raw", getPackageName());
                Log.d(TAG, "Resource ID for siren: " + resId);

                if (resId == 0) {
                    Log.e(TAG, "siren.mp3 not found in res/raw/");
                    return;
                }

                // Use raw resource siren.mp3
                mediaPlayer = MediaPlayer.create(this, resId);

                if (mediaPlayer == null) {
                    Log.e(TAG, "MediaPlayer.create() returned null - file may be invalid");
                    return;
                }

                Log.d(TAG, "MediaPlayer created successfully");

                // Set audio attributes for alarm
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    AudioAttributes attributes = new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build();
                    mediaPlayer.setAudioAttributes(attributes);
                    Log.d(TAG, "Audio attributes set to ALARM stream");
                } else {
                    mediaPlayer.setAudioStreamType(AudioManager.STREAM_ALARM);
                    Log.d(TAG, "Audio stream set to ALARM (legacy)");
                }

                // Set looping
                mediaPlayer.setLooping(true);
                Log.d(TAG, "Looping enabled");

                // Set volume to maximum
                AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
                if (audioManager != null) {
                    int maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM);
                    int currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_ALARM);
                    Log.d(TAG, "Alarm volume: " + currentVolume + "/" + maxVolume);

                    // Set to max
                    audioManager.setStreamVolume(AudioManager.STREAM_ALARM, maxVolume, 0);
                    Log.d(TAG, "Alarm volume set to maximum");
                }

                mediaPlayer.setVolume(1.0f, 1.0f);
                Log.d(TAG, "MediaPlayer volume set to 1.0");
            }

            if (!mediaPlayer.isPlaying()) {
                mediaPlayer.start();
                Log.d(TAG, "MediaPlayer.start() called - SOUND SHOULD BE PLAYING NOW");
            } else {
                Log.d(TAG, "MediaPlayer already playing");
            }

        } catch (Exception e) {
            Log.e(TAG, "Error starting alarm sound", e);
            e.printStackTrace();
        }
    }

    private void stopAlarmSound() {
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                mediaPlayer.release();
                mediaPlayer = null;
                Log.d(TAG, "Alarm sound stopped");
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
                    NotificationManager.IMPORTANCE_HIGH);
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
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Intent openIntent = new Intent(this, MainActivity.class);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent openPendingIntent = PendingIntent.getActivity(
                this,
                0,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("🚨 EMERGENCY ALERT")
                .setContentText("Emergency alert is active. Tap STOP to silence.")
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setOngoing(true)
                .setAutoCancel(false)
                .setContentIntent(openPendingIntent)
                .addAction(
                        android.R.drawable.ic_delete,
                        "STOP",
                        stopPendingIntent);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            builder.setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE);
        }

        return builder.build();
    }

    @Override
    public void onDestroy() {
        Log.d(TAG, "EmergencyService destroyed");
        stopAlarmSound();

        if (vibrator != null) {
            vibrator.cancel();
        }

        if (wakeLock != null && wakeLock.isHeld()) {
            wakeLock.release();
        }

        if (timeoutHandler != null && timeoutRunnable != null) {
            timeoutHandler.removeCallbacks(timeoutRunnable);
        }

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
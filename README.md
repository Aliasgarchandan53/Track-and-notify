# Emergency Alert App

A Capacitor-wrapped React app demonstrating push notifications, emergency wake+ring, and real-time location tracking for Android.

## Features

1. **Push Notifications** via Firebase Cloud Messaging (FCM)
2. **Emergency Wake + Long Ring**: Phone wakes from sleep, plays looping siren for up to 2 minutes
3. **Real-Time Location**: High-accuracy GPS tracking with live map display

## Architecture

### Frontend (React + Vite)
- `App.tsx`: Main UI with location tracking controls
- `services/push.ts`: FCM registration and notification handling
- `services/location.ts`: GPS tracking with Capacitor Geolocation
- `services/ring.ts`: Emergency ring state management
- `components/LocationMap.tsx`: Leaflet map showing live location
- `components/EmergencyStop.tsx`: Full-screen emergency UI with STOP button

### Native Android
- `EmergencyService.java`: Foreground service that plays looping siren audio
- `MyFirebaseMessagingService.java`: FCM push handler that triggers emergency service
- `EmergencyPlugin.java`: Capacitor plugin bridge for native methods
- `EmergencyReceiver.java`: Broadcast receiver for emergency actions

### How It Works
1. App registers for push notifications on startup
2. When emergency push received (data: `{type: "emergency"}`):
   - FCM service detects emergency flag
   - Starts `EmergencyService` as foreground service
   - Service acquires wake lock to wake device
   - Plays `siren.mp3` looping at max volume on ALARM stream
   - Vibrates continuously
   - Shows persistent notification with STOP action
   - Auto-stops after 2 minutes
3. User can press STOP button in app or notification to silence immediately
4. Location tracking runs independently, updating map in real-time

## Prerequisites

- Node.js 18+
- npm or yarn
- Android Studio (latest)
- Physical Android device (API 24+, Android 7.0+)
- Firebase project with FCM enabled

## Setup Instructions

### 1. Create Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Create new project or select existing
3. Add Android app with package ID: `com.emergency.alert`
4. Download `google-services.json`
5. Get your Firebase config (Project Settings → General → Web app config)

### 2. Install and Build
```bash
# Install dependencies
npm install

# Update Firebase config in src/firebase-config.ts with your values

# Initialize Capacitor
npx cap init

# Add Android platform
npx cap add android

# Build web assets
npm run build

# Sync to native
npx cap sync android

# Place google-services.json
# Copy google-services.json to android/app/google-services.json

# Add siren audio
# Place your siren.mp3 file in android/app/src/main/res/raw/siren.mp3
# Create the 'raw' folder if it doesn't exist
```

### 3. Android Studio Setup
```bash
# Open Android project
npx cap open android
```

In Android Studio:
1. Wait for Gradle sync to complete
2. Verify `google-services.json` is in `app/` folder
3. Verify `siren.mp3` is in `app/src/main/res/raw/`
4. Build → Make Project (check for errors)
5. Connect physical Android device via USB
6. Enable USB debugging on device
7. Run → Run 'app'

### 4. First Launch Setup

On device:
1. Grant notification permission when prompted
2. Grant location permission when prompted (select "While using app" or "Always")
3. App should display "Push notifications enabled"

## Testing

### Test Location Tracking

1. Tap "Start Tracking" button
2. Current coordinates should display below buttons
3. Map should show your location with blue marker
4. Walk around - map should update in real-time
5. Tap "Stop Tracking" to stop

### Test Emergency Alert (Local)

1. Tap "🚨 Test Emergency Alert" button at bottom
2. Full-screen red emergency screen should appear immediately
3. Loud siren should play and loop
4. Phone should vibrate continuously
5. Tap large white "STOP" button to silence
6. Everything should stop immediately

### Test Emergency Push (Real FCM)

#### Option A: Firebase Console (Easiest)

1. Open [Firebase Console](https://console.firebase.google.com/)
2. Go to your project → Cloud Messaging
3. Click "Send your first message"
4. Fill in:
   - **Notification title**: Emergency Test
   - **Notification text**: This is a test
5. Click "Next"
6. Select your Android app
7. Click "Next"
8. Under "Additional options" → "Custom data":
   - Key: `type`, Value: `emergency`
9. Click "Review" → "Publish"

#### Option B: Using curl with Server Key
```bash
# Get Server Key from Firebase Console → Project Settings → Cloud Messaging → Server Key

curl -X POST https://fcm.googleapis.com/fcm/send \
  -H "Authorization: key=YOUR_SERVER_KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "to": "DEVICE_FCM_TOKEN",
    "data": {
      "type": "emergency",
      "title": "Emergency Alert",
      "body": "This is an emergency test"
    },
    "priority": "high"
  }'
```

**Get Device FCM Token**: Check Android Studio Logcat for "FCM Token: ..." on app start

### Full Demo Checklist (10 minutes)

- [ ] App launches without errors
- [ ] Push and location permissions granted
- [ ] Start location tracking → map shows current position
- [ ] Walk around → map updates live
- [ ] Lock phone screen
- [ ] Send emergency push via Firebase Console
- [ ] Phone wakes up with screen on
- [ ] Loud siren plays and loops
- [ ] Phone vibrates
- [ ] Unlock and open app → emergency screen visible
- [ ] Press STOP → siren and vibration stop immediately
- [ ] Check location still updating on map

## Platform Support

### ✅ Android (Fully Supported)
- Emergency wake from sleep: ✅
- Looping siren for 2 minutes: ✅
- Max volume on ALARM stream: ✅
- Foreground service with notification: ✅
- Wake lock to keep screen on: ✅
- Location tracking (foreground/background): ✅
- Push notifications: ✅

### ⚠️ iOS (Limited)
- Push notifications: ✅
- Location tracking: ✅
- Emergency audio while app in foreground: ✅
- **Emergency audio while locked: ❌ (iOS restrictions)**
- **Background audio loops: ❌ (iOS limits background audio)**
- **Wake from sleep: ❌ (iOS doesn't allow apps to wake device)**

**iOS Limitations**: Apple restricts background audio and wake capabilities for security/battery reasons. VoIP apps can play ringtones, but require special entitlements. This demo focuses on Android where all features work reliably.

## Troubleshooting

### Push notifications not working
- Verify `google-services.json` is in correct location
- Check Logcat for "FCM Token" - if missing, FCM not initialized
- Ensure device has internet connection
- Try uninstall/reinstall app to get fresh FCM token
- Check Firebase Console → Cloud Messaging for quota/errors

### Siren not playing
- Verify `siren.mp3` exists in `android/app/src/main/res/raw/`
- Check Android Studio → Build → Clean Project → Rebuild
- Check Logcat for "MediaPlayer" errors
- Try different audio file (MP3, 44.1kHz, stereo recommended)
- Ensure phone not in Do Not Disturb mode (DND can block alarm audio)

### Phone doesn't wake
- Check wake lock permission in manifest
- Some manufacturers (Samsung, Xiaomi) have aggressive battery optimization:
  - Settings → Apps → Emergency Alert → Battery → Unrestricted
  - Settings → Battery → Background restrictions → turn OFF for this app
- Test with screen on first to isolate wake lock issue

### Location not updating
- Grant location permission (both foreground and background if needed)
- Check GPS is enabled on device
- Test outdoors (GPS weak indoors)
- Check Logcat for "Location" errors
- Some devices require "High accuracy" mode in location settings

### Service stops prematurely
- Check battery optimization settings (see "Phone doesn't wake" above)
- Some manufacturers kill foreground services aggressively
- Check Logcat for service lifecycle messages
- Try increasing service priority in manifest

### App crashes on launch
- Check all Java files compiled without errors
- Verify AndroidManifest.xml syntax
- Check Gradle build output for dependency conflicts
- Check Logcat for stack trace

## Debug Commands
```bash
# View real-time logs
adb logcat | grep -E "EmergencyService|FCMService|Emergency"

# Check if service is running
adb shell dumpsys activity services | grep EmergencyService

# Check notifications
adb shell dumpsys notification

# Check location permissions
adb shell dumpsys package com.emergency.alert | grep permission

# Clear app data and restart
adb shell pm clear com.emergency.alert
```

## File Checklist

Ensure these files exist before building:
- `android/app/google-services.json` (from Firebase)
- `android/app/src/main/res/raw/siren.mp3` (your audio file)
- All Java files in `android/app/src/main/java/com/emergency/alert/`
- Updated `src/firebase-config.ts` with your Firebase config

## Production Considerations

Before deploying to production:
1. Replace test `siren.mp3` with professional alarm sound
2. Implement server-side location tracking endpoint (currently optional)
3. Add user authentication and push token storage
4. Handle edge cases (low battery, airplane mode, etc.)
5. Add analytics to track emergency response times
6. Test on multiple device manufacturers (Samsung, Pixel, OnePlus, etc.)
7. Implement proper error reporting (Sentry, Crashlytics)
8. Add UI for viewing location history
9. Consider adding emergency contacts auto-notification
10. Add battery optimization detection and user prompts

## License

MIT - This is a demonstration/test project.

## Support

For issues:
1. Check Troubleshooting section above
2. Review Android Studio Logcat output
3. Verify all setup steps completed
4. Test on different device if possible

---

**Version**: 1.0.0  
**Last Updated**: 2025-01-04  
**Tested On**: Android 11, 12, 13, 14 (API 30-34)
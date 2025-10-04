import { PushNotifications } from '@capacitor/push-notifications';
import type { Token, PushNotificationSchema } from '@capacitor/push-notifications';

import { Capacitor } from '@capacitor/core';
import { startEmergencyRing, stopEmergencyRing } from './ring';

let isInitialized = false;

export const initializePush = async (): Promise<string | null> => {
  if (!Capacitor.isNativePlatform()) {
    console.log('Push notifications only work on native platforms');
    return null;
  }

  if (isInitialized) {
    console.log('Push already initialized');
    return null;
  }

  try {
    // Request permission
    let permStatus = await PushNotifications.requestPermissions();
    
    if (permStatus.receive !== 'granted') {
      console.error('Push notification permission not granted');
      return null;
    }

    // Register with FCM
    await PushNotifications.register();

    // Listen for token
    PushNotifications.addListener('registration', (token: Token) => {
      console.log('FCM Token:', token.value);
      // Send this token to your backend if needed
    });

    // Handle errors
    PushNotifications.addListener('registrationError', (error: any) => {
      console.error('Push registration error:', error);
    });

    // Handle foreground notifications
    PushNotifications.addListener(
      'pushNotificationReceived',
      (notification: PushNotificationSchema) => {
        console.log('Push received (foreground):', notification);
        handleNotification(notification);
      }
    );

    // Handle notification tap (app opened from notification)
    PushNotifications.addListener(
      'pushNotificationActionPerformed',
      (notification: any) => {
        console.log('Push action performed:', notification);
        handleNotification(notification.notification);
      }
    );

    isInitialized = true;
    console.log('Push notifications initialized');
    return 'initialized';
  } catch (error) {
    console.error('Error initializing push:', error);
    return null;
  }
};

// Handle incoming notification and check if it's emergency
function handleNotification(notification: any) {
  const data = notification.data || {};
  const isEmergency = data.type === 'emergency' || data.emergency === 'true';
  
  if (isEmergency) {
    console.log('EMERGENCY NOTIFICATION DETECTED - Starting ring');
    startEmergencyRing();
  }
}

export const getPushToken = async (): Promise<string | null> => {
  try {
    const result = await PushNotifications.register();
    return null; // Token is delivered via listener
  } catch (error) {
    console.error('Error getting push token:', error);
    return null;
  }
};
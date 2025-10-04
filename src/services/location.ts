import { Geolocation } from '@capacitor/geolocation';
import type { Position } from '@capacitor/geolocation';

let watchId: string | null = null;
let locationCallback: ((position: Position) => void) | null = null;

export const startWatchingLocation = async (
  callback: (position: Position) => void
): Promise<boolean> => {
  try {
    // Request permissions
    const permissions = await Geolocation.requestPermissions();
    
    if (permissions.location !== 'granted') {
      console.error('Location permission not granted');
      return false;
    }

    // Start watching
    watchId = await Geolocation.watchPosition(
      {
        enableHighAccuracy: true,
        timeout: 10000,
        maximumAge: 0
      },
      (position, err) => {
        if (err) {
          console.error('Location error:', err);
          return;
        }
        if (position) {
          callback(position);
          // Optional: Send to backend
          sendLocationToBackend(position);
        }
      }
    );

    locationCallback = callback;
    console.log('Started watching location');
    return true;
  } catch (error) {
    console.error('Error starting location watch:', error);
    return false;
  }
};

export const stopWatchingLocation = async (): Promise<void> => {
  if (watchId) {
    await Geolocation.clearWatch({ id: watchId });
    watchId = null;
    locationCallback = null;
    console.log('Stopped watching location');
  }
};

export const getCurrentLocation = async (): Promise<Position | null> => {
  try {
    const position = await Geolocation.getCurrentPosition({
      enableHighAccuracy: true,
      timeout: 10000
    });
    return position;
  } catch (error) {
    console.error('Error getting current location:', error);
    return null;
  }
};

// Optional: Send location to backend endpoint
async function sendLocationToBackend(position: Position) {
  try {
    const { latitude, longitude, accuracy } = position.coords;
    const timestamp = position.timestamp;
    
    // Replace with your backend endpoint
    const BACKEND_URL = 'https://your-backend.com/api/location';
    
    await fetch(BACKEND_URL, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        latitude,
        longitude,
        accuracy,
        timestamp
      })
    });
    
    console.log('Location sent to backend');
  } catch (error) {
    console.error('Error sending location to backend:', error);
  }
}
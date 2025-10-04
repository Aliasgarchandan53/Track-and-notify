import { Capacitor } from '@capacitor/core';
import { EmergencyAlert } from '../../plugins/emergency-alert/src';
// This will trigger the native Android foreground service
export const startEmergencyRing = () => {
  if (Capacitor.getPlatform() === 'android') {
    // Call native Android code via plugin or intent
    // The native service will be triggered by the push notification handler
    EmergencyAlert.startEmergency()
    console.log('Emergency ring start signal sent to native layer');
    
    // Trigger custom event that native layer listens to
    window.dispatchEvent(new CustomEvent('startEmergencyRing'));
    
    // Store state
    localStorage.setItem('emergencyRinging', 'true');
    window.dispatchEvent(new Event('emergencyStateChanged'));
  } else {
    console.warn('Emergency ring only works on Android');
    // Fallback for web testing
    playWebSiren();
  }
};

export const stopEmergencyRing = () => {
  if (Capacitor.getPlatform() === 'android') {
    console.log('Emergency ring stop signal sent to native layer');
    EmergencyAlert.stopEmergency();
    
    // Trigger custom event that native layer listens to
    window.dispatchEvent(new CustomEvent('stopEmergencyRing'));
    
    // Clear state
    localStorage.removeItem('emergencyRinging');
    window.dispatchEvent(new Event('emergencyStateChanged'));
  } else {
    stopWebSiren();
  }
};

export const isEmergencyRinging = (): boolean => {
  return localStorage.getItem('emergencyRinging') === 'true';
};

// Fallback web audio for testing
let webAudio: HTMLAudioElement | null = null;

function playWebSiren() {
  webAudio = new Audio('/siren.mp3');
  webAudio.loop = true;
  webAudio.volume = 1.0;
  webAudio.play().catch(e => console.error('Web audio error:', e));
}

function stopWebSiren() {
  if (webAudio) {
    webAudio.pause();
    webAudio.currentTime = 0;
    webAudio = null;
  }
}
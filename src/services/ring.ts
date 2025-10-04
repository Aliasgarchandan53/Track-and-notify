import { Capacitor } from '@capacitor/core';

declare global {
  interface Window {
    AndroidEmergency?: {
      startEmergencyRing: () => void;
      stopEmergencyRing: () => void;
    };
  }
}

export const startEmergencyRing = () => {
  console.log('🚨 startEmergencyRing called');
  
  if (Capacitor.getPlatform() === 'android') {
    // Try to call native Android method directly
    if (window.AndroidEmergency) {
      console.log('✓ Calling AndroidEmergency.startEmergencyRing()');
      window.AndroidEmergency.startEmergencyRing();
    } else {
      console.warn('⚠️ AndroidEmergency interface not found');
    }
    
    // Also dispatch custom event as fallback
    window.dispatchEvent(new CustomEvent('startEmergencyRing'));
    
    // Store state
    localStorage.setItem('emergencyRinging', 'true');
    window.dispatchEvent(new Event('emergencyStateChanged'));
    
    console.log('Emergency ring started');
  } else if (Capacitor.getPlatform() === 'web') {
    console.log('Web platform - using fallback audio');
    playWebSiren();
    localStorage.setItem('emergencyRinging', 'true');
    window.dispatchEvent(new Event('emergencyStateChanged'));
  } else {
    console.warn('Emergency ring only works on Android');
  }
};

export const stopEmergencyRing = () => {
  console.log('🛑 stopEmergencyRing called');
  
  if (Capacitor.getPlatform() === 'android') {
    // Try to call native Android method directly
    if (window.AndroidEmergency) {
      console.log('✓ Calling AndroidEmergency.stopEmergencyRing()');
      window.AndroidEmergency.stopEmergencyRing();
    } else {
      console.warn('⚠️ AndroidEmergency interface not found');
    }
    
    // Also dispatch custom event as fallback
    window.dispatchEvent(new CustomEvent('stopEmergencyRing'));
    
    // Clear state
    localStorage.removeItem('emergencyRinging');
    window.dispatchEvent(new Event('emergencyStateChanged'));
    
    console.log('Emergency ring stopped');
  } else if (Capacitor.getPlatform() === 'web') {
    stopWebSiren();
    localStorage.removeItem('emergencyRinging');
    window.dispatchEvent(new Event('emergencyStateChanged'));
  }
};

export const isEmergencyRinging = (): boolean => {
  return localStorage.getItem('emergencyRinging') === 'true';
};

// Fallback web audio for testing in browser
let webAudio: HTMLAudioElement | null = null;

function playWebSiren() {
  webAudio = new Audio('/siren.mp3');
  webAudio.loop = true;
  webAudio.volume = 1.0;
  webAudio.play().catch(e => console.error('Web audio error:', e));
  console.log('Web siren playing');
}

function stopWebSiren() {
  if (webAudio) {
    webAudio.pause();
    webAudio.currentTime = 0;
    webAudio = null;
    console.log('Web siren stopped');
  }
}
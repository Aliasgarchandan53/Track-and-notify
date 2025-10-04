import React, { useState, useEffect } from 'react';
import { Position } from '@capacitor/geolocation';
import { Capacitor } from '@capacitor/core';
import { initializePush } from './services/push';
import { 
  startWatchingLocation, 
  stopWatchingLocation, 
  getCurrentLocation 
} from './services/location';
import { isEmergencyRinging } from './services/ring';
import { LocationMap } from './components/LocationMap';
import { EmergencyStop } from './components/EmergencyStop';

function App() {
  const [isTracking, setIsTracking] = useState(false);
  const [currentPosition, setCurrentPosition] = useState<Position | null>(null);
  const [pushInitialized, setPushInitialized] = useState(false);
  const [showEmergency, setShowEmergency] = useState(false);
  const [statusMessage, setStatusMessage] = useState('');

  // Only listen for emergency state changes on mount
  useEffect(() => {
    const handleEmergencyChange = () => {
      setShowEmergency(isEmergencyRinging());
    };
    window.addEventListener('emergencyStateChanged', handleEmergencyChange);
    return () => {
      window.removeEventListener('emergencyStateChanged', handleEmergencyChange);
      stopWatchingLocation();
    };
  }, []);
  // Handler for requesting push notification permission
  const handleEnablePush = async () => {
    const result = await initializePush();
    if (result) {
      setPushInitialized(true);
      setStatusMessage('Push notifications enabled');
    } else {
      setStatusMessage('Push notifications unavailable (use device)');
    }
  };

  // Handler for requesting location permission and getting current location
  const handleEnableLocation = async () => {
    const pos = await getCurrentLocation();
    if (pos) {
      setCurrentPosition(pos);
      setStatusMessage('Location permission granted');
    } else {
      setStatusMessage('Location permission denied or unavailable');
    }
  };

  const handleStartTracking = async () => {
    const started = await startWatchingLocation((position) => {
      setCurrentPosition(position);
      console.log('Location update:', position.coords);
    });
    
    if (started) {
      setIsTracking(true);
      setStatusMessage('Location tracking active');
    } else {
      setStatusMessage('Failed to start location tracking');
    }
  };

  const handleStopTracking = async () => {
    await stopWatchingLocation();
    setIsTracking(false);
    setStatusMessage('Location tracking stopped');
  };

  const handleTestEmergency = () => {
    // For testing: simulate emergency
    setShowEmergency(true);
    localStorage.setItem('emergencyRinging', 'true');
  };

  // Show emergency screen if ringing
  if (showEmergency) {
    return <EmergencyStop />;
  }

  return (
    <div style={{
      padding: '20px',
      maxWidth: '800px',
      margin: '0 auto',
      fontFamily: 'system-ui, sans-serif'
    }}>
      <header style={{ marginBottom: '30px', textAlign: 'center' }}>
        <h1 style={{ color: '#333', marginBottom: '10px' }}>
          Emergency Alert System
        </h1>
        <p style={{ color: '#666', fontSize: '14px' }}>
          Platform: {Capacitor.getPlatform()} | 
          Push: {pushInitialized ? '✅' : '❌'} | 
          Tracking: {isTracking ? '✅' : '❌'}
        </p>
        <div style={{ display: 'flex', gap: '10px', justifyContent: 'center', marginBottom: '10px' }}>
          <button
            onClick={handleEnablePush}
            disabled={pushInitialized}
            style={{
              padding: '10px 18px',
              fontSize: '15px',
              backgroundColor: pushInitialized ? '#ccc' : '#007bff',
              color: 'white',
              border: 'none',
              borderRadius: '6px',
              cursor: pushInitialized ? 'not-allowed' : 'pointer',
              fontWeight: 'bold'
            }}
          >
            Enable Push Notifications
          </button>
          <button
            onClick={handleEnableLocation}
            disabled={!!currentPosition}
            style={{
              padding: '10px 18px',
              fontSize: '15px',
              backgroundColor: currentPosition ? '#ccc' : '#17a2b8',
              color: 'white',
              border: 'none',
              borderRadius: '6px',
              cursor: currentPosition ? 'not-allowed' : 'pointer',
              fontWeight: 'bold'
            }}
          >
            Enable Location
          </button>
        </div>
        {statusMessage && (
          <p style={{ 
            color: '#0066cc', 
            fontSize: '14px', 
            marginTop: '10px',
            padding: '8px',
            backgroundColor: '#e6f2ff',
            borderRadius: '4px'
          }}>
            {statusMessage}
          </p>
        )}
      </header>

      <div style={{ marginBottom: '30px' }}>
        <h2 style={{ fontSize: '20px', marginBottom: '15px' }}>
          Location Tracking
        </h2>
        <div style={{ display: 'flex', gap: '10px', marginBottom: '20px' }}>
          <button
            onClick={handleStartTracking}
            disabled={isTracking}
            style={{
              flex: 1,
              padding: '12px 20px',
              fontSize: '16px',
              backgroundColor: isTracking ? '#ccc' : '#28a745',
              color: 'white',
              border: 'none',
              borderRadius: '6px',
              cursor: isTracking ? 'not-allowed' : 'pointer',
              fontWeight: 'bold'
            }}
          >
            Start Tracking
          </button>
          <button
            onClick={handleStopTracking}
            disabled={!isTracking}
            style={{
              flex: 1,
              padding: '12px 20px',
              fontSize: '16px',
              backgroundColor: !isTracking ? '#ccc' : '#dc3545',
              color: 'white',
              border: 'none',
              borderRadius: '6px',
              cursor: !isTracking ? 'not-allowed' : 'pointer',
              fontWeight: 'bold'
            }}
          >
            Stop Tracking
          </button>
        </div>

        {currentPosition && (
          <div style={{ 
            padding: '15px', 
            backgroundColor: '#f8f9fa', 
            borderRadius: '6px',
            marginBottom: '20px'
          }}>
            <h3 style={{ fontSize: '16px', marginBottom: '10px' }}>
              Current Coordinates:
            </h3>
            <p style={{ margin: '5px 0', fontSize: '14px' }}>
              <strong>Latitude:</strong> {currentPosition.coords.latitude.toFixed(6)}
            </p>
            <p style={{ margin: '5px 0', fontSize: '14px' }}>
              <strong>Longitude:</strong> {currentPosition.coords.longitude.toFixed(6)}
            </p>
            <p style={{ margin: '5px 0', fontSize: '14px' }}>
              <strong>Accuracy:</strong> ±{currentPosition.coords.accuracy?.toFixed(0)}m
            </p>
            <p style={{ margin: '5px 0', fontSize: '14px', color: '#666' }}>
              Updated: {new Date(currentPosition.timestamp).toLocaleTimeString()}
            </p>
          </div>
        )}

        {currentPosition && (
          <LocationMap
            latitude={currentPosition.coords.latitude}
            longitude={currentPosition.coords.longitude}
            accuracy={currentPosition.coords.accuracy}
          />
        )}
      </div>

      <div style={{ 
        marginTop: '30px', 
        padding: '20px', 
        backgroundColor: '#fff3cd',
        borderRadius: '6px',
        border: '1px solid #ffc107'
      }}>
        <h2 style={{ fontSize: '20px', marginBottom: '15px' }}>
          Emergency Test
        </h2>
        <p style={{ fontSize: '14px', marginBottom: '15px', color: '#856404' }}>
          This button simulates an emergency alert. On a real device, send a push 
          notification with data: {'{'}type: "emergency"{'}'}
        </p>
        <button
          onClick={handleTestEmergency}
          style={{
            padding: '12px 24px',
            fontSize: '16px',
            backgroundColor: '#ff9800',
            color: 'white',
            border: 'none',
            borderRadius: '6px',
            cursor: 'pointer',
            fontWeight: 'bold'
          }}
        >
          🚨 Test Emergency Alert
        </button>
      </div>

      <footer style={{ 
        marginTop: '40px', 
        paddingTop: '20px', 
        borderTop: '1px solid #ddd',
        fontSize: '12px',
        color: '#999',
        textAlign: 'center'
      }}>
        <p>Emergency Alert Demo v1.0</p>
        <p>Requires physical device for full testing</p>
      </footer>
    </div>
  );
}

export default App;
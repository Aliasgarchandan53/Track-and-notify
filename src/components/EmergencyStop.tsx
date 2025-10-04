import React from 'react';
import { stopEmergencyRing } from '../services/ring';

export const EmergencyStop: React.FC = () => {
  const handleStop = () => {
    stopEmergencyRing();
    console.log('STOP button pressed');
  };

  return (
    <div style={{
      position: 'fixed',
      top: 0,
      left: 0,
      right: 0,
      bottom: 0,
      backgroundColor: '#ff0000',
      display: 'flex',
      flexDirection: 'column',
      alignItems: 'center',
      justifyContent: 'center',
      zIndex: 9999
    }}>
      <h1 style={{
        color: 'white',
        fontSize: '48px',
        marginBottom: '40px',
        textAlign: 'center',
        animation: 'pulse 1s infinite'
      }}>
        🚨 EMERGENCY ALERT 🚨
      </h1>
      
      <button
        onClick={handleStop}
        style={{
          backgroundColor: '#ffffff',
          color: '#ff0000',
          border: 'none',
          borderRadius: '50%',
          width: '200px',
          height: '200px',
          fontSize: '32px',
          fontWeight: 'bold',
          cursor: 'pointer',
          boxShadow: '0 8px 16px rgba(0,0,0,0.3)',
          transition: 'transform 0.2s'
        }}
        onMouseDown={(e) => {
          e.currentTarget.style.transform = 'scale(0.95)';
        }}
        onMouseUp={(e) => {
          e.currentTarget.style.transform = 'scale(1)';
        }}
      >
        STOP
      </button>

      <p style={{
        color: 'white',
        fontSize: '18px',
        marginTop: '40px',
        textAlign: 'center'
      }}>
        Press STOP to silence the alarm
      </p>

      <style>{`
        @keyframes pulse {
          0%, 100% { opacity: 1; }
          50% { opacity: 0.7; }
        }
      `}</style>
    </div>
  );
};
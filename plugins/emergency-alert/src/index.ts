import { registerPlugin } from '@capacitor/core';

export interface EmergencyAlertPlugin {
  startEmergency(): Promise<void>;
  stopEmergency(): Promise<void>;
}

export const EmergencyAlert = registerPlugin<EmergencyAlertPlugin>('EmergencyAlert');

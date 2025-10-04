package main.java.com.emergency.alert;

import android.content.Intent;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.PluginMethod;

@CapacitorPlugin(name = "EmergencyAlert")
public class EmergencyAlertPlugin extends Plugin {

    @PluginMethod
    public void startEmergency(PluginCall call) {
        Intent intent = new Intent(getContext(), EmergencyService.class);
        intent.setAction("START_EMERGENCY");
        getContext().startService(intent);
        call.resolve();
    }

    @PluginMethod
    public void stopEmergency(PluginCall call) {
        Intent intent = new Intent(getContext(), EmergencyService.class);
        intent.setAction("STOP_EMERGENCY");
        getContext().startService(intent);
        call.resolve();
    }
}

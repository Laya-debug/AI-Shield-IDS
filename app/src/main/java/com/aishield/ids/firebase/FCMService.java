package com.aishield.ids.firebase;

import androidx.annotation.NonNull;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;

public class FCMService extends FirebaseMessagingService {

    @Override
    public void onMessageReceived(@NonNull RemoteMessage message) {
        super.onMessageReceived(message);

        Map<String, String> data = message.getData();
        if (data.containsKey("attackType")) {
            String attackType = data.getOrDefault("attackType", "Unknown Attack");
            String severity = data.getOrDefault("threatSeverity", "High");
            String sourceIp = data.getOrDefault("sourceIp", "0.0.0.0");
            String timestamp = data.getOrDefault("timestamp", "Just now");

            NotificationHelper.triggerIntrusionAlert(this, attackType, severity, sourceIp, timestamp);
        }
    }

    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        // Token updated
    }
}

package com.aishield.ids.firebase;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;

import com.aishield.ids.R;
import com.aishield.ids.activities.MainActivity;

public class NotificationHelper {

    public static final String CHANNEL_ID = "ai_shield_threat_alerts";
    public static final String CHANNEL_NAME = "AI Shield Threat Notifications";
    public static final String FG_CHANNEL_ID = "ai_shield_foreground_service";
    public static final String FG_CHANNEL_NAME = "AI Shield Monitoring Status";

    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Alerts for detected malicious network intrusions.");
            channel.enableVibration(true);

            NotificationChannel fgChannel = new NotificationChannel(
                    FG_CHANNEL_ID,
                    FG_CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_LOW
            );
            fgChannel.setDescription("Persistent status notification for network intrusion monitoring.");

            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
                manager.createNotificationChannel(fgChannel);
            }
        }
    }

    public static android.app.Notification createForegroundNotification(Context context, String statusMessage) {
        createNotificationChannel(context);

        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        return new NotificationCompat.Builder(context, FG_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_shield_cyber)
                .setContentTitle("AI Shield IDS Protection")
                .setContentText(statusMessage)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setOngoing(true)
                .setContentIntent(pendingIntent)
                .build();
    }

    public static void triggerIntrusionAlert(Context context, String attackType, String threatSeverity, String sourceIp, String timestamp) {
        createNotificationChannel(context);

        Intent intent = new Intent(context, MainActivity.class);
        intent.putExtra("OPEN_FRAGMENT", "ALERTS");
        intent.putExtra("ATTACK_TYPE", attackType);
        intent.putExtra("THREAT_SEVERITY", threatSeverity);
        intent.putExtra("SOURCE_IP", sourceIp);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                (int) System.currentTimeMillis(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        String contentText = "Severity: " + threatSeverity + " | Source: " + sourceIp + " | Time: " + timestamp;

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_alert)
                .setContentTitle("🚨 INTRUSION DETECTED: " + attackType)
                .setContentText(contentText)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(
                        "Attack Type: " + attackType + "\nSeverity: " + threatSeverity + "\nSource IP: " + sourceIp + "\nTime: " + timestamp
                ))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify((int) System.currentTimeMillis(), builder.build());
        }
    }
}

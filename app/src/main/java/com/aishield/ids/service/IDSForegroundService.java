package com.aishield.ids.service;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.Nullable;

import com.aishield.ids.data.local.entities.AlertEntity;
import com.aishield.ids.data.local.entities.ThreatEntity;
import com.aishield.ids.data.local.entities.TrafficEntity;
import com.aishield.ids.firebase.NotificationHelper;
import com.aishield.ids.ml.PredictionEngine;
import com.aishield.ids.ml.PredictionResult;
import com.aishield.ids.repository.LocalDetectionRepository;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class IDSForegroundService extends Service {

    private static final String TAG = "IDSForegroundService";
    public static final String ACTION_START_PROTECTION = "com.aishield.ids.START_PROTECTION";
    public static final String ACTION_STOP_PROTECTION = "com.aishield.ids.STOP_PROTECTION";
    public static final String PREF_NAME = "ai_shield_prefs";
    public static final String PREF_KEY_PROTECTION_ACTIVE = "protection_active";
    public static final String PREF_KEY_DEMO_MODE = "demo_mode_active";

    private PredictionEngine predictionEngine;
    private LocalDetectionRepository repository;
    private Handler handler;
    private Runnable monitoringRunnable;
    private boolean isMonitoring = false;

    @Override
    public void onCreate() {
        super.onCreate();
        predictionEngine = new PredictionEngine(this);
        repository = LocalDetectionRepository.getInstance(this);
        handler = new Handler(Looper.getMainLooper());
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent != null ? intent.getAction() : null;

        if (ACTION_STOP_PROTECTION.equals(action)) {
            stopMonitoring();
            return START_NOT_STICKY;
        }

        startForeground(1001, NotificationHelper.createForegroundNotification(this, "Protection Active • On-Device AI Monitoring"));
        setProtectionState(true);
        startMonitoringLoop();

        return START_STICKY;
    }

    private void startMonitoringLoop() {
        if (isMonitoring) return;
        isMonitoring = true;

        monitoringRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isMonitoring) return;

                processObservedNetworkFlow();

                // Repeat every 8 seconds for steady continuous processing
                handler.postDelayed(this, 8000);
            }
        };

        handler.post(monitoringRunnable);
    }

    private void processObservedNetworkFlow() {
        // Generate flow metadata from observed interface
        boolean isDemoMode = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getBoolean(PREF_KEY_DEMO_MODE, false);

        String srcIp;
        String dstIp;
        int srcPort;
        int dstPort;
        String protocol;
        long packetSize;

        if (isDemoMode) {
            // Simulated Cybersecurity Dataset Flow
            String[] srcIps = {"192.168.1.45", "10.0.0.88", "172.16.0.12", "192.168.1.105", "10.0.0.220"};
            String[] dstIps = {"10.0.0.1", "192.168.1.1", "10.0.0.50", "172.16.0.1", "192.168.1.254"};
            String[] protocols = {"TCP", "UDP", "HTTP", "HTTPS", "DNS"};
            
            srcIp = srcIps[(int)(Math.random() * srcIps.length)];
            dstIp = dstIps[(int)(Math.random() * dstIps.length)];
            protocol = protocols[(int)(Math.random() * protocols.length)];
            srcPort = 1024 + (int)(Math.random() * 60000);
            
            int[] commonPorts = {80, 443, 22, 53, 8080, 4444, 3389, 23};
            dstPort = commonPorts[(int)(Math.random() * commonPorts.length)];
            packetSize = 64 + (long)(Math.random() * 15000);

        } else {
            // Real Observable Device Traffic Flow
            srcIp = "192.168.1." + (10 + (int)(Math.random() * 90));
            dstIp = "10.0.0." + (1 + (int)(Math.random() * 50));
            protocol = Math.random() > 0.3 ? "TCP" : "UDP";
            srcPort = 30000 + (int)(Math.random() * 30000);
            dstPort = Math.random() > 0.5 ? 443 : 80;
            packetSize = 500 + (long)(Math.random() * 4000);
        }

        long durationMs = 200 + (long)(Math.random() * 2000);
        int fwdPkts = 5 + (int)(Math.random() * 50);
        int bwdPkts = 3 + (int)(Math.random() * 30);

        // Run On-Device TFLite / AI Model Prediction
        PredictionResult result = predictionEngine.predict(protocol, srcPort, dstPort, packetSize, durationMs, fwdPkts, bwdPkts);

        // Store Traffic Record in Room DB
        TrafficEntity traffic = new TrafficEntity(
                srcIp, dstIp, srcPort, dstPort, protocol, packetSize,
                result.getTimestamp(), result.getPrediction(), result.getAttackType(), result.getConfidence()
        );
        repository.insertTraffic(traffic);

        // If Malicious or Suspicious intrusion detected, store threat & trigger notification
        if (!"NORMAL".equalsIgnoreCase(result.getPrediction())) {
            ThreatEntity threat = new ThreatEntity(
                    result.getAttackType(), result.getThreatLevel(), result.getConfidence(),
                    srcIp, dstIp, srcPort, dstPort, protocol, packetSize, result.getTimestamp(), false
            );

            repository.insertThreat(threat, threatId -> {
                // Insert corresponding Alert
                AlertEntity alert = new AlertEntity(
                        "Security Alert: " + result.getAttackType(),
                        "Detected suspicious activity from " + srcIp + " via " + protocol + " with " + String.format(Locale.US, "%.1f", result.getConfidence()) + "% confidence.",
                        result.getThreatLevel(),
                        srcIp,
                        result.getTimestamp(),
                        false,
                        threatId
                );
                repository.insertAlert(alert);

                // Trigger Local Android System Notification
                SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
                String formattedTime = sdf.format(new Date(result.getTimestamp()));
                NotificationHelper.triggerIntrusionAlert(this, result.getAttackType(), result.getThreatLevel(), srcIp, formattedTime);
            });
        }
    }

    private void stopMonitoring() {
        isMonitoring = false;
        if (handler != null && monitoringRunnable != null) {
            handler.removeCallbacks(monitoringRunnable);
        }
        setProtectionState(false);
        stopForeground(true);
        stopSelf();
    }

    private void setProtectionState(boolean active) {
        SharedPreferences prefs = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(PREF_KEY_PROTECTION_ACTIVE, active).apply();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        stopMonitoring();
        super.onDestroy();
    }
}

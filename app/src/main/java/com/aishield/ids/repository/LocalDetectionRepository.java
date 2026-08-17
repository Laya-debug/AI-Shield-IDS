package com.aishield.ids.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.aishield.ids.data.local.dao.AlertDao;
import com.aishield.ids.data.local.dao.StatisticsDao;
import com.aishield.ids.data.local.dao.ThreatDao;
import com.aishield.ids.data.local.dao.TrafficDao;
import com.aishield.ids.data.local.database.AppDatabase;
import com.aishield.ids.data.local.entities.AlertEntity;
import com.aishield.ids.data.local.entities.StatisticsEntity;
import com.aishield.ids.data.local.entities.ThreatEntity;
import com.aishield.ids.data.local.entities.TrafficEntity;

import java.util.ArrayList;
import java.util.List;

public class LocalDetectionRepository {

    private static volatile LocalDetectionRepository INSTANCE;

    private final TrafficDao trafficDao;
    private final ThreatDao threatDao;
    private final AlertDao alertDao;
    private final StatisticsDao statisticsDao;

    public interface OnThreatInsertedCallback {
        void onInserted(long threatId);
    }

    private LocalDetectionRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context.getApplicationContext());
        trafficDao = db.trafficDao();
        threatDao = db.threatDao();
        alertDao = db.alertDao();
        statisticsDao = db.statisticsDao();
    }

    public static LocalDetectionRepository getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (LocalDetectionRepository.class) {
                if (INSTANCE == null) {
                    INSTANCE = new LocalDetectionRepository(context);
                }
            }
        }
        return INSTANCE;
    }

    // Traffic Queries
    public LiveData<List<TrafficEntity>> getAllTrafficLiveData() {
        return trafficDao.getAllTrafficLiveData();
    }

    public LiveData<Long> getTotalFlowCountLiveData() {
        return trafficDao.getTotalFlowCountLiveData();
    }

    public void insertTraffic(TrafficEntity traffic) {
        AppDatabase.databaseWriteExecutor.execute(() -> trafficDao.insert(traffic));
    }

    // Threat Queries
    public LiveData<List<ThreatEntity>> getAllThreatsLiveData() {
        return threatDao.getAllThreatsLiveData();
    }

    public LiveData<List<ThreatEntity>> getRecentThreatsLiveData(int limit) {
        return threatDao.getRecentThreatsLiveData(limit);
    }

    public LiveData<Long> getTotalThreatsCountLiveData() {
        return threatDao.getTotalThreatsCountLiveData();
    }

    public LiveData<Long> getCriticalThreatsCountLiveData() {
        return threatDao.getCriticalThreatsCountLiveData();
    }

    public LiveData<Float> getAverageConfidenceLiveData() {
        return threatDao.getAverageConfidenceLiveData();
    }

    public void insertThreat(ThreatEntity threat, OnThreatInsertedCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long id = threatDao.insert(threat);
            if (callback != null) {
                callback.onInserted(id);
            }
        });
    }

    public void markThreatReviewed(long threatId) {
        AppDatabase.databaseWriteExecutor.execute(() -> threatDao.markAsReviewed(threatId));
    }

    public void deleteThreat(long threatId) {
        AppDatabase.databaseWriteExecutor.execute(() -> threatDao.deleteById(threatId));
    }

    // Alert Queries
    public LiveData<List<AlertEntity>> getAllAlertsLiveData() {
        return alertDao.getAllAlertsLiveData();
    }

    public void insertAlert(AlertEntity alert) {
        AppDatabase.databaseWriteExecutor.execute(() -> alertDao.insert(alert));
    }

    public void markAlertRead(long alertId) {
        AppDatabase.databaseWriteExecutor.execute(() -> alertDao.markAsRead(alertId));
    }

    public void markAllAlertsRead() {
        AppDatabase.databaseWriteExecutor.execute(() -> alertDao.markAllAsRead());
    }

    public void deleteAlert(long alertId) {
        AppDatabase.databaseWriteExecutor.execute(() -> alertDao.deleteById(alertId));
    }

    // Statistics Queries
    public LiveData<StatisticsEntity> getLatestStatisticsLiveData() {
        return statisticsDao.getLatestStatisticsLiveData();
    }

    // Clear DB
    public void clearAllData() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            trafficDao.deleteAll();
            threatDao.deleteAll();
            alertDao.deleteAll();
        });
    }

    // Pre-populate Demo Mode Data (50 traffic records, 20 threat records)
    public void seedDemoData() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long now = System.currentTimeMillis();
            List<TrafficEntity> trafficList = new ArrayList<>();
            List<ThreatEntity> threatList = new ArrayList<>();
            List<AlertEntity> alertList = new ArrayList<>();

            String[] attackTypes = {"DDoS Attack", "SQL Injection", "XSS", "Port Scan", "Brute Force", "Botnet", "Malware"};
            String[] severities = {"CRITICAL", "HIGH", "MEDIUM", "LOW"};
            String[] protocols = {"TCP", "UDP", "HTTP", "HTTPS", "DNS"};

            // Generate 50 realistic traffic records
            for (int i = 0; i < 50; i++) {
                boolean isMalicious = (i % 3 == 0);
                String proto = protocols[i % protocols.length];
                String srcIp = "192.168.1." + (10 + (i % 80));
                String dstIp = "10.0.0." + (1 + (i % 40));
                int srcPort = 10000 + i * 23;
                int dstPort = isMalicious ? 8080 : 443;
                long size = 500 + i * 350;
                long timestamp = now - (i * 180000L);

                String status = isMalicious ? "MALICIOUS" : "NORMAL";
                String attack = isMalicious ? attackTypes[i % attackTypes.length] : "Normal Traffic";
                float conf = isMalicious ? (88.0f + (i % 10)) : (96.0f + (i % 4));

                trafficList.add(new TrafficEntity(srcIp, dstIp, srcPort, dstPort, proto, size, timestamp, status, attack, conf));

                if (isMalicious && threatList.size() < 20) {
                    String sev = severities[threatList.size() % severities.length];
                    ThreatEntity threat = new ThreatEntity(attack, sev, conf, srcIp, dstIp, srcPort, dstPort, proto, size, timestamp, false);
                    long threatId = threatDao.insert(threat);

                    alertList.add(new AlertEntity(
                            "Demo Intrusion: " + attack,
                            "Simulated " + sev + " intrusion detected from " + srcIp,
                            sev,
                            srcIp,
                            timestamp,
                            false,
                            threatId
                    ));
                }
            }

            trafficDao.insertAll(trafficList);
            alertDao.insertAll(alertList);
        });
    }
}

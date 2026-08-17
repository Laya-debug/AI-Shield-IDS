package com.aishield.ids.data;

import com.aishield.ids.models.AttackRecord;
import com.aishield.ids.models.IntrusionAlert;
import com.aishield.ids.models.NetworkTraffic;
import com.aishield.ids.models.DashboardSummary;
import com.aishield.ids.models.AnalyticsSummary;
import com.aishield.ids.models.UserProfile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class MockDataProvider {

    private static final String[] ATTACK_TYPES = {
            "DDoS Attack",
            "SQL Injection",
            "Cross-Site Scripting (XSS)",
            "Port Scanning",
            "Brute Force Attack",
            "Botnet Activity",
            "Malware Detection"
    };

    private static final String[] PROTOCOLS = {"TCP", "UDP", "HTTP", "HTTPS", "ICMP"};

    private static final String[] SOURCE_IPS = {
            "192.168.1.105", "10.0.0.45", "172.16.0.88", "185.220.101.5",
            "45.33.32.156", "103.253.145.22", "198.51.100.42", "203.0.113.195",
            "192.168.1.140", "10.0.4.12", "172.20.14.99", "185.190.140.7"
    };

    private static final String[] DEST_IPS = {
            "192.168.1.1", "10.0.0.1", "172.16.0.1", "192.168.1.50"
    };

    public static List<NetworkTraffic> generateTrafficList() {
        List<NetworkTraffic> trafficList = new ArrayList<>();
        Random random = new Random(42); // fixed seed for consistency

        for (int i = 1; i <= 55; i++) {
            String id = "TRF-" + String.format("%04d", i);
            String srcIp = SOURCE_IPS[random.nextInt(SOURCE_IPS.length)];
            String destIp = DEST_IPS[random.nextInt(DEST_IPS.length)];
            String protocol = PROTOCOLS[random.nextInt(PROTOCOLS.length)];
            int packetSize = 64 + random.nextInt(4096);
            int minuteOffset = (55 - i) * 3;
            String timestamp = "2026-08-06 14:" + String.format("%02d", (60 - (i % 60))) + ":22";

            boolean isMalicious = (i % 3 == 0) || (i % 7 == 0);
            String aiPrediction;
            double confidence;

            if (isMalicious) {
                aiPrediction = ATTACK_TYPES[random.nextInt(ATTACK_TYPES.length)];
                confidence = 0.85 + (random.nextDouble() * 0.14); // 85% - 99%
            } else {
                aiPrediction = "BENIGN TRAFFIC";
                confidence = 0.94 + (random.nextDouble() * 0.05); // 94% - 99%
            }

            trafficList.add(new NetworkTraffic(id, srcIp, destIp, protocol, packetSize, timestamp, isMalicious, aiPrediction, Math.round(confidence * 1000.0) / 1000.0));
        }

        return trafficList;
    }

    public static List<AttackRecord> generateAttackHistory() {
        List<AttackRecord> attackList = new ArrayList<>();
        Random random = new Random(101);

        for (int i = 1; i <= 24; i++) {
            String id = "ATK-" + String.format("%04d", i);
            String attackType = ATTACK_TYPES[i % ATTACK_TYPES.length];
            String srcIp = SOURCE_IPS[random.nextInt(SOURCE_IPS.length)];
            String destIp = DEST_IPS[random.nextInt(DEST_IPS.length)];
            String protocol = PROTOCOLS[random.nextInt(PROTOCOLS.length)];
            int packetSize = 512 + random.nextInt(8192);
            String prediction = "MALICIOUS (" + attackType + ")";
            double confidence = 0.88 + (random.nextDouble() * 0.11);

            String threatLevel;
            if (attackType.equals("DDoS Attack") || attackType.equals("Botnet Activity")) {
                threatLevel = "Critical";
            } else if (attackType.equals("SQL Injection") || attackType.equals("Malware Detection")) {
                threatLevel = "High";
            } else if (attackType.equals("Brute Force Attack") || attackType.equals("Cross-Site Scripting (XSS)")) {
                threatLevel = "Medium";
            } else {
                threatLevel = "Low";
            }

            String timestamp = "2026-08-06 13:" + String.format("%02d", (i * 2)) + ":15";

            attackList.add(new AttackRecord(id, attackType, srcIp, destIp, protocol, packetSize, prediction, Math.round(confidence * 1000.0) / 1000.0, threatLevel, timestamp));
        }

        return attackList;
    }

    public static List<IntrusionAlert> generateAlerts() {
        List<IntrusionAlert> alertList = new ArrayList<>();
        List<AttackRecord> attackRecords = generateAttackHistory();

        for (int i = 0; i < Math.min(15, attackRecords.size()); i++) {
            AttackRecord record = attackRecords.get(i);
            boolean isRead = (i > 4); // First 5 alerts unread
            alertList.add(new IntrusionAlert(
                    "ALT-" + String.format("%04d", i + 1),
                    record.getAttackType(),
                    record.getThreatLevel(),
                    record.getSourceIP(),
                    record.getDestinationIP(),
                    record.getTimestamp(),
                    isRead
            ));
        }

        return alertList;
    }

    public static DashboardSummary getDashboardSummary() {
        return new DashboardSummary(
                "THREAT DETECTED",
                "Random Forest Model v2.4 (Active)",
                142850,
                24,
                6,
                94
        );
    }

    public static AnalyticsSummary getAnalyticsSummary() {
        Map<String, Integer> categories = new HashMap<>();
        categories.put("DDoS Attack", 6);
        categories.put("SQL Injection", 4);
        categories.put("XSS Attack", 4);
        categories.put("Port Scanning", 3);
        categories.put("Brute Force", 3);
        categories.put("Botnet Activity", 2);
        categories.put("Malware", 2);

        return new AnalyticsSummary(
                142850,
                142826,
                24,
                98.4,
                "Critical",
                24,
                categories
        );
    }

    public static UserProfile getDefaultProfile() {
        return new UserProfile(
                "mock_admin_uid",
                "Alexander Vance",
                "admin.vance@aishield.io",
                "+1 (555) 019-2834",
                "Senior Cybersecurity Administrator",
                true,
                true,
                System.currentTimeMillis()
        );
    }
}

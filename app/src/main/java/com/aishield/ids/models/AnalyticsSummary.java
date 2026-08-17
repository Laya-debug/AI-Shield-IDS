package com.aishield.ids.models;

import java.util.Map;

public class AnalyticsSummary {
    private int totalPackets;
    private int normalTrafficCount;
    private int maliciousTrafficCount;
    private double avgConfidence;
    private String highestThreatLevel;
    private int totalIntrusions;
    private Map<String, Integer> attackCategories; // e.g. "DDoS": 12, "SQLi": 8

    public AnalyticsSummary() {}

    public AnalyticsSummary(int totalPackets, int normalTrafficCount, int maliciousTrafficCount,
                            double avgConfidence, String highestThreatLevel, int totalIntrusions,
                            Map<String, Integer> attackCategories) {
        this.totalPackets = totalPackets;
        this.normalTrafficCount = normalTrafficCount;
        this.maliciousTrafficCount = maliciousTrafficCount;
        this.avgConfidence = avgConfidence;
        this.highestThreatLevel = highestThreatLevel;
        this.totalIntrusions = totalIntrusions;
        this.attackCategories = attackCategories;
    }

    public int getTotalPackets() { return totalPackets; }
    public int getNormalTrafficCount() { return normalTrafficCount; }
    public int getMaliciousTrafficCount() { return maliciousTrafficCount; }
    public double getAvgConfidence() { return avgConfidence; }
    public String getHighestThreatLevel() { return highestThreatLevel; }
    public int getTotalIntrusions() { return totalIntrusions; }
    public Map<String, Integer> getAttackCategories() { return attackCategories; }
}

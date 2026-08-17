package com.aishield.ids.models;

public class DashboardSummary {
    private String networkStatus;
    private String aiEngineStatus;
    private int totalPacketsProcessed;
    private int totalIntrusionsDetected;
    private int criticalThreatCount;
    private int networkHealthScore; // e.g. 94%

    public DashboardSummary() {}

    public DashboardSummary(String networkStatus, String aiEngineStatus, int totalPacketsProcessed,
                            int totalIntrusionsDetected, int criticalThreatCount, int networkHealthScore) {
        this.networkStatus = networkStatus;
        this.aiEngineStatus = aiEngineStatus;
        this.totalPacketsProcessed = totalPacketsProcessed;
        this.totalIntrusionsDetected = totalIntrusionsDetected;
        this.criticalThreatCount = criticalThreatCount;
        this.networkHealthScore = networkHealthScore;
    }

    public String getNetworkStatus() { return networkStatus; }
    public String getAiEngineStatus() { return aiEngineStatus; }
    public int getTotalPacketsProcessed() { return totalPacketsProcessed; }
    public int getTotalIntrusionsDetected() { return totalIntrusionsDetected; }
    public int getCriticalThreatCount() { return criticalThreatCount; }
    public int getNetworkHealthScore() { return networkHealthScore; }
}

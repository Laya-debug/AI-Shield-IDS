package com.aishield.ids.ml;

public class PredictionResult {
    private String prediction;   // "NORMAL", "MALICIOUS", "SUSPICIOUS"
    private String attackType;   // "Normal Traffic", "DDoS Attack", "Port Scan", "Brute Force", "SQL Injection", "XSS", "Botnet", "Malware"
    private float confidence;    // e.g. 98.7f
    private String threatLevel;  // "LOW", "MEDIUM", "HIGH", "CRITICAL"
    private long timestamp;

    public PredictionResult(String prediction, String attackType, float confidence, String threatLevel, long timestamp) {
        this.prediction = prediction;
        this.attackType = attackType;
        this.confidence = confidence;
        this.threatLevel = threatLevel;
        this.timestamp = timestamp;
    }

    public String getPrediction() { return prediction; }
    public String getAttackType() { return attackType; }
    public float getConfidence() { return confidence; }
    public String getThreatLevel() { return threatLevel; }
    public long getTimestamp() { return timestamp; }
}

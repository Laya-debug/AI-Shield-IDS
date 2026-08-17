package com.aishield.ids.models;

public class PredictionResponse {
    private String attackType;
    private String threatSeverity;
    private double confidenceScore;
    private String sourceIp;
    private String destinationIp;
    private String timestamp;
    private String predictionStatus;

    public PredictionResponse() {}

    public PredictionResponse(String attackType, String threatSeverity, double confidenceScore,
                              String sourceIp, String destinationIp, String timestamp, String predictionStatus) {
        this.attackType = attackType;
        this.threatSeverity = threatSeverity;
        this.confidenceScore = confidenceScore;
        this.sourceIp = sourceIp;
        this.destinationIp = destinationIp;
        this.timestamp = timestamp;
        this.predictionStatus = predictionStatus;
    }

    public String getAttackType() { return attackType; }
    public String getThreatSeverity() { return threatSeverity; }
    public double getConfidenceScore() { return confidenceScore; }
    public String getSourceIp() { return sourceIp; }
    public String getDestinationIp() { return destinationIp; }
    public String getTimestamp() { return timestamp; }
    public String getPredictionStatus() { return predictionStatus; }
}

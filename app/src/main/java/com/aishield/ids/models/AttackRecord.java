package com.aishield.ids.models;

public class AttackRecord {
    private String id;
    private String attackType;
    private String sourceIP;
    private String destinationIP;
    private String protocol;
    private int packetSize;
    private String prediction;
    private double confidence;
    private String threatLevel; // Low, Medium, High, Critical
    private String timestamp;

    public AttackRecord() {}

    public AttackRecord(String id, String attackType, String sourceIP, String destinationIP,
                        String protocol, int packetSize, String prediction, double confidence,
                        String threatLevel, String timestamp) {
        this.id = id;
        this.attackType = attackType;
        this.sourceIP = sourceIP;
        this.destinationIP = destinationIP;
        this.protocol = protocol;
        this.packetSize = packetSize;
        this.prediction = prediction;
        this.confidence = confidence;
        this.threatLevel = threatLevel;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getAttackType() { return attackType; }
    public void setAttackType(String attackType) { this.attackType = attackType; }

    public String getSourceIP() { return sourceIP; }
    public void setSourceIP(String sourceIP) { this.sourceIP = sourceIP; }

    public String getDestinationIP() { return destinationIP; }
    public void setDestinationIP(String destinationIP) { this.destinationIP = destinationIP; }

    public String getProtocol() { return protocol; }
    public void setProtocol(String protocol) { this.protocol = protocol; }

    public int getPacketSize() { return packetSize; }
    public void setPacketSize(int packetSize) { this.packetSize = packetSize; }

    public String getPrediction() { return prediction; }
    public void setPrediction(String prediction) { this.prediction = prediction; }

    public double getConfidence() { return confidence; }
    public void setConfidence(double confidence) { this.confidence = confidence; }

    public String getThreatLevel() { return threatLevel; }
    public void setThreatLevel(String threatLevel) { this.threatLevel = threatLevel; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
}

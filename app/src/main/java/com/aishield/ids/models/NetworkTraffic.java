package com.aishield.ids.models;

public class NetworkTraffic {
    private String id;
    private String sourceIp;
    private String destinationIp;
    private String protocol;
    private int packetSize; // KB
    private String timestamp;
    private boolean isMalicious;
    private String aiPrediction;
    private double confidenceScore; // e.g. 0.98

    public NetworkTraffic() {}

    public NetworkTraffic(String id, String sourceIp, String destinationIp, String protocol,
                          int packetSize, String timestamp, boolean isMalicious,
                          String aiPrediction, double confidenceScore) {
        this.id = id;
        this.sourceIp = sourceIp;
        this.destinationIp = destinationIp;
        this.protocol = protocol;
        this.packetSize = packetSize;
        this.timestamp = timestamp;
        this.isMalicious = isMalicious;
        this.aiPrediction = aiPrediction;
        this.confidenceScore = confidenceScore;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSourceIp() { return sourceIp; }
    public void setSourceIp(String sourceIp) { this.sourceIp = sourceIp; }

    public String getDestinationIp() { return destinationIp; }
    public void setDestinationIp(String destinationIp) { this.destinationIp = destinationIp; }

    public String getProtocol() { return protocol; }
    public void setProtocol(String protocol) { this.protocol = protocol; }

    public int getPacketSize() { return packetSize; }
    public void setPacketSize(int packetSize) { this.packetSize = packetSize; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public boolean isMalicious() { return isMalicious; }
    public void setMalicious(boolean malicious) { isMalicious = malicious; }

    public String getAiPrediction() { return aiPrediction; }
    public void setAiPrediction(String aiPrediction) { this.aiPrediction = aiPrediction; }

    public double getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(double confidenceScore) { this.confidenceScore = confidenceScore; }
}

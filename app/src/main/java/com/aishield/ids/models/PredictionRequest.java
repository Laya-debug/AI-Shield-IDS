package com.aishield.ids.models;

public class PredictionRequest {
    private String sourceIp;
    private String destinationIp;
    private String protocol;
    private int packetSize;

    public PredictionRequest() {}

    public PredictionRequest(String sourceIp, String destinationIp, String protocol, int packetSize) {
        this.sourceIp = sourceIp;
        this.destinationIp = destinationIp;
        this.protocol = protocol;
        this.packetSize = packetSize;
    }

    public String getSourceIp() { return sourceIp; }
    public String getDestinationIp() { return destinationIp; }
    public String getProtocol() { return protocol; }
    public int getPacketSize() { return packetSize; }
}

package com.aishield.ids.models;

public class IntrusionAlert {
    private String id;
    private String attackType;
    private String threatSeverity; // Low, Medium, High, Critical
    private String sourceIp;
    private String destinationIp;
    private String timestamp;
    private boolean isRead;

    public IntrusionAlert() {}

    public IntrusionAlert(String id, String attackType, String threatSeverity, String sourceIp, String destinationIp, String timestamp, boolean isRead) {
        this.id = id;
        this.attackType = attackType;
        this.threatSeverity = threatSeverity;
        this.sourceIp = sourceIp;
        this.destinationIp = destinationIp;
        this.timestamp = timestamp;
        this.isRead = isRead;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getAttackType() { return attackType; }
    public void setAttackType(String attackType) { this.attackType = attackType; }

    public String getThreatSeverity() { return threatSeverity; }
    public void setThreatSeverity(String threatSeverity) { this.threatSeverity = threatSeverity; }

    public String getSourceIp() { return sourceIp; }
    public void setSourceIp(String sourceIp) { this.sourceIp = sourceIp; }

    public String getDestinationIp() { return destinationIp; }
    public void setDestinationIp(String destinationIp) { this.destinationIp = destinationIp; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }
}

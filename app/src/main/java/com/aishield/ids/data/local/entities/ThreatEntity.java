package com.aishield.ids.data.local.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "threat_records")
public class ThreatEntity {
    @PrimaryKey(autoGenerate = true)
    private long id;

    private String attackType;
    private String threatLevel; // LOW, MEDIUM, HIGH, CRITICAL
    private float confidence;
    private String srcIp;
    private String dstIp;
    private int srcPort;
    private int dstPort;
    private String protocol;
    private long packetSize;
    private long timestamp;
    private boolean isReviewed;

    public ThreatEntity(String attackType, String threatLevel, float confidence,
                        String srcIp, String dstIp, int srcPort, int dstPort,
                        String protocol, long packetSize, long timestamp, boolean isReviewed) {
        this.attackType = attackType;
        this.threatLevel = threatLevel;
        this.confidence = confidence;
        this.srcIp = srcIp;
        this.dstIp = dstIp;
        this.srcPort = srcPort;
        this.dstPort = dstPort;
        this.protocol = protocol;
        this.packetSize = packetSize;
        this.timestamp = timestamp;
        this.isReviewed = isReviewed;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getAttackType() { return attackType; }
    public String getThreatLevel() { return threatLevel; }
    public float getConfidence() { return confidence; }
    public String getSrcIp() { return srcIp; }
    public String getDstIp() { return dstIp; }
    public int getSrcPort() { return srcPort; }
    public int getDstPort() { return dstPort; }
    public String getProtocol() { return protocol; }
    public long getPacketSize() { return packetSize; }
    public long getTimestamp() { return timestamp; }
    public boolean isReviewed() { return isReviewed; }
    public void setReviewed(boolean reviewed) { isReviewed = reviewed; }
}

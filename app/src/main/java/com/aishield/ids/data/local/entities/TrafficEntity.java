package com.aishield.ids.data.local.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "traffic_records")
public class TrafficEntity {
    @PrimaryKey(autoGenerate = true)
    private long id;

    private String srcIp;
    private String dstIp;
    private int srcPort;
    private int dstPort;
    private String protocol;
    private long packetSize;
    private long timestamp;
    private String status; // NORMAL, SUSPICIOUS, MALICIOUS, CRITICAL
    private String attackType;
    private float confidence;

    public TrafficEntity(String srcIp, String dstIp, int srcPort, int dstPort, String protocol,
                         long packetSize, long timestamp, String status, String attackType, float confidence) {
        this.srcIp = srcIp;
        this.dstIp = dstIp;
        this.srcPort = srcPort;
        this.dstPort = dstPort;
        this.protocol = protocol;
        this.packetSize = packetSize;
        this.timestamp = timestamp;
        this.status = status;
        this.attackType = attackType;
        this.confidence = confidence;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getSrcIp() { return srcIp; }
    public String getDstIp() { return dstIp; }
    public int getSrcPort() { return srcPort; }
    public int getDstPort() { return dstPort; }
    public String getProtocol() { return protocol; }
    public long getPacketSize() { return packetSize; }
    public long getTimestamp() { return timestamp; }
    public String getStatus() { return status; }
    public String getAttackType() { return attackType; }
    public float getConfidence() { return confidence; }
}

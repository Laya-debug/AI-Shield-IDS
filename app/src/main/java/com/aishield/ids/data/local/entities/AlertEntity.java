package com.aishield.ids.data.local.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "alert_records")
public class AlertEntity {
    @PrimaryKey(autoGenerate = true)
    private long id;

    private String title;
    private String message;
    private String severity; // LOW, MEDIUM, HIGH, CRITICAL
    private String srcIp;
    private long timestamp;
    private boolean isRead;
    private long threatId;

    public AlertEntity(String title, String message, String severity, String srcIp, long timestamp, boolean isRead, long threatId) {
        this.title = title;
        this.message = message;
        this.severity = severity;
        this.srcIp = srcIp;
        this.timestamp = timestamp;
        this.isRead = isRead;
        this.threatId = threatId;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getSeverity() { return severity; }
    public String getSrcIp() { return srcIp; }
    public long getTimestamp() { return timestamp; }
    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }
    public long getThreatId() { return threatId; }
}

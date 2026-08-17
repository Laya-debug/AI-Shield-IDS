package com.aishield.ids.data.local.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "statistics_records")
public class StatisticsEntity {
    @PrimaryKey(autoGenerate = true)
    private long id;

    private long totalFlows;
    private long totalIntrusions;
    private long criticalThreats;
    private float avgConfidence;
    private long timestamp;

    public StatisticsEntity(long totalFlows, long totalIntrusions, long criticalThreats, float avgConfidence, long timestamp) {
        this.totalFlows = totalFlows;
        this.totalIntrusions = totalIntrusions;
        this.criticalThreats = criticalThreats;
        this.avgConfidence = avgConfidence;
        this.timestamp = timestamp;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getTotalFlows() { return totalFlows; }
    public long getTotalIntrusions() { return totalIntrusions; }
    public long getCriticalThreats() { return criticalThreats; }
    public float getAvgConfidence() { return avgConfidence; }
    public long getTimestamp() { return timestamp; }
}

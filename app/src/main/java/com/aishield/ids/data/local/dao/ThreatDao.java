package com.aishield.ids.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.aishield.ids.data.local.entities.ThreatEntity;

import java.util.List;

@Dao
public interface ThreatDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(ThreatEntity threat);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<ThreatEntity> threatList);

    @Query("SELECT * FROM threat_records ORDER BY timestamp DESC")
    LiveData<List<ThreatEntity>> getAllThreatsLiveData();

    @Query("SELECT * FROM threat_records ORDER BY timestamp DESC LIMIT :limit")
    LiveData<List<ThreatEntity>> getRecentThreatsLiveData(int limit);

    @Query("SELECT * FROM threat_records ORDER BY timestamp DESC")
    List<ThreatEntity> getAllThreatsSync();

    @Query("SELECT COUNT(*) FROM threat_records")
    LiveData<Long> getTotalThreatsCountLiveData();

    @Query("SELECT COUNT(*) FROM threat_records WHERE threatLevel = 'CRITICAL'")
    LiveData<Long> getCriticalThreatsCountLiveData();

    @Query("SELECT AVG(confidence) FROM threat_records")
    LiveData<Float> getAverageConfidenceLiveData();

    @Query("UPDATE threat_records SET isReviewed = 1 WHERE id = :id")
    void markAsReviewed(long id);

    @Query("DELETE FROM threat_records WHERE id = :id")
    void deleteById(long id);

    @Query("DELETE FROM threat_records")
    void deleteAll();
}

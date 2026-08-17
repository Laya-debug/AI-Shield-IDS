package com.aishield.ids.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.aishield.ids.data.local.entities.TrafficEntity;

import java.util.List;

@Dao
public interface TrafficDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(TrafficEntity traffic);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<TrafficEntity> trafficList);

    @Query("SELECT * FROM traffic_records ORDER BY timestamp DESC")
    LiveData<List<TrafficEntity>> getAllTrafficLiveData();

    @Query("SELECT * FROM traffic_records ORDER BY timestamp DESC LIMIT :limit")
    List<TrafficEntity> getRecentTrafficSync(int limit);

    @Query("SELECT COUNT(*) FROM traffic_records")
    LiveData<Long> getTotalFlowCountLiveData();

    @Query("SELECT COUNT(*) FROM traffic_records")
    long getTotalFlowCountSync();

    @Query("DELETE FROM traffic_records")
    void deleteAll();
}

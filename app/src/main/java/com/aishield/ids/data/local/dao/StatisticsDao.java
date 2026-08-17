package com.aishield.ids.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.aishield.ids.data.local.entities.StatisticsEntity;

@Dao
public interface StatisticsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(StatisticsEntity statistics);

    @Query("SELECT * FROM statistics_records ORDER BY timestamp DESC LIMIT 1")
    LiveData<StatisticsEntity> getLatestStatisticsLiveData();

    @Query("SELECT * FROM statistics_records ORDER BY timestamp DESC LIMIT 1")
    StatisticsEntity getLatestStatisticsSync();
}

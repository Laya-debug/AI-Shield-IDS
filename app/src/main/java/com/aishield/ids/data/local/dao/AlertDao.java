package com.aishield.ids.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.aishield.ids.data.local.entities.AlertEntity;

import java.util.List;

@Dao
public interface AlertDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(AlertEntity alert);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<AlertEntity> alerts);

    @Query("SELECT * FROM alert_records ORDER BY timestamp DESC")
    LiveData<List<AlertEntity>> getAllAlertsLiveData();

    @Query("UPDATE alert_records SET isRead = 1 WHERE id = :id")
    void markAsRead(long id);

    @Query("UPDATE alert_records SET isRead = 1")
    void markAllAsRead();

    @Query("DELETE FROM alert_records WHERE id = :id")
    void deleteById(long id);

    @Query("DELETE FROM alert_records")
    void deleteAll();
}

package com.aishield.ids.data.local.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.aishield.ids.data.local.dao.AlertDao;
import com.aishield.ids.data.local.dao.StatisticsDao;
import com.aishield.ids.data.local.dao.ThreatDao;
import com.aishield.ids.data.local.dao.TrafficDao;
import com.aishield.ids.data.local.entities.AlertEntity;
import com.aishield.ids.data.local.entities.StatisticsEntity;
import com.aishield.ids.data.local.entities.ThreatEntity;
import com.aishield.ids.data.local.entities.TrafficEntity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
    entities = {TrafficEntity.class, ThreatEntity.class, AlertEntity.class, StatisticsEntity.class},
    version = 1,
    exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public abstract TrafficDao trafficDao();
    public abstract ThreatDao threatDao();
    public abstract AlertDao alertDao();
    public abstract StatisticsDao statisticsDao();

    public static AppDatabase getInstance(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "aishield_ids_database"
                    )
                    .fallbackToDestructiveMigration()
                    .addCallback(sRoomDatabaseCallback)
                    .build();
                }
            }
        }
        return INSTANCE;
    }

    private static final RoomDatabase.Callback sRoomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            databaseWriteExecutor.execute(() -> {
                // Initialize empty statistics row
                StatisticsDao statsDao = INSTANCE.statisticsDao();
                statsDao.insert(new StatisticsEntity(0, 0, 0, 0.0f, System.currentTimeMillis()));
            });
        }
    };
}

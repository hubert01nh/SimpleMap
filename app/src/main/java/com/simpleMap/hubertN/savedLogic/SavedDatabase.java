package com.simpleMap.hubertN.savedLogic;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {SavedLocationEntity.class}, version = 1, exportSchema = false)
public abstract class SavedDatabase extends RoomDatabase {
    private static volatile SavedDatabase instance;
    public abstract SavedLocationDao savedLocationDao();

    public static SavedDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (SavedDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(), SavedDatabase.class, "saved_locations.db").build();
                }
            }
        }
        return instance;
    }
}
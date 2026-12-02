package com.simpleMap.hubertN.savedLogic;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "saved_locations")
public class SavedLocationEntity {
    @PrimaryKey(autoGenerate = true) public long id;
    @NonNull public String longitude;
    @NonNull public String latitude;
    @NonNull public String title;
    @Nullable public String description;

    public SavedLocationEntity(@NonNull String longitude, @NonNull String latitude, @NonNull String title, @Nullable String description) {
        this.longitude = longitude;
        this.latitude = latitude;
        this.title = title;
        this.description = description;
    }
}
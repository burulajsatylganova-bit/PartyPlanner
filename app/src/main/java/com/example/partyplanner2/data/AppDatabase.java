package com.example.partyplanner2.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(
        entities = {Event.class, Person.class, EventGuestCrossRef.class},
        version = 3
)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    public abstract EventDao eventDao();
    public abstract PersonDao personDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "AppDatabase"
                    )
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries() // для учебного проекта ок
                    .build();
        }
        return instance;
    }
}

package com.example.partyplanner2.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "events")
public class Event {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String title;
    public long dateMillis;         // дата в миллисекундах
    public String location;
    public String description;

    public long organizerId;        // кто организатор (Person.id)

    public Event(String title, long dateMillis, String location, String description, long organizerId) {
        this.title = title;
        this.dateMillis = dateMillis;
        this.location = location;
        this.description = description;
        this.organizerId = organizerId;
    }
}

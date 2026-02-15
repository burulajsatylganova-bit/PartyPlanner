package com.example.partyplanner2.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "persons")
public class Person {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String name;

    public String photoUrl;   // ссылка на фото (может быть null)
    public String contacts;   // email/телефон

    public Person(@NonNull String name, String photoUrl, String contacts) {
        this.name = name;
        this.photoUrl = photoUrl;
        this.contacts = contacts;
    }
}

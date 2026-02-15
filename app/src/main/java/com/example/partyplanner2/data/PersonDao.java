package com.example.partyplanner2.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface PersonDao {

    @Insert
    long insert(Person person);

    @Delete
    void delete(Person person);

    @Query("DELETE FROM persons WHERE id=:id")
    void deleteById(long id);

    @Query("SELECT * FROM persons ORDER BY name")
    List<Person> getAll();

    @Query("SELECT * FROM persons WHERE id=:id LIMIT 1")
    Person getById(long id);
}

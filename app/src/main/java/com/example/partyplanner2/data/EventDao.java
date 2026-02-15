package com.example.partyplanner2.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import java.util.List;

@Dao
public interface EventDao {

    @Insert
    long insert(Event event);

    @Update
    void update(Event event);

    @Query("DELETE FROM events WHERE id=:id")
    void deleteById(long id);

    @Query("SELECT * FROM events ORDER BY dateMillis DESC")
    List<Event> getAll();

    @Query("SELECT * FROM events WHERE organizerId = :myId ORDER BY dateMillis DESC")
    List<Event> getMine(long myId);

    @Query("SELECT e.* FROM events e " +
            "JOIN EventGuestCrossRef eg ON e.id = eg.eventId " +
            "WHERE eg.personId = :myId AND e.organizerId != :myId " +
            "ORDER BY e.dateMillis DESC")
    List<Event> getInvited(long myId);

    @Query("SELECT eventId FROM EventGuestCrossRef WHERE personId=:myId")
    List<Long> getInvitedEventIds(long myId);

    @Query("SELECT * FROM events WHERE id=:eventId LIMIT 1")
    Event getById(long eventId);

    @Insert
    void addGuest(EventGuestCrossRef crossRef);

    @Query("DELETE FROM EventGuestCrossRef WHERE eventId=:eventId")
    void clearGuests(long eventId);

    @Transaction
    @Query("SELECT * FROM events WHERE id=:eventId LIMIT 1")
    EventWithGuests getEventWithGuests(long eventId);
}

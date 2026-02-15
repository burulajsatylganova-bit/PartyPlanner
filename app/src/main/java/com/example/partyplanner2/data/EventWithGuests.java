package com.example.partyplanner2.data;

import androidx.room.Embedded;
import androidx.room.Junction;
import androidx.room.Relation;

import java.util.List;

public class EventWithGuests {
    @Embedded
    public Event event;

    @Relation(
            parentColumn = "id",
            entityColumn = "id",
            associateBy = @Junction(
                    value = EventGuestCrossRef.class,
                    parentColumn = "eventId",
                    entityColumn = "personId"
            )
    )
    public List<Person> guests;
}


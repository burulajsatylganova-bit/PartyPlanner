package com.example.partyplanner2.data;

import androidx.room.Entity;

@Entity(primaryKeys = {"eventId", "personId"})
public class EventGuestCrossRef {
    public long eventId;
    public long personId;

    public EventGuestCrossRef(long eventId, long personId) {
        this.eventId = eventId;
        this.personId = personId;
    }
}


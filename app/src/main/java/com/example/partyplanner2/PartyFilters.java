package com.example.partyplanner2;

import com.example.partyplanner2.data.Event;

import java.util.ArrayList;
import java.util.List;

/**
 * Фильтрация и сортировка списка мероприятий
 */
public class PartyFilters {

    /**
     * @param list исходный список событий
     * @param timeFilter all / future / past
     * @param myUserId id текущего пользователя
     * @param onlyMine показывать только мои
     * @param onlyInvited показывать только приглашения
     */
    public static List<Event> apply(
            List<Event> list,
            String timeFilter,
            long myUserId,
            boolean onlyMine,
            boolean onlyInvited,
            List<Long> invitedEventIds
    ) {

        List<Event> result = new ArrayList<>();
        long now = System.currentTimeMillis();

        if (list == null) return result;

        for (Event e : list) {

            // --- фильтр по времени ---
            if (!"all".equals(timeFilter)) {
                long t = e.dateMillis;

                if ("future".equals(timeFilter) && t < now) continue;
                if ("past".equals(timeFilter) && t >= now) continue;
            }

            // --- только мои ---
            if (onlyMine && e.organizerId != myUserId) continue;

            // --- только приглашения ---
            if (onlyInvited && (invitedEventIds == null || !invitedEventIds.contains(e.id)))
                continue;

            result.add(e);
        }

        return result;
    }
}

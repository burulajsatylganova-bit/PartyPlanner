package com.example.partyplanner2;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.partyplanner2.data.AppDatabase;
import com.example.partyplanner2.data.Event;
import com.example.partyplanner2.data.EventWithGuests;
import com.example.partyplanner2.data.Person;
import com.example.partyplanner2.ui.adapters.EventAdapter;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private AppDatabase db;

    private LinearLayout emptyContainer;
    private EventAdapter adapter;

    private Chip chipAll, chipOwn, chipInvited;

    // учебный "текущий пользователь"
    private long myUserId = 1;

    private enum Tab { ALL, MINE, INVITED }
    private Tab currentTab = Tab.ALL;

    // ✅ фильтры/сортировка
    private String currentSort = "date";           // date / organizer / guests
    private String currentTimeFilter = "all";      // all / future / past
    private String currentOrganizerFilter = "";    // имя организатора
    private String currentGuestFilter = "";        // имя гостя

    private final ActivityResultLauncher<Intent> sortFilterLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();
                    currentSort = safeStr(data.getStringExtra("sort"), "date");
                    currentTimeFilter = safeStr(data.getStringExtra("time"), "all");
                    currentOrganizerFilter = safeStr(data.getStringExtra("organizerName"), "");
                    currentGuestFilter = safeStr(data.getStringExtra("guestName"), "");
                    loadEvents();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = AppDatabase.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        emptyContainer = findViewById(R.id.emptyContainer);

        chipAll = findViewById(R.id.chipAll);
        chipOwn = findViewById(R.id.chipOwn);
        chipInvited = findViewById(R.id.chipInvited);

        RecyclerView rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EventAdapter();
        rv.setAdapter(adapter);

        adapter.setMyUserId(myUserId);
        adapter.setOnEventClickListener(event -> {
            Intent i = new Intent(this, EventDetailsActivity.class);
            i.putExtra("eventId", event.id);
            i.putExtra("myUserId", myUserId);
            startActivity(i);
        });

        // ✅ кнопка Sort/Filter
        View sortBtn = findViewById(R.id.btnSortFilter);
        if (sortBtn != null) {
            sortBtn.setOnClickListener(v ->
                    sortFilterLauncher.launch(new Intent(this, SortFilterActivity.class))
            );
        }

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> startActivity(new Intent(this, AddEventActivity.class)));

        ensureMyUser();

        chipAll.setOnClickListener(v -> { currentTab = Tab.ALL; loadEvents(); });
        chipOwn.setOnClickListener(v -> { currentTab = Tab.MINE; loadEvents(); });
        chipInvited.setOnClickListener(v -> { currentTab = Tab.INVITED; loadEvents(); });

        chipAll.setChecked(true);
        loadEvents();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEvents();
    }

    private void loadEvents() {
        // список id мероприятий, куда я приглашён (нужен и для бейджа "Я приглашён")
        List<Long> invitedEventIdsForMe = db.eventDao().getInvitedEventIds(myUserId);
        adapter.setInvitedEventIds(invitedEventIdsForMe);

        // 1) базовый список по вкладке
        List<Event> list;
        if (currentTab == Tab.MINE) {
            list = db.eventDao().getMine(myUserId);
        } else if (currentTab == Tab.INVITED) {
            list = db.eventDao().getInvited(myUserId);
        } else {
            list = db.eventDao().getAll();
        }

        // 2) применяем фильтры/сортировку
        list = applyFiltersAndSort(list);

        adapter.setEvents(list);
        emptyContainer.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private List<Event> applyFiltersAndSort(List<Event> list) {
        if (list == null) return new ArrayList<>();

        // --- фильтр по времени ---
        long now = System.currentTimeMillis();
        if ("future".equals(currentTimeFilter)) {
            List<Event> filtered = new ArrayList<>();
            for (Event e : list) if (e.dateMillis >= now) filtered.add(e);
            list = filtered;
        } else if ("past".equals(currentTimeFilter)) {
            List<Event> filtered = new ArrayList<>();
            for (Event e : list) if (e.dateMillis < now) filtered.add(e);
            list = filtered;
        }

        // --- фильтр по организатору (вводишь: Aigerim) ---
        if (currentOrganizerFilter != null && !currentOrganizerFilter.trim().isEmpty()) {
            String needle = currentOrganizerFilter.trim().toLowerCase();
            List<Event> filtered = new ArrayList<>();
            for (Event e : list) {
                Person org = db.personDao().getById(e.organizerId);
                String orgName = (org == null || org.name == null) ? "" : org.name.toLowerCase();
                if (orgName.contains(needle)) filtered.add(e);
            }
            list = filtered;
        }

        // --- фильтр по гостю ---
        if (currentGuestFilter != null && !currentGuestFilter.trim().isEmpty()) {
            String needle = currentGuestFilter.trim().toLowerCase();
            List<Event> filtered = new ArrayList<>();
            for (Event e : list) {
                EventWithGuests ew = db.eventDao().getEventWithGuests(e.id);
                boolean ok = false;

                if (ew != null && ew.guests != null) {
                    for (Person p : ew.guests) {
                        if (p.name != null && p.name.toLowerCase().contains(needle)) {
                            ok = true;
                            break;
                        }
                    }
                }

                if (ok) filtered.add(e);
            }
            list = filtered;
        }

        // --- сортировка ---
        if ("date".equals(currentSort)) {
            Collections.sort(list, Comparator.comparingLong(a -> a.dateMillis));
        } else if ("organizer".equals(currentSort)) {
            Collections.sort(list, (a, b) -> {
                Person pa = db.personDao().getById(a.organizerId);
                Person pb = db.personDao().getById(b.organizerId);
                String na = (pa == null || pa.name == null) ? "" : pa.name;
                String nb = (pb == null || pb.name == null) ? "" : pb.name;
                return na.compareToIgnoreCase(nb);
            });
        } else if ("guests".equals(currentSort)) {
            Collections.sort(list, (a, b) -> {
                EventWithGuests ea = db.eventDao().getEventWithGuests(a.id);
                EventWithGuests eb = db.eventDao().getEventWithGuests(b.id);
                int ca = (ea == null || ea.guests == null) ? 0 : ea.guests.size();
                int cb = (eb == null || eb.guests == null) ? 0 : eb.guests.size();
                return Integer.compare(cb, ca); // по убыванию
            });
        }

        return list;
    }

    private void ensureMyUser() {
        Person me = db.personDao().getById(myUserId);
        if (me == null) {
            long id = db.personDao().insert(new Person("burulai", null, "burulai@example.com"));
            myUserId = id;
        }
        adapter.setMyUserId(myUserId);
    }

    private String safeStr(String s, String def) {
        return s == null ? def : s;
    }
}

package com.example.partyplanner2;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.partyplanner2.data.AppDatabase;
import com.example.partyplanner2.data.EventWithGuests;
import com.example.partyplanner2.data.Person;

import java.util.ArrayList;
import java.util.List;

public class GuestsActivity extends AppCompatActivity {

    private AppDatabase db;

    private long eventId = -1;

    private final List<String> guests = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    private TextView tvTitle;
    private ListView listView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_guests);

        db = AppDatabase.getInstance(this);

        eventId = getIntent().getLongExtra("eventId", -1);

        tvTitle = findViewById(R.id.tvGuestsTitle);
        listView = findViewById(R.id.listGuests);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, guests);
        listView.setAdapter(adapter);

        loadGuests();
    }

    private void loadGuests() {
        new Thread(() -> {
            EventWithGuests ew = db.eventDao().getEventWithGuests(eventId);

            guests.clear();
            if (ew != null && ew.guests != null) {
                for (Person p : ew.guests) {
                    String line = p.name;
                    if (p.contacts != null && !p.contacts.trim().isEmpty()) {
                        line += " (" + p.contacts + ")";
                    }
                    guests.add(line);
                }
            }

            runOnUiThread(() -> {
                tvTitle.setText("Гости (" + guests.size() + ")");
                adapter.notifyDataSetChanged();
            });
        }).start();
    }
}

package com.example.partyplanner2;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.partyplanner2.data.AppDatabase;
import com.example.partyplanner2.data.Event;
import com.example.partyplanner2.data.EventGuestCrossRef;
import com.example.partyplanner2.data.EventWithGuests;
import com.example.partyplanner2.data.Person;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AddEventActivity extends AppCompatActivity {

    private AppDatabase db;

    private EditText etTitle, etAddress, etDate, etDescription, etOrgName, etOrgContacts, etGuests;
    private Button btnSave;

    private long editingEventId = -1;
    private long myUserId = 1; // учебный текущий пользователь

    private final SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_event);

        db = AppDatabase.getInstance(this);

        etTitle = findViewById(R.id.etTitle);
        etAddress = findViewById(R.id.etAddress);
        etDate = findViewById(R.id.etDate);
        etDescription = findViewById(R.id.etDescription);
        etOrgName = findViewById(R.id.etOrgName);
        etOrgContacts = findViewById(R.id.etOrgContacts);
        etGuests = findViewById(R.id.etGuests);
        btnSave = findViewById(R.id.btnSave);

        editingEventId = getIntent().getLongExtra("eventId", -1);
        myUserId = getIntent().getLongExtra("myUserId", 1);

        if (editingEventId != -1) {
            loadEvent(editingEventId);
        } else {
            // по умолчанию организатор = текущий пользователь
            Person me = db.personDao().getById(myUserId);
            if (me != null) {
                etOrgName.setText(me.name);
                etOrgContacts.setText(me.contacts == null ? "" : me.contacts);
            }
        }

        btnSave.setOnClickListener(v -> saveEvent());
    }

    private void loadEvent(long id) {
        new Thread(() -> {
            Event event = db.eventDao().getById(id);
            EventWithGuests ew = db.eventDao().getEventWithGuests(id);

            runOnUiThread(() -> {
                if (event == null) return;

                etTitle.setText(event.title);
                etAddress.setText(event.location == null ? "" : event.location);
                etDescription.setText(event.description == null ? "" : event.description);

                etDate.setText(sdf.format(new Date(event.dateMillis)));

                Person org = db.personDao().getById(event.organizerId);
                if (org != null) {
                    etOrgName.setText(org.name);
                    etOrgContacts.setText(org.contacts == null ? "" : org.contacts);
                }

                if (ew != null && ew.guests != null && !ew.guests.isEmpty()) {
                    StringBuilder sb = new StringBuilder();
                    for (Person p : ew.guests) {
                        sb.append(p.name).append(", ");
                    }
                    if (sb.length() >= 2) sb.setLength(sb.length() - 2);
                    etGuests.setText(sb.toString());
                } else {
                    etGuests.setText("");
                }
            });
        }).start();
    }

    private void saveEvent() {
        String title = etTitle.getText().toString().trim();
        String location = etAddress.getText().toString().trim();
        String dateStr = etDate.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        String orgName = etOrgName.getText().toString().trim();
        String orgContacts = etOrgContacts.getText().toString().trim();

        String guestsStr = etGuests.getText().toString().trim(); // "Aigerim, Ulan"

        if (title.isEmpty()) {
            toast("Введите название");
            return;
        }

        long dateMillis;
        try {
            Date d = sdf.parse(dateStr);
            dateMillis = (d == null) ? System.currentTimeMillis() : d.getTime();
        } catch (ParseException e) {
            toast("Дата в формате: dd.MM.yy (например 12.10.26)");
            return;
        }

        new Thread(() -> {
            // 1) найти/создать организатора
            long organizerId = ensurePerson(orgName.isEmpty() ? "Организатор" : orgName, orgContacts);

            // 2) insert/update события
            if (editingEventId == -1) {
                long newId = db.eventDao().insert(new Event(title, dateMillis, location, description, organizerId));
                editingEventId = newId;
            } else {
                Event e = db.eventDao().getById(editingEventId);
                if (e != null) {
                    e.title = title;
                    e.dateMillis = dateMillis;
                    e.location = location;
                    e.description = description;
                    e.organizerId = organizerId;
                    db.eventDao().update(e);
                }
            }

            // 3) обновить гостей (many-to-many)
            db.eventDao().clearGuests(editingEventId);

            if (!guestsStr.isEmpty()) {
                String[] names = guestsStr.split(",");
                for (String raw : names) {
                    String name = raw.trim();
                    if (name.isEmpty()) continue;

                    long pid = ensurePerson(name, null);
                    db.eventDao().addGuest(new EventGuestCrossRef(editingEventId, pid));
                }
            }

            runOnUiThread(() -> {
                toast("Сохранено");
                finish();
            });
        }).start();
    }

    private long ensurePerson(String name, String contacts) {
        // пытаемся найти по имени (простая учебная логика)
        List<Person> all = db.personDao().getAll();
        if (all != null) {
            for (Person p : all) {
                if (p.name != null && p.name.equalsIgnoreCase(name)) {
                    // обновим контакты если пришли
                    if (contacts != null && !contacts.trim().isEmpty()) {
                        p.contacts = contacts.trim();
                        // update для Person не добавляю, чтобы не усложнять — можно оставить как есть
                    }
                    return p.id;
                }
            }
        }
        return db.personDao().insert(new Person(name, null, contacts));
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}

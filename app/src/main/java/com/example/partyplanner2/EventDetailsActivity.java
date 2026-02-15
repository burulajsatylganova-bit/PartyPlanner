package com.example.partyplanner2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.partyplanner2.data.AppDatabase;
import com.example.partyplanner2.data.Event;
import com.example.partyplanner2.data.EventWithGuests;
import com.example.partyplanner2.data.Person;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class EventDetailsActivity extends AppCompatActivity {

    private AppDatabase db;

    private long eventId;
    private long myUserId = 1;

    private Event event;
    private Person organizer;

    private final SimpleDateFormat sdf =
            new SimpleDateFormat("dd.MM.yy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_details);

        db = AppDatabase.getInstance(this);

        eventId = getIntent().getLongExtra("eventId", -1);
        myUserId = getIntent().getLongExtra("myUserId", 1);

        TextView tvTitle = findViewById(R.id.tvTitle);
        TextView tvDate = findViewById(R.id.tvDate);
        TextView tvLocation = findViewById(R.id.tvLocation);
        TextView tvOrganizer = findViewById(R.id.tvOrganizer);
        TextView tvOrganizerContacts = findViewById(R.id.tvOrganizerContacts);
        TextView tvDescription = findViewById(R.id.tvDescription);
        TextView tvGuests = findViewById(R.id.tvGuests);

        Button btnInvite = findViewById(R.id.btnInvite);
        Button btnEdit = findViewById(R.id.btnEdit);
        Button btnDelete = findViewById(R.id.btnDelete);

        EventWithGuests data = db.eventDao().getEventWithGuests(eventId);
        if (data == null || data.event == null) {
            finish();
            return;
        }

        event = data.event;
        organizer = db.personDao().getById(event.organizerId);

        tvTitle.setText(event.title);
        tvDate.setText("Дата: " + sdf.format(event.dateMillis));
        tvLocation.setText("Место: " + (event.location == null ? "-" : event.location));
        tvDescription.setText("Описание: " + (event.description == null ? "-" : event.description));

        tvOrganizer.setText("Организатор: " + (organizer == null ? "-" : organizer.name));
        tvOrganizerContacts.setText("Контакты: " +
                (organizer == null || organizer.contacts == null ? "-" : organizer.contacts));

        if (data.guests == null || data.guests.isEmpty()) {
            tvGuests.setText("Гостей нет");
        } else {
            StringBuilder sb = new StringBuilder();
            for (Person p : data.guests) {
                sb.append("• ").append(p.name).append("\n");
            }
            tvGuests.setText(sb.toString());
        }

        // 🔹 Пригласить
        btnInvite.setOnClickListener(v -> shareInvite());

        // 🔒 Только организатор может редактировать и удалять
        if (event.organizerId != myUserId) {
            btnEdit.setEnabled(false);
            btnEdit.setText("Редактирование недоступно");

            btnDelete.setEnabled(false);
            btnDelete.setText("Удаление недоступно");
        }

        // ✏️ Редактировать
        btnEdit.setOnClickListener(v -> {
            Intent i = new Intent(this, AddEventActivity.class);
            i.putExtra("eventId", eventId);
            i.putExtra("myUserId", myUserId);
            startActivity(i);
        });

        // 🗑 Удалить
        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Удалить мероприятие?")
                    .setMessage("Это действие нельзя отменить.")
                    .setPositiveButton("Удалить", (d, w) -> deleteEvent())
                    .setNegativeButton("Отмена", null)
                    .show();
        });
    }

    private void deleteEvent() {
        new Thread(() -> {
            db.eventDao().clearGuests(eventId);
            db.eventDao().deleteById(eventId);

            runOnUiThread(() -> {
                Toast.makeText(this, "Мероприятие удалено", Toast.LENGTH_SHORT).show();
                finish();
            });
        }).start();
    }

    private void shareInvite() {
        String text =
                "Приглашаю на мероприятие 🎉\n\n" +
                        "Название: " + event.title + "\n" +
                        "Дата: " + sdf.format(event.dateMillis) + "\n" +
                        "Место: " + (event.location == null ? "-" : event.location) + "\n" +
                        "Организатор: " + (organizer == null ? "-" : organizer.name);

        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/plain");
        share.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(share, "Отправить приглашение"));
    }
}

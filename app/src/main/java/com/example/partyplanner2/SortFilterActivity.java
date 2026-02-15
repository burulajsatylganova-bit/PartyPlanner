package com.example.partyplanner2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;

public class SortFilterActivity extends AppCompatActivity {

    // sort: date / organizer / guests
    // time: all / future / past

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sort_filter);

        RadioGroup rgSort = findViewById(R.id.rgSort);
        RadioGroup rgTime = findViewById(R.id.rgTimeFilter);

        EditText etOrganizer = findViewById(R.id.etOrganizerFilter);
        EditText etGuest = findViewById(R.id.etGuestFilter);

        Button btnApply = findViewById(R.id.btnApply);
        Button btnReset = findViewById(R.id.btnReset);

        // значения по умолчанию
        ((RadioButton) findViewById(R.id.rbSortDate)).setChecked(true);
        ((RadioButton) findViewById(R.id.rbAll)).setChecked(true);

        btnApply.setOnClickListener(v -> {
            String sort = "date";
            int sortId = rgSort.getCheckedRadioButtonId();
            if (sortId == R.id.rbSortOrganizer) sort = "organizer";
            else if (sortId == R.id.rbSortGuests) sort = "guests";

            String time = "all";
            int timeId = rgTime.getCheckedRadioButtonId();
            if (timeId == R.id.rbFuture) time = "future";
            else if (timeId == R.id.rbPast) time = "past";

            String organizerName = etOrganizer.getText().toString().trim();
            String guestName = etGuest.getText().toString().trim();

            Intent data = new Intent();
            data.putExtra("sort", sort);
            data.putExtra("time", time);
            data.putExtra("organizerName", organizerName);
            data.putExtra("guestName", guestName);

            setResult(RESULT_OK, data);
            finish();
        });

        btnReset.setOnClickListener(v -> {
            ((RadioButton) findViewById(R.id.rbSortDate)).setChecked(true);
            ((RadioButton) findViewById(R.id.rbAll)).setChecked(true);
            etOrganizer.setText("");
            etGuest.setText("");

            Intent data = new Intent();
            data.putExtra("sort", "date");
            data.putExtra("time", "all");
            data.putExtra("organizerName", "");
            data.putExtra("guestName", "");

            setResult(RESULT_OK, data);
            finish();
        });
    }
}

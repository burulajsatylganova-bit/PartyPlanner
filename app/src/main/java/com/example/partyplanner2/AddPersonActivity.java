package com.example.partyplanner2;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.partyplanner2.data.AppDatabase;
import com.example.partyplanner2.data.Person;

public class AddPersonActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_person);

        EditText etName = findViewById(R.id.etPersonName);
        EditText etContacts = findViewById(R.id.etPersonContacts);
        Button btnSave = findViewById(R.id.btnSavePerson);

        AppDatabase db = AppDatabase.getInstance(this);

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String contacts = etContacts.getText().toString().trim();

            if (name.isEmpty()) {
                Toast.makeText(this, "Введите имя", Toast.LENGTH_SHORT).show();
                return;
            }

            new Thread(() -> {
                db.personDao().insert(new Person(name, "", contacts));
                runOnUiThread(this::finish);
            }).start();
        });
    }
}


package com.example.partyplanner2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.partyplanner2.data.AppDatabase;
import com.example.partyplanner2.data.Person;

import java.util.ArrayList;
import java.util.List;

public class PersonListActivity extends AppCompatActivity {

    private AppDatabase db;
    private final ArrayList<String> items = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private List<Person> persons;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_person_list);

        db = AppDatabase.getInstance(this);

        ListView list = findViewById(R.id.listPersons);
        Button btnAdd = findViewById(R.id.btnAddPerson);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items);
        list.setAdapter(adapter);

        btnAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddPersonActivity.class))
        );

        // долгий тап — удалить
        list.setOnItemLongClickListener((parent, view, position, id) -> {
            Person p = persons.get(position);
            new Thread(() -> {
                db.personDao().delete(p);
                runOnUiThread(this::loadPersons);
            }).start();
            return true;
        });

        loadPersons();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPersons();
    }

    private void loadPersons() {
        new Thread(() -> {
            persons = db.personDao().getAll();
            items.clear();
            for (Person p : persons) {
                items.add(p.name + " (" + p.contacts + ")");
            }
            runOnUiThread(() -> adapter.notifyDataSetChanged());
        }).start();
    }
}


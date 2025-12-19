package com.example.notesapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class EditNoteActivity extends AppCompatActivity {
    private EditText editTitle;
    private EditText editDescription;
    private CheckBox editFavorite;
    private Button saveButton;

    private String mode;
    private int position = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_note);

        Toolbar toolbar = findViewById(R.id.toolbar_edit);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        editTitle = findViewById(R.id.edit_title);
        editDescription = findViewById(R.id.edit_description);
        editFavorite = findViewById(R.id.edit_favorite);
        saveButton = findViewById(R.id.button_save);

        Intent intent = getIntent();
        if (intent != null) {
            mode = intent.getStringExtra("mode");

            if ("edit".equals(mode)) {
                position = intent.getIntExtra("position", -1);
                String title = intent.getStringExtra("title");
                String description = intent.getStringExtra("description");
                boolean favorite = intent.getBooleanExtra("favorite", false);

                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle("Редактировать заметку");
                }

                editTitle.setText(title);
                editDescription.setText(description);
                editFavorite.setChecked(favorite);
            } else {
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle("Новая заметка");
                }
            }
        }

        saveButton.setOnClickListener(v -> saveNote());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void saveNote() {
        String title = editTitle.getText().toString();
        String description = editDescription.getText().toString();
        boolean favorite = editFavorite.isChecked();

        if (title.trim().isEmpty()) {
            editTitle.setError("Введите заголовок");
            return;
        }

        Intent resultIntent = new Intent();
        resultIntent.putExtra("mode", mode);
        resultIntent.putExtra("title", title);
        resultIntent.putExtra("description", description);
        resultIntent.putExtra("favorite", favorite);

        if ("edit".equals(mode)) {
            resultIntent.putExtra("position", position);
        }

        setResult(RESULT_OK, resultIntent);
        finish();
    }
}
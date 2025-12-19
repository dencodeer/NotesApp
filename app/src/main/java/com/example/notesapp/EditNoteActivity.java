package com.example.notesapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class EditNoteActivity extends AppCompatActivity {

    private EditText editTitle;
    private EditText editDescription;
    private CheckBox editFavorite;
    private Button saveButton;
    private int notePosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_note);

        editTitle = findViewById(R.id.edit_title);
        editDescription = findViewById(R.id.edit_description);
        editFavorite = findViewById(R.id.edit_favorite);
        saveButton = findViewById(R.id.button_save);

        Intent intent = getIntent();
        if (intent != null) {
            notePosition = intent.getIntExtra("note_position", -1);
            if (notePosition != -1) {
                String title = intent.getStringExtra("note_title");
                String description = intent.getStringExtra("note_description");
                boolean favorite = intent.getBooleanExtra("note_favorite", false);

                editTitle.setText(title);
                editDescription.setText(description);
                editFavorite.setChecked(favorite);
            }
        }

        saveButton.setOnClickListener(v -> saveNote());
    }

    private void saveNote() {
        String title = editTitle.getText().toString();
        String description = editDescription.getText().toString();
        boolean favorite = editFavorite.isChecked();

        Intent resultIntent = new Intent();
        resultIntent.putExtra("note_position", notePosition);
        resultIntent.putExtra("note_title", title);
        resultIntent.putExtra("note_description", description);
        resultIntent.putExtra("note_favorite", favorite);

        setResult(RESULT_OK, resultIntent);
        finish();
    }
}
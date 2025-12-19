package com.example.notesapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.textfield.TextInputEditText;
import androidx.appcompat.app.AppCompatActivity;

public class EditNoteActivity extends AppCompatActivity {
    private TextInputEditText editTitle;
    private TextInputEditText editDescription;
    private MaterialCheckBox editFavorite;
    private Button saveButton;
    private int notePosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_note);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_edit);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        editTitle = findViewById(R.id.edit_title);
        editDescription = findViewById(R.id.edit_description);
        editFavorite = findViewById(R.id.edit_favorite);
        saveButton = findViewById(R.id.button_save);

        Intent intent = getIntent();
        if (intent != null) {
            notePosition = intent.getIntExtra("note_position", -1);

            if (notePosition != -1) {
                toolbar.setTitle(R.string.edit_note_title);

                String title = intent.getStringExtra("note_title");
                String description = intent.getStringExtra("note_description");
                boolean favorite = intent.getBooleanExtra("note_favorite", false);

                editTitle.setText(title);
                editDescription.setText(description);
                editFavorite.setChecked(favorite);
            } else {
                toolbar.setTitle(R.string.new_note_title);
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
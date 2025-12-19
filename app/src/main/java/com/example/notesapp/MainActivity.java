package com.example.notesapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {
    private static final int REQUEST_CODE_EDIT_NOTE = 100;
    private static final int PERMISSION_REQUEST_CODE = 200;

    private NotesViewModel viewModel;
    private NotesAdapter adapter;
    private NotificationHelper notificationHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        notificationHelper = new NotificationHelper(this);
        checkNotificationPermission();

        RecyclerView recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new NotesAdapter();
        recyclerView.setAdapter(adapter);

        DividerItemDecoration itemDecoration = new DividerItemDecoration(this, LinearLayoutManager.VERTICAL);
        itemDecoration.setDrawable(getResources().getDrawable(R.drawable.separator, null));
        recyclerView.addItemDecoration(itemDecoration);

        viewModel = new ViewModelProvider(this).get(NotesViewModel.class);

        viewModel.getNotes().observe(this, notes -> {
            adapter.setNotes(notes);
        });

        viewModel.getMessage().observe(this, message -> {
            if (message != null && !message.isEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getNoteAction().observe(this, noteAction -> {
            if (noteAction != null) {
                openEditNoteActivity(noteAction.position, noteAction.note);
            }
        });

        adapter.setOnItemClickListener(position -> {
            Toast.makeText(this, "Заметка: " + position, Toast.LENGTH_SHORT).show();
        });

        adapter.setOnItemLongClickListener((view, position) -> {
            openContextMenu(view, position);
            return true;
        });

        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, EditNoteActivity.class);
            intent.putExtra("mode", "add");
            startActivityForResult(intent, REQUEST_CODE_EDIT_NOTE);
        });
    }

    private void checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        PERMISSION_REQUEST_CODE);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Разрешение на уведомления получено", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void openEditNoteActivity(int position, Note note) {
        Intent intent = new Intent(this, EditNoteActivity.class);
        intent.putExtra("mode", "edit");
        intent.putExtra("position", position);
        intent.putExtra("title", note.getTitle());
        intent.putExtra("description", note.getDescription());
        intent.putExtra("favorite", note.isFavorite());
        startActivityForResult(intent, REQUEST_CODE_EDIT_NOTE);
    }

    private void openContextMenu(View view, int position) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Выберите действие")
                .setItems(new String[]{"Редактировать", "Удалить"}, (dialog, which) -> {
                    if (which == 0) {
                        viewModel.requestEditNote(position);
                    } else {
                        viewModel.deleteNote(position);
                    }
                })
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_EDIT_NOTE && resultCode == RESULT_OK && data != null) {
            String mode = data.getStringExtra("mode");
            String title = data.getStringExtra("title");
            String description = data.getStringExtra("description");
            boolean favorite = data.getBooleanExtra("favorite", false);

            if ("add".equals(mode)) {
                viewModel.addNote(title, description, favorite);
                notificationHelper.showNoteAddedNotification(title);
            } else if ("edit".equals(mode)) {
                int position = data.getIntExtra("position", -1);
                if (position != -1) {
                    viewModel.updateNote(position, title, description, favorite);
                }
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.notes_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull android.view.MenuItem item) {
        if (item.getItemId() == R.id.action_clear) {
            viewModel.clearAllNotes();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
package com.example.notesapp;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.notesapp.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private boolean isFabExpanded = false;
    private NotesViewModel viewModel;
    private NotesAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();
        setContentView(view);

        Toolbar toolbar = binding.toolbar;
        setSupportActionBar(toolbar);

        viewModel = new ViewModelProvider(this).get(NotesViewModel.class);

        setupRecyclerView();
        setupFabMenu();
        setInitialFabState();
        setupObservers();
    }

    private void setupRecyclerView() {
        RecyclerView recyclerView = binding.recyclerView;
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new NotesAdapter();
        recyclerView.setAdapter(adapter);

        DividerItemDecoration itemDecoration = new DividerItemDecoration(this, LinearLayoutManager.VERTICAL);
        itemDecoration.setDrawable(getResources().getDrawable(R.drawable.separator, null));
        recyclerView.addItemDecoration(itemDecoration);

        adapter.setOnItemClickListener(position -> {
            Toast.makeText(this, "Заметка: " + position, Toast.LENGTH_SHORT).show();
        });

        adapter.setOnItemLongClickListener((v, position) -> {
            showContextMenu(v, position);
            return true;
        });
    }

    private void setupObservers() {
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
    }

    private void setupFabMenu() {
        binding.fab.setOnClickListener(v -> {
            if (isFabExpanded) {
                collapseFabMenu();
            } else {
                expandFabMenu();
            }
        });

        binding.optionTextContainer.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditNoteActivity.class);
            intent.putExtra("mode", "add");
            startActivityForResult(intent, 100);
            collapseFabMenu();
        });

        binding.optionImageContainer.setOnClickListener(v -> {
            Toast.makeText(this, "Функция 'Добавить картинку' в разработке", Toast.LENGTH_SHORT).show();
            collapseFabMenu();
        });

        binding.optionVoiceContainer.setOnClickListener(v -> {
            Toast.makeText(this, "Функция 'Добавить голос' в разработке", Toast.LENGTH_SHORT).show();
            collapseFabMenu();
        });

        binding.transparentBackground.setOnClickListener(v -> collapseFabMenu());
    }

    private void setInitialFabState() {
        binding.transparentBackground.setAlpha(0f);
        binding.optionTextContainer.setAlpha(0f);
        binding.optionTextContainer.setClickable(false);
        binding.optionImageContainer.setAlpha(0f);
        binding.optionImageContainer.setClickable(false);
        binding.optionVoiceContainer.setAlpha(0f);
        binding.optionVoiceContainer.setClickable(false);
    }

    private void expandFabMenu() {
        isFabExpanded = true;

        ObjectAnimator.ofFloat(binding.plusImageview, "rotation", 0f, 135f)
                .setDuration(300).start();

        ObjectAnimator.ofFloat(binding.optionTextContainer, "translationY", -200f).start();
        ObjectAnimator.ofFloat(binding.optionImageContainer, "translationY", -140f).start();
        ObjectAnimator.ofFloat(binding.optionVoiceContainer, "translationY", -80f).start();

        binding.optionTextContainer.animate()
                .alpha(1f)
                .setDuration(300)
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        binding.optionTextContainer.setClickable(true);
                    }
                });

        binding.optionImageContainer.animate()
                .alpha(1f)
                .setDuration(300)
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        binding.optionImageContainer.setClickable(true);
                    }
                });

        binding.optionVoiceContainer.animate()
                .alpha(1f)
                .setDuration(300)
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        binding.optionVoiceContainer.setClickable(true);
                    }
                });

        binding.transparentBackground.animate()
                .alpha(0.7f)
                .setDuration(300)
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        binding.transparentBackground.setClickable(true);
                    }
                });
    }

    private void collapseFabMenu() {
        isFabExpanded = false;

        ObjectAnimator.ofFloat(binding.plusImageview, "rotation", 135f, 0f)
                .setDuration(300).start();

        ObjectAnimator.ofFloat(binding.optionTextContainer, "translationY", 0f).start();
        ObjectAnimator.ofFloat(binding.optionImageContainer, "translationY", 0f).start();
        ObjectAnimator.ofFloat(binding.optionVoiceContainer, "translationY", 0f).start();

        binding.optionTextContainer.animate()
                .alpha(0f)
                .setDuration(300)
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        binding.optionTextContainer.setClickable(false);
                    }
                });

        binding.optionImageContainer.animate()
                .alpha(0f)
                .setDuration(300)
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        binding.optionImageContainer.setClickable(false);
                    }
                });

        binding.optionVoiceContainer.animate()
                .alpha(0f)
                .setDuration(300)
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        binding.optionVoiceContainer.setClickable(false);
                    }
                });

        binding.transparentBackground.animate()
                .alpha(0f)
                .setDuration(300)
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        binding.transparentBackground.setClickable(false);
                    }
                });
    }

    private void showContextMenu(View view, int position) {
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

    private void openEditNoteActivity(int position, Note note) {
        Intent intent = new Intent(this, EditNoteActivity.class);
        intent.putExtra("mode", "edit");
        intent.putExtra("position", position);
        intent.putExtra("title", note.getTitle());
        intent.putExtra("description", note.getDescription());
        intent.putExtra("favorite", note.isFavorite());
        startActivityForResult(intent, 100);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            String mode = data.getStringExtra("mode");
            String title = data.getStringExtra("title");
            String description = data.getStringExtra("description");
            boolean favorite = data.getBooleanExtra("favorite", false);

            if ("add".equals(mode)) {
                viewModel.addNote(title, description, favorite);
            } else if ("edit".equals(mode)) {
                int position = data.getIntExtra("position", -1);
                if (position != -1) {
                    viewModel.updateNote(position, title, description, favorite);
                }
            }
        }
    }
}
package com.example.agendaugc.ui.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.agendaugc.R;
import com.example.agendaugc.TaskDetailActivity;
import com.example.agendaugc.dataa.Repo;
import com.example.agendaugc.data.model.Task;
import com.example.agendaugc.databinding.FragmentTasksBinding;
import com.example.agendaugc.ui.adapters.TasksAdapter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

public class TasksFragment extends Fragment {

    private FragmentTasksBinding b;
    private Repo repo;

    private List<Task> all = new ArrayList<>();
    private boolean sortByPriority = false;
    private String query = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        b = FragmentTasksBinding.inflate(inflater, container, false);
        repo = new Repo(requireContext());

        b.rvTasks.setLayoutManager(new LinearLayoutManager(getContext()));
        attachSwipeToDelete();
        b.btnAll.setOnClickListener(v -> {
            sortByPriority = false;
            render();
        });

        b.btnPriority.setOnClickListener(v -> {
            sortByPriority = true;
            render();
        });

        b.edtSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                query = s.toString().trim().toLowerCase();
                render();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        b.btnAddTask.setOnClickListener(v -> openAddTaskDialog());

        load();
        return b.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        // ✅ Para que cuando vuelvas del detalle, se refresque la lista
        load();
    }

    private void load() {
        all = repo.getTasks();
        render();
    }

    private void render() {
        List<Task> filtered = new ArrayList<>();
        for (Task t : all) {
            String text = (t.title + " " + (t.note == null ? "" : t.note)).toLowerCase();
            if (query.isEmpty() || text.contains(query)) filtered.add(t);
        }

        // Orden: primero NO hechas, luego hechas
        filtered.sort((a, c) -> {
            if (a.done == c.done) return 0;
            return a.done ? 1 : -1; // done=true va al final
        });

// Dentro de cada grupo, orden normal
        if (sortByPriority) {
            filtered.sort((a, c) -> {
                if (a.done != c.done) return a.done ? 1 : -1;
                return prioRank(c.priority) - prioRank(a.priority);
            });
        } else {
            filtered.sort((a, c) -> {
                if (a.done != c.done) return a.done ? 1 : -1;
                return (a.date == null ? "" : a.date).compareTo(c.date == null ? "" : c.date);
            });
        }

        TasksAdapter adapter = new TasksAdapter(
                filtered,
                (task, done) -> {
                    task.done = done;
                    repo.saveTasks(all);
                    render();
                },
                task -> {
                    Intent i = new Intent(getContext(), TaskDetailActivity.class);
                    i.putExtra(TaskDetailActivity.EXTRA_TASK_ID, task.id);
                    startActivity(i);
                }
        );

        b.rvTasks.setAdapter(adapter);
        updateProgress();
    }

    // Dialog para añadir tarea------------------------------------------------------------------------------------------------------------------
    private void openAddTaskDialog() {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_task, null);

        EditText edtTitle = dialogView.findViewById(R.id.edtTitle);
        EditText edtNote = dialogView.findViewById(R.id.edtNote);
        EditText edtDate = dialogView.findViewById(R.id.edtDate);
        Spinner sp = dialogView.findViewById(R.id.spPriority);

        ArrayAdapter<String> prioAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Alta", "Media", "Baja"}//importancia
        );
        sp.setAdapter(prioAdapter);
        sp.setSelection(1); // Media por defecto

        new AlertDialog.Builder(getContext())
                .setView(dialogView)
                .setPositiveButton("Guardar", (d, which) -> {
                    String title = edtTitle.getText().toString().trim();
                    if (title.isEmpty()) {//que no este vacio el tutlo
                        Toast.makeText(getContext(), "Pon un título ", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Task t = new Task();
                    t.title = title;
                    t.note = edtNote.getText().toString().trim();
                    t.date = edtDate.getText().toString().trim();
                    t.priority = sp.getSelectedItem().toString();
                    t.done = false;

                    repo.addTask(t);
                    load();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private int prioRank(String p) {
        if (p == null) return 2;
        if (p.equalsIgnoreCase("Alta")) return 3;
        if (p.equalsIgnoreCase("Media")) return 2;
        return 1;
    }

    private void updateProgress() {
        int done = 0;
        for (Task t : all) if (t.done) done++;

        b.txtProgress.setText(done + "/" + all.size() + " tareas");
        b.progressBar.setMax(Math.max(1, all.size()));
        b.progressBar.setProgress(done);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
    private void attachSwipeToDelete() {

        ItemTouchHelper.SimpleCallback callback =
                new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {

                    @Override
                    public boolean onMove(@NonNull RecyclerView recyclerView,
                                          @NonNull RecyclerView.ViewHolder viewHolder,
                                          @NonNull RecyclerView.ViewHolder target) {
                        return false;
                    }

                    @Override
                    public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {

                        int pos = viewHolder.getAdapterPosition();
                        RecyclerView.Adapter adapter = b.rvTasks.getAdapter();

                        if (!(adapter instanceof TasksAdapter)) {
                            load();
                            return;
                        }

                        TasksAdapter a = (TasksAdapter) adapter;
                        Task toDelete = a.getItem(pos);

                        new AlertDialog.Builder(requireContext())
                                .setTitle("¿Eliminar tarea?")
                                .setMessage("Vas a borrar: \"" + toDelete.title + "\"")
                                .setPositiveButton("Sí, eliminar", (dialog, which) -> {
                                    repo.deleteTask(toDelete.id);
                                    load();
                                })
                                .setNegativeButton("Cancelar", (dialog, which) -> {
                                    render(); // “deshace” el swipe
                                })
                                .setOnCancelListener(d -> render())
                                .show();
                    }
                };

        new ItemTouchHelper(callback).attachToRecyclerView(b.rvTasks);
    }
}

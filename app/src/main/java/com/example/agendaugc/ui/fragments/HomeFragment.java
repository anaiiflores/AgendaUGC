package com.example.agendaugc.ui.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agendaugc.TaskDetailActivity;
import com.example.agendaugc.data.model.Task;
import com.example.agendaugc.dataa.Repo;
import com.example.agendaugc.databinding.FragmentHomeBinding;
import com.example.agendaugc.ui.adapters.EventAdapter;
import com.example.agendaugc.ui.adapters.TaskAdapter;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding b;
    private Repo repo;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        b = FragmentHomeBinding.inflate(inflater, container, false);
        repo = new Repo(requireContext());

        b.rvToday.setLayoutManager(new LinearLayoutManager(getContext()));
        b.rvNext.setLayoutManager(new LinearLayoutManager(getContext()));

        render();
        attachSwipeToDeleteHomeTasks();

        return b.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        render(); // refresca al volver de editar
    }

    private void render() {
        // Tareas (clicables) aqui uso los adapters
        b.rvToday.setAdapter(new TaskAdapter(repo.getTasks(), task -> openTaskDetail(task.id)));

        // Eventos
        b.rvNext.setAdapter(new EventAdapter(repo.getEvents()));

        b.txtEventsCount.setText("Eventos\n" + repo.getEvents().size());
        b.txtTasksCount.setText("Tareas\n" + repo.getTasks().size());
    }

    private void openTaskDetail(String taskId) {
        Intent i = new Intent(requireContext(), TaskDetailActivity.class);
        i.putExtra(TaskDetailActivity.EXTRA_TASK_ID, taskId);
        startActivity(i);
    }

    // Swipe
    private void attachSwipeToDeleteHomeTasks() {

        ItemTouchHelper.SimpleCallback cb = new ItemTouchHelper.SimpleCallback(
                0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT
        ) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {

                int pos = viewHolder.getAdapterPosition();
                RecyclerView.Adapter a = b.rvToday.getAdapter();

                if (!(a instanceof TaskAdapter)) {
                    render();
                    return;
                }

                TaskAdapter adapter = (TaskAdapter) a;
                Task toDelete = adapter.getItem(pos);

                new AlertDialog.Builder(requireContext())
                        .setTitle("¿Eliminar tarea?")
                        .setMessage("Vas a borrar: \"" + toDelete.title + "\"")
                        .setPositiveButton("Sí, eliminar", (d, w) -> {
                            repo.deleteTask(toDelete.id);
                            render();
                        })
                        .setNegativeButton("Cancelar", (d, w) -> render())
                        .setOnCancelListener(d -> render())
                        .show();
            }
        };

        new ItemTouchHelper(cb).attachToRecyclerView(b.rvToday);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
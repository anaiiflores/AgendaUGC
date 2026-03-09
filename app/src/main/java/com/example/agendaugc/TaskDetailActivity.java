package com.example.agendaugc;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.agendaugc.data.model.Task;
import com.example.agendaugc.dataa.Repo;
import com.example.agendaugc.databinding.ActivityTaskDetailBinding;

public class TaskDetailActivity extends AppCompatActivity {

    public static final String EXTRA_TASK_ID = "task_id";

    private ActivityTaskDetailBinding b;
    private Repo repo;
    private Task task;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityTaskDetailBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        repo = new Repo(this);

        String id = getIntent().getStringExtra(EXTRA_TASK_ID);
        if (id == null) {
            finish();
            return;
        }

        task = repo.getTaskById(id);
        if (task == null) {
            finish();
            return;
        }

        // Spinner prioridades
        ArrayAdapter<String> prioAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Alta", "Media", "Baja"}
        );
        b.spPriority.setAdapter(prioAdapter);

        // Rellenar campos
        b.edtTitle.setText(task.title);
        b.edtNote.setText(task.note == null ? "" : task.note);
        b.edtDate.setText(task.date == null ? "" : task.date);
        b.chkDone.setChecked(task.done);

        int pos = 1; // Media por defecto
        if ("Alta".equalsIgnoreCase(task.priority)) pos = 0;
        else if ("Baja".equalsIgnoreCase(task.priority)) pos = 2;
        b.spPriority.setSelection(pos);

        b.btnSave.setOnClickListener(v -> save());

        b.btnDelete.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Eliminar tarea")
                .setMessage("¿Seguro que quieres eliminarla?")
                .setPositiveButton("Sí, eliminar", (d, w) -> {
                    repo.deleteTask(task.id);
                    finish();
                })
                .setNegativeButton("Cancelar", null)
                .show()
        );
    }

    private void save() {
        String title = b.edtTitle.getText().toString().trim();
        if (title.isEmpty()) {
            Toast.makeText(this, "El título no puede estar vacío", Toast.LENGTH_SHORT).show();
            return;
        }

        task.title = title;
        task.note = b.edtNote.getText().toString().trim();
        task.date = b.edtDate.getText().toString().trim();
        task.priority = b.spPriority.getSelectedItem().toString();
        task.done = b.chkDone.isChecked();

        repo.updateTask(task);
        Toast.makeText(this, "Guardado ✅", Toast.LENGTH_SHORT).show();
        finish();
    }
}

package com.example.agendaugc.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agendaugc.R;
import com.example.agendaugc.data.model.Task;

import java.util.List;

public class TasksAdapter extends RecyclerView.Adapter<TasksAdapter.VH> {

    public interface OnToggle {
        void onChanged(Task t, boolean done);
    }

    public interface OnItemClick {
        void onClick(Task t);
    }

    private final List<Task> list;
    private final OnToggle onToggle;
    private final OnItemClick onItemClick;

    public TasksAdapter(List<Task> list, OnToggle onToggle, OnItemClick onItemClick) {
        this.list = list;
        this.onToggle = onToggle;
        this.onItemClick = onItemClick;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task_row, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int i) {
        Task t = list.get(i);

        h.title.setText(t.title);
        h.note.setText(t.note == null ? "" : t.note);
        h.priority.setText(t.priority == null ? "Media" : t.priority);
        // Tachado + efecto visual si está hecha
        if (t.done) {
            h.title.setPaintFlags(h.title.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
            h.note.setPaintFlags(h.note.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
            h.itemView.setAlpha(0.55f);
        } else {
            h.title.setPaintFlags(h.title.getPaintFlags() & (~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG));
            h.note.setPaintFlags(h.note.getPaintFlags() & (~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG));
            h.itemView.setAlpha(1f);
        }

        // Checkbox (evita triggers raros)
        h.chk.setOnCheckedChangeListener(null);
        h.chk.setChecked(t.done);
        h.chk.setOnCheckedChangeListener((buttonView, isChecked) -> onToggle.onChanged(t, isChecked));

        // Click en toda la card/fila
        h.itemView.setOnClickListener(v -> onItemClick.onClick(t));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        CheckBox chk;
        TextView title, note, priority;

        VH(View v) {
            super(v);
            chk = v.findViewById(R.id.chk);
            title = v.findViewById(R.id.txtTitle);
            note = v.findViewById(R.id.txtNote);
            priority = v.findViewById(R.id.txtPriority);
        }
    }
    public Task getItem(int position) {
        return list.get(position);
    }
}

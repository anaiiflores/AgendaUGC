package com.example.agendaugc.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agendaugc.R;
import com.example.agendaugc.data.model.Task;

import java.util.List;


public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.VH> {


      //Interfaz para manejar clicks en una tarea.

    public interface OnItemClick {
        void onClick(Task t);
    }

    private final List<Task> list;           // lista de tareas a mostrar
    private final OnItemClick onItemClick;


    public TaskAdapter(List<Task> list, OnItemClick onItemClick) {
        this.list = list;
        this.onItemClick = onItemClick;
    }


      //Se llama cuando RecyclerView necesita crear una nueva fila

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        // Inflamos el layout XML de una fila
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task_card, parent, false);

        // Creamos y devolvemos el ViewHolder
        return new VH(v);
    }


     // Se llama para rellenar una fila con datos

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {

        // Obtenemos la tarea correspondiente
        Task t = list.get(position);

        // Asignamos los datos a los TextView
        h.title.setText(t.title);
        h.note.setText(t.note == null ? "" : t.note);

        // Detectamos click en la fila
        h.itemView.setOnClickListener(v -> {
            if (onItemClick != null) {
                onItemClick.onClick(t);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();//num total en la lisaatA
    }


    static class VH extends RecyclerView.ViewHolder {//guarda la referencia de vista por linea

        TextView title, note;

        VH(View v) {
            super(v);
            title = v.findViewById(R.id.txtTitle);
            note = v.findViewById(R.id.txtNote);
        }
    }

    //devuelve una tarea pos posicion.
    public Task getItem(int position) {
        return list.get(position);
    }
}
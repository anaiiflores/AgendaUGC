package com.example.agendaugc.ui.adapters;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agendaugc.R;
import com.example.agendaugc.data.model.Event;

import java.util.List;


//se NECESITA UN ADAPTER PORQUE UN RECYCLE VIEW, NO SABE QUE DATOS TIENES
//
public class CalendarDayAdapter extends RecyclerView.Adapter<CalendarDayAdapter.VH> {

    private final List<Event> list;

    public CalendarDayAdapter(List<Event> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_calendar_event, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int i) {
        Event e = list.get(i);
        h.title.setText(e.title);
        h.time.setText(e.startTime + " - " + e.endTime);
        h.place.setText(e.location == null ? "" : e.location);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, time, place;
        VH(View v) {
            super(v);
            title = v.findViewById(R.id.txtTitle);
            time = v.findViewById(R.id.txtTime);
            place = v.findViewById(R.id.txtPlace);
        }
    }
}

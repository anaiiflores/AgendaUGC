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

public class CalendarWeekAdapter extends RecyclerView.Adapter<CalendarWeekAdapter.VH> {

    public static class WeekRow {
        public String dow;
        public int dayNumber;
        public List<Event> events;

        public WeekRow(String dow, int dayNumber, List<Event> events) {
            this.dow = dow;
            this.dayNumber = dayNumber;
            this.events = events;
        }
    }

    private final List<WeekRow> rows;

    public CalendarWeekAdapter(List<WeekRow> rows) {
        this.rows = rows;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_week_row, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int i) {
        WeekRow r = rows.get(i);
        h.day.setText(r.dayNumber + " • " + r.dow);

        if (r.events == null || r.events.isEmpty()) {
            h.summary.setText("Sin eventos");
        } else {
            h.summary.setText(r.events.size() + " evento(s)");
        }
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView day, summary;
        VH(View v) {
            super(v);
            day = v.findViewById(R.id.txtDay);
            summary = v.findViewById(R.id.txtSummary);
        }
    }
}

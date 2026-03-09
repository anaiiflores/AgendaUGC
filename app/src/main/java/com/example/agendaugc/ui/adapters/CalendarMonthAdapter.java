package com.example.agendaugc.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agendaugc.R;
import com.example.agendaugc.data.model.Event;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class CalendarMonthAdapter extends RecyclerView.Adapter<CalendarMonthAdapter.VH> {

    public interface OnDayClick {
        void onClick(Calendar day);
    }

    private final List<Calendar> days = new ArrayList<>();
    private final Calendar selected;
    private final List<Event> events;
    private final OnDayClick onDayClick;

    private final SimpleDateFormat fmtKey = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    public CalendarMonthAdapter(Calendar selected, List<Event> events, OnDayClick onDayClick) {
        this.selected = (Calendar) selected.clone();
        this.events = events;
        this.onDayClick = onDayClick;
        buildMonthDays();
    }

    private void buildMonthDays() {
        Calendar first = (Calendar) selected.clone();
        first.set(Calendar.DAY_OF_MONTH, 1);

        // Queremos grid empezando en LUNES
        int dayOfWeek = first.get(Calendar.DAY_OF_WEEK); // lunes=1..dom=7
        int shiftToMonday = (dayOfWeek == Calendar.SUNDAY) ? 6 : (dayOfWeek - Calendar.MONDAY);

        // huecos vacíos al inicio del mes
        for (int i = 0; i < shiftToMonday; i++) {
            days.add(null);
        }

        int max = first.getActualMaximum(Calendar.DAY_OF_MONTH);
        for (int d = 1; d <= max; d++) {
            Calendar c = (Calendar) first.clone();
            c.set(Calendar.DAY_OF_MONTH, d);
            days.add(c);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_month_day, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Calendar day = days.get(position);

        if (day == null) {
            h.txt.setText("");
            h.txt.setAlpha(0f);
            h.txt.setOnClickListener(null);
            return;
        }

        h.txt.setAlpha(1f);
        h.txt.setText(String.valueOf(day.get(Calendar.DAY_OF_MONTH)));

        boolean has = hasEvents(day);
        h.txt.setTextColor(has
                ? h.txt.getResources().getColor(R.color.pink_primary)
                : h.txt.getResources().getColor(R.color.text_title));

        h.txt.setOnClickListener(v -> onDayClick.onClick(day));
    }

    private boolean hasEvents(Calendar d) {
        String key = fmtKey.format(d.getTime());
        for (Event e : events) {
            if (key.equals(e.date)) return true;
        }
        return false;
    }

    @Override
    public int getItemCount() {
        return days.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView txt;

        VH(View v) {
            super(v);
            txt = v.findViewById(R.id.txtDay);
        }
    }
}

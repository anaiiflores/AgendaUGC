package com.example.agendaugc.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.agendaugc.TaskDetailActivity;
import com.example.agendaugc.data.model.Event;
import com.example.agendaugc.data.model.Task;
import com.example.agendaugc.dataa.Repo;
import com.example.agendaugc.databinding.FragmentCalendarBinding;
import com.example.agendaugc.ui.adapters.CalendarDayAdapter;
import com.example.agendaugc.ui.adapters.CalendarMonthAdapter;
import com.example.agendaugc.ui.adapters.CalendarWeekAdapter;
import com.example.agendaugc.ui.adapters.TaskAdapter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class CalendarFragment extends Fragment {

    private FragmentCalendarBinding b;
    private Repo repo;

    private final Calendar selected = Calendar.getInstance();

    private final SimpleDateFormat fmtKey = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    private final SimpleDateFormat fmtHeader = new SimpleDateFormat("d 'de' MMMM", new Locale("es", "ES"));
    private final SimpleDateFormat fmtDowShort = new SimpleDateFormat("EEE", new Locale("es", "ES"));

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        b = FragmentCalendarBinding.inflate(inflater, container, false);
        repo = new Repo(requireContext());

        selected.set(2026, Calendar.JANUARY, 20);

        b.rvDay.setLayoutManager(new LinearLayoutManager(getContext()));
        b.rvDayTasks.setLayoutManager(new LinearLayoutManager(getContext())); //-
        b.rvWeek.setLayoutManager(new LinearLayoutManager(getContext()));
        b.rvMonth.setLayoutManager(new GridLayoutManager(getContext(), 7));
//togleview, para el dia,semana,mes
        b.toggleView.check(b.btnDay.getId());
        renderAll();

        b.toggleView.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;

            boolean isDay = checkedId == b.btnDay.getId();
            b.dayContainer.setVisibility(isDay ? View.VISIBLE : View.GONE);
            b.rvWeek.setVisibility(checkedId == b.btnWeek.getId() ? View.VISIBLE : View.GONE);
            b.rvMonth.setVisibility(checkedId == b.btnMonth.getId() ? View.VISIBLE : View.GONE);
        });
//listeners de los textsviewa
        b.btnPrev.setOnClickListener(v -> {
            selected.add(Calendar.DAY_OF_MONTH, -1);
            renderAll();
        });

        b.btnNext.setOnClickListener(v -> {
            selected.add(Calendar.DAY_OF_MONTH, 1);
            renderAll();
        });

        b.btnToday.setOnClickListener(v -> {
            selected.set(2026, Calendar.JANUARY, 20);
            renderAll();
        });

        return b.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        renderAll(); // refresca al volver de editar tarea
    }

    private void renderAll() {//selecciona el formato que quieras
        b.txtHeaderDate.setText(fmtHeader.format(selected.getTime()));

        String key = fmtKey.format(selected.getTime());

        // ---------- EVENTOS ----------
        List<Event> events = repo.getEvents();

        // Día (eventos del día)
        b.rvDay.setAdapter(new CalendarDayAdapter(filterEventsByKey(events, key)));

        // Semana (solo eventos por ahora)
        b.rvWeek.setAdapter(new CalendarWeekAdapter(buildWeekRows(events)));

        // Mes
        b.rvMonth.setAdapter(new CalendarMonthAdapter(selected, events, dayCal -> {
            selected.setTime(dayCal.getTime());
            b.toggleView.check(b.btnDay.getId());
            renderAll();
        }));

        // ---------- TAREAS ----------
        List<Task> tasks = repo.getTasks();
        List<Task> dayTasks = filterTasksByKey(tasks, key);

        b.rvDayTasks.setAdapter(new TaskAdapter(dayTasks, task -> openTaskDetail(task.id)));
    }

    private List<Event> filterEventsByKey(List<Event> all, String key) {
        //recorre los eventos y muestra el que sea de esa fecha
        List<Event> out = new ArrayList<>();
        for (Event e : all) {
            if (key.equals(e.date)) out.add(e);
        }
        return out;
    }

    private List<Task> filterTasksByKey(List<Task> all, String key) {
        List<Task> out = new ArrayList<>();
        for (Task t : all) {
            if (key.equals(t.date)) out.add(t);
        }
        return out;
    }

    private List<CalendarWeekAdapter.WeekRow> buildWeekRows(List<Event> all) {
        List<CalendarWeekAdapter.WeekRow> rows = new ArrayList<>();

        Calendar monday = (Calendar) selected.clone();
        int dayOfWeek = monday.get(Calendar.DAY_OF_WEEK); // SUN=1 ... SAT=7
        int shiftToMonday = (dayOfWeek == Calendar.SUNDAY) ? -6 : (Calendar.MONDAY - dayOfWeek);
        monday.add(Calendar.DAY_OF_MONTH, shiftToMonday);

        for (int i = 0; i < 7; i++) {
            Calendar d = (Calendar) monday.clone();
            d.add(Calendar.DAY_OF_MONTH, i);

            String key = fmtKey.format(d.getTime());
            List<Event> dayEvents = filterEventsByKey(all, key);

            String dow = fmtDowShort.format(d.getTime()); // lun, mar...
            int dayNum = d.get(Calendar.DAY_OF_MONTH);

            rows.add(new CalendarWeekAdapter.WeekRow(dow, dayNum, dayEvents));
        }

        return rows;
    }



    private void openTaskDetail(String taskId) {
        Intent i = new Intent(requireContext(), TaskDetailActivity.class);
        i.putExtra(TaskDetailActivity.EXTRA_TASK_ID, taskId);
        startActivity(i);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}

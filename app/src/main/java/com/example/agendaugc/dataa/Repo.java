package com.example.agendaugc.dataa;

import android.content.Context;

import com.example.agendaugc.data.model.Event;
import com.example.agendaugc.data.model.Task;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Repo {

    private static final String K_EVENTS = "events";
    private static final String K_TASKS = "tasks";

    private final LocalStore store;
    private final Gson gson = new Gson();

    public Repo(Context c) {
        String email = new SessionManager(c).getCurrentUser();
        String safe = (email == null) ? "default" : email.replaceAll("[^a-zA-Z0-9]", "_");
        String prefName = "agenda_ugc_" + safe;

        store = new LocalStore(c, prefName);

        seedIfEmpty();
    }

    private void seedIfEmpty() {
        if (getEvents().isEmpty() && getTasks().isEmpty()) {

            // EVENTS demo
            List<Event> events = new ArrayList<>();

            Event e1 = new Event();
            e1.id = UUID.randomUUID().toString();
            e1.title = "Reunión de equipo";
            e1.location = "Sala de juntas";
            e1.date = "2026-01-20";
            e1.startTime = "10:00";
            e1.endTime = "11:00";
            e1.color = "blue";
            events.add(e1);

            Event e2 = new Event();
            e2.id = UUID.randomUUID().toString();
            e2.title = "Almuerzo con cliente";
            e2.location = "Restaurante La Plaza";
            e2.date = "2026-01-20";
            e2.startTime = "13:30";
            e2.endTime = "15:00";
            e2.color = "orange";
            events.add(e2);

            Event e3 = new Event();
            e3.id = UUID.randomUUID().toString();
            e3.title = "Clase de yoga";
            e3.location = "";
            e3.date = "2026-01-21";
            e3.startTime = "18:00";
            e3.endTime = "19:00";
            e3.color = "green";
            events.add(e3);

            // TASKS demo
            List<Task> tasks = new ArrayList<>();

            Task t1 = new Task();
            t1.id = UUID.randomUUID().toString();
            t1.title = "Preparar presentación";
            t1.note = "Crear slides para la reunión del lunes";
            t1.date = "2026-01-20";
            t1.priority = "Alta";
            t1.done = false;
            tasks.add(t1);

            Task t2 = new Task();
            t2.id = UUID.randomUUID().toString();
            t2.title = "Llamar al dentista";
            t2.note = "Agendar cita para revisión";
            t2.date = "2026-01-20";
            t2.priority = "Media";
            t2.done = false;
            tasks.add(t2);

            Task t3 = new Task();
            t3.id = UUID.randomUUID().toString();
            t3.title = "Comprar regalo cumpleaños";
            t3.note = "";
            t3.date = "2026-01-21";
            t3.priority = "Baja";
            t3.done = false;
            tasks.add(t3);

            saveEvents(events);
            saveTasks(tasks);
        }
    }
    public List<Event> getEvents() {
        String raw = store.getRaw(K_EVENTS);
        if (raw == null) return new ArrayList<>();
        Type type = new TypeToken<List<Event>>() {}.getType();
        List<Event> list = gson.fromJson(raw, type);
        return list == null ? new ArrayList<>() : list;
    }

    public void saveEvents(List<Event> events) {
        store.putRaw(K_EVENTS, gson.toJson(events));
    }

    public List<Task> getTasks() {
        String raw = store.getRaw(K_TASKS);
        if (raw == null) return new ArrayList<>();
        Type type = new TypeToken<List<Task>>() {}.getType();
        List<Task> list = gson.fromJson(raw, type);
        return list == null ? new ArrayList<>() : list;
    }

    public void saveTasks(List<Task> tasks) {
        store.putRaw(K_TASKS, gson.toJson(tasks));
    }

    public void addTask(Task t) {
        List<Task> list = getTasks();
        if (t.id == null || t.id.trim().isEmpty()) {
            t.id = UUID.randomUUID().toString();
        }
        list.add(t);
        saveTasks(list);
    }

    public void updateTask(Task updated) {
        List<Task> list = getTasks();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id != null && list.get(i).id.equals(updated.id)) {
                list.set(i, updated);
                saveTasks(list);
                return;
            }
        }
    }

    public Task getTaskById(String id) {
        for (Task t : getTasks()) {
            if (t.id != null && t.id.equals(id)) return t;
        }
        return null;
    }

    public void deleteTask(String id) {
        List<Task> list = getTasks();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id != null && list.get(i).id.equals(id)) {
                list.remove(i);
                saveTasks(list);
                return;
            }
        }
    }
}
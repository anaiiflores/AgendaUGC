package com.example.agendaugc.dataa;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;

public class LocalStore {
    private static final String PREF_DEFAULT = "agenda_ugc";

    private final SharedPreferences sp;
    private final Gson gson = new Gson();

    public LocalStore(Context c) {
        sp = c.getSharedPreferences(PREF_DEFAULT, Context.MODE_PRIVATE);
    }

    public LocalStore(Context c, String prefName) {
        sp = c.getSharedPreferences(prefName, Context.MODE_PRIVATE);
    }


    public <T> T get(String key, Class<T> cls) {
        String json = sp.getString(key, null);
        if (json == null) return null;
        return gson.fromJson(json, cls);
    }

    public void putRaw(String key, String json) {
        sp.edit().putString(key, json).apply();
    }

    public String getRaw(String key) {
        return sp.getString(key, null);
    }

}
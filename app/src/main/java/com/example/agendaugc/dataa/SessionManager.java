package com.example.agendaugc.dataa;


import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF = "session";
    private static final String KEY_USER = "current_user_email";

    private final SharedPreferences sp;

    public SessionManager(Context c) {
        sp = c.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public void setCurrentUser(String email) {
        sp.edit().putString(KEY_USER, email).apply();
    }

    public String getCurrentUser() {
        return sp.getString(KEY_USER, null);
    }

    public void clearSession() {
        sp.edit().clear().apply();
    }
}
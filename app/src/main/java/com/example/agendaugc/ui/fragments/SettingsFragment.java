package com.example.agendaugc.ui.fragments;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.agendaugc.dataa.LocalStore;
import com.example.agendaugc.databinding.FragmentSettingsBinding;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding b;
    private LocalStore store;

    private static final String K_PUSH = "set_push";
    private static final String K_EMAIL = "set_email";
    private static final String K_REMIND = "set_remind";
    private static final String K_DARK = "set_dark";
    private static final String K_COMPACT = "set_compact";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentSettingsBinding.inflate(inflater, container, false);
        store = new LocalStore(requireContext());

        // Perfil demo
        b.txtUser.setText("Usuario");
        b.txtEmail.setText("usuario@ejemplo.com");

        // Cargar estados guardados
        b.swPush.setChecked(getBool(K_PUSH, true));
        b.swEmail.setChecked(getBool(K_EMAIL, false));
        b.swReminders.setChecked(getBool(K_REMIND, true));
        b.swDark.setChecked(getBool(K_DARK, false));
        b.swCompact.setChecked(getBool(K_COMPACT, false));

        // Guardar al cambiar
        b.swPush.setOnCheckedChangeListener((v, isChecked) -> putBool(K_PUSH, isChecked));
        b.swEmail.setOnCheckedChangeListener((v, isChecked) -> putBool(K_EMAIL, isChecked));
        b.swReminders.setOnCheckedChangeListener((v, isChecked) -> putBool(K_REMIND, isChecked));
        b.swDark.setOnCheckedChangeListener((v, isChecked) -> putBool(K_DARK, isChecked));
        b.swCompact.setOnCheckedChangeListener((v, isChecked) -> putBool(K_COMPACT, isChecked));

        return b.getRoot();
    }

    private boolean getBool(String key, boolean def) {
        String raw = store.getRaw(key);
        if (raw == null) return def;
        return "true".equals(raw);
    }

    private void putBool(String key, boolean v) {
        store.putRaw(key, v ? "true" : "false");
    }
}

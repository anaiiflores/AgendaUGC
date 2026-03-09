package com.example.agendaugc;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;


import androidx.fragment.app.Fragment;

import com.example.agendaugc.databinding.ActivityMainBinding;
import com.example.agendaugc.ui.fragments.CalendarFragment;
import com.example.agendaugc.ui.fragments.ContactsFragment;
import com.example.agendaugc.ui.fragments.HomeFragment;
import com.example.agendaugc.ui.fragments.SettingsFragment;
import com.example.agendaugc.ui.fragments.TasksFragment;


public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding b;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        if (savedInstanceState == null) {
            open(new HomeFragment());
        }

        b.bottomNav.setOnItemSelectedListener(item -> {
            Fragment f;
            int id = item.getItemId();

            if (id == R.id.nav_home) f = new HomeFragment();
            else if (id == R.id.nav_calendar) f = new CalendarFragment();
            else if (id == R.id.nav_tasks) f = new TasksFragment();
            else if (id == R.id.nav_contacts) f = new ContactsFragment();
            else f = new SettingsFragment();

            open(f);
            return true;
        });
    }

    private void open(Fragment f) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.navHost, f)
                .commit();
    }
}

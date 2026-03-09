package com.example.agendaugc;


import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.agendaugc.databinding.ActivityLauncherBinding;

public class LauncherActivity extends AppCompatActivity {

    private ActivityLauncherBinding b;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityLauncherBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        b.btnAgenda.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
        });

        b.btn2048.setOnClickListener(v -> {
            startActivity(new Intent(this, JuegoMainActivity.class));
        });
    }
}


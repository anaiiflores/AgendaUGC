package com.example.agendaugc;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.agendaugc.data.model.User;
import com.example.agendaugc.data.model.db.UsersOpenHelper;
import com.example.agendaugc.dataa.SessionManager;
import com.example.agendaugc.databinding.ActivityLoginBinding;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";

    private ActivityLoginBinding b;
    private UsersOpenHelper usersDb;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        usersDb = new UsersOpenHelper(this);

        //animacion-----------------------------------------------------------------------------------animate
        b.txtLogo.setAlpha(0f);
        b.txtSubtitle.setAlpha(0f);
        b.cardLogin.setAlpha(0f);
        b.cardLogin.setScaleX(0.92f);
        b.cardLogin.setScaleY(0.92f);

        b.txtLogo.animate().alpha(1f).translationYBy(10f).setDuration(550).start();
        b.txtSubtitle.animate().alpha(1f).setStartDelay(120).setDuration(550).start();
        b.cardLogin.animate()
                .alpha(1f)
                .scaleX(1f).scaleY(1f)
                .setStartDelay(220)
                .setDuration(650)
                .setInterpolator(new OvershootInterpolator(1.0f))
                .start();

        //login real
        b.btnLogin.setOnClickListener(v -> handleLogin());

    }

    private void handleLogin() {
        String email = b.edtEmail.getText().toString().trim().toLowerCase();
        String pass = b.edtPass.getText().toString().trim();

        if (email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Completa email y contraseña ", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d(TAG, "Intentando login email=" + email);

        // 1) Login
        if (usersDb.login(email, pass)) {
            Log.d(TAG, "LOGIN OK -> guardo sesión y entro");
            new SessionManager(this).setCurrentUser(email);
            goMain();
            return;
        }

        // 2) Email existe pero pass mal
        if (usersDb.existsEmail(email)) {
            Toast.makeText(this, "Contraseña incorrecta ", Toast.LENGTH_SHORT).show();
            return;
        }

        // 3) Crear usuario
        long id = usersDb.insert(new User(email, pass));
        Log.d(TAG, "Insert result id=" + id);

        if (id > 0) {
            Toast.makeText(this, "Usuario creado ", Toast.LENGTH_SHORT).show();
            new SessionManager(this).setCurrentUser(email);
            goMain();
        } else {
            Toast.makeText(this, "No se pudo crear usuario (mira Logcat)", Toast.LENGTH_SHORT).show();
        }
    }

    private void goMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
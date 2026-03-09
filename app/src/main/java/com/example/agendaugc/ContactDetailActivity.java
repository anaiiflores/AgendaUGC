package com.example.agendaugc;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.agendaugc.data.model.Contact;
import com.example.agendaugc.data.model.db.ContactsOpenHelper;
import com.example.agendaugc.databinding.ActivityContactDetailBinding;

public class ContactDetailActivity extends AppCompatActivity {

    public static final String EXTRA_CONTACT_ID = "contact_id";

    private ActivityContactDetailBinding b;
    private ContactsOpenHelper db;
    private Contact contact;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityContactDetailBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        db = new ContactsOpenHelper(this);

        long id = getIntent().getLongExtra(EXTRA_CONTACT_ID, -1);
        if (id == -1) {
            finish();
            return;
        }

        contact = db.getById(id);
        if (contact == null) {
            finish();
            return;
        }

        // Rellenar
        b.edtName.setText(contact.name);
        b.edtCompany.setText(contact.company == null ? "" : contact.company);
        b.edtEmail.setText(contact.email == null ? "" : contact.email);
        b.edtPhone.setText(contact.phone == null ? "" : contact.phone);

        b.btnSave.setOnClickListener(v -> save());

        b.btnDelete.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Eliminar contacto")
                .setMessage("¿Seguro que quieres eliminar a \"" + contact.name + "\"?")
                .setPositiveButton("Sí, eliminar", (d, w) -> {
                    db.delete(contact.id);
                    finish();
                })
                .setNegativeButton("Cancelar", null)
                .show()
        );
    }

    private void save() {
        String name = b.edtName.getText().toString().trim();
        if (name.isEmpty()) {
            Toast.makeText(this, "El nombre es obligatorio", Toast.LENGTH_SHORT).show();
            return;
        }

        contact.name = name;
        contact.company = b.edtCompany.getText().toString().trim();
        contact.email = b.edtEmail.getText().toString().trim();
        contact.phone = b.edtPhone.getText().toString().trim();

        db.update(contact);
        Toast.makeText(this, "Guardado ✅", Toast.LENGTH_SHORT).show();
        finish();
    }
}
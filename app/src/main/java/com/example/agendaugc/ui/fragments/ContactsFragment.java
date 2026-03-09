package com.example.agendaugc.ui.fragments;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.agendaugc.R;
import com.example.agendaugc.data.model.db.ContactsOpenHelper;
import com.example.agendaugc.data.model.Contact;
import com.example.agendaugc.databinding.FragmentContactsBinding;
import com.example.agendaugc.ui.adapters.ContactsAdapter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;
import android.app.AlertDialog;
import android.content.Intent;
import com.example.agendaugc.ContactDetailActivity;
import android.util.Patterns;

public class ContactsFragment extends Fragment {

    private FragmentContactsBinding b;
    private ContactsOpenHelper db;

    private List<Contact> all = new ArrayList<>();
    private String query = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        b = FragmentContactsBinding.inflate(inflater, container, false);
        db = new ContactsOpenHelper(requireContext());

        b.rvContacts.setLayoutManager(new LinearLayoutManager(getContext()));

        attachSwipeToDelete();

        b.edtSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                query = s.toString().trim().toLowerCase();
                render();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        b.btnAddContact.setOnClickListener(v -> openAddContactDialog());

        load();
        return b.getRoot();
    }
//refescar al volver
    @Override
    public void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        all = db.getAll();
        all.sort(Comparator.comparing(c -> c.name == null ? "" : c.name));
        b.txtCount.setText(String.valueOf(all.size()));
        render();
    }

    private void render() {
        List<Contact> filtered = new ArrayList<>();
        for (Contact c : all) {
            String text = (c.name + " " + (c.company == null ? "" : c.company)).toLowerCase();
            if (query.isEmpty() || text.contains(query)) filtered.add(c);
        }
        b.rvContacts.setAdapter(new ContactsAdapter(filtered, contact -> {
            Intent i = new Intent(getContext(), ContactDetailActivity.class);
            i.putExtra(ContactDetailActivity.EXTRA_CONTACT_ID, contact.id);
            startActivity(i);
        }));    }



    // -------------------------
    //  Añadir contacto
    // -------------------------
    private void openAddContactDialog() {
        View view = LayoutInflater.from(getContext())
                .inflate(R.layout.dialog_add_contact, null);

        EditText edtName = view.findViewById(R.id.edtName);
        EditText edtCompany = view.findViewById(R.id.edtCompany);
        EditText edtEmail = view.findViewById(R.id.edtEmail);
        EditText edtPhone = view.findViewById(R.id.edtPhone);

        new AlertDialog.Builder(getContext())
                .setView(view)
                .setPositiveButton("Guardar", (d, w) -> {
                    String name = edtName.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(getContext(), "El nombre es obligatorio 🙏", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String email = edtEmail.getText().toString().trim();

                    if (!email.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                        Toast.makeText(getContext(), "Email inválido (ej: nombre@gmail.com)", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Contact c = new Contact();
                    c.name = name;

                    c.company = edtCompany.getText().toString().trim();
                    c.email = email;
                    c.phone = edtPhone.getText().toString().trim();

                    db.insert(c);
                    load();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
    private void attachSwipeToDelete() {
        ItemTouchHelper.SimpleCallback callback =
                new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {

                    @Override
                    public boolean onMove(@NonNull RecyclerView recyclerView,
                                          @NonNull RecyclerView.ViewHolder viewHolder,
                                          @NonNull RecyclerView.ViewHolder target) {
                        return false;
                    }

                    @Override
                    public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {

                        int pos = viewHolder.getAdapterPosition();
                        RecyclerView.Adapter adapter = b.rvContacts.getAdapter();

                        if (!(adapter instanceof ContactsAdapter)) {
                            load();
                            return;
                        }

                        ContactsAdapter a = (ContactsAdapter) adapter;
                        Contact toDelete = a.getItem(pos);

                        // Confirmación
                        new AlertDialog.Builder(requireContext())
                                .setTitle("¿Eliminar contacto?")
                                .setMessage("Vas a borrar: \"" + toDelete.name + "\"")
                                .setPositiveButton("Sí, eliminar", (dialog, which) -> {
                                    db.delete(toDelete.id); // ✅ SQLite
                                    load();                 // ✅ refresca lista y contador
                                })
                                .setNegativeButton("Cancelar", (dialog, which) -> {
                                    // si cancela, hay que volver a “poner” el item
                                    load();
                                })
                                .setOnCancelListener(d -> load())
                                .show();
                    }
                };

        new ItemTouchHelper(callback).attachToRecyclerView(b.rvContacts);
    }


}
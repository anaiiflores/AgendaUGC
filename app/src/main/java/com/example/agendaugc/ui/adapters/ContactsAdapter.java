package com.example.agendaugc.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agendaugc.R;
import com.example.agendaugc.data.model.Contact;

import java.util.List;

public class ContactsAdapter extends RecyclerView.Adapter<ContactsAdapter.VH> {

    public interface OnItemClick {
        void onClick(Contact c);
    }

    private final List<Contact> list;
    private final OnItemClick onItemClick;

    public ContactsAdapter(List<Contact> list, OnItemClick onItemClick) {
        this.list = list;
        this.onItemClick = onItemClick;
    }

    public Contact getItem(int position) {
        return list.get(position);
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_contact, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int i) {
        Contact c = list.get(i);
        h.name.setText(c.name);
        h.company.setText(c.company == null ? "" : c.company);
        h.email.setText(c.email == null ? "" : c.email);
        h.phone.setText(c.phone == null ? "" : c.phone);

        h.itemView.setOnClickListener(v -> onItemClick.onClick(c));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView name, company, email, phone;

        VH(View v) {
            super(v);
            name = v.findViewById(R.id.txtName);
            company = v.findViewById(R.id.txtCompany);
            email = v.findViewById(R.id.txtEmail);
            phone = v.findViewById(R.id.txtPhone);
        }
    }
}
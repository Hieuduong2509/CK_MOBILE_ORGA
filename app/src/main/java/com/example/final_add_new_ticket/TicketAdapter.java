package com.example.final_add_new_ticket;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ImageButton;

import java.util.ArrayList;

public class TicketAdapter extends BaseAdapter {
    private Context context;
    private ArrayList<Ticket> tickets;

    public TicketAdapter(Context context, ArrayList<Ticket> tickets) {
        this.context = context;
        this.tickets = tickets;
    }

    @Override
    public int getCount() {
        return tickets.size();
    }

    @Override
    public Object getItem(int position) {
        return tickets.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_ticket, parent, false);
        }

        EditText editType = convertView.findViewById(R.id.editTicketType);
        EditText editQty = convertView.findViewById(R.id.editTicketQuantity);
        ImageButton btnDelete = convertView.findViewById(R.id.btnDeleteTicket);
        EditText editPrice = convertView.findViewById(R.id.editTicketPrice);
        Ticket ticket = tickets.get(position);
        editType.setText(ticket.getType());
        editQty.setText(String.valueOf(ticket.getQuantity()));

        // Cập nhật dữ liệu khi người dùng thay đổi
        editType.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                ticket.setType(editType.getText().toString());
            }
        });

        editQty.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                String text = editQty.getText().toString();
                ticket.setQuantity(text.isEmpty() ? 0 : Integer.parseInt(text));
            }
        });
        editPrice.setText(String.valueOf(ticket.getPrice()));
        editPrice.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                String text = editPrice.getText().toString();
                ticket.setPrice(text.isEmpty() ? 0 : Double.parseDouble(text));
            }
        });
        // Xóa vé
        btnDelete.setOnClickListener(v -> {
            tickets.remove(position);
            notifyDataSetChanged();
        });

        return convertView;
    }
}

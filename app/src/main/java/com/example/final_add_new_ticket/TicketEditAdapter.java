package com.example.final_add_new_ticket;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ImageButton;



import java.util.List;

public class TicketEditAdapter extends BaseAdapter {

    private Context context;
    private List<Ticket> ticketList;
    private LayoutInflater inflater;

    public TicketEditAdapter(Context context, List<Ticket> ticketList) {
        this.context = context;
        this.ticketList = ticketList;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return ticketList.size();
    }

    @Override
    public Object getItem(int position) {
        return ticketList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        convertView = inflater.inflate(R.layout.item_ticket, null);

        EditText editType = convertView.findViewById(R.id.editTicketType);
        EditText editQty = convertView.findViewById(R.id.editTicketQuantity);
        EditText editPrice = convertView.findViewById(R.id.editTicketPrice);
        ImageButton btnDelete = convertView.findViewById(R.id.btnDeleteTicket);

        Ticket ticket = ticketList.get(position);

        editType.setText(ticket.getSeatName());
        editQty.setText(String.valueOf(ticket.getAvailableSeats()));
        editPrice.setText(String.valueOf(ticket.getPrice()));

        editType.addTextChangedListener(new SimpleTextWatcher(s -> {
            ticket.setSeatName(s);
        }));
        editQty.addTextChangedListener(new SimpleTextWatcher(s -> {

            if (s == null || s.trim().isEmpty()) {
                ticket.setAvailableSeats(0);
                return;
            }

            try {
                ticket.setAvailableSeats(Integer.parseInt(s.trim()));
            } catch (Exception e) {
                Log.e("QTY_ERROR", "Invalid number: " + s);
            }
        }));

        editPrice.addTextChangedListener(new SimpleTextWatcher(s -> {

            if (s == null || s.trim().isEmpty()) {
                ticket.setPrice(0);
                return;
            }

            try {
                ticket.setPrice(Double.parseDouble(s.trim()));
            } catch (Exception e) {
                Log.e("PRICE_ERROR", "Invalid number: " + s);
            }
        }));



        btnDelete.setOnClickListener(v -> {
            ticketList.remove(position);
            notifyDataSetChanged();
        });

        return convertView;
    }
}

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

public class SeatTypeEditAdapter extends BaseAdapter {

    private Context context;
    private List<SeatType> list;
    private LayoutInflater inflater;

    public SeatTypeEditAdapter(Context context, List<SeatType> list) {
        this.context = context;
        this.list = list;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() { return list.size(); }

    @Override
    public Object getItem(int position) { return list.get(position); }

    @Override
    public long getItemId(int position) { return position; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        ViewHolder holder;

        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_ticket, parent, false);
            holder = new ViewHolder();

            holder.editType = convertView.findViewById(R.id.editTicketType);
            holder.editQty = convertView.findViewById(R.id.editTicketQuantity);
            holder.editPrice = convertView.findViewById(R.id.editTicketPrice);
            holder.btnDelete = convertView.findViewById(R.id.btnDeleteTicket);

            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        SeatType seat = list.get(position);

        holder.editType.setText(seat.getSeatName());
        holder.editQty.setText(String.valueOf(seat.getAvailableSeats()));
        holder.editPrice.setText(String.valueOf(seat.getPrice()));

        holder.editType.addTextChangedListener(new SimpleTextWatcher(s -> {
            seat.setSeatName(s.toString());
        }));

        holder.editQty.addTextChangedListener(new SimpleTextWatcher(s -> {
            seat.setAvailableSeats(s.isEmpty() ? 0 : Integer.parseInt(s));
        }));

        holder.editPrice.addTextChangedListener(new SimpleTextWatcher(s -> {
            seat.setPrice(s.isEmpty() ? 0 : Double.parseDouble(s));
        }));

        holder.btnDelete.setOnClickListener(v -> {
            list.remove(position);
            notifyDataSetChanged();
        });

        return convertView;
    }

    static class ViewHolder {
        EditText editType, editQty, editPrice;
        ImageButton btnDelete;
    }

}

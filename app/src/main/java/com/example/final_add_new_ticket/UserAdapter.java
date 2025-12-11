package com.example.final_add_new_ticket;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import com.example.final_add_new_ticket.R;


import java.util.ArrayList;

public class UserAdapter extends BaseAdapter {
    private Context context;
    private ArrayList<User> users;

    public UserAdapter(Context context, ArrayList<User> users) {
        this.context = context;
        this.users = users;
    }

    @Override
    public int getCount() { return users.size(); }

    @Override
    public Object getItem(int position) { return users.get(position); }

    @Override
    public long getItemId(int position) { return position; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_invitor, parent, false);
        }

        User user = users.get(position);

        TextView name = convertView.findViewById(R.id.invitorName);
        TextView role = convertView.findViewById(R.id.invitorRole);
        TextView phone = convertView.findViewById(R.id.invitorPhone);
        TextView email = convertView.findViewById(R.id.invitorEmail);
        TextView dob = convertView.findViewById(R.id.invitorDob);



        return convertView;
    }
}

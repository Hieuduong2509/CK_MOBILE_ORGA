package com.example.final_add_new_ticket;

// ParticipantAdapter.java
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ParticipantAdapter extends RecyclerView.Adapter<ParticipantAdapter.VH> {

    private List<Participant> list;

    public ParticipantAdapter(List<Participant> list) {
        this.list = list;
    }

    @Override
    public VH onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_participant, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(VH holder, int position) {
        Participant p = list.get(position);
        holder.tvName.setText(p.getFull_name() != null ? p.getFull_name() : "—");
        holder.tvPhone.setText(p.getPhone() != null ? p.getPhone() : "—");

        String seat = (p.getSeat_name() != null ? p.getSeat_name() : "Unknown");
        seat += "  (x" + p.getQuantity() + ")";
        holder.tvSeat.setText(seat);

        String orderInfo = "Order: " + (p.getOrder_id() != null ? p.getOrder_id() : "—")
                + "  •  " + "Created: " + (p.getOrder_created_at() != null ? p.getOrder_created_at() : "—");
        holder.tvOrderInfo.setText(orderInfo);
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    public static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvPhone, tvSeat, tvOrderInfo;
        public VH(View v) {
            super(v);
            tvName = v.findViewById(R.id.tvPName);
            tvPhone = v.findViewById(R.id.tvPPhone);
            tvSeat = v.findViewById(R.id.tvPSeat);
            tvOrderInfo = v.findViewById(R.id.tvPOrderInfo);
        }
    }

    // helper: update list
    public void updateList(List<Participant> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }
}

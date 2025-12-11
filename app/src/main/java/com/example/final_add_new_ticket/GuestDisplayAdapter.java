package com.example.final_add_new_ticket;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.imageview.ShapeableImageView;
//import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class GuestDisplayAdapter extends RecyclerView.Adapter<GuestDisplayAdapter.GuestViewHolder> {

    private List<Inviters> guestList;

    public GuestDisplayAdapter(List<Inviters> guestList) {
        this.guestList = guestList;
    }

    @NonNull
    @Override
    public GuestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_guest_display, parent, false);
        return new GuestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GuestViewHolder holder, int position) {
        Inviters inviter = guestList.get(position);

        holder.tvName.setText(inviter.getFullName());
        holder.tvRole.setText("Role: " + inviter.getRoleId());

        String base64 = inviter.getImage();

        if (base64 != null && !base64.isEmpty()) {

            // Remove prefix if exists
            if (base64.contains(",")) {
                base64 = base64.substring(base64.indexOf(",") + 1);
            }

            try {
                byte[] decoded = Base64.decode(base64, Base64.DEFAULT);
                Bitmap bmp = BitmapFactory.decodeByteArray(decoded, 0, decoded.length);

                if (bmp != null) holder.imgAvatar.setImageBitmap(bmp);
                else holder.imgAvatar.setImageResource(R.drawable.ic_add);

            } catch (Exception e) {
                holder.imgAvatar.setImageResource(R.drawable.ic_add);
            }

        } else {
            holder.imgAvatar.setImageResource(R.drawable.ic_add);
        }
    }


    @Override
    public int getItemCount() {
        return guestList.size();
    }

    static class GuestViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvRole;
        ShapeableImageView imgAvatar;

        public GuestViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvGuestNameDisplay);
            tvRole = itemView.findViewById(R.id.tvGuestRoleDisplay);
            imgAvatar = itemView.findViewById(R.id.imgGuestAvatarDisplay);
        }
    }
    private Bitmap decodeBase64(String base64) {
        try {
            byte[] decodedBytes = Base64.decode(base64, Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
        } catch (Exception e) {
            return null;
        }
    }

}

// DonorAdapter.java
package com.example.nosql1;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class DonorAdapter extends RecyclerView.Adapter<DonorAdapter.DonorViewHolder> {

    private final List<Donor> donorList;
    private final DonorClickListener listener;

    public DonorAdapter(List<Donor> donorList, DonorClickListener listener) {
        this.donorList = donorList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DonorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_donor, parent, false);
        return new DonorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DonorViewHolder holder, int position) {
        Donor donor = donorList.get(position);
        holder.donorName.setText(donor.getName());
        holder.donorAddress.setText(donor.getAddress());
        holder.donorDistance.setText(String.format("%.2f km", donor.getDistance()));

        holder.itemView.setOnClickListener(v -> listener.onDonorClick(donor));
    }

    @Override
    public int getItemCount() {
        return donorList.size();
    }

    public interface DonorClickListener {
        void onDonorClick(Donor donor);
    }

    public static class DonorViewHolder extends RecyclerView.ViewHolder {
        TextView donorName, donorAddress, donorDistance;

        public DonorViewHolder(@NonNull View itemView) {
            super(itemView);
            donorName = itemView.findViewById(R.id.donorNameTextView);
            donorAddress = itemView.findViewById(R.id.donorAddressTextView);
            donorDistance = itemView.findViewById(R.id.donorDistanceTextView);
        }
    }
}

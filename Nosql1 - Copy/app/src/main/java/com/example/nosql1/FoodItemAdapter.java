// FoodItemAdapter.java
package com.example.nosql1;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class FoodItemAdapter extends RecyclerView.Adapter<FoodItemAdapter.FoodItemViewHolder> {
    private final List<FoodItem> foodItems;

    public FoodItemAdapter(List<FoodItem> foodItems) {
        this.foodItems = foodItems;
    }

    @NonNull
    @Override
    public FoodItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.food_item_card, parent, false);
        return new FoodItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FoodItemViewHolder holder, int position) {
        FoodItem foodItem = foodItems.get(position);
        holder.foodItemNameTextView.setText(foodItem.getName());
        holder.foodItemQuantityTextView.setText(foodItem.getQuantity());
        holder.foodItemShelfLifeTextView.setText(foodItem.getShelfLife());

        // Load the image using Glide or Picasso
        Glide.with(holder.itemView.getContext())
                .load(foodItem.getImageUrl())
                .into(holder.foodItemImageView);
    }

    @Override
    public int getItemCount() {
        return foodItems.size();
    }

    static class FoodItemViewHolder extends RecyclerView.ViewHolder {
        TextView foodItemNameTextView, foodItemQuantityTextView, foodItemUnitTextView, foodItemShelfLifeTextView;
        ImageView foodItemImageView;

        public FoodItemViewHolder(@NonNull View itemView) {
            super(itemView);
            foodItemNameTextView = itemView.findViewById(R.id.foodItemNameTextView);
            foodItemQuantityTextView = itemView.findViewById(R.id.foodItemQuantityTextView);
            foodItemShelfLifeTextView = itemView.findViewById(R.id.foodItemShelfLifeTextView);
            foodItemImageView = itemView.findViewById(R.id.foodItemImageView);
        }
    }
}


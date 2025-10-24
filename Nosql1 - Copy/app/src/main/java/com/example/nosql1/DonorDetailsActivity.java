// DonorDetailsActivity.java
package com.example.nosql1;

import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class DonorDetailsActivity extends AppCompatActivity {

    private TextView donorNameTextView, donorAddressTextView, donorPinCodeTextView, donorMobileTextView;
    private FoodItemAdapter foodItemAdapter;
    private List<FoodItem> foodItemList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donor_details);

        // Initialize views
        donorNameTextView = findViewById(R.id.donorNameTextView);
        donorAddressTextView = findViewById(R.id.donorAddressTextView);
        donorPinCodeTextView = findViewById(R.id.donorPincodeTextView);
        donorMobileTextView = findViewById(R.id.donorMobileTextView);
        RecyclerView foodItemRecyclerView = findViewById(R.id.foodItemsRecyclerView);

        foodItemList = new ArrayList<>();
        foodItemAdapter = new FoodItemAdapter(foodItemList);

        foodItemRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        foodItemRecyclerView.setAdapter(foodItemAdapter);

        String donorId = getIntent().getStringExtra("donorId");
        if (donorId != null) {
            fetchDonorDetails(donorId);
        }
    }

    private void fetchDonorDetails(String donorId) {
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("Users").child(donorId);

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String donorName = snapshot.child("name").getValue(String.class);
                    String donorAddress = snapshot.child("address").getValue(String.class);
                    String donorPinCode = snapshot.child("pincode").getValue(String.class);
                    String donorMobile = snapshot.child("phno").getValue(String.class);

                    donorNameTextView.setText(donorName);
                    donorAddressTextView.setText(donorAddress);
                    donorPinCodeTextView.setText(donorPinCode);
                    donorMobileTextView.setText(donorMobile);

                    // Fetch food donations
                    fetchFoodDonations(donorId);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("DonorDetailsActivity", "Error fetching donor details: " + error.getMessage());
            }
        });
    }

    private void fetchFoodDonations(String donorId) {
        DatabaseReference donationsRef = FirebaseDatabase.getInstance().getReference("Users").child(donorId).child("Donations");
        donationsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                foodItemList.clear();
                List<Donation> donationList = new ArrayList<>();

                // Collect all donations in a list
                for (DataSnapshot donationDateSnapshot : dataSnapshot.getChildren()) {
                    String donationDate = donationDateSnapshot.getKey(); // Get the date
                    for (DataSnapshot donationIdSnapshot : donationDateSnapshot.getChildren()) {
                        String foodItemName = donationIdSnapshot.child("foodItemName").getValue(String.class);
                        String shelfLife = donationIdSnapshot.child("shelfLife").getValue(String.class);
                        String quantity = donationIdSnapshot.child("quantity").getValue(String.class);
                        String imageUrl = donationIdSnapshot.child("imageUrl").getValue(String.class);

                        // Create a Donation object
                        Donation donation = new Donation(donationDate, foodItemName, shelfLife, quantity, imageUrl);
                        donationList.add(donation);
                    }
                }

                // Sort donations by date in descending order
                donationList.sort((d1, d2) -> d2.getDate().compareTo(d1.getDate()));

                // Add sorted food items to the foodItemList
                for (Donation donation : donationList) {
                    FoodItem foodItem = new FoodItem(donation.getFoodItemName(), donation.getShelfLife(), donation.getQuantity(), donation.getImageUrl());
                    foodItemList.add(foodItem);
                }
                foodItemAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("DonorDetailsActivity", "Error fetching donations: " + databaseError.getMessage());
            }
        });
    }

}

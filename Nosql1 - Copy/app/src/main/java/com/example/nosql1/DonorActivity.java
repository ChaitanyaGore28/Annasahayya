package com.example.nosql1;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.model.LatLng;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import android.view.View;
import android.widget.ProgressBar;

public class DonorActivity extends AppCompatActivity {

    private FusedLocationProviderClient fusedLocationClient;
    private DonorAdapter donorAdapter;
    private List<Donor> donorList;
    private double userLatitude, userLongitude;
    private EditText kmRadiusInput;
    private ProgressBar loadingProgressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donor);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        RecyclerView recyclerView = findViewById(R.id.donorRecyclerView);
        kmRadiusInput = findViewById(R.id.kmRadiusInput);
        Button findDonorsBtn = findViewById(R.id.findDonorsBtn);
        loadingProgressBar = findViewById(R.id.loadingProgressBar);

        donorList = new ArrayList<>();
        donorAdapter = new DonorAdapter(donorList, donor -> {
            Intent intent = new Intent(DonorActivity.this, DonorDetailsActivity.class);
            intent.putExtra("donorId", donor.getUserId());
            startActivity(intent);
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(donorAdapter);

        findDonorsBtn.setOnClickListener(v -> {
            String kmRadius = kmRadiusInput.getText().toString();
            if (!kmRadius.isEmpty()) {
                loadingProgressBar.setVisibility(View.VISIBLE);
                getCurrentLocation(Double.parseDouble(kmRadius));
            } else {
                Toast.makeText(DonorActivity.this, "Please enter a radius value", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void getCurrentLocation(double kmRadius) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                userLatitude = location.getLatitude();
                userLongitude = location.getLongitude();
                findNearbyDonors(kmRadius);
            } else {
                loadingProgressBar.setVisibility(View.GONE);
                Toast.makeText(DonorActivity.this, "Unable to retrieve location", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void findNearbyDonors(double kmRadius) {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("Users");

        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                donorList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    String address = snapshot.child("address").getValue(String.class);
                    String pinCode = snapshot.child("pincode").getValue(String.class);
                    String donorName = snapshot.child("name").getValue(String.class);
                    String userId = snapshot.getKey();

                    if (snapshot.hasChild("Donations") && address != null && pinCode != null) {
                        String fullAddress = address + ", " + pinCode;
                        LatLng donorLocation = getLocationFromAddress(fullAddress);

                        if (donorLocation != null && isWithinRadius(donorLocation, kmRadius)) {
                            removeExpiredDonations(userId, () -> {
                                checkIfDonorHasValidDonations(userId, hasValid -> {
                                    if (hasValid) {
                                        Donor donor = new Donor(userId, donorName, fullAddress,
                                                getDistanceInKm(donorLocation.latitude, donorLocation.longitude));
                                        donorList.add(donor);
                                        donorList.sort((d1, d2) -> Double.compare(d1.getDistance(), d2.getDistance()));
                                        donorAdapter.notifyDataSetChanged();
                                    }
                                    loadingProgressBar.setVisibility(View.GONE);
                                });
                            });
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("DonorActivity", "Error fetching donors: " + databaseError.getMessage());
                loadingProgressBar.setVisibility(View.GONE);
            }
        });
    }

    private LatLng getLocationFromAddress(String strAddress) {
        Geocoder coder = new Geocoder(this);
        try {
            List<Address> addressList = coder.getFromLocationName(strAddress, 5);
            if (addressList == null || addressList.isEmpty()) {
                return null;
            }
            Address location = addressList.get(0);
            return new LatLng(location.getLatitude(), location.getLongitude());
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    private boolean isWithinRadius(LatLng donorLocation, double kmRadius) {
        return getDistanceInKm(donorLocation.latitude, donorLocation.longitude) <= kmRadius;
    }

    private double getDistanceInKm(double lat, double lon) {
        float[] results = new float[1];
        Location.distanceBetween(userLatitude, userLongitude, lat, lon, results);
        return results[0] / 1000;
    }

    // Remove expired donations before checking donor
    private void removeExpiredDonations(String donorId, Runnable onComplete) {
        DatabaseReference donationsRef = FirebaseDatabase.getInstance()
                .getReference("Users")
                .child(donorId)
                .child("Donations");

        donationsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for (DataSnapshot yearSnapshot : dataSnapshot.getChildren()) {
                    for (DataSnapshot monthSnapshot : yearSnapshot.getChildren()) {
                        for (DataSnapshot dateSnapshot : monthSnapshot.getChildren()) {
                            String donationDateStr = dateSnapshot.getKey(); // yyyy/MM/dd
                            for (DataSnapshot foodItemSnapshot : dateSnapshot.getChildren()) {
                                Long shelfLife = foodItemSnapshot.child("shelfLife").getValue(Long.class);
                                if (shelfLife == null) continue;

                                try {
                                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd", Locale.getDefault());
                                    Date donationDate = sdf.parse(donationDateStr);
                                    if (donationDate != null) {
                                        long daysSinceDonation = (System.currentTimeMillis() - donationDate.getTime()) / (1000 * 60 * 60 * 24);
                                        if (daysSinceDonation > shelfLife) {
                                            foodItemSnapshot.getRef().removeValue();
                                            Log.d("DonorActivity", "Expired donation removed for donor: " + donorId);
                                        }
                                    }
                                } catch (ParseException e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                    }
                }
                onComplete.run();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("DonorActivity", "Error checking expired donations: " + databaseError.getMessage());
                onComplete.run();
            }
        });
    }

    // Check if donor has valid donations after cleanup
    private void checkIfDonorHasValidDonations(String donorId, DonorCheckCallback callback) {
        DatabaseReference donationsRef = FirebaseDatabase.getInstance()
                .getReference("Users")
                .child(donorId)
                .child("Donations");

        donationsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                boolean hasValid = false;
                outerLoop:
                for (DataSnapshot yearSnapshot : snapshot.getChildren()) {
                    for (DataSnapshot monthSnapshot : yearSnapshot.getChildren()) {
                        if (monthSnapshot.hasChildren()) {
                            hasValid = true;
                            break outerLoop;
                        }
                    }
                }
                callback.onResult(hasValid);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onResult(false);
            }
        });
    }

    interface DonorCheckCallback {
        void onResult(boolean hasValid);
    }
}

package com.example.nosql1;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class Maps extends AppCompatActivity implements OnMapReadyCallback {
    private GoogleMap mGoogleMap;

    // Firebase Database reference
    private FirebaseDatabase firebaseDatabase;
    private DatabaseReference databaseReference;
    private FusedLocationProviderClient fusedLocationClient;
    private String userAddress; // For storing the combined user address

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.id_map);
        mapFragment.getMapAsync(this);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        getLastLocationAndAddMarker();

        // Get user address from Firebase
        getUserAddressFromFirebase();
    }

    //Show custom marker
    private void getLastLocationAndAddMarker() {
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                // Custom marker setup
                Bitmap customMarkerBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.ic_map);
                customMarkerBitmap = Bitmap.createScaledBitmap(customMarkerBitmap, 150, 150, false);

                LatLng currentLocation = new LatLng(location.getLatitude(), location.getLongitude());
                mGoogleMap.addMarker(new MarkerOptions()
                        .position(currentLocation)
                        .title("Custom Marker")
                        .icon(BitmapDescriptorFactory.fromBitmap(customMarkerBitmap)));
                mGoogleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 15));
            }
        });
    }

    private void getUserAddressFromFirebase() {
        // Get the currently authenticated user's ID
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        firebaseDatabase = FirebaseDatabase.getInstance();
        databaseReference = firebaseDatabase.getReference("Users").child(userId);

        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Retrieve fields from Firebase and combine them into a single address string
                    String Address = snapshot.child("address").getValue(String.class);
                    String Pincode = snapshot.child("pincode").getValue(String.class);

                    if (Address != null && Pincode != null) {
                        userAddress = Address + ", " + Pincode;

                        // Convert address to LatLng and display on map
                        getLocationFromAddress(userAddress);
                    } else {
                        Log.d("MapsActivity", "Address or Pincode not found.");
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle error
                Log.d("MapsActivity", "Error retrieving data from Firebase: " + error.getMessage());
            }
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mGoogleMap = googleMap;
        // Check for permission to access the user's location
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // Request the permission.
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
            return;
        }
        // Enable the location layer
        mGoogleMap.setMyLocationEnabled(true);
        getLastLocationAndAddMarker();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted, proceed with accessing the location
                onMapReady(mGoogleMap);
            }
        }
    }

    private void getLocationFromAddress(String address) {
        Geocoder geocoder = new Geocoder(Maps.this, Locale.getDefault());
        try {
            List<Address> addressList = geocoder.getFromLocationName(address, 1);
            if (addressList != null && !addressList.isEmpty()) {
                Address location = addressList.get(0);
                double latitude = location.getLatitude();
                double longitude = location.getLongitude();

                Bitmap customMarkerBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.ic_map);
                customMarkerBitmap = Bitmap.createScaledBitmap(customMarkerBitmap, 150, 150, false);

                LatLng Location = new LatLng(latitude, longitude);
                mGoogleMap.addMarker(new MarkerOptions()
                        .position(Location)
                        .title("User Location")
                        .icon(BitmapDescriptorFactory.fromBitmap(customMarkerBitmap)));
                mGoogleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(Location, 15));
            } else {
                Log.d("MapsActivity", "Geocoder couldn't find location for: " + address);
            }
        } catch (IOException e) {
            e.printStackTrace();
            Log.e("MapsActivity", "Geocoder error: " + e.getMessage());
        }
    }
}

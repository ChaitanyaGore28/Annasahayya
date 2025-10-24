package com.example.nosql1;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class MainActivity5 extends AppCompatActivity {
    Button logoutclick;
    private EditText userName, userPhone, userAddress, userPincode;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main5);

        // Initialize Firebase
        FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        logoutclick = findViewById(R.id.logout);
        logoutclick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseAuth.getInstance().signOut();

                Intent intent = new Intent(MainActivity5.this, MainActivity2.class);
                intent.putExtra("isLoggedout", true);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

                Toast.makeText(MainActivity5.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                startActivity(intent);
                finish();
            }
        });

        if (currentUser != null) {
            // Reference to the current user in Firebase
            databaseReference = FirebaseDatabase.getInstance().getReference("Users").child(currentUser.getUid());
        }

        // Initialize EditTexts
        userName = findViewById(R.id.userName);
        userPhone = findViewById(R.id.userPhone);
        userAddress = findViewById(R.id.userAddress);
        userPincode = findViewById(R.id.userPincode);
        Button updateButton = findViewById(R.id.updateButton);

        // Fetch the current user data
        fetchUserProfile();

        // Update button to save the modified data
        updateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateUserProfile();
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Redirect to login if user is not authenticated
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Intent intent = new Intent(MainActivity5.this, MainActivity2.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }
    }

    // Fetch user profile from Firebase
    private void fetchUserProfile() {
        UserProfileFetcher userProfileFetcher = new UserProfileFetcher();
        userProfileFetcher.fetchUserProfile(new UserProfileFetcher.UserProfileCallback() {
            @Override
            public void onUserProfileFetched(Users user) {
                // Populate the EditText fields with the fetched data
                userName.setText(user.name);
                userPhone.setText(user.phno);
                userAddress.setText(user.address);
                userPincode.setText(user.pincode);
            }

            @Override
            public void onError(String error) {
                // Handle error
                Toast.makeText(MainActivity5.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Update user profile in Firebase Realtime Database
    private void updateUserProfile() {
        String name = userName.getText().toString().trim();
        String phone = userPhone.getText().toString().trim();
        String address = userAddress.getText().toString().trim();
        String pincode = userPincode.getText().toString().trim();

        // Input validation
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(phone) ||
                TextUtils.isEmpty(address) || TextUtils.isEmpty(pincode)) {
            Toast.makeText(MainActivity5.this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!phone.matches("\\d{10}")) {  // Phone number validation
            Toast.makeText(MainActivity5.this, "Please enter a valid 10-digit phone number", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!pincode.matches("\\d{6}")) {  // Pincode validation
            Toast.makeText(MainActivity5.this, "Please enter a valid 6-digit pincode", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create a new Users object with the updated information
        Users updatedUser = new Users(name, address, phone, pincode);

        // Update the user's details in Firebase
        databaseReference.setValue(updatedUser)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(MainActivity5.this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(MainActivity5.this, "Failed to update profile", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}

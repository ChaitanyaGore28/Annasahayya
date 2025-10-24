package com.example.nosql1;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Objects;

public class UserdetailsActivity extends AppCompatActivity {

    // Declare UI components and Firebase variables
    EditText name, phno, address, pincode;
    Button done;
    FirebaseDatabase firebaseDatabase;
    DatabaseReference databaseReference;
    FirebaseAuth firebaseAuth;

    @SuppressLint("WrongViewCast")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_userdetails);

        // Initialize Firebase
        FirebaseApp.initializeApp(UserdetailsActivity.this);
        firebaseAuth = FirebaseAuth.getInstance();

        // Initialize UI elements
        name = findViewById(R.id.username1);
        phno = findViewById(R.id.mobno1);
        address = findViewById(R.id.useraddress1);
        pincode = findViewById(R.id.userpincode1);
        done = findViewById(R.id.donebutton);

        // Set filters to enforce input length limits
        phno.setFilters(new InputFilter[]{new InputFilter.LengthFilter(10)});
        pincode.setFilters(new InputFilter[]{new InputFilter.LengthFilter(6)});

        done.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Get the currently authenticated user
                FirebaseUser currentUser = firebaseAuth.getCurrentUser();

                if (currentUser == null) {
                    Toast.makeText(UserdetailsActivity.this, "User is not authenticated", Toast.LENGTH_SHORT).show();
                    return;
                }

                String userId = currentUser.getUid(); // Get the authenticated user's UID
                String email = currentUser.getEmail(); // Get the authenticated user's email

                // Initialize Firebase instance
                firebaseDatabase = FirebaseDatabase.getInstance();
                databaseReference = firebaseDatabase.getReference("Users"); // Reference to "Users" node

                // Capture user input
                String Name = name.getText().toString();
                String Address = address.getText().toString();
                String Phno = phno.getText().toString();
                String Pincode = pincode.getText().toString();

                // Check for empty fields
                if (Name.isEmpty() || Address.isEmpty() || Phno.isEmpty() || Pincode.isEmpty()) {
                    Toast.makeText(UserdetailsActivity.this, "Please fill in all fields!", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Validate phone number and pincode
                if (!Phno.matches("\\d{10}")) {
                    Toast.makeText(UserdetailsActivity.this, "Please enter a valid 10-digit phone number.", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!Pincode.matches("\\d{6}")) {
                    Toast.makeText(UserdetailsActivity.this, "Please enter a valid 6-digit pincode.", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Create a User object with the details, including the email
                Users users = new Users(Name, Address, Phno, Pincode);

                // Store the user data under the user's UID in Firebase Realtime Database
                databaseReference.child(userId).setValue(users)
                        .addOnCompleteListener(new OnCompleteListener<Void>() {
                            @Override
                            public void onComplete(@NonNull Task<Void> task) {
                                if (task.isSuccessful()) {
                                    Toast.makeText(UserdetailsActivity.this, "Data saved successfully!", Toast.LENGTH_SHORT).show();
                                    // Navigate to Main Dashboard
                                    Intent intent = new Intent(UserdetailsActivity.this, MainDashboard.class);
                                    finish();
                                    startActivity(intent);
                                } else {
                                    // Log the error message
                                    Toast.makeText(UserdetailsActivity.this, "Error saving data: " + Objects.requireNonNull(task.getException()).getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            }
                        })
                        .addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                // Log any failure in writing to the database
                                Toast.makeText(UserdetailsActivity.this, "Failed to save data: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            }
                        });
            }
        });
    }
}

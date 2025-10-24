package com.example.nosql1;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class UserProfileFetcher {

    private DatabaseReference databaseReference;
    private FirebaseAuth firebaseAuth;
    private FirebaseUser currentUser;

    // Interface to handle the callback
    public interface UserProfileCallback {
        void onUserProfileFetched(Users user);
        void onError(String error);
    }

    public UserProfileFetcher() {
        // Initialize Firebase authentication and database reference
        firebaseAuth = FirebaseAuth.getInstance();
        currentUser = firebaseAuth.getCurrentUser();

        if (currentUser != null) {
            // Reference the current user node in Firebase Realtime Database
            databaseReference = FirebaseDatabase.getInstance().getReference("Users").child(currentUser.getUid());
        }
    }

    // Method to fetch user data from Firebase Realtime Database
    public void fetchUserProfile(final UserProfileCallback callback) {
        if (currentUser == null) {
            callback.onError("User is not authenticated");
            return;
        }

        // Attach a ValueEventListener to retrieve user data
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Map snapshot to the Users class
                    Users user = snapshot.getValue(Users.class);
                    if (user != null) {
                        // Return user data through the callback
                        callback.onUserProfileFetched(user);
                    } else {
                        callback.onError("Failed to parse user data");
                    }
                } else {
                    callback.onError("User data not found");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle database errors
                callback.onError("Database error: " + error.getMessage());
            }
        });
    }
}

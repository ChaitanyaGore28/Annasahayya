package com.example.nosql1;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import android.widget.AdapterView;

public class MainActivity3 extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private LinearLayout foodItemsLayout;
    private int foodItemIndex = 0;
    private ImageView foodImageView; // Declare foodImageView at class level

    // Map to store selected image URIs for each food item
    private Map<Integer, Uri> foodItemImagesMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main3);

        foodItemsLayout = findViewById(R.id.foodItemsLayout);

        Button addFoodItemBtn = findViewById(R.id.addFoodItemBtn);
        Button donateBtn = findViewById(R.id.donateBtn);

        addFoodItemBtn.setOnClickListener(v -> addFoodItem());

        donateBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                uploadDataToFirebase();
            }
        });
    }

    private void addFoodItem() {
        View foodItemView = LayoutInflater.from(this).inflate(R.layout.food_item_layout, foodItemsLayout, false);

        Spinner foodItemSpinner = foodItemView.findViewById(R.id.foodItemSpinner);
        EditText otherFoodItemInput = foodItemView.findViewById(R.id.otherFoodItemInput);
        Spinner unitSpinner = foodItemView.findViewById(R.id.unitSpinner);
        Button selectImageBtn = foodItemView.findViewById(R.id.selectImageBtn);
        foodImageView = foodItemView.findViewById(R.id.foodImageView); // Initialize here

        ArrayAdapter<CharSequence> foodAdapter = ArrayAdapter.createFromResource(this,
                R.array.food_items_array, android.R.layout.simple_spinner_item);
        foodAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        foodItemSpinner.setAdapter(foodAdapter);

        // Unit Spinner
        ArrayAdapter<CharSequence> unitAdapter = ArrayAdapter.createFromResource(this,
                R.array.units_array, android.R.layout.simple_spinner_item);
        unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        unitSpinner.setAdapter(unitAdapter);

        // Open file chooser for image
        selectImageBtn.setOnClickListener(v -> openFileChooser(foodItemIndex));  // Pass the index of the food item

        foodItemSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                if (position == foodAdapter.getCount()) {
                    otherFoodItemInput.setVisibility(View.VISIBLE);
                } else {
                    otherFoodItemInput.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parentView) {}
        });

        foodItemsLayout.addView(foodItemView);
        foodItemIndex++; // Increment the index for the next food item
    }

    private void openFileChooser(int foodItemIndex) {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_IMAGE_REQUEST);

        // Associate this image selection with the food item index
        foodItemImagesMap.put(foodItemIndex, null);  // Add entry in the map for this food item (URI will be updated in onActivityResult)
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            Uri selectedImageUri = data.getData();
            if (foodImageView != null) {
                foodImageView.setImageURI(selectedImageUri);  // Display the image in the ImageView
                foodImageView.setVisibility(View.VISIBLE);

                // Get the food item index from the ImageView's tag (set during openFileChooser)
                int index = foodItemsLayout.getChildCount() - 1;

                // Update the selected image URI in the map for this specific food item
                foodItemImagesMap.put(index, selectedImageUri);
            }
        }
    }

    private void uploadDataToFirebase() {
        // Get the authenticated user's ID
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("Users").child(userId);

        boolean allFieldsValid = true;

        for (int i = 0; i < foodItemsLayout.getChildCount(); i++) {
            View foodItemView = foodItemsLayout.getChildAt(i);

            Spinner foodItemSpinner = foodItemView.findViewById(R.id.foodItemSpinner);
            EditText quantityInput = foodItemView.findViewById(R.id.quantityInput);
            Spinner unitSpinner = foodItemView.findViewById(R.id.unitSpinner);
            EditText shelfLifeInput = foodItemView.findViewById(R.id.shelfLifeInput);
            EditText otherFoodItemInput = foodItemView.findViewById(R.id.otherFoodItemInput);

            // Get values from the fields
            String foodItem = foodItemSpinner.getSelectedItem().toString();
            String quantity = quantityInput.getText().toString();
            String unit = unitSpinner.getSelectedItem().toString();
            String shelfLife = shelfLifeInput.getText().toString();

            if (foodItem.equals("Other")) {
                foodItem = otherFoodItemInput.getText().toString();
            }

            // Get the selected image URI for the current food item
            Uri foodImageUri = foodItemImagesMap.get(i);

            // Validate that none of the fields are empty, including the image
            if (foodItem.isEmpty() || quantity.isEmpty() || unit.isEmpty() || shelfLife.isEmpty() || foodImageUri == null) {
                allFieldsValid = false;  // Set flag to false if any field or image is missing
                Toast.makeText(this, "Please fill all fields and attach an image before submitting.", Toast.LENGTH_SHORT).show();
                break;  // Stop further validation and uploading
            }

            // Prepare the data to be uploaded to Firebase
            Map<String, Object> foodItemData = new HashMap<>();
            foodItemData.put("quantity", quantity + " " + unit);
            foodItemData.put("foodItemName", foodItem);
            foodItemData.put("shelfLife", shelfLife);

            // Handle image upload
            StorageReference storageReference = FirebaseStorage.getInstance().getReference("Images")
                    .child("foodItem" + i + ".jpg");

            int finalI = i;
            storageReference.putFile(foodImageUri)
                    .addOnSuccessListener(taskSnapshot -> storageReference.getDownloadUrl().addOnSuccessListener(uri -> {
                        foodItemData.put("imageUrl", uri.toString());
                        databaseReference.child("Donations").child(getCurrentDate()).child("foodItem" + finalI).setValue(foodItemData);
                    }))
                    .addOnFailureListener(e -> Toast.makeText(MainActivity3.this, "Image Upload Failed", Toast.LENGTH_SHORT).show());
        }

        // If all fields are valid, proceed to the next activity
        if (allFieldsValid) {
            Toast.makeText(MainActivity3.this, "Food items added for donation!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity3.this, MainDashboard.class);
            startActivity(intent);
        }
    }


    // Change date format to "yyyy/MM/dd"
    private String getCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return sdf.format(new Date());
    }
}

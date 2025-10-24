package com.example.nosql1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainDashboard extends AppCompatActivity {

    Button  map,profile,FindDonor;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main_dashboard);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        //For map
        map=findViewById(R.id.button8);
        map.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(MainDashboard.this,Maps.class);
                startActivity(intent);
            }
        });

        //For profile
        profile=findViewById(R.id.user);
        profile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent=new Intent(MainDashboard.this,MainActivity5.class);
                startActivity(intent);
            }
        });
        FindDonor=findViewById(R.id.findDonar);
        FindDonor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent=new Intent(MainDashboard.this,DonorActivity.class);
                startActivity(intent);
            }
        });
    }
    public void click(View view){
        Intent intent=new Intent(this, MainActivity3.class);
        startActivity(intent);

    }


    }



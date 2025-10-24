package com.example.nosql1;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

import java.util.Objects;

public class MainActivity4 extends AppCompatActivity {
    private FirebaseAuth auth;
    private EditText signupemail,signuppassword;
    private Button signupbutton;
    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main4);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        TextView textView=findViewById(R.id.Redirectext);
        auth=FirebaseAuth.getInstance();
        signupemail =findViewById(R.id.edituserid);
        signuppassword=findViewById(R.id.userpassword);
        signupbutton= findViewById(R.id.button);

        textView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent=new Intent(MainActivity4.this,MainActivity2.class);
                startActivity(intent);
            }
        });

        signupbutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String user=signupemail.getText().toString().trim();
                String pass=signuppassword.getText().toString().trim();

                if(user.isEmpty()){
                    signupemail.setError("Email cannot be empty!");
                }
                if(pass.isEmpty()){
                    signuppassword.setError("Password cannot be empty!");

                }
                if (pass.length()!=6){
                    signuppassword.setError("Password must contain 6 digits!");
                }
                    else{
                    auth.createUserWithEmailAndPassword(user,pass).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                        @SuppressLint("ShowToast")
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {
                            if(task.isSuccessful()){
                                  Toast.makeText(MainActivity4.this, "Sign up Successful", Toast.LENGTH_SHORT);
                                  startActivity(new Intent(MainActivity4.this,UserdetailsActivity.class
                                  ));

                            }
                            else {
                                Toast.makeText(MainActivity4.this,"Signup failed"+ Objects.requireNonNull(task.getException()).getMessage(),Toast.LENGTH_SHORT).show();

                            }
                        }
                    });
                }

            }
        });

    }
}
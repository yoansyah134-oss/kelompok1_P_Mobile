package com.example.belanjo;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PrivacyPolicyActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_privacy_policy);

        // Bottom Nav
        Button btnHome = findViewById(R.id.btnHome);
        Button btnMenu = findViewById(R.id.btnMenu);
        Button btnOrder = findViewById(R.id.btnOrder);
        Button btnMe = findViewById(R.id.btnMe);

        btnHome.setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));

        btnMenu.setOnClickListener(v ->
                startActivity(new Intent(this, MenuActivity.class)));

        btnOrder.setOnClickListener(v ->
                startActivity(new Intent(this, OrderActivity.class)));

        btnMe.setOnClickListener(v ->
                finish()); // kembali ke Me
    }
}


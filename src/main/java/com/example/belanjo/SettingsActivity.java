package com.example.belanjo;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        LinearLayout btnAbout = findViewById(R.id.btnAbout);
        LinearLayout btnAlamat = findViewById(R.id.btnAlamat);
        Button btnHome = findViewById(R.id.btnHome);
        Button btnMenu = findViewById(R.id.btnMenu);
        Button btnOrder = findViewById(R.id.btnOrder);
        Button btnMe = findViewById(R.id.btnMe);

        btnAbout.setOnClickListener(v ->
                startActivity(new Intent(this, About_activity.class))

        );

        btnAlamat.setOnClickListener(v ->
                startActivity(new Intent(SettingsActivity.this, AlamatTujuanActivity.class))
        );
        btnHome.setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));

        btnMenu.setOnClickListener(v ->
                startActivity(new Intent(this, MenuActivity.class)));

        btnOrder.setOnClickListener(v ->
                startActivity(new Intent(this, OrderActivity.class)));

        btnMe.setOnClickListener(v ->
                Toast.makeText(this, "Kamu sudah di halaman Me", Toast.LENGTH_SHORT).show());

    }
}

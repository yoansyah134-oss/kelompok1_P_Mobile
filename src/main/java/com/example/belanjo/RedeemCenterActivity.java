package com.example.belanjo;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RedeemCenterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_redeem_center);

        // Semua tombol masih dummy
        Toast.makeText(this, "Redeem Center dibuka", Toast.LENGTH_SHORT).show();
    }
}

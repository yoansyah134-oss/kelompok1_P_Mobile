package com.example.belanjo;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MeActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private String nomorTeleponUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ===== CEK LOGIN (PENTING) =====
        SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
        if (!pref.getBoolean("isLoggedIn", false)) {
            Intent intent = new Intent(MeActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_me);

        dbHelper = DatabaseHelper.getInstance(this);
        nomorTeleponUser = pref.getString("phone", "");

        loadUserInfo();

        // ===== BOTTOM NAV =====
        Button btnHome = findViewById(R.id.btnHome);
        Button btnMenu = findViewById(R.id.btnMenu);
        Button btnOrder = findViewById(R.id.btnOrder);
        Button btnMe = findViewById(R.id.btnMe);

        findViewById(R.id.itemSettings).setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));

        findViewById(R.id.itemRedeem).setOnClickListener(v ->
                startActivity(new Intent(this, RedeemCenterActivity.class)));

        // ===== TAMBAHAN: TOMBOL RIWAYAT =====
        findViewById(R.id.itemRiwayat).setOnClickListener(v ->
                startActivity(new Intent(this, RiwayatActivity.class)));

        btnHome.setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));

        findViewById(R.id.itemHelp).setOnClickListener(v ->
                startActivity(new Intent(this, HelpCenterActivity.class)));

        findViewById(R.id.itemPrivacy).setOnClickListener(v ->
                startActivity(new Intent(this, PrivacyPolicyActivity.class)));

        btnMenu.setOnClickListener(v ->
                startActivity(new Intent(this, MenuActivity.class)));

        btnOrder.setOnClickListener(v ->
                startActivity(new Intent(this, OrderActivity.class)));

        btnMe.setOnClickListener(v ->
                Toast.makeText(this, "Kamu sudah di halaman Me", Toast.LENGTH_SHORT).show());

        // ===== ITEM MENU (SAFE) =====
        TextView tvSettings = findTitle(R.id.itemSettings);
        TextView tvRedeem = findTitle(R.id.itemRedeem);
        TextView tvPrivacy = findTitle(R.id.itemPrivacy);
        TextView tvHelp = findTitle(R.id.itemHelp);
        TextView tvRiwayat = findTitle(R.id.itemRiwayat);

        if (tvSettings == null) {
            Toast.makeText(this, "Layout MeActivity error (itemSettings)", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        tvSettings.setText("Settings");
        tvRedeem.setText("Redeem Center");
        tvPrivacy.setText("Privacy Policy");
        tvHelp.setText("Help Center");
        tvRiwayat.setText("Riwayat Transaksi");

        // ===== LOGOUT =====
        TextView btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> showLogoutDialog());
    }

    private void loadUserInfo() {
        if (nomorTeleponUser.isEmpty()) return;

        DatabaseHelper.UserInfo userInfo = dbHelper.getUserInfo(nomorTeleponUser);
        if (userInfo != null) {
            ((TextView) findViewById(R.id.tvUserName))
                    .setText(userInfo.name != null ? userInfo.name : "User");

            ((TextView) findViewById(R.id.tvUserEmail))
                    .setText(userInfo.email != null ? userInfo.email : nomorTeleponUser);
        }
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Apakah Anda yakin ingin keluar?")
                .setPositiveButton("Ya, Logout", (dialog, which) -> logout())
                .setNegativeButton("Batal", null)
                .show();
    }

    private void logout() {
        SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
        pref.edit().clear().apply();

        Toast.makeText(this, "Berhasil logout", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(MeActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private TextView findTitle(int itemId) {
        try {
            if (findViewById(itemId) == null) return null;
            return findViewById(itemId).findViewById(R.id.tvTitle);
        } catch (Exception e) {
            return null;
        }
    }
}
package com.example.belanjo;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AlamatTujuanActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private String nomorTeleponUser;
    private LinearLayout containerAlamat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ===== CEK LOGIN =====
        SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
        if (!pref.getBoolean("isLoggedIn", false)) {
            Intent intent = new Intent(AlamatTujuanActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_alamat_tujuan);

        dbHelper = DatabaseHelper.getInstance(this);
        nomorTeleponUser = pref.getString("phone", "");

        // Load user info
        loadUserInfo();

        // Tombol "Tambah Alamat"
        TextView btnTambah = findViewById(R.id.btnTambahAlamat);
        btnTambah.setOnClickListener(v ->
                startActivity(new Intent(this, FormAlamatActivity.class))
        );

        // Container untuk list alamat
        containerAlamat = findViewById(R.id.containerAlamat);

        // Load alamat
        loadAlamatList();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh list alamat setiap kali activity muncul
        loadAlamatList();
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

    private void loadAlamatList() {
        containerAlamat.removeAllViews();

        Cursor cursor = dbHelper.getAlamatByUser(nomorTeleponUser);

        if (cursor.getCount() == 0) {
            TextView tvEmpty = new TextView(this);
            tvEmpty.setText("Belum ada alamat tersimpan");
            tvEmpty.setPadding(32, 32, 32, 32);
            tvEmpty.setTextSize(14);
            tvEmpty.setTextColor(0xFF999999);
            containerAlamat.addView(tvEmpty);
        } else {
            while (cursor.moveToNext()) {
                int alamatId = cursor.getInt(cursor.getColumnIndexOrThrow("alamat_id"));
                String label = cursor.getString(cursor.getColumnIndexOrThrow("label"));
                String penerima = cursor.getString(cursor.getColumnIndexOrThrow("penerima"));
                String noTelp = cursor.getString(cursor.getColumnIndexOrThrow("no_telp"));
                String alamatLengkap = cursor.getString(cursor.getColumnIndexOrThrow("alamat_lengkap"));
                boolean isDefault = cursor.getInt(cursor.getColumnIndexOrThrow("is_default")) == 1;

                View itemView = createAlamatItemView(alamatId, label, penerima, noTelp, alamatLengkap, isDefault);
                containerAlamat.addView(itemView);
            }
        }
        cursor.close();
    }

    private View createAlamatItemView(int alamatId, String label, String penerima,
                                      String noTelp, String alamatLengkap, boolean isDefault) {
        LinearLayout itemLayout = new LinearLayout(this);
        itemLayout.setOrientation(LinearLayout.VERTICAL);
        itemLayout.setPadding(32, 24, 32, 24);
        itemLayout.setBackgroundColor(0xFFFFFFFF);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 16);
        itemLayout.setLayoutParams(params);

        // Label (Rumah/Kantor/dll)
        TextView tvLabel = new TextView(this);
        tvLabel.setText(label + (isDefault ? " (Default)" : ""));
        tvLabel.setTextSize(16);
        tvLabel.setTextColor(0xFF000000);
        tvLabel.setTypeface(null, android.graphics.Typeface.BOLD);
        itemLayout.addView(tvLabel);

        // Penerima
        TextView tvPenerima = new TextView(this);
        tvPenerima.setText(penerima + " | " + noTelp);
        tvPenerima.setTextSize(14);
        tvPenerima.setTextColor(0xFF666666);
        tvPenerima.setPadding(0, 8, 0, 0);
        itemLayout.addView(tvPenerima);

        // Alamat
        TextView tvAlamat = new TextView(this);
        tvAlamat.setText(alamatLengkap);
        tvAlamat.setTextSize(14);
        tvAlamat.setTextColor(0xFF333333);
        tvAlamat.setPadding(0, 8, 0, 0);
        itemLayout.addView(tvAlamat);

        // Click listener
        itemLayout.setOnClickListener(v -> {
            Intent intent = new Intent(this, FormAlamatActivity.class);
            intent.putExtra("alamat_id", alamatId);
            startActivity(intent);
        });

        return itemLayout;
    }
}
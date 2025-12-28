package com.example.belanjo;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";

    private EditText etPhone, etPassword;
    private Button btnLogin;
    private TextView tvDaftar;
    private DatabaseHelper dbHelper;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = DatabaseHelper.getInstance(this);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Memproses...");
        progressDialog.setCancelable(false);

        // Cek apakah sudah login
        if (isUserLoggedIn()) {
            goToMainActivity();
            return;
        }

        initViews();
        setClickListeners();
    }

    private void initViews() {
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvDaftar = findViewById(R.id.tvDaftar);
    }

    private void setClickListeners() {
        btnLogin.setOnClickListener(v -> prosesLogin());

        tvDaftar.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void prosesLogin() {
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Validasi input
        if (TextUtils.isEmpty(phone)) {
            etPhone.setError("Masukkan nomor HP");
            etPhone.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Masukkan password");
            etPassword.requestFocus();
            return;
        }

        // Format nomor HP (tambahkan 0 jika diawali 8)
        if (phone.startsWith("8")) {
            phone = "0" + phone;
        }

        progressDialog.show();

        // Simulasi delay untuk UX
        final String finalPhone = phone;
        new Thread(() -> {
            try {
                Thread.sleep(1000);

                boolean isValid = dbHelper.loginUser(finalPhone, password);

                runOnUiThread(() -> {
                    progressDialog.dismiss();

                    if (isValid) {
                        // Simpan session
                        saveUserSession(finalPhone);

                        Toast.makeText(LoginActivity.this,
                                "Login berhasil!", Toast.LENGTH_SHORT).show();

                        Log.d(TAG, "Login success: " + finalPhone);

                        // Pindah ke MainActivity
                        goToMainActivity();
                    } else {
                        Toast.makeText(LoginActivity.this,
                                "Nomor HP atau password salah!", Toast.LENGTH_LONG).show();
                        Log.d(TAG, "Login failed: " + finalPhone);
                    }
                });

            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void saveUserSession(String phone) {
        SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
        SharedPreferences.Editor editor = pref.edit();
        editor.putString("phone", phone);
        editor.putBoolean("isLoggedIn", true);
        editor.apply();

        Log.d(TAG, "User session saved: " + phone);
    }

    private boolean isUserLoggedIn() {
        SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
        return pref.getBoolean("isLoggedIn", false);
    }

    private void goToMainActivity() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        // Disable back button di login screen
        moveTaskToBack(true);
    }
}
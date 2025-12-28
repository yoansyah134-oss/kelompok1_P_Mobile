package com.example.belanjo;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private static final String TAG = "RegisterActivity";

    private ImageView btnBack;
    private EditText etName, etPhone, etEmail, etPassword, etConfirmPassword;
    private Button btnRegister;
    private TextView tvLogin;
    private DatabaseHelper dbHelper;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = DatabaseHelper.getInstance(this);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Mendaftar...");
        progressDialog.setCancelable(false);

        initViews();
        setClickListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);
    }

    private void setClickListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnRegister.setOnClickListener(v -> prosesRegister());

        tvLogin.setOnClickListener(v -> finish());
    }

    private void prosesRegister() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        // Validasi input
        if (TextUtils.isEmpty(name)) {
            etName.setError("Masukkan nama lengkap");
            etName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(phone)) {
            etPhone.setError("Masukkan nomor HP");
            etPhone.requestFocus();
            return;
        }

        if (phone.length() < 10 || phone.length() > 13) {
            etPhone.setError("Nomor HP tidak valid (10-13 digit)");
            etPhone.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Masukkan email");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Email tidak valid");
            etEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Masukkan password");
            etPassword.requestFocus();
            return;
        }

        if (password.length() < 6) {
            etPassword.setError("Password minimal 6 karakter");
            etPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Password tidak sama");
            etConfirmPassword.requestFocus();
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

                // Cek apakah nomor sudah terdaftar
                if (dbHelper.isPhoneExists(finalPhone)) {
                    runOnUiThread(() -> {
                        progressDialog.dismiss();
                        Toast.makeText(RegisterActivity.this,
                                "Nomor HP sudah terdaftar!", Toast.LENGTH_LONG).show();
                    });
                    return;
                }

                // Register user
                boolean success = dbHelper.registerUser(finalPhone, email, password, name);

                runOnUiThread(() -> {
                    progressDialog.dismiss();

                    if (success) {
                        Toast.makeText(RegisterActivity.this,
                                "Registrasi berhasil! Silakan login", Toast.LENGTH_LONG).show();

                        Log.d(TAG, "Registration success: " + finalPhone);

                        // Kembali ke LoginActivity
                        finish();
                    } else {
                        Toast.makeText(RegisterActivity.this,
                                "Registrasi gagal! Coba lagi", Toast.LENGTH_SHORT).show();

                        Log.e(TAG, "Registration failed: " + finalPhone);
                    }
                });

            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }
}
package com.example.belanjo;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class OrderActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private String phoneUser;
    private TextView txtCart, txtCartCount;
    private Button btnGoToPayment;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_order);

        db = DatabaseHelper.getInstance(this);

        // Ambil dari session
        SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
        phoneUser = pref.getString("phone", "");

        if (phoneUser.isEmpty()) {
            Toast.makeText(this, "Silakan login terlebih dahulu", Toast.LENGTH_SHORT).show();
            goToLogin();
            return;
        }

        txtCart = findViewById(R.id.txtCart);
        txtCartCount = findViewById(R.id.txtCartCount);
        btnGoToPayment = findViewById(R.id.btnGoToPayment);

        // Load cart pertama kali
        loadCartData();

        // Button ke halaman payment
        btnGoToPayment.setOnClickListener(v -> {
            Intent intent = new Intent(OrderActivity.this, PaymentActivity.class);
            startActivity(intent);
        });

        // Setup Bottom Navigation
        setupBottomNavigation();
    }

    private void loadCartData() {
        Cursor c = db.getCart(phoneUser);

        StringBuilder sb = new StringBuilder();
        int count = 0;

        if (c != null) {
            while (c.moveToNext()) {
                sb.append(c.getString(c.getColumnIndexOrThrow("product_name")))
                        .append(" x ")
                        .append(c.getInt(c.getColumnIndexOrThrow("qty")))
                        .append(" = Rp ")
                        .append(formatRupiah(c.getInt(c.getColumnIndexOrThrow("subtotal"))))
                        .append("\n");
                count++;
            }
            c.close();
        }

        if (count == 0) {
            txtCart.setText("Keranjang masih kosong");
            btnGoToPayment.setEnabled(false);
            btnGoToPayment.setAlpha(0.5f);
        } else {
            txtCart.setText(sb.toString());
            txtCartCount.setText(count + " item(s)");
            btnGoToPayment.setEnabled(true);
            btnGoToPayment.setAlpha(1f);
        }
    }

    private void setupBottomNavigation() {
        Button btnHome = findViewById(R.id.btnHome);
        Button btnMenu = findViewById(R.id.btnMenu);
        Button btnOrder = findViewById(R.id.btnOrder);
        Button btnMe = findViewById(R.id.btnMe);

        if (btnHome != null) {
            btnHome.setOnClickListener(v -> {
                startActivity(new Intent(OrderActivity.this, MainActivity.class));
                finish();
            });
        }

        if (btnMenu != null) {
            btnMenu.setOnClickListener(v -> {
                startActivity(new Intent(OrderActivity.this, MenuActivity.class));
                finish();
            });
        }

        if (btnOrder != null) {
            btnOrder.setOnClickListener(v -> {
                // Already on Order page
            });
        }

        if (btnMe != null) {
            btnMe.setOnClickListener(v -> {
                startActivity(new Intent(OrderActivity.this, MeActivity.class));
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh cart data saat kembali ke halaman ini
        loadCartData();
    }

    private String formatRupiah(int amount) {
        return String.format("%,d", amount).replace(',', '.');
    }

    private void goToLogin() {
        Intent intent = new Intent(OrderActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
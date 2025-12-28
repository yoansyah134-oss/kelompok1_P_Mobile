package com.example.belanjo;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class PaymentActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView tvSubtotal, tvTotal, tvSaldo;
    private Button btnCheckout, btnBack;

    private DatabaseHelper db;
    private String phoneUser;
    private CartAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        db = DatabaseHelper.getInstance(this);

        // Ambil dari session
        SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
        phoneUser = pref.getString("phone", "");

        if (phoneUser.isEmpty()) {
            Toast.makeText(this, "Silakan login terlebih dahulu", Toast.LENGTH_SHORT).show();
            goToLogin();
            return;
        }

        // Init views
        recyclerView = findViewById(R.id.recyclerCart);
        tvSubtotal = findViewById(R.id.tvSubtotal);
        tvTotal = findViewById(R.id.tvTotal);
        tvSaldo = findViewById(R.id.tvSaldo);
        btnCheckout = findViewById(R.id.btnCheckout);
        btnBack = findViewById(R.id.btnBack);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Load cart
        loadCart();

        // Load saldo
        updateSaldo();

        // Checkout button
        btnCheckout.setOnClickListener(v -> processCheckout());

        // Back button
        btnBack.setOnClickListener(v -> finish());

        // Handle back press dengan cara modern
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        });
    }

    private void loadCart() {
        Cursor cursor = db.getCart(phoneUser);

        adapter = new CartAdapter(this, cursor, phoneUser, new CartAdapter.OnCartChangeListener() {
            @Override
            public void onQuantityChanged() {
                updateTotal();
                updateSaldo();
            }

            @Override
            public void onItemRemoved() {
                loadCart(); // Reload
            }
        });

        recyclerView.setAdapter(adapter);
        updateTotal();
    }

    private void updateTotal() {
        int total = db.getCartTotal(phoneUser);

        tvSubtotal.setText("Rp " + formatRupiah(total));
        tvTotal.setText("Rp " + formatRupiah(total));
    }

    private void updateSaldo() {
        int saldo = db.getSaldo(phoneUser);
        tvSaldo.setText("Saldo: Rp " + formatRupiah(saldo));
    }

    private void processCheckout() {
        int total = db.getCartTotal(phoneUser);
        int saldo = db.getSaldo(phoneUser);

        if (total <= 0) {
            Toast.makeText(this, "Keranjang kosong", Toast.LENGTH_SHORT).show();
            return;
        }

        // Konfirmasi pembayaran
        new AlertDialog.Builder(this)
                .setTitle("Konfirmasi Pembayaran")
                .setMessage("Total pembayaran: Rp " + formatRupiah(total) + "\n" +
                        "Saldo Anda: Rp " + formatRupiah(saldo) + "\n\n" +
                        "Lanjutkan pembayaran?")
                .setPositiveButton("Bayar", (dialog, which) -> {
                    long orderId = db.checkout(phoneUser);

                    if (orderId == -2) {
                        // Saldo tidak cukup
                        new AlertDialog.Builder(PaymentActivity.this)
                                .setTitle("Saldo Tidak Cukup")
                                .setMessage("Saldo Anda tidak mencukupi.\nSilakan top up terlebih dahulu.")
                                .setPositiveButton("Top Up", (d, w) -> {
                                    // Redirect ke halaman top up
                                    Intent intent = new Intent(PaymentActivity.this, isiPulsaActivity.class);
                                    startActivity(intent);
                                    finish();
                                })
                                .setNegativeButton("Batal", null)
                                .show();

                    } else if (orderId > 0) {
                        // Berhasil
                        new AlertDialog.Builder(PaymentActivity.this)
                                .setTitle("Pembayaran Berhasil!")
                                .setMessage("Order ID: " + orderId + "\n\n" +
                                        "Terima kasih atas pembelian Anda.")
                                .setPositiveButton("OK", (d, w) -> {
                                    // Kembali ke MainActivity
                                    Intent intent = new Intent(PaymentActivity.this, MainActivity.class);
                                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                                    startActivity(intent);
                                    finish();
                                })
                                .setCancelable(false)
                                .show();

                    } else {
                        Toast.makeText(PaymentActivity.this,
                                "Pembayaran gagal. Silakan coba lagi.",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private String formatRupiah(int amount) {
        return String.format("%,d", amount).replace(',', '.');
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCart();
        updateSaldo();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (adapter != null) {
            adapter.closeCursor();
        }
    }

    private void goToLogin() {
        Intent intent = new Intent(PaymentActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
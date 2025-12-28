package com.example.belanjo;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    TextView tvSaldo, tvUsername;
    RecyclerView recyclerProducts;
    DatabaseHelper dbHelper;
    String nomorTeleponUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ===== CEK LOGIN =====
        if (!isUserLoggedIn()) {
            goToLoginActivity();
            return;
        }

        setContentView(R.layout.activity_main);

        dbHelper = DatabaseHelper.getInstance(this);

        SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
        nomorTeleponUser = pref.getString("phone", "");

        if (!nomorTeleponUser.isEmpty()) {
            dbHelper.initUserSaldo(nomorTeleponUser);
        }

        tvSaldo = findViewById(R.id.tvSaldo);
        tvUsername = findViewById(R.id.tvUsername);
        recyclerProducts = findViewById(R.id.recyclerProducts);
        Button btnTopUp = findViewById(R.id.btnTopUp);
        Button btnTF = findViewById(R.id.btnTF);

        loadSaldo();
        loadUsername();
        loadProducts();

        // ===== TOP UP =====
        btnTopUp.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, isiPulsaActivity.class));
        });

        btnTF.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, isiPulsaActivity.class));
        });

        // ===== BOTTOM NAV =====
        findViewById(R.id.btnMenu).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, MenuActivity.class)));

        findViewById(R.id.btnOrder).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, OrderActivity.class)));

        findViewById(R.id.btnMe).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Jangan ganggu activity lain
        if (!isUserLoggedIn()) {
            goToLoginActivity();
            return;
        }

        loadSaldo();
        loadUsername();
    }

    private boolean isUserLoggedIn() {
        SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
        return pref.getBoolean("isLoggedIn", false);
    }

    private void goToLoginActivity() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void loadSaldo() {
        if (nomorTeleponUser.isEmpty()) {
            tvSaldo.setText("Rp0");
            return;
        }

        int saldo = dbHelper.getSaldo(nomorTeleponUser);
        tvSaldo.setText("Rp" + formatRupiah(saldo));
    }

    private void loadUsername() {
        if (nomorTeleponUser.isEmpty()) {
            tvUsername.setText("Beranda");
            return;
        }

        DatabaseHelper.UserInfo userInfo = dbHelper.getUserInfo(nomorTeleponUser);
        if (userInfo != null && userInfo.name != null && !userInfo.name.isEmpty()) {
            tvUsername.setText("Halo, " + userInfo.name);
        } else {
            tvUsername.setText("Beranda");
        }
    }

    private void loadProducts() {
        // Setup RecyclerView dengan GridLayoutManager (3 kolom)
        recyclerProducts.setLayoutManager(new GridLayoutManager(this, 3));

        // Load products dari database
        ArrayList<Product> productList = new ArrayList<>();
        Cursor cursor = dbHelper.getAllProducts();

        if (cursor != null) {
            // Ambil hanya 6 produk pertama untuk homepage
            int count = 0;
            while (cursor.moveToNext() && count < 6) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("product_id"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("product_name"));
                int price = cursor.getInt(cursor.getColumnIndexOrThrow("price"));
                String category = cursor.getString(cursor.getColumnIndexOrThrow("category"));
                int stock = cursor.getInt(cursor.getColumnIndexOrThrow("stock"));

                // ✅ TAMBAHKAN INI - Ambil image_resource dari database
                String imageResource = cursor.getString(cursor.getColumnIndexOrThrow("image_resource"));

                // ✅ GUNAKAN CONSTRUCTOR DENGAN 6 PARAMETER
                productList.add(new Product(id, name, price, category, stock, imageResource));
                count++;
            }
            cursor.close();
        }

        // Set adapter dengan parameter isGridLayout = true
        ProductAdapter adapter = new ProductAdapter(this, productList, nomorTeleponUser, true);
        recyclerProducts.setAdapter(adapter);
    }

    private String formatRupiah(int nominal) {
        return String.format("%,d", nominal).replace(",", ".");
    }

    @Override
    public void onBackPressed() {
        new AlertDialog.Builder(this)
                .setTitle("Keluar Aplikasi")
                .setMessage("Yakin ingin keluar?")
                .setPositiveButton("Ya", (dialog, which) -> finish())
                .setNegativeButton("Batal", null)
                .show();
    }
}
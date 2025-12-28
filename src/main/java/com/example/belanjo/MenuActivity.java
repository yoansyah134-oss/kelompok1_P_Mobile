package com.example.belanjo;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MenuActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private String phoneUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        db = DatabaseHelper.getInstance(this);

        // Ambil dari session
        SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
        phoneUser = pref.getString("phone", "");

        if (phoneUser.isEmpty()) {
            Toast.makeText(this, "Silakan login terlebih dahulu", Toast.LENGTH_SHORT).show();
            goToLogin();
            return;
        }

        // Setup RecyclerView
        RecyclerView rv = findViewById(R.id.recyclerMenu);
        rv.setLayoutManager(new LinearLayoutManager(this));

        // Load products dari database
        ArrayList<Product> list = loadProductsFromDatabase();

        if (list.isEmpty()) {
            Toast.makeText(this, "Tidak ada produk tersedia", Toast.LENGTH_SHORT).show();
        }

        ProductAdapter adapter = new ProductAdapter(this, list, phoneUser);
        rv.setAdapter(adapter);

        // Bottom Navigation
        setupBottomNavigation();

        // Handle back press - kembali ke MainActivity
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Intent intent = new Intent(MenuActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            }
        });
    }

    private ArrayList<Product> loadProductsFromDatabase() {
        ArrayList<Product> list = new ArrayList<>();

        Cursor cursor = db.getAllProducts();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("product_id"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("product_name"));
                int price = cursor.getInt(cursor.getColumnIndexOrThrow("price"));
                String category = cursor.getString(cursor.getColumnIndexOrThrow("category"));
                int stock = cursor.getInt(cursor.getColumnIndexOrThrow("stock"));

                // ✅ TAMBAHKAN INI - Ambil image_resource dari database
                String imageResource = cursor.getString(cursor.getColumnIndexOrThrow("image_resource"));

                // ✅ GUNAKAN CONSTRUCTOR DENGAN 6 PARAMETER
                list.add(new Product(id, name, price, category, stock, imageResource));
            }
            cursor.close();
        }

        return list;
    }

    private void setupBottomNavigation() {
        Button btnHome = findViewById(R.id.btnHome);
        Button btnMenu = findViewById(R.id.btnMenu);
        Button btnOrder = findViewById(R.id.btnOrder);
        Button btnMe = findViewById(R.id.btnMe);

        btnHome.setOnClickListener(v -> {
            startActivity(new Intent(MenuActivity.this, MainActivity.class));
            finish();
        });

        btnMenu.setOnClickListener(v -> {
            // Stay di halaman menu
        });

        btnOrder.setOnClickListener(v -> {
            startActivity(new Intent(MenuActivity.this, OrderActivity.class));
        });

        btnMe.setOnClickListener(v -> {
            startActivity(new Intent(MenuActivity.this, MeActivity.class));
        });
    }

    private void goToLogin() {
        Intent intent = new Intent(MenuActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
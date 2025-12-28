package com.example.belanjo;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class isiPulsaActivity extends AppCompatActivity {

    private static final String TAG = "IsiPulsaActivity";

    private ImageView btnBack;
    private TextView tvPulsaTersedia, btnAmbilDariKontak, btnLanjut;
    private EditText etNomorHandphone;

    private CardView btn25k, btn50k, btn100k, btn200k, btn300k, btn500k, btn1jt;

    private int selectedNominalValue = 0;
    private String selectedNominal = "";
    private String nomorTeleponUser;
    private String mode = "topup";

    private DatabaseHelper dbHelper;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_isi_pulsa);

        Log.d(TAG, "isiPulsaActivity onCreate");

        dbHelper = DatabaseHelper.getInstance(this);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Memproses...");
        progressDialog.setCancelable(false);

        initViews();
        loadUserData();
        loadSaldoFromDatabase();
        setClickListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        tvPulsaTersedia = findViewById(R.id.tvPulsaTersedia);
        etNomorHandphone = findViewById(R.id.etNomorHandphone);
        btnAmbilDariKontak = findViewById(R.id.btnAmbilDariKontak);
        btnLanjut = findViewById(R.id.btnLanjut);

        btn25k = findViewById(R.id.btn25k);
        btn50k = findViewById(R.id.btn50k);
        btn100k = findViewById(R.id.btn100k);
        btn200k = findViewById(R.id.btn200k);
        btn300k = findViewById(R.id.btn300k);
        btn500k = findViewById(R.id.btn500k);
        btn1jt = findViewById(R.id.btn1jt);

        btnLanjut.setEnabled(false);
        btnLanjut.setAlpha(0.6f);
    }

    private void loadUserData() {
        SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
        nomorTeleponUser = pref.getString("phone", "");
        etNomorHandphone.setText(nomorTeleponUser);
    }

    private void loadSaldoFromDatabase() {
        int saldo = dbHelper.getSaldo(nomorTeleponUser);
        tvPulsaTersedia.setText("Rp" + formatRupiah(saldo));
    }

    private void setClickListeners() {

        btnBack.setOnClickListener(v -> finish());

        btnAmbilDariKontak.setOnClickListener(v ->
                Toast.makeText(this, "Fitur ambil dari kontak", Toast.LENGTH_SHORT).show()
        );

        btn25k.setOnClickListener(v -> selectNominal("25.000", 25000, btn25k));
        btn50k.setOnClickListener(v -> selectNominal("50.000", 50000, btn50k));
        btn100k.setOnClickListener(v -> selectNominal("100.000", 100000, btn100k));
        btn200k.setOnClickListener(v -> selectNominal("200.000", 200000, btn200k));
        btn300k.setOnClickListener(v -> selectNominal("300.000", 300000, btn300k));
        btn500k.setOnClickListener(v -> selectNominal("500.000", 500000, btn500k));
        btn1jt.setOnClickListener(v -> selectNominal("1.000.000", 1000000, btn1jt));

        btnLanjut.setOnClickListener(v -> {
            if (selectedNominalValue == 0) {
                Toast.makeText(this, "Pilih nominal dulu", Toast.LENGTH_SHORT).show();
                return;
            }

            String nomorTujuan = etNomorHandphone.getText().toString().trim();
            mode = nomorTujuan.equals(nomorTeleponUser) ? "topup" : "isi_pulsa";
            showConfirmationDialog();
        });
    }

    private void selectNominal(String label, int value, CardView card) {
        resetAllCards();
        card.setCardBackgroundColor(0xFFE74C3C);
        selectedNominal = label;
        selectedNominalValue = value;

        btnLanjut.setEnabled(true);
        btnLanjut.setAlpha(1f);
    }

    private void resetAllCards() {
        btn25k.setCardBackgroundColor(0xFFFFFFFF);
        btn50k.setCardBackgroundColor(0xFFFFFFFF);
        btn100k.setCardBackgroundColor(0xFFFFFFFF);
        btn200k.setCardBackgroundColor(0xFFFFFFFF);
        btn300k.setCardBackgroundColor(0xFFFFFFFF);
        btn500k.setCardBackgroundColor(0xFFFFFFFF);
        btn1jt.setCardBackgroundColor(0xFFFFFFFF);
    }

    private void showConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Konfirmasi")
                .setMessage("Lanjutkan transaksi Rp" + selectedNominal + "?")
                .setPositiveButton("Ya", (d, w) -> prosesTransaksi())
                .setNegativeButton("Batal", null)
                .show();
    }

    private void prosesTransaksi() {
        progressDialog.show();

        new Thread(() -> {
            boolean success = mode.equals("topup")
                    ? dbHelper.topUpSaldo(nomorTeleponUser, selectedNominalValue)
                    : dbHelper.isiPulsa(nomorTeleponUser,
                    etNomorHandphone.getText().toString(),
                    selectedNominalValue);

            runOnUiThread(() -> {
                progressDialog.dismiss();
                Toast.makeText(this,
                        success ? "Transaksi berhasil" : "Transaksi gagal",
                        Toast.LENGTH_LONG).show();
                if (success) finish();
            });
        }).start();
    }

    private String formatRupiah(int n) {
        return String.format("%,d", n).replace(",", ".");
    }
}

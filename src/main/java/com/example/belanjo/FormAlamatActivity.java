package com.example.belanjo;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class FormAlamatActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private String nomorTeleponUser;
    private int alamatId = -1; // -1 = mode tambah, >0 = mode edit

    private EditText etLabel, etPenerima, etNoTelp, etAlamat, etCatatan;
    private CheckBox cbDefault;
    private Button btnSimpan, btnHapus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form_alamat);

        dbHelper = DatabaseHelper.getInstance(this);

        SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
        nomorTeleponUser = pref.getString("phone", "");

        // Initialize views
        etLabel = findViewById(R.id.etLabel);
        etPenerima = findViewById(R.id.etPenerima);
        etNoTelp = findViewById(R.id.etNoTelp);
        etAlamat = findViewById(R.id.etAlamat);
        etCatatan = findViewById(R.id.etCatatan);
        cbDefault = findViewById(R.id.cbDefault);
        btnSimpan = findViewById(R.id.btnSimpan);
        btnHapus = findViewById(R.id.btnHapus);

        // Check if edit mode
        alamatId = getIntent().getIntExtra("alamat_id", -1);

        if (alamatId != -1) {
            // Mode edit - load data
            loadAlamatData();
            btnHapus.setEnabled(true);
        } else {
            // Mode tambah baru
            btnHapus.setEnabled(false);
        }

        btnSimpan.setOnClickListener(v -> saveAlamat());
        btnHapus.setOnClickListener(v -> showDeleteConfirmation());
    }

    private void loadAlamatData() {
        DatabaseHelper.AlamatInfo alamat = dbHelper.getAlamatById(alamatId);

        if (alamat != null) {
            etLabel.setText(alamat.label);
            etPenerima.setText(alamat.penerima);
            etNoTelp.setText(alamat.noTelp);
            etAlamat.setText(alamat.alamatLengkap);
            etCatatan.setText(alamat.catatan);
            cbDefault.setChecked(alamat.isDefault);
        }
    }

    private void saveAlamat() {
        String label = etLabel.getText().toString().trim();
        String penerima = etPenerima.getText().toString().trim();
        String noTelp = etNoTelp.getText().toString().trim();
        String alamatLengkap = etAlamat.getText().toString().trim();
        String catatan = etCatatan.getText().toString().trim();
        boolean isDefault = cbDefault.isChecked();

        // Validasi
        if (label.isEmpty()) {
            etLabel.setError("Label harus diisi");
            etLabel.requestFocus();
            return;
        }

        if (penerima.isEmpty()) {
            etPenerima.setError("Nama penerima harus diisi");
            etPenerima.requestFocus();
            return;
        }

        if (noTelp.isEmpty()) {
            etNoTelp.setError("No. telepon harus diisi");
            etNoTelp.requestFocus();
            return;
        }

        if (alamatLengkap.isEmpty()) {
            etAlamat.setError("Alamat harus diisi");
            etAlamat.requestFocus();
            return;
        }

        boolean success;

        if (alamatId == -1) {
            // Mode tambah baru
            success = dbHelper.saveAlamat(nomorTeleponUser, label, penerima,
                    noTelp, alamatLengkap, catatan, isDefault);
        } else {
            // Mode update
            success = dbHelper.updateAlamat(alamatId, label, penerima,
                    noTelp, alamatLengkap, catatan, isDefault, nomorTeleponUser);
        }

        if (success) {
            Toast.makeText(this, "Alamat berhasil disimpan", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Gagal menyimpan alamat", Toast.LENGTH_SHORT).show();
        }
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Alamat")
                .setMessage("Apakah Anda yakin ingin menghapus alamat ini?")
                .setPositiveButton("Ya, Hapus", (dialog, which) -> deleteAlamat())
                .setNegativeButton("Batal", null)
                .show();
    }

    private void deleteAlamat() {
        boolean success = dbHelper.deleteAlamat(alamatId);

        if (success) {
            Toast.makeText(this, "Alamat berhasil dihapus", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Gagal menghapus alamat", Toast.LENGTH_SHORT).show();
        }
    }
}
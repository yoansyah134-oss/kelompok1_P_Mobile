package com.example.belanjo;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class HelpCenterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help_center);

        setupHelp(
                R.id.helpLogin,
                "Cara membuat akun dan login",
                "1. Buka aplikasi Belanjo\n" +
                        "2. Pilih menu Daftar atau Login\n" +
                        "3. Masukkan data yang diperlukan\n" +
                        "4. Verifikasi akun jika diperlukan\n" +
                        "5. Jika lupa kata sandi, pilih lupa password"
        );

        setupHelp(
                R.id.helpBelanja,
                "Cara berbelanja di Belanjo",
                "1. Cari produk melalui kolom pencarian\n" +
                        "2. Pilih kategori yang diinginkan\n" +
                        "3. Lihat detail produk dan harga\n" +
                        "4. Klik Tambah ke Keranjang\n" +
                        "5. Lanjutkan ke Checkout\n" +
                        "6. Konfirmasi pesanan"
        );

        setupHelp(
                R.id.helpPayment,
                "Metode pembayaran",
                "1. Pilih metode pembayaran\n" +
                        "2. Ikuti instruksi pembayaran\n" +
                        "3. Tunggu konfirmasi pembayaran\n" +
                        "4. Pesanan diproses setelah pembayaran berhasil"
        );

        setupHelp(
                R.id.helpShipping,
                "Pengiriman dan pelacakan pesanan",
                "1. Pesanan dikirim setelah pembayaran\n" +
                        "2. Buka menu Pesanan Saya\n" +
                        "3. Pilih pesanan yang ingin dilacak\n" +
                        "4. Lihat status dan informasi pengiriman"
        );

        setupHelp(
                R.id.helpProblem,
                "Masalah akun dan transaksi",
                "1. Buka menu Help Center\n" +
                        "2. Pilih Masalah Akun dan Transaksi\n" +
                        "3. Baca panduan yang tersedia\n" +
                        "4. Jika belum terselesaikan, hubungi layanan pelanggan"
        );
    }

    private void setupHelp(int layoutId, String title, String content) {
        LinearLayout container = findViewById(layoutId);
        TextView tvTitle = container.findViewById(R.id.tvTitle);
        TextView tvContent = container.findViewById(R.id.tvContent);
        TextView tvArrow = container.findViewById(R.id.tvArrow);

        tvTitle.setText(title);
        tvContent.setText(content);

        container.findViewById(R.id.header).setOnClickListener(v -> {
            if (tvContent.getVisibility() == View.GONE) {
                tvContent.setVisibility(View.VISIBLE);
                tvArrow.setText("▲");
            } else {
                tvContent.setVisibility(View.GONE);
                tvArrow.setText("▼");
            }
        });
    }
}

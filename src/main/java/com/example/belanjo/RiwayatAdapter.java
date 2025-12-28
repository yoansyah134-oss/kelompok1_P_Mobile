package com.example.belanjo;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class RiwayatAdapter extends RecyclerView.Adapter<RiwayatAdapter.ViewHolder> {

    private Context context;
    private Cursor cursor;

    public RiwayatAdapter(Context context, Cursor cursor) {
        this.context = context;
        this.cursor = cursor;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_riwayat, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (!cursor.moveToPosition(position)) {
            return;
        }

        String type = cursor.getString(cursor.getColumnIndexOrThrow("type"));
        int nominal = cursor.getInt(cursor.getColumnIndexOrThrow("nominal"));
        String target = cursor.getString(cursor.getColumnIndexOrThrow("target_phone"));
        String date = cursor.getString(cursor.getColumnIndexOrThrow("trans_date"));
        int saldoBefore = cursor.getInt(cursor.getColumnIndexOrThrow("saldo_before"));
        int saldoAfter = cursor.getInt(cursor.getColumnIndexOrThrow("saldo_after"));

        // Set judul transaksi
        String title = getTransactionTitle(type);
        holder.tvTitle.setText(title);

        // Set nominal dengan warna
        if (type.equals("topup") || type.equals("terima_pulsa")) {
            holder.tvNominal.setText("+ Rp " + formatRupiah(nominal));
            holder.tvNominal.setTextColor(0xFF4CAF50); // Hijau untuk pemasukan
        } else {
            holder.tvNominal.setText("- Rp " + formatRupiah(nominal));
            holder.tvNominal.setTextColor(0xFFF44336); // Merah untuk pengeluaran
        }

        // Set detail
        StringBuilder detail = new StringBuilder();

        if (type.equals("isi_pulsa")) {
            detail.append("Ke: ").append(target != null ? target : "-");
        } else if (type.equals("terima_pulsa")) {
            detail.append("Dari: ").append(target != null ? target : "-");
        } else if (type.equals("payment")) {
            detail.append("Pembayaran belanja");
        } else if (type.equals("topup")) {
            detail.append("Top up saldo");
        }

        holder.tvDetail.setText(detail.toString());

        // Set tanggal
        holder.tvDate.setText(formatDate(date));

        // Set saldo
        holder.tvSaldo.setText("Saldo: Rp " + formatRupiah(saldoAfter));
    }

    @Override
    public int getItemCount() {
        return cursor == null ? 0 : cursor.getCount();
    }

    private String getTransactionTitle(String type) {
        switch (type) {
            case "topup":
                return "Top Up";
            case "isi_pulsa":
                return "Isi Pulsa";
            case "terima_pulsa":
                return "Terima Pulsa";
            case "payment":
                return "Pembayaran";
            default:
                return "Transaksi";
        }
    }

    private String formatRupiah(int amount) {
        return String.format("%,d", amount).replace(',', '.');
    }

    private String formatDate(String dateString) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());
            Date date = inputFormat.parse(dateString);
            return outputFormat.format(date);
        } catch (Exception e) {
            return dateString;
        }
    }

    public void closeCursor() {
        if (cursor != null) {
            cursor.close();
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvNominal, tvDetail, tvDate, tvSaldo;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvNominal = itemView.findViewById(R.id.tvNominal);
            tvDetail = itemView.findViewById(R.id.tvDetail);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvSaldo = itemView.findViewById(R.id.tvSaldo);
        }
    }
}
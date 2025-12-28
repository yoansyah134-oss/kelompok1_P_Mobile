package com.example.belanjo;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    private Context context;
    private Cursor cursor;
    private String phoneUser;
    private DatabaseHelper db;
    private OnCartChangeListener listener;

    public interface OnCartChangeListener {
        void onQuantityChanged();
        void onItemRemoved();
    }

    public CartAdapter(Context context, Cursor cursor, String phoneUser, OnCartChangeListener listener) {
        this.context = context;
        this.cursor = cursor;
        this.phoneUser = phoneUser;
        this.listener = listener;
        this.db = DatabaseHelper.getInstance(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (!cursor.moveToPosition(position)) {
            return;
        }

        int productId = cursor.getInt(cursor.getColumnIndexOrThrow("product_id"));
        String productName = cursor.getString(cursor.getColumnIndexOrThrow("product_name"));
        int price = cursor.getInt(cursor.getColumnIndexOrThrow("price"));
        int qty = cursor.getInt(cursor.getColumnIndexOrThrow("qty"));
        int subtotal = cursor.getInt(cursor.getColumnIndexOrThrow("subtotal"));

        holder.tvProductName.setText(productName);
        holder.tvPrice.setText("Rp " + formatRupiah(price));
        holder.tvQty.setText(String.valueOf(qty));
        holder.tvSubtotal.setText("Rp " + formatRupiah(subtotal));

        // Tombol Plus
        holder.btnPlus.setOnClickListener(v -> {
            int newQty = qty + 1;
            db.updateCartQty(phoneUser, productId, newQty);
            refreshCursor();
            if (listener != null) {
                listener.onQuantityChanged();
            }
        });

        // Tombol Minus
        holder.btnMinus.setOnClickListener(v -> {
            int newQty = qty - 1;
            if (newQty <= 0) {
                // Hapus item
                db.removeFromCart(phoneUser, productId);
                refreshCursor();
                if (listener != null) {
                    listener.onItemRemoved();
                }
            } else {
                db.updateCartQty(phoneUser, productId, newQty);
                refreshCursor();
                if (listener != null) {
                    listener.onQuantityChanged();
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return cursor == null ? 0 : cursor.getCount();
    }

    private void refreshCursor() {
        Cursor newCursor = db.getCart(phoneUser);
        Cursor oldCursor = cursor;
        cursor = newCursor;

        if (oldCursor != null) {
            oldCursor.close();
        }

        notifyDataSetChanged();
    }

    private String formatRupiah(int amount) {
        return String.format("%,d", amount).replace(',', '.');
    }

    public void closeCursor() {
        if (cursor != null) {
            cursor.close();
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvProductName, tvPrice, tvQty, tvSubtotal;
        Button btnPlus, btnMinus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvQty = itemView.findViewById(R.id.tvQty);
            tvSubtotal = itemView.findViewById(R.id.tvSubtotal);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnMinus = itemView.findViewById(R.id.btnMinus);
        }
    }
}
package com.example.belanjo;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    private Context context;
    private ArrayList<Product> productList;
    private String phoneUser;
    private DatabaseHelper db;
    private boolean isGridLayout;

    public ProductAdapter(Context context, ArrayList<Product> productList, String phoneUser) {
        this.context = context;
        this.productList = productList;
        this.phoneUser = phoneUser;
        this.db = DatabaseHelper.getInstance(context);
        this.isGridLayout = false;
    }

    public ProductAdapter(Context context, ArrayList<Product> productList, String phoneUser, boolean isGridLayout) {
        this.context = context;
        this.productList = productList;
        this.phoneUser = phoneUser;
        this.db = DatabaseHelper.getInstance(context);
        this.isGridLayout = isGridLayout;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        if (isGridLayout) {
            view = LayoutInflater.from(context).inflate(R.layout.item_product_grid, parent, false);
        } else {
            view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        }
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = productList.get(position);

        holder.tvName.setText(product.getName());
        holder.tvPrice.setText("Rp " + formatRupiah(product.getPrice()));

        // Set gambar berdasarkan imageResource dari database
        if (product.getImageResource() != null && !product.getImageResource().isEmpty()) {
            int imageResId = context.getResources().getIdentifier(
                    product.getImageResource(),
                    "drawable",
                    context.getPackageName()
            );

            if (imageResId != 0) {
                holder.imgProduct.setImageResource(imageResId);
            } else {
                // Gunakan gambar default jika tidak ditemukan
                holder.imgProduct.setImageResource(R.drawable.ic_launcher_foreground);
            }
        } else {
            // Gambar default
            holder.imgProduct.setImageResource(R.drawable.ic_launcher_foreground);
        }

        holder.btnAdd.setOnClickListener(v -> {
            boolean success = db.addToCart(phoneUser, product.getId(), 1);

            if (success) {
                Toast.makeText(context, product.getName() + " ditambahkan ke keranjang",
                        Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Gagal menambahkan ke keranjang",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    private String formatRupiah(int amount) {
        return String.format("%,d", amount).replace(',', '.');
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct;
        TextView tvName, tvPrice, btnAdd;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduct = itemView.findViewById(R.id.imgProduct);
            tvName = itemView.findViewById(R.id.tvProductName);
            tvPrice = itemView.findViewById(R.id.tvProductPrice);
            btnAdd = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}
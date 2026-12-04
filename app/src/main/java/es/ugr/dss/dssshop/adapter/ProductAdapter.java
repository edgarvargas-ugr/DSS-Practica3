package es.ugr.dss.dssshop.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;
import java.util.Locale;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.model.Product;
import es.ugr.dss.dssshop.model.ShoppingCart;

public class ProductAdapter extends RecyclerView.Adapter<ProductViewHolder> {
    private final List<Product> products;
    public ProductAdapter(List<Product> products) {
        this.products = products;
    }

    @Override
    public ProductViewHolder onCreateViewHolder(
            ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(row);
    }
    @Override
    public void onBindViewHolder(ProductViewHolder holder, int position) {
        Product p = products.get(position);
        holder.txtName.setText(p.getName());
        holder.txtPrice.setText(String.format(
                Locale.getDefault(), " %.2f EUR", p.getPrice()));


        holder.btnAdd.setOnClickListener(v -> {
            ShoppingCart.getInstance().addProducts(p);
            Toast.makeText(v.getContext(),
                    p.getName() + " añadido al carrito",
                    Toast.LENGTH_LONG).show();
            });

        Glide.with(holder.itemView.getContext())
                .load(p.getImageUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(holder.imgProduct);
    }


    @Override public int getItemCount() {
        return products.size();
    }
}

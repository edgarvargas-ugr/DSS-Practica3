package es.ugr.dss.dssshop.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;
import java.util.Locale;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.model.CartItem;
import es.ugr.dss.dssshop.model.Product;
import es.ugr.dss.dssshop.model.ShoppingCart;

public class ManageProductAdapter extends RecyclerView.Adapter<ManageProductAdapterHolder> {

    public interface Listener {
        void onEdit(Product p);
        void onDelete(Product p);
    }

    private final List<Product> products;
    private final Listener listener;

    public ManageProductAdapter(List<Product> products, Listener listener) {
        this.products = products;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ManageProductAdapterHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ManageProductAdapterHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product_admin, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ManageProductAdapterHolder h, int position) {
        Product p = products.get(position);
        h.name.setText(p.getName());
        h.price.setText(String.format(Locale.getDefault(), "%.2f EUR", p.getPrice()));
        h.edit.setOnClickListener(v -> listener.onEdit(p));
        h.delete.setOnClickListener(v -> listener.onDelete(p));

        Glide.with(h.itemView.getContext())
                .load(p.getImageUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(h.imgProduct);
    }

    @Override public int getItemCount() { return products.size(); }
}

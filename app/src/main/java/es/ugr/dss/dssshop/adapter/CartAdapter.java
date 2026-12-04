package es.ugr.dss.dssshop.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.model.CartItem;
import es.ugr.dss.dssshop.model.Product;
import es.ugr.dss.dssshop.model.ShoppingCart;

public class CartAdapter extends RecyclerView.Adapter<CartAdapterHolder> {

    private final List<CartItem> items = ShoppingCart.getInstance().getItems();
    private final Runnable onCartChanged;
    public CartAdapter(Runnable onCartChanged) {
        this.onCartChanged = onCartChanged;
    }

    @NonNull
    @Override
    public CartAdapterHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new CartAdapterHolder(row);
    }

    @Override
    public void onBindViewHolder(@NonNull CartAdapterHolder holder, int position) {
        CartItem item = items.get(position);
        Product p = item.getProduct();
        holder.txtName.setText(p.getName());
        holder.txtPrice.setText(String.format(
                Locale.getDefault(), " %.2f EUR", p.getPrice()));

        holder.btnRemove.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;

            int before = items.size();
            ShoppingCart.getInstance().removeProducts(pos);

            if (items.size() < before) {
                notifyItemRemoved(pos);     // llegó a 0: se quitó la fila
            } else {
                notifyItemChanged(pos);     // solo bajó la cantidad
            }
            onCartChanged.run();
        });

        holder.txtQuantity.setText("X" + item.getQuantity());

        Glide.with(holder.itemView.getContext())
                .load(p.getImageUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(holder.imageProduct);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }
}

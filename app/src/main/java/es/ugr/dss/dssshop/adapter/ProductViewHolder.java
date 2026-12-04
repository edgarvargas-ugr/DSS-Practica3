package es.ugr.dss.dssshop.adapter;

import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import es.ugr.dss.dssshop.R;

public class ProductViewHolder extends RecyclerView.ViewHolder {
    final TextView txtName;
    final TextView txtPrice;
    final Button btnAdd;
    final ImageView imgProduct;

    public ProductViewHolder(@NonNull View itemView) {
        super(itemView);
        txtName = itemView.findViewById(R.id.txtProductName);
        txtPrice = itemView.findViewById(R.id.txtProductPrice);
        btnAdd = itemView.findViewById(R.id.btnAddToCart);
        imgProduct = itemView.findViewById(R.id.imgProduct);
    }

}

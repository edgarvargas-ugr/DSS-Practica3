package es.ugr.dss.dssshop.adapter;

import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import es.ugr.dss.dssshop.R;

public class CartAdapterHolder extends RecyclerView.ViewHolder{

    final TextView txtName;
    final TextView txtPrice;
    final Button btnRemove;
    final TextView txtQuantity;

    public CartAdapterHolder(@NonNull View itemView) {
        super(itemView);
        txtName = itemView.findViewById(R.id.txtCartProductName);
        txtPrice = itemView.findViewById(R.id.txtCartProductPrice);
        btnRemove = itemView.findViewById(R.id.btnRemoveFromCart);
        txtQuantity = itemView.findViewById(R.id.txtCantidad);
    }
}

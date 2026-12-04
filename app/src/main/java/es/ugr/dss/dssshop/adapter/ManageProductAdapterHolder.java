package es.ugr.dss.dssshop.adapter;

import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import es.ugr.dss.dssshop.R;

public class ManageProductAdapterHolder extends RecyclerView.ViewHolder{

    final TextView name, price;
    final Button edit, delete;
    final ImageView imgProduct;
    public ManageProductAdapterHolder(@NonNull View v) {
        super(v);
        name = v.findViewById(R.id.txtProductName);
        price = v.findViewById(R.id.txtProductPrice);
        edit = v.findViewById(R.id.btnEdit);
        delete = v.findViewById(R.id.btnDelete);
        imgProduct = v.findViewById(R.id.imgProduct);
    }
}

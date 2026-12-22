package es.ugr.dss.dssshop.adapter;

import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import es.ugr.dss.dssshop.R;

public class ManageStoreAdapterHolder extends RecyclerView.ViewHolder{

    final TextView name, address;
    final Button edit, delete;

    public ManageStoreAdapterHolder(@NonNull View v) {
        super(v);
        name = v.findViewById(R.id.txtStoreName);
        address = v.findViewById(R.id.txtStoreAddress);
        edit = v.findViewById(R.id.btnEdit);
        delete = v.findViewById(R.id.btnDelete);
    }
}

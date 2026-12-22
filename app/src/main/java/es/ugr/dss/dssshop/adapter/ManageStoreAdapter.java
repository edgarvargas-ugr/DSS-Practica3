package es.ugr.dss.dssshop.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.model.Store;

public class ManageStoreAdapter extends RecyclerView.Adapter<ManageStoreAdapterHolder> {

    public interface Listener {
        void onEdit(Store s);
        void onDelete(Store s);
    }

    private final List<Store> stores;
    private final Listener listener;

    public ManageStoreAdapter(List<Store> stores, Listener listener) {
        this.stores = stores;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ManageStoreAdapterHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ManageStoreAdapterHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_store_admin, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ManageStoreAdapterHolder h, int position) {
        Store s = stores.get(position);
        h.name.setText(s.getName());
        h.address.setText(s.getAddress());
        h.edit.setOnClickListener(v -> listener.onEdit(s));
        h.delete.setOnClickListener(v -> listener.onDelete(s));
    }

    @Override public int getItemCount() { return stores.size(); }
}

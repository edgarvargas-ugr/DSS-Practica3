package es.ugr.dss.dssshop;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import es.ugr.dss.dssshop.adapter.ManageStoreAdapter;
import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.Store;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ManageStoresActivity extends AppCompatActivity {

    private RecyclerView recycler;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_gestion_tiendas);

        recycler = findViewById(R.id.recyclerManage);
        recycler.setLayoutManager(new LinearLayoutManager(this));

        Button btnAdd = findViewById(R.id.btnAddStore);
        btnAdd.setOnClickListener(v ->
                startActivity(new Intent(this, StoreFormActivity.class)));

        findViewById(R.id.btnCerrarSesion).setOnClickListener(v -> {
            AuthSession.logout();
            Toast.makeText(this, "Session closed", Toast.LENGTH_SHORT).show();
            finish();
        });

        ApiClient.getProductApi()
                .ping(AuthSession.getAuth())
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> r) {
                        if (!r.isSuccessful()) {
                            AuthSession.logout();
                            new AlertDialog.Builder(ManageStoresActivity.this)
                                    .setTitle("Invalid credentials")
                                    .setMessage("Check your admin credentials and try again.")
                                    .setCancelable(false)
                                    .setPositiveButton("OK", (d, w) -> finish())
                                    .show();
                            return;
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        AuthSession.logout();
                        new AlertDialog.Builder(ManageStoresActivity.this)
                                .setTitle("Error")
                                .setMessage("The operation could not be completed. Check your credentials and try again.")
                                .setCancelable(false)
                                .setPositiveButton("OK", (d, w) -> finish())
                                .show();
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (AuthSession.isLoggedIn()) loadStores();
    }

    private void loadStores() {
        ApiClient.getStoreApi().getStores().enqueue(new Callback<List<Store>>() {
            @Override
            public void onResponse(Call<List<Store>> call, Response<List<Store>> r) {
                if (!r.isSuccessful() || r.body() == null) {
                    Toast.makeText(ManageStoresActivity.this,
                            "Error loading: " + r.code(), Toast.LENGTH_SHORT).show();
                    return;
                }
                recycler.setAdapter(new ManageStoreAdapter(r.body(),
                        new ManageStoreAdapter.Listener() {
                            @Override public void onEdit(Store s) { openEdit(s); }
                            @Override public void onDelete(Store s) { confirmDelete(s); }
                        }));
            }

            @Override
            public void onFailure(Call<List<Store>> call, Throwable t) {
                Toast.makeText(ManageStoresActivity.this,
                        "Connection error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openEdit(Store s) {
        Intent i = new Intent(this, StoreFormActivity.class);
        i.putExtra("id", s.getId());
        i.putExtra("name", s.getName());
        i.putExtra("address", s.getAddress());
        if (s.getLatitude() != null) i.putExtra("latitude", s.getLatitude().toString());
        if (s.getLongitude() != null) i.putExtra("longitude", s.getLongitude().toString());
        startActivity(i);
    }

    private void confirmDelete(Store s) {
        new AlertDialog.Builder(this)
                .setTitle("Delete store")
                .setMessage("Delete \"" + s.getName() + "\"?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (d, w) -> deleteStore(s))
                .show();
    }

    private void deleteStore(Store s) {
        ApiClient.getStoreApi()
                .deleteStore(AuthSession.getAuth(), s.getId())
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> r) {
                        if (!r.isSuccessful()) {
                            if (r.code() == 401 || r.code() == 403 || r.code() == 405) {
                                AuthSession.logout();
                            }
                            new AlertDialog.Builder(ManageStoresActivity.this)
                                    .setTitle("Error")
                                    .setMessage("The operation could not be completed. Check your credentials and try again.")
                                    .setPositiveButton("OK", null)
                                    .show();
                            return;
                        }
                        Toast.makeText(ManageStoresActivity.this,
                                "Store deleted", Toast.LENGTH_SHORT).show();
                        loadStores();
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        new AlertDialog.Builder(ManageStoresActivity.this)
                                .setTitle("Error")
                                .setMessage("The operation could not be completed. Check your credentials and try again.")
                                .setPositiveButton("OK", null)
                                .show();
                    }
                });
    }
}

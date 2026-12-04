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

import es.ugr.dss.dssshop.adapter.ManageProductAdapter;
import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.Product;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ManageProductsActivity extends AppCompatActivity {

    private RecyclerView recycler;
    private boolean validated = false;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_gestion_productos);

        recycler = findViewById(R.id.recyclerManage);
        recycler.setLayoutManager(new LinearLayoutManager(this));

        Button btnAdd = findViewById(R.id.btnAddProduct);
        btnAdd.setOnClickListener(v ->
                startActivity(new Intent(this, ProductFormActivity.class)));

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
                            new AlertDialog.Builder(ManageProductsActivity.this)
                                    .setTitle("Invalid credentials")
                                    .setMessage("Check your admin credentials and try again.")
                                    .setCancelable(false)
                                    .setPositiveButton("OK", (d, w) -> finish())
                                    .show();
                            return;
                        }
                        validated = true;
                        loadProducts();
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        AuthSession.logout();
                        new AlertDialog.Builder(ManageProductsActivity.this)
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
        if (AuthSession.isLoggedIn()) loadProducts();
    }

    private void loadProducts() {
        ApiClient.getProductApi().getProducts().enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> r) {
                if (!r.isSuccessful() || r.body() == null) {
                    Toast.makeText(ManageProductsActivity.this,
                            "Error loading: " + r.code(), Toast.LENGTH_SHORT).show();
                    return;
                }
                recycler.setAdapter(new ManageProductAdapter(r.body(),
                        new ManageProductAdapter.Listener() {
                            @Override public void onEdit(Product p) { openEdit(p); }
                            @Override public void onDelete(Product p) { confirmDelete(p); }
                        }));
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                Toast.makeText(ManageProductsActivity.this,
                        "Connection error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openEdit(Product p) {
        Intent i = new Intent(this, ProductFormActivity.class);
        i.putExtra("id", p.getId());
        i.putExtra("name", p.getName());
        i.putExtra("price", p.getPrice());
        i.putExtra("imageUrl", p.getImageUrl());
        startActivity(i);
    }

    private void confirmDelete(Product p) {
        new AlertDialog.Builder(this)
                .setTitle("Delete product")
                .setMessage("Delete \"" + p.getName() + "\"?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (d, w) -> deleteProduct(p))
                .show();
    }

    private void deleteProduct(Product p) {
        ApiClient.getProductApi()
                .deleteProduct(AuthSession.getAuth(), p.getId())
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> r) {
                        if (!r.isSuccessful()) {
                            if (r.code() == 401 || r.code() == 403 || r.code() == 405) {
                                AuthSession.logout();
                            }
                            new AlertDialog.Builder(ManageProductsActivity.this)
                                    .setTitle("Error")
                                    .setMessage("The operation could not be completed. Check your credentials and try again.")
                                    .setPositiveButton("OK", null)
                                    .show();
                            return;
                        }
                        Toast.makeText(ManageProductsActivity.this,
                                "Product deleted", Toast.LENGTH_SHORT).show();
                        loadProducts();
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        new AlertDialog.Builder(ManageProductsActivity.this)
                                .setTitle("Error")
                                .setMessage("The operation could not be completed. Check your credentials and try again.")
                                .setPositiveButton("OK", null)
                                .show();
                    }
                });
    }
}
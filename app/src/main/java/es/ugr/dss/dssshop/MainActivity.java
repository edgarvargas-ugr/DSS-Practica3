package es.ugr.dss.dssshop;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;
import java.util.Locale;

import es.ugr.dss.dssshop.adapter.ProductAdapter;
import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.Product;
import es.ugr.dss.dssshop.model.ShoppingCart;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class MainActivity extends AppCompatActivity {

    private EditText etSearch, etMinPrice, etMaxPrice;
    private RecyclerView recyclerProducts;


    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        ShoppingCart.getInstance().init(this);
        recyclerProducts = findViewById(R.id.recyclerProducts);
        recyclerProducts.setLayoutManager(
                new LinearLayoutManager(this));

        Button botonIrAlCarrito = findViewById(R.id.btnGoToCart);

        botonIrAlCarrito.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, CartActivity.class);
                startActivity(intent);
            }
        });

        Button btnViewStoresMap =
                findViewById(R.id.btnViewStoresMap);
        btnViewStoresMap.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this,
                    MapsActivity.class);
            startActivity(intent);
        });

        Button btnManage = findViewById(R.id.btnManageProducts);
        btnManage.setOnClickListener(v -> {
            if (AuthSession.isLoggedIn()) {
                startActivity(new Intent(this, ManageProductsActivity.class));
            } else {
                LoginDialog.show(this, () ->
                        startActivity(new Intent(this, ManageProductsActivity.class)));
            }
        });

        findViewById(R.id.btnManageStores).setOnClickListener(v -> {
            if (AuthSession.isLoggedIn()) {
                startActivity(new Intent(this, ManageStoresActivity.class));
            } else {
                LoginDialog.show(this, () ->
                        startActivity(new Intent(this, ManageStoresActivity.class)));
            }
        });

        btnManage.setEnabled(true);
        botonIrAlCarrito.setEnabled(true);

        etSearch = findViewById(R.id.etSearch);
        etMinPrice = findViewById(R.id.etMinPrice);
        etMaxPrice = findViewById(R.id.etMaxPrice);

        findViewById(R.id.btnSearch).setOnClickListener(v -> loadProducts());
        findViewById(R.id.btnClear).setOnClickListener(v -> {
            etSearch.setText("");
            etMinPrice.setText("");
            etMaxPrice.setText("");
            loadProducts();
        });
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                loadProducts();
                return true;
            }
            return false;
        });

    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }
    private void loadProducts() {

        String nombre = etSearch.getText().toString().trim();
        Double min = parseOrNull(etMinPrice.getText().toString());
        Double max = parseOrNull(etMaxPrice.getText().toString());

        Call<List<Product>> call = (nombre.isEmpty() && min == null && max == null)
                ? ApiClient.getProductApi().getProducts()
                : ApiClient.getProductApi().searchProducts(nombre.isEmpty() ? null : nombre, min, max);

        call.enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(MainActivity.this, "Error al cargar: " + response.code(), Toast.LENGTH_LONG).show();
                    return;
                }
                List<Product> products = response.body();
                recyclerProducts.setAdapter(new ProductAdapter(products));
                if (products.isEmpty()) {
                    Toast.makeText(MainActivity.this, "No se encontraron productos", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Error de conexión")
                        .setMessage("No se pudo conectar con el servidor. Compruebe que el backend está en ejecución e inténtelo de nuevo.")
                        .setPositiveButton("OK", null)
                        .show();
                findViewById(R.id.btnManageProducts).setEnabled(false);
                findViewById(R.id.btnManageStores).setEnabled(false);
                findViewById(R.id.btnGoToCart).setEnabled(false);
            }
        });
    }

    private Double parseOrNull(String s) {
        try { return s.trim().isEmpty() ? null : Double.valueOf(s.trim().replace(',', '.')); }
        catch (NumberFormatException e) { return null; }
    }
}
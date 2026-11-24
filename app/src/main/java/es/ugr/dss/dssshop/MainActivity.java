package es.ugr.dss.dssshop;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import java.util.List;
import java.util.Locale;

import es.ugr.dss.dssshop.adapter.ProductAdapter;
import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.Product;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class MainActivity extends AppCompatActivity {

    private TextView txtProducts;
    private RecyclerView recyclerProducts;


    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        recyclerProducts = findViewById(R.id.recyclerProducts);
        recyclerProducts.setLayoutManager(
                new LinearLayoutManager(this));
        loadProducts();

        Button botonIrAlCarrito = findViewById(R.id.btnGoToCart);

        botonIrAlCarrito.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, CartActivity.class);
                startActivity(intent);
            }
        });
    }


    private void loadProducts() {

        ApiClient.getProductApi()
                .getProducts()
                .enqueue(new Callback<List<Product>>() {

                    @Override
                    public void onResponse(
                            Call<List<Product>> call,
                            Response<List<Product>> response) {

                        if (!response.isSuccessful()) {
                            //txtProducts.setText(
                            //        "HTTP error: " + response.code());
                            List<Product> products = response.body();
                            recyclerProducts.setAdapter(new ProductAdapter(products));
                            return;
                        }

                        List<Product> products = response.body();

                        if (products == null || products.isEmpty()) {
                            txtProducts.setText("No products found");
                            return;
                        }

                        StringBuilder result = new StringBuilder();
                        result.append("PRODUCT CATALOG\n\n");

                        for (Product p : products) {
                            result.append(p.getName())
                                    .append("\n")
                                    .append(String.format(
                                            Locale.getDefault(),
                                            "%.2f EUR\n\n",
                                            p.getPrice()));
                        }

                        recyclerProducts.setAdapter(new ProductAdapter(products));
                    }

                    @Override
                    public void onFailure(
                            Call<List<Product>> call,
                            Throwable t) {

                        txtProducts.setText(
                                "Connection error: " + t.getMessage());
                    }
                });
    }
}
package es.ugr.dss.dssshop;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import es.ugr.dss.dssshop.adapter.CartAdapter;
import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.CartItem;
import es.ugr.dss.dssshop.model.ShoppingCart;
import okhttp3.Credentials;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CartActivity extends AppCompatActivity {

    private RecyclerView recyclerProducts;
    private TextView txtTotal;


    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_cart);
        ShoppingCart.getInstance().init(this);

        Button botonIrAlCatalogo = findViewById(R.id.btnGoToCatalog);
        Button botonCheckout = findViewById(R.id.btnCheckout);

        botonIrAlCatalogo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CartActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });

        botonCheckout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showCheckoutDialog();
            }
        });

        txtTotal = findViewById(R.id.txtTotalSuma);
        updateTotal();

        recyclerProducts = findViewById(R.id.cartProductsSelected);
        recyclerProducts.setLayoutManager(
                new LinearLayoutManager(this));
        recyclerProducts.setAdapter(new CartAdapter(this::updateTotal));

    }

    private void updateTotal() {
        txtTotal.setText(String.format(Locale.getDefault(), "%.2f EUR",
                ShoppingCart.getInstance().sumarProducts()));
    }

    private void showCheckoutDialog() {

        EditText inputUsername = new EditText(this);
        inputUsername.setHint("Username");
        inputUsername.setSingleLine(true);

        EditText inputPassword = new EditText(this);
        inputPassword.setHint("Password");
        inputPassword.setSingleLine(true);
        inputPassword.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_VARIATION_PASSWORD);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        int padding = (int) (
                20 * getResources().getDisplayMetrics().density);

        layout.setPadding(padding, 0, padding, 0);
        layout.addView(inputUsername);
        layout.addView(inputPassword);

        new AlertDialog.Builder(this)
                .setTitle("Checkout authentication")
                .setMessage(
                        "Enter your Spring Boot shop credentials")
                .setView(layout)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Continue", (dialog, which) -> {

                    String username =
                            inputUsername.getText().toString().trim();

                    String password =
                            inputPassword.getText().toString();

                    if (username.isEmpty() || password.isEmpty()) {
                        Toast.makeText(
                                this,
                                "Username and password are required",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    Toast.makeText(
                            this,
                            "Credentials entered. Checkout ready.",
                            Toast.LENGTH_SHORT
                    ).show();
                    sendOrder(username, password);
                })
                .show();
    }

    private void sendOrder(String username, String password) {

        // Arma el JSON: { "items": [ { "productId": 1, "quantity": 2 }, ... ] }
        List<Map<String, Object>> items = new ArrayList<>();
        for (CartItem item : ShoppingCart.getInstance().getItems()) {
            Map<String, Object> orderItem = new HashMap<>();
            orderItem.put("productId", item.getProduct().getId());
            orderItem.put("quantity", item.getQuantity());
            items.add(orderItem);
        }
        Map<String, Object> order = new HashMap<>();
        order.put("items", items);

        String auth = Credentials.basic(username, password);

        ApiClient.getProductApi()
                .checkout(auth, order)
                .enqueue(new Callback<Map<String, Object>>() {

                    @Override
                    public void onResponse(
                            Call<Map<String, Object>> call,
                            Response<Map<String, Object>> response) {

                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(CartActivity.this,
                                    "Checkout error: " + response.code(),
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        Map<String, Object> result = response.body();
                        long orderId = ((Number) result.get("orderId")).longValue();
                        double total = ((Number) result.get("total")).doubleValue();

                        new AlertDialog.Builder(CartActivity.this)
                                .setTitle("Order confirmed")
                                .setMessage("Order #" + orderId
                                        + "\nStatus: " + result.get("status")
                                        + "\nTotal: " + String.format(Locale.getDefault(), "%.2f EUR", total))
                                .setPositiveButton("OK", null)
                                .show();

                        ShoppingCart.getInstance().clear();
                        recyclerProducts.getAdapter().notifyDataSetChanged();
                        updateTotal();
                    }

                    @Override
                    public void onFailure(
                            Call<Map<String, Object>> call,
                            Throwable t) {

                        Toast.makeText(CartActivity.this,
                                "Connection error: " + t.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

}

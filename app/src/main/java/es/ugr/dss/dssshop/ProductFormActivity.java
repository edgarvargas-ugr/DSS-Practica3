package es.ugr.dss.dssshop;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.Product;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductFormActivity extends AppCompatActivity {

    private EditText etName, etPrice, etImageUrl;
    private long productId = -1;   // -1 = producto nuevo

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_edit_product);

        if (!AuthSession.isLoggedIn()) {
            finish();
            return;
        }

        TextView title = findViewById(R.id.txtFormTitle);
        etName = findViewById(R.id.etName);
        etPrice = findViewById(R.id.etPrice);

        etImageUrl = findViewById(R.id.etImageUrl);

        Button btnSave = findViewById(R.id.btnSave);

        productId = getIntent().getLongExtra("id", -1);
        if (productId != -1) {
            title.setText("EDIT PRODUCT");
            etName.setText(getIntent().getStringExtra("name"));
            etPrice.setText(String.valueOf(getIntent().getDoubleExtra("price", 0.0)));
            etImageUrl.setText(getIntent().getStringExtra("imageUrl"));
        } else {
            title.setText("NEW PRODUCT");
        }

        btnSave.setOnClickListener(v -> save());
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void save() {
        String name = etName.getText().toString().trim();
        String priceText = etPrice.getText().toString().trim();
        String imageUrl = etImageUrl.getText().toString().trim();

        if (name.isEmpty() || priceText.isEmpty()) {
            Toast.makeText(this, "Name and price are required", Toast.LENGTH_SHORT).show();
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceText);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid price", Toast.LENGTH_SHORT).show();
            return;
        }
        if (price < 0) {
            Toast.makeText(this, "Price cannot be negative", Toast.LENGTH_SHORT).show();
            return;
        }

        Product product = new Product(name, price, imageUrl.isEmpty() ? null : imageUrl);

        Call<Product> call = (productId == -1)
                ? ApiClient.getProductApi().createProduct(AuthSession.getAuth(), product)
                : ApiClient.getProductApi().updateProduct(AuthSession.getAuth(), productId, product);

        call.enqueue(new Callback<Product>() {
            @Override
            public void onResponse(Call<Product> c, Response<Product> r) {
                if (!r.isSuccessful()) {
                    if (r.code() == 401 || r.code() == 403 || r.code() == 405) {
                        AuthSession.logout();   // obliga a iniciar sesión otra vez
                    }
                    new AlertDialog.Builder(ProductFormActivity.this)
                            .setTitle("Error")
                            .setMessage("The operation could not be completed. Check your credentials and try again.")
                            .setPositiveButton("OK", null)
                            .show();
                    return;
                }
                Toast.makeText(ProductFormActivity.this, "Saved", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onFailure(Call<Product> c, Throwable t) {
                new AlertDialog.Builder(ProductFormActivity.this)
                        .setTitle("Error")
                        .setMessage("The operation could not be completed. Check your credentials and try again.")
                        .setPositiveButton("OK", null)
                        .show();
            }
        });
    }
}

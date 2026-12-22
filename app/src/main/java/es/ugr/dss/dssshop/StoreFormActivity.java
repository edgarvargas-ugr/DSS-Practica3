package es.ugr.dss.dssshop;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.Store;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StoreFormActivity extends AppCompatActivity {

    private EditText etName, etAddress, etLatitude, etLongitude;
    private long storeId = -1;   // -1 = tienda nueva

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_edit_store);

        if (!AuthSession.isLoggedIn()) {
            finish();
            return;
        }

        TextView title = findViewById(R.id.txtFormTitle);
        etName = findViewById(R.id.etName);
        etAddress = findViewById(R.id.etAddress);
        etLatitude = findViewById(R.id.etLatitude);
        etLongitude = findViewById(R.id.etLongitude);

        Button btnSave = findViewById(R.id.btnSave);

        storeId = getIntent().getLongExtra("id", -1);
        if (storeId != -1) {
            title.setText("EDIT STORE");
            etName.setText(getIntent().getStringExtra("name"));
            etAddress.setText(getIntent().getStringExtra("address"));
            etLatitude.setText(getIntent().getStringExtra("latitude"));
            etLongitude.setText(getIntent().getStringExtra("longitude"));
        } else {
            title.setText("NEW STORE");
        }

        btnSave.setOnClickListener(v -> save());
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void save() {
        String name = etName.getText().toString().trim();
        String address = etAddress.getText().toString().trim();

        if (name.isEmpty() || address.isEmpty()) {
            Toast.makeText(this, "Name and address are required", Toast.LENGTH_SHORT).show();
            return;
        }

        double latitude, longitude;
        try {
            latitude = Double.parseDouble(etLatitude.getText().toString().trim());
            longitude = Double.parseDouble(etLongitude.getText().toString().trim());
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid coordinates", Toast.LENGTH_SHORT).show();
            return;
        }
        if (Math.abs(latitude) > 90 || Math.abs(longitude) > 180) {
            Toast.makeText(this, "Coordinates out of range", Toast.LENGTH_SHORT).show();
            return;
        }

        Store store = new Store(name, address, latitude, longitude);

        Call<Store> call = (storeId == -1)
                ? ApiClient.getStoreApi().createStore(AuthSession.getAuth(), store)
                : ApiClient.getStoreApi().updateStore(AuthSession.getAuth(), storeId, store);

        call.enqueue(new Callback<Store>() {
            @Override
            public void onResponse(Call<Store> c, Response<Store> r) {
                if (!r.isSuccessful()) {
                    if (r.code() == 401 || r.code() == 403 || r.code() == 405) {
                        AuthSession.logout();   // obliga a iniciar sesión otra vez
                    }
                    new AlertDialog.Builder(StoreFormActivity.this)
                            .setTitle("Error")
                            .setMessage("The operation could not be completed. Check your credentials and try again.")
                            .setPositiveButton("OK", null)
                            .show();
                    return;
                }
                Toast.makeText(StoreFormActivity.this, "Saved", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onFailure(Call<Store> c, Throwable t) {
                new AlertDialog.Builder(StoreFormActivity.this)
                        .setTitle("Error")
                        .setMessage("The operation could not be completed. Check your credentials and try again.")
                        .setPositiveButton("OK", null)
                        .show();
            }
        });
    }
}

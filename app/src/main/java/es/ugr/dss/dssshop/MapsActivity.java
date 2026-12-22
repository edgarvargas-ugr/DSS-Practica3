package es.ugr.dss.dssshop;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.List;
import java.util.Locale;

import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.Store;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MapsActivity extends AppCompatActivity
        implements OnMapReadyCallback {
    private GoogleMap googleMap;
    private Marker selectedMarker;
    private Location userLocation;
    private final LatLng granada = new LatLng(37.1773, -3.5986);
    private static final int REQ_LOCATION = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);
        Button btnBack = findViewById(R.id.btnBackFromMap);
        btnBack.setOnClickListener(v -> finish());
        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;

        googleMap.setOnMarkerClickListener(marker -> {
            selectedMarker = marker;
            showDistance();
            return false;   // el mapa se centra en la tienda
        });

        googleMap.setOnInfoWindowClickListener(marker -> {
            LatLng p = marker.getPosition();
            Intent intent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("google.navigation:q=" + p.latitude + "," + p.longitude));
            intent.setPackage("com.google.android.apps.maps");
            startActivity(intent);
        });

        googleMap.moveCamera(CameraUpdateFactory
                .newLatLngZoom(granada, 14f));
        googleMap.getUiSettings().setZoomControlsEnabled(true);

        loadStores();
        enableLocation();
    }

    private void loadStores() {
        ApiClient.getStoreApi().getStores().enqueue(new Callback<List<Store>>() {
            @Override
            public void onResponse(Call<List<Store>> call, Response<List<Store>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(MapsActivity.this, "Error al cargar: " + response.code(), Toast.LENGTH_LONG).show();
                    return;
                }
                int total = response.body().size();
                Toast.makeText(MapsActivity.this,
                        total == 1 ? "1 tienda disponible" : total + " tiendas disponibles",
                        Toast.LENGTH_LONG).show();
                showStores(response.body());
            }

            @Override
            public void onFailure(Call<List<Store>> call, Throwable t) {
                Toast.makeText(MapsActivity.this, "No se pudieron cargar las tiendas", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showStores(List<Store> stores) {
        Bitmap original = BitmapFactory.decodeResource(getResources(), R.drawable.icon_store);
        Bitmap small = Bitmap.createScaledBitmap(original, 96, 96, false);

        for (Store store : stores) {
            if (store.getLatitude() == null || store.getLongitude() == null) continue;

            LatLng position = new LatLng(store.getLatitude(), store.getLongitude());
            Marker marker = googleMap.addMarker(new MarkerOptions()
                    .position(position).title(store.getName())
                    .snippet(store.getAddress())
                    .icon(BitmapDescriptorFactory.fromBitmap(small)));
            marker.setTag(store.getAddress());

            googleMap.addCircle(new CircleOptions()
                    .center(position).radius(30)
                    .strokeColor(Color.BLUE).fillColor(0x220000FF));

            // De entrada se selecciona la primera tienda
            if (selectedMarker == null) {
                selectedMarker = marker;
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(position, 14f));
                showDistance();
            }
        }
    }

    private void showDistance() {
        if (userLocation == null) {
            selectedMarker.setSnippet("Calculando distancia...");
        } else {
            LatLng p = selectedMarker.getPosition();
            float[] result = new float[1];
            Location.distanceBetween(userLocation.getLatitude(), userLocation.getLongitude(),
                    p.latitude, p.longitude, result);

            String distance = result[0] >= 1000
                    ? String.format(Locale.getDefault(), "%.1f km", result[0] / 1000)
                    : Math.round(result[0]) + " m";

            selectedMarker.setSnippet("Distancia: " + distance + " · " + selectedMarker.getTag());
        }
        selectedMarker.showInfoWindow();
    }

    @SuppressLint("MissingPermission")
    private void enableLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQ_LOCATION);
            return;
        }

        googleMap.setMyLocationEnabled(true);   // punto azul del usuario

        LocationServices.getFusedLocationProviderClient(this)
                .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(loc -> {
                    if (loc == null) return;
                    userLocation = loc;
                    if (selectedMarker != null) showDistance();
                });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_LOCATION
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            enableLocation();
        }
    }

}

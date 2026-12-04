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

import java.util.Locale;

public class MapsActivity extends AppCompatActivity
        implements OnMapReadyCallback {
    private GoogleMap googleMap;
    private Marker storeMarker;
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

        Bitmap original = BitmapFactory.decodeResource(getResources(), R.drawable.icon_store);
        Bitmap small = Bitmap.createScaledBitmap(original, 96, 96, false);

        storeMarker = googleMap.addMarker(new MarkerOptions()
                .position(granada).title("DSSShop - Granada")
                .snippet("Abre de 9 am a 2 pm")
                .icon(BitmapDescriptorFactory.fromBitmap(small)));
        storeMarker.showInfoWindow();

        googleMap.setOnInfoWindowClickListener(marker -> {
            LatLng p = marker.getPosition();
            Intent intent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("google.navigation:q=" + p.latitude + "," + p.longitude));
            intent.setPackage("com.google.android.apps.maps");
            startActivity(intent);
        });

        googleMap.addCircle(new CircleOptions()
                .center(granada).radius(30)
                .strokeColor(Color.BLUE).fillColor(0x220000FF));

        googleMap.moveCamera(CameraUpdateFactory
                .newLatLngZoom(granada, 14f));
        googleMap.getUiSettings().setZoomControlsEnabled(true);

        enableLocation();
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

                    float[] result = new float[1];
                    Location.distanceBetween(loc.getLatitude(), loc.getLongitude(),
                            granada.latitude, granada.longitude, result);

                    String distance = result[0] >= 1000
                            ? String.format(Locale.getDefault(), "%.1f km", result[0] / 1000)
                            : Math.round(result[0]) + " m";

                    storeMarker.setSnippet("Distance: " + distance + " · Tap for directions");
                    storeMarker.showInfoWindow();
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

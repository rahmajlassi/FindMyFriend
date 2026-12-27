package rahma.jlassi.findmyfriend;

import android.os.Bundle;
import android.util.Log;

import androidx.fragment.app.FragmentActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import rahma.jlassi.findmyfriend.databinding.ActivityMapsBinding;


public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private ActivityMapsBinding binding;
    private double latitude = 0.0;
    private double longitude = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMapsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Get latitude and longitude from Intent
        if (getIntent() != null) {
            try {
                String latStr = getIntent().getStringExtra("latitude");
                String lonStr = getIntent().getStringExtra("longitude");

                if (latStr != null && lonStr != null) {
                    latitude = Double.parseDouble(latStr);
                    longitude = Double.parseDouble(lonStr);
                    Log.d("MapsActivity", "Received coordinates: " + latitude + ", " + longitude);
                } else {
                    Log.e("MapsActivity", "No coordinates found in intent extras");
                }
            } catch (Exception e) {
                Log.e("MapsActivity", "Error parsing coordinates: " + e.getMessage());
            }
        }

        // Load the map
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        //  If valid coordinates are received, use them
        if (latitude != 0.0 && longitude != 0.0) {
            LatLng friendLocation = new LatLng(latitude, longitude);
            mMap.addMarker(new MarkerOptions()
                    .position(friendLocation)
                    .title("Position de votre ami"));
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(friendLocation, 15)); // zoom closer
        } else {

            LatLng defaultLocation = new LatLng(36.8065, 10.1815); // Tunis example
            mMap.addMarker(new MarkerOptions()
                    .position(defaultLocation)
                    .title("Position par défaut"));
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 10));
        }
    }
}


package com.example.campusbite;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "CampusBite";

    private ActivityResultLauncher<String> notificationPermissionLauncher;
    private ActivityResultLauncher<String[]> locationPermissionLauncher;

    private LocationManager locationManager;
    private LocationListener locationListener;

    private TextView textLocation;

    private boolean locationUpdatesActive = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            CartManager.initialize(this);

            WindowCompat.enableEdgeToEdge(getWindow());

            setContentView(R.layout.activity_main);

            registerPermissionLaunchers();

            NotificationHelper.createNotificationChannel(this);

            requestNotificationPermission();

            locationManager = (LocationManager)
                    getSystemService(LOCATION_SERVICE);

            addLocationDisplay();
            addGalleryButton();
            setupWindowInsets();
            setupFoodButtons();

            requestLocationPermission();

        } catch (Exception e) {
            Log.e(TAG, "Main activity initialization error", e);

            Toast.makeText(
                    this,
                    "Unable to start CampusBite. Please restart the app.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // Register notification and location permission launchers
    private void registerPermissionLaunchers() {

        notificationPermissionLauncher =
                registerForActivityResult(
                        new ActivityResultContracts.RequestPermission(),
                        isGranted -> {

                            if (isGranted) {
                                Toast.makeText(
                                        this,
                                        "Notifications enabled!",
                                        Toast.LENGTH_SHORT
                                ).show();
                            } else {
                                Toast.makeText(
                                        this,
                                        "Notifications are disabled. You can enable them in Settings.",
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        }
                );

        locationPermissionLauncher =
                registerForActivityResult(
                        new ActivityResultContracts.RequestMultiplePermissions(),
                        permissions -> {

                            boolean locationGranted =
                                    Boolean.TRUE.equals(
                                            permissions.get(
                                                    Manifest.permission.ACCESS_FINE_LOCATION
                                            )
                                    ) ||
                                            Boolean.TRUE.equals(
                                                    permissions.get(
                                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                                    )
                                            );

                            if (locationGranted) {
                                getCurrentLocation();
                            } else {
                                stopLocationUpdates();

                                if (textLocation != null) {
                                    textLocation.setText(
                                            "Location permission denied. Enable it in Settings if needed."
                                    );
                                }

                                Toast.makeText(
                                        this,
                                        "Location permission was not granted.",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        }
                );
    }

    // Configure system bar spacing
    private void setupWindowInsets() {

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );
    }

    // Add food ordering button functionality
    private void setupFoodButtons() {

        Button buttonBurger =
                findViewById(R.id.buttonOrderBurger);

        Button buttonPizza =
                findViewById(R.id.buttonOrderPizza);

        Button buttonViewCart =
                findViewById(R.id.buttonViewCart);

        buttonBurger.setOnClickListener(v -> {

            try {
                CartManager.addItem("Classic Veg Burger");

                int quantity =
                        CartManager.getQuantity("Classic Veg Burger");

                Toast.makeText(
                        this,
                        "Burger added! Quantity: " + quantity,
                        Toast.LENGTH_SHORT
                ).show();

            } catch (Exception e) {
                Log.e(TAG, "Burger addition error", e);

                Toast.makeText(
                        this,
                        "Unable to add burger. Please try again.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        buttonPizza.setOnClickListener(v -> {

            try {
                CartManager.addItem("Cheese Pizza");

                int quantity =
                        CartManager.getQuantity("Cheese Pizza");

                Toast.makeText(
                        this,
                        "Pizza added! Quantity: " + quantity,
                        Toast.LENGTH_SHORT
                ).show();

            } catch (Exception e) {
                Log.e(TAG, "Pizza addition error", e);

                Toast.makeText(
                        this,
                        "Unable to add pizza. Please try again.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        buttonViewCart.setOnClickListener(v -> {

            try {
                Intent intent = new Intent(
                        MainActivity.this,
                        CartActivity.class
                );

                startActivity(intent);

            } catch (Exception e) {
                Log.e(TAG, "Unable to open cart", e);

                Toast.makeText(
                        this,
                        "Unable to open your cart.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    // Add gallery button dynamically
    private void addGalleryButton() {

        android.widget.ScrollView scrollView =
                findViewById(R.id.main);

        if (scrollView == null ||
                !(scrollView.getChildAt(0) instanceof LinearLayout)) {

            Log.e(TAG, "Main layout unavailable for gallery button");
            return;
        }

        LinearLayout mainLayout =
                (LinearLayout) scrollView.getChildAt(0);

        Button buttonOpenGallery = new Button(this);

        buttonOpenGallery.setText("Open Image Gallery");

        buttonOpenGallery.setOnClickListener(v -> {

            try {
                Intent intent = new Intent(
                        MainActivity.this,
                        ImageActivity.class
                );

                startActivity(intent);

            } catch (Exception e) {
                Log.e(TAG, "Gallery opening error", e);

                Toast.makeText(
                        this,
                        "Unable to open image gallery.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        mainLayout.addView(
                buttonOpenGallery,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                )
        );
    }

    // Add location display to the home screen
    private void addLocationDisplay() {

        android.widget.ScrollView scrollView =
                findViewById(R.id.main);

        if (scrollView == null ||
                !(scrollView.getChildAt(0) instanceof LinearLayout)) {

            Log.e(TAG, "Main layout unavailable for location display");
            return;
        }

        LinearLayout mainLayout =
                (LinearLayout) scrollView.getChildAt(0);

        textLocation = new TextView(this);

        textLocation.setText(
                "Campus location: Waiting for permission..."
        );

        textLocation.setTextSize(13);
        textLocation.setTextColor(0xFF6549A5);
        textLocation.setPadding(0, 12, 0, 12);

        mainLayout.addView(
                textLocation,
                0,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                )
        );
    }

    // Request notification permission
    private void requestNotificationPermission() {

        if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED) {

            notificationPermissionLauncher.launch(
                    Manifest.permission.POST_NOTIFICATIONS
            );
        }
    }

    // Request location permissions
    private void requestLocationPermission() {

        boolean fineGranted =
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;

        boolean coarseGranted =
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;

        if (fineGranted || coarseGranted) {
            getCurrentLocation();
        } else {
            locationPermissionLauncher.launch(
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    }
            );
        }
    }

    // Check whether location permission is available
    private boolean hasLocationPermission() {

        boolean fineGranted =
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;

        boolean coarseGranted =
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;

        return fineGranted || coarseGranted;
    }

    // Get current location
    private void getCurrentLocation() {

        if (textLocation == null) {
            return;
        }

        if (locationManager == null) {
            textLocation.setText("Location service unavailable.");
            return;
        }

        if (!hasLocationPermission()) {
            textLocation.setText("Location permission not available.");
            return;
        }

        try {
            boolean fineGranted =
                    ContextCompat.checkSelfPermission(
                            this,
                            Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED;

            String provider = null;

            // Prefer GPS when fine location is available
            if (fineGranted &&
                    locationManager.isProviderEnabled(
                            LocationManager.GPS_PROVIDER
                    )) {

                provider = LocationManager.GPS_PROVIDER;

            } else if (locationManager.isProviderEnabled(
                    LocationManager.NETWORK_PROVIDER
            )) {

                provider = LocationManager.NETWORK_PROVIDER;
            }

            if (provider == null) {
                stopLocationUpdates();

                textLocation.setText(
                        "Please enable device location services."
                );

                return;
            }

            textLocation.setText("Finding your current location...");

            // Display previously recorded location if available
            Location lastLocation =
                    locationManager.getLastKnownLocation(provider);

            if (lastLocation != null) {
                displayLocation(lastLocation);
            }

            // Remove any previous location listener
            stopLocationUpdates();

            locationListener = new LocationListener() {

                @Override
                public void onLocationChanged(Location location) {

                    if (location != null) {
                        displayLocation(location);
                        stopLocationUpdates();
                    }
                }
            };

            // Request fresh location updates
            locationManager.requestLocationUpdates(
                    provider,
                    1000,
                    0,
                    locationListener
            );

            locationUpdatesActive = true;

        } catch (SecurityException e) {

            Log.e(TAG, "Location permission security error", e);

            textLocation.setText(
                    "Location permission error. Please check Settings."
            );

        } catch (IllegalArgumentException e) {

            Log.e(TAG, "Invalid location provider", e);

            textLocation.setText(
                    "Location provider is unavailable."
            );

        } catch (Exception e) {

            Log.e(TAG, "Location retrieval error", e);

            textLocation.setText(
                    "Unable to retrieve location. Please try again."
            );
        }
    }

    // Display coordinates
    private void displayLocation(Location location) {

        if (location == null || textLocation == null) {
            return;
        }

        double latitude = location.getLatitude();
        double longitude = location.getLongitude();

        textLocation.setText(
                "Your Location\n" +
                        "Latitude: " + latitude + "\n" +
                        "Longitude: " + longitude
        );

        Log.d(
                TAG,
                "Location received: " + latitude + ", " + longitude
        );
    }

    // Stop location updates and release listener
    private void stopLocationUpdates() {

        if (locationManager != null &&
                locationListener != null) {

            try {
                locationManager.removeUpdates(locationListener);

            } catch (SecurityException e) {
                Log.e(TAG, "Unable to stop location updates", e);
            } catch (Exception e) {
                Log.e(TAG, "Location cleanup error", e);
            }

            locationListener = null;
        }

        locationUpdatesActive = false;
    }

    @Override
    protected void onStop() {
        super.onStop();

        stopLocationUpdates();
    }

    @Override
    protected void onDestroy() {
        stopLocationUpdates();
        super.onDestroy();
    }
}

package com.simpleMap.hubertN;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.transition.AutoTransition;
import androidx.transition.TransitionManager;

import com.google.android.material.navigationrail.NavigationRailView;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.CustomZoomButtonsController;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.gridlines.LatLonGridlineOverlay2;

import java.util.List;

public class MainActivity extends AppCompatActivity implements LocationListener {
    private static final String TAG = "MainActivity__DevHN";
    private static final int MY_PERMISSION_ACCESS_FINE_LOCATION = 1;
    protected boolean wyswietlSiatke = false;
    private LatLonGridlineOverlay2 gridlineOverlay;
    private MapView mapView;
    private NavigationRailView navigationRail;
    private ImageButton railExpandButton;
    private boolean railExpanded = false;
    private SwipeRefreshLayout swipeLayout;
    private TextView zrodlo;
    private TextView koordynaty;
    private TextView internet_textView;
    private TextView gps_textView;
    private LocationManager locationManager;
    private Location lastReceivedLocation;
    private String currentProvider = null;
    private int nrPomiaru = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getApplicationContext().getSharedPreferences(getApplicationContext().getPackageName() + "_preferences", Context.MODE_PRIVATE);
        Configuration.getInstance().load(getApplicationContext(), prefs);

        setContentView(R.layout.activity_main);
        setSupportActionBar(findViewById(R.id.toolbar_main));

        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        initMapView();
        initNavigationRail();
        initRefreshing();
    }

    private void initMapView() {
        mapView = findViewById(R.id.mapView);
        mapView.setTileSource(TileSourceFactory.MAPNIK);

        mapView.getZoomController().setVisibility(CustomZoomButtonsController.Visibility.NEVER);
        mapView.setMultiTouchControls(true);
        mapView.setVerticalMapRepetitionEnabled(false);
        mapView.setHorizontalMapRepetitionEnabled(false);

        IMapController mapController = mapView.getController();
        mapController.setZoom(8.0);
        GeoPoint startPoint = new GeoPoint(52.0, 19.0);
        mapController.setCenter(startPoint);
    }

    private void initNavigationRail() {
        navigationRail = findViewById(R.id.navigation_rail_main);
        View header = navigationRail.getHeaderView();
        if (header != null) {
            railExpandButton = header.findViewById(R.id.button_expand_rail_main);
            railExpandButton.setOnClickListener(v -> toggleNavigationRail());
        }

        navigationRail.setSelectedItemId(R.id.nav_map);
        navigationRail.collapse();
        railExpanded = false;

        navigationRail.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_map) {
                return true;
            } else if (id == R.id.nav_weather) {
                startActivity(new Intent(this, WeatherActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_saved) {
                startActivity(new Intent(this, SavedActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_settings) {
                try {
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    intent.setData(Uri.parse("package:" + getPackageName()));
                    startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(this, "Nie udało się otworzyć ustawień.", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Błąd ustawień", e);
                }
                return true;
            }
            return false;
        });
    }

    private void toggleNavigationRail() {
        LinearLayout root = findViewById(R.id.layout_main);
        TransitionManager.beginDelayedTransition(root, new AutoTransition());
        if (railExpanded) {
            navigationRail.collapse();
            railExpanded = false;
        } else {
            navigationRail.expand();
            railExpanded = true;
        }
    }

    private void initRefreshing() {
        swipeLayout = findViewById(R.id.swipeRefreshLayout);

        zrodlo = findViewById(R.id.zrodlo);
        koordynaty = findViewById(R.id.koordynaty);

        internet_textView = findViewById(R.id.internet);
        gps_textView = findViewById(R.id.gps);

        swipeLayout.setColorSchemeColors(ContextCompat.getColor(this, R.color.toolbar_main));
        swipeLayout.setOnRefreshListener(() -> {
            updateGpsStatus();
            updateProviderStatus();
            updateLocationStatus();
            startLocationUpdates();
            updateInternetStatus();
            swipeLayout.setRefreshing(false);
        });

        updateInternetStatus();
        updateGpsStatus();
        updateProviderStatus();
        updateLocationStatus();
        startLocationUpdates();
    }

    @SuppressLint("SetTextI18n")
    private void updateProviderStatus() {
        boolean fineGranted = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        boolean coarseGranted = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;

        if (!fineGranted && !coarseGranted) {
            requestPermissions(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            }, MY_PERMISSION_ACCESS_FINE_LOCATION);
            return;
        }

        currentProvider = null;
        List<String> enabledProviders = locationManager.getProviders(true);

        if (android.os.Build.VERSION.SDK_INT >= 31 && enabledProviders.contains(LocationManager.FUSED_PROVIDER)) {
            currentProvider = LocationManager.FUSED_PROVIDER;
        } else if (fineGranted && enabledProviders.contains(LocationManager.GPS_PROVIDER)) {
            currentProvider = LocationManager.GPS_PROVIDER;
        } else if (enabledProviders.contains(LocationManager.NETWORK_PROVIDER)) {
            currentProvider = LocationManager.NETWORK_PROVIDER;
        }

        if (currentProvider != null) {
            zrodlo.setText("Źródło: " + currentProvider);
            zrodlo.setTextColor(ContextCompat.getColor(this, R.color.polaczenie_wykryto));
            Log.d(TAG, "Wybrany provider: " + currentProvider);
        } else {
            zrodlo.setText("Źródło: brak dostępnego dostawcy");
            zrodlo.setTextColor(ContextCompat.getColor(this, R.color.brak_blad_wykrycia));
            Log.d(TAG, "Nie znaleziono dostępnego dostawcy lokalizacji");
        }
    }

    @SuppressLint("SetTextI18n")
    private void updateLocationStatus() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            }, MY_PERMISSION_ACCESS_FINE_LOCATION);
            return;
        }

        if (currentProvider == null) {
            zrodlo.setText("Źródło: brak dostawcy");
            zrodlo.setTextColor(ContextCompat.getColor(this, R.color.brak_blad_wykrycia));
            koordynaty.setText("Koordynaty: brak danych lokalizacyjnych");
            koordynaty.setTextColor(ContextCompat.getColor(this, R.color.brak_blad_wykrycia));
            return;
        }

        lastReceivedLocation = locationManager.getLastKnownLocation(currentProvider);

        if (lastReceivedLocation != null) {
            zrodlo.setText("Źródło: " + currentProvider);
            zrodlo.setTextColor(ContextCompat.getColor(this, R.color.polaczenie_wykryto));
            koordynaty.setText("Koordynaty: " + lastReceivedLocation.getLatitude() + ", " + lastReceivedLocation.getLongitude());
            koordynaty.setTextColor(ContextCompat.getColor(this, R.color.polaczenie_wykryto));
        } else {
            koordynaty.setText("Koordynaty: oczekiwanie na dane...");
            koordynaty.setTextColor(ContextCompat.getColor(this, R.color.nieznane_niewykryto));
        }
    }

    @SuppressLint("SetTextI18n")
    private void updateGpsStatus() {
        if (locationManager == null) {
            gps_textView.setText("Łączność GPS: błąd wykrywania");
            gps_textView.setTextColor(ContextCompat.getColor(this, R.color.brak_blad_wykrycia));
            return;
        }

        boolean gpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        if (gpsEnabled) {
            gps_textView.setText("Łączność GPS: włączony");
            gps_textView.setTextColor(ContextCompat.getColor(this, R.color.polaczenie_wykryto));
        } else {
            gps_textView.setText("Łączność GPS: wyłączony");
            gps_textView.setTextColor(ContextCompat.getColor(this, R.color.brak_blad_wykrycia));
        }
    }

    @SuppressLint("SetTextI18n")
    private void updateInternetStatus() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);

        if (cm == null) {
            internet_textView.setText("Łączność internetu: błąd w wykryciu");
            internet_textView.setTextColor(ContextCompat.getColor(this, R.color.brak_blad_wykrycia));
            return;
        }

        Network network = cm.getActiveNetwork();

        if (network == null) {
            internet_textView.setText("Łączność internetu: brak połączenia");
            internet_textView.setTextColor(ContextCompat.getColor(this, R.color.brak_blad_wykrycia));
            return;
        }

        NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);

        if (capabilities == null) {
            internet_textView.setText("Łączność internetu: nie można odczytać stanu sieci");
            internet_textView.setTextColor(ContextCompat.getColor(this, R.color.brak_blad_wykrycia));
            return;
        }

        boolean hasInternet = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        boolean isValidated = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);

        String networkType = "nieznana sieć";

        if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
            networkType = "Wi-Fi";
        } else if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
            networkType = "dane komórkowe";
        } else if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) {
            networkType = "Ethernet";
        }

        if (isValidated) {
            internet_textView.setText("Łączność internetu: połączono (" + networkType + ")");
            internet_textView.setTextColor(ContextCompat.getColor(this, R.color.polaczenie_wykryto));
        } else if (hasInternet) {
            internet_textView.setText("Łączność internetu: dostępny, brak potwierdzonej sieci");
            internet_textView.setTextColor(ContextCompat.getColor(this, R.color.brak_blad_wykrycia));
        } else {
            internet_textView.setText("Łączność internetu: połączono, brak dostępu do Internetu");
            internet_textView.setTextColor(ContextCompat.getColor(this, R.color.nieznane_niewykryto));
        }
    }

    @SuppressLint("MissingPermission")
    private void startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            }, MY_PERMISSION_ACCESS_FINE_LOCATION);
            return;
        }

        updateProviderStatus();

        if (currentProvider == null) return;
        try {
            locationManager.removeUpdates(this);
            locationManager.requestLocationUpdates(currentProvider, 500, 0.5f, this);
            Log.d(TAG, "Uruchomiono aktualizowanie lokalizacji: " + currentProvider);
        } catch (SecurityException e) {
            Log.e(TAG, "Brak uprawnień do lokalizacji", e);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_main_share) {
            Log.i(TAG, "Przejście do udostępniania.");
            if (lastReceivedLocation == null) {
                Toast.makeText(this, "Brak lokalizacji do udostępnienia.", Toast.LENGTH_SHORT).show();
                return true;
            }

            try {
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_TEXT,
                        "Moja lokalizacja:\n\n"
                                + "Źródło: " + lastReceivedLocation.getProvider() + "\n"
                                + "Szerokość geograficzna: " + lastReceivedLocation.getLatitude() + "\n"
                                + "Długość geograficzna: " + lastReceivedLocation.getLongitude() + "\n\n"
                                + "Mapy:\n" + "https://www.google.com/maps?q="
                                + lastReceivedLocation.getLatitude() + "," + lastReceivedLocation.getLongitude());

                startActivity(Intent.createChooser(intent, "Udostępnij lokalizację"));
                Log.i(TAG, "Poprawne otwarcie udostępniania.");
            } catch (Exception e) {
                Toast.makeText(this, "Nie udało się udostępnić lokalizacji.", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Błąd udostępniania", e);
            }
            return true;
        } else if (id == R.id.menu_main_settings) {
            Log.i(TAG, "Przejście do ustawień lokalizacji.");
            try {
                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                startActivity(intent);
                Log.i(TAG, "Poprawne przejście do ustawień lokalizacji.");
            } catch (Exception e) {
                Toast.makeText(this, "Nie udało się otworzyć ustawień lokalizacji.", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Błąd w przejściu do ustawień lokalizacji.", e);
            }
            return true;
        } else if (id == R.id.menu_main_archival) {
            return true;
        } else if (id == R.id.menu_main_grid_lines) {
            wyswietlSiatke = !wyswietlSiatke;
            if (wyswietlSiatke) {
                gridlineOverlay = new LatLonGridlineOverlay2();
                gridlineOverlay.setMultiplier(2.0f);
                mapView.getOverlays().add(gridlineOverlay);
            } else {
                if (gridlineOverlay != null) {
                    mapView.getOverlays().remove(gridlineOverlay);
                    gridlineOverlay = null;
                }
            }
            mapView.invalidate();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mapView != null) mapView.onResume();
        updateGpsStatus();
        updateProviderStatus();
        updateLocationStatus();
        startLocationUpdates();
    }

    @Override
    protected void onPause() {
        if (locationManager != null) locationManager.removeUpdates(this);
        if (mapView != null) mapView.onPause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (mapView != null) {
            mapView.onDetach();
            mapView = null;
        }
        super.onDestroy();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == MY_PERMISSION_ACCESS_FINE_LOCATION) {
            boolean fineGranted = false;
            boolean coarseGranted = false;

            for (int i = 0; i < permissions.length; i++) {
                if (grantResults[i] == PackageManager.PERMISSION_GRANTED) {
                    if (permissions[i].equals(Manifest.permission.ACCESS_FINE_LOCATION)) {
                        fineGranted = true;
                    }
                    if (permissions[i].equals(Manifest.permission.ACCESS_COARSE_LOCATION)) {
                        coarseGranted = true;
                    }
                }
            }
            if (fineGranted) {
                Log.d(TAG, "Permissions ACCESS_FINE_LOCATION was granted");
                Toast.makeText(this, "Permissions ACCESS_FINE_LOCATION was granted", Toast.LENGTH_SHORT).show();
            } else if (coarseGranted) {
                Log.d(TAG, "Permissions ACCESS_COARSE_LOCATION was granted");
                Toast.makeText(this, "Permissions ACCESS_COARSE_LOCATION was granted", Toast.LENGTH_SHORT).show();
            } else {
                Log.d(TAG, "Permission ACCESS_FINE_LOCATION denied");
                Toast.makeText(this, "Permission ACCESS_FINE_LOCATION denied", Toast.LENGTH_SHORT).show();
                return;
            }
            updateProviderStatus();
            updateLocationStatus();
            updateGpsStatus();
            startLocationUpdates();
        } else {
            Log.d(TAG, "Another permissions");
        }
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onLocationChanged(@NonNull Location location) {
        if (lastReceivedLocation == null || location.getTime() >= lastReceivedLocation.getTime()) {
            lastReceivedLocation = location;
            zrodlo.setText("Źródło: " + location.getProvider());
            zrodlo.setTextColor(ContextCompat.getColor(this, R.color.polaczenie_wykryto));
            koordynaty.setText("Koordynaty: " + lastReceivedLocation.getLatitude() + ", " + lastReceivedLocation.getLongitude());
            koordynaty.setTextColor(ContextCompat.getColor(this, R.color.polaczenie_wykryto));
            nrPomiaru++;
            Log.d(TAG, nrPomiaru + " pomiar: " + location.getProvider() + " " + location.getLongitude() + " " + location.getLatitude());
        }
    }

    @Override
    public void onProviderEnabled(@NonNull String provider) {
        updateGpsStatus();
        updateProviderStatus();
        updateLocationStatus();
        startLocationUpdates();
    }

    @Override
    public void onProviderDisabled(@NonNull String provider) {
        updateGpsStatus();
        updateProviderStatus();
        updateLocationStatus();
        startLocationUpdates();
    }

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) { }
}
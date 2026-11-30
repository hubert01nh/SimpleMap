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
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.transition.AutoTransition;
import androidx.transition.TransitionManager;

import com.google.android.material.navigationrail.NavigationRailView;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.events.MapListener;
import org.osmdroid.events.ScrollEvent;
import org.osmdroid.events.ZoomEvent;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.CustomZoomButtonsController;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.gridlines.LatLonGridlineOverlay2;

import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements LocationListener {
    private static final String TAG = "MainActivity__DevHN";
    private static final int LOCATION_PERMISSION_CODE = 1;
    private boolean fineGranted = false;
    private boolean coarseGranted = false;
    private boolean askedForPermissions = false;
    protected boolean wyswietlSiatke = false;
    private LatLonGridlineOverlay2 gridlineOverlay;
    IMapController mapController;
    private MapView mapView;
    private Marker marker;
    private NavigationRailView navigationRail;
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
        initLocationRequests();

        Log.d(TAG, "onCreate(), fineGranted: " + fineGranted + ", coarseGranted: " + coarseGranted);
    }

    private void initMapView() {
        mapView = findViewById(R.id.mapView);
        mapView.setTileSource(TileSourceFactory.MAPNIK);

        mapView.getZoomController().setVisibility(CustomZoomButtonsController.Visibility.NEVER);
        mapView.setMultiTouchControls(true);
        mapView.setVerticalMapRepetitionEnabled(false);
        mapView.setHorizontalMapRepetitionEnabled(false);

        mapController = mapView.getController();
        mapController.setZoom(8.0);
        GeoPoint startPoint = new GeoPoint(52.0, 19.0);
        mapController.setCenter(startPoint);
        mapController.animateTo(startPoint);

        mapView.addMapListener(new MapListener() {
            @Override
            public boolean onScroll(ScrollEvent event) {
                // Log.i(TAG,"mapa - onScroll()");
                return false;
            }

            @Override
            public boolean onZoom(ZoomEvent event) {
                // Log.i(TAG,"mapa - onZoom()");
                return false;
            }
        });

        marker = new Marker(mapView);
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marker.setIcon(AppCompatResources.getDrawable(this, R.drawable.ic_map_marker_red));
        marker.setTitle("Moja pozycja");
        marker.setVisible(false);
        mapView.getOverlays().add(marker);
    }

    private void initNavigationRail() {
        navigationRail = findViewById(R.id.navigation_rail_main);
        View header = navigationRail.getHeaderView();
        if (header != null) {
            ImageButton railExpandButton = header.findViewById(R.id.button_expand_rail_main);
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
            initLocationRequests();
            swipeLayout.setRefreshing(false);
        });
    }

    @SuppressLint("SetTextI18n")
    private void updateProvider() {
        if (locationManager == null) {
            Log.d(TAG, "updateProvider(), locationManager = null, return");
            return;
        }

        fineGranted = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        coarseGranted = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;

        Log.d(TAG, "sprawdzanie uprawnień, updateProvider()");
        if (!fineGranted && !coarseGranted && !askedForPermissions) {
            try {
                Log.d(TAG, "Pytam o uprawnienia, updateProvider()");
                requestPermissions(new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                }, LOCATION_PERMISSION_CODE);
            } finally {
                askedForPermissions = true;
            }
            return;
        }

        currentProvider = null;
        Log.d(TAG, "currentProvider ustawiony na null, updateProvider()");
        List<String> enabledProviders = locationManager.getProviders(true);
        Log.v(TAG, "Odebrani dostępni providerzy: " + enabledProviders);

        if (android.os.Build.VERSION.SDK_INT >= 31 && enabledProviders.contains(LocationManager.FUSED_PROVIDER)) {
            currentProvider = LocationManager.FUSED_PROVIDER;
        } else if (fineGranted && enabledProviders.contains(LocationManager.GPS_PROVIDER)) {
            currentProvider = LocationManager.GPS_PROVIDER;
        } else if (enabledProviders.contains(LocationManager.NETWORK_PROVIDER)) {
            currentProvider = LocationManager.NETWORK_PROVIDER;
        }

        Log.d(TAG, "stan currentProvider: " + currentProvider);
        if (currentProvider != null) {
            zrodlo.setText("Źródło: " + currentProvider);
            zrodlo.setTextColor(ContextCompat.getColor(this, R.color.polaczenie_wykryto));
        } else {
            zrodlo.setText("Źródło: brak dostępnego dostawcy");
            zrodlo.setTextColor(ContextCompat.getColor(this, R.color.brak_blad_wykrycia));
        }
    }

    @SuppressLint("SetTextI18n")
    private void updateCoordinates() {
        if (locationManager == null) {
            Log.d(TAG, "updateCoordinates(), locationManager = null, return");
            return;
        }

        fineGranted = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        coarseGranted = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        Log.d(TAG, "sprawdzanie uprawnień, updateCoordinates()");
        if (!fineGranted && !coarseGranted && !askedForPermissions) {
            try {
                Log.d(TAG, "Pytam o uprawnienia, updateCoordinates()");
                requestPermissions(new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                }, LOCATION_PERMISSION_CODE);
            } finally {
                askedForPermissions = true;
            }
            return;
        }

        if (currentProvider == null || !locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            lastReceivedLocation = null;
            updateMapMarker("hide");
            koordynaty.setText("Koordynaty: brak danych lokalizacyjnych");
            koordynaty.setTextColor(ContextCompat.getColor(this, R.color.brak_blad_wykrycia));
            return;
        }

        Location knownLocation = locationManager.getLastKnownLocation(currentProvider);
        if (knownLocation != null &&
                (
                    lastReceivedLocation == null || knownLocation.getTime() >= lastReceivedLocation.getTime()
                )
        ) lastReceivedLocation = knownLocation;

        Log.d(TAG, "currentProvider = " + currentProvider + ", updateCoordinates()");
        Log.d(TAG, "knownLocation = " + knownLocation + ", updateCoordinates()");
        Log.d(TAG, "Odebrano lokalizację w updateCoordinates(), lastReceivedLocation zostało podmienione: " + (lastReceivedLocation == knownLocation));

        if (lastReceivedLocation != null) {
            Log.d(TAG, "lastReceivedLocation = " + lastReceivedLocation + ", updateCoordinates()");
            updateMapMarker("show");
            koordynaty.setText("Koordynaty: "
                    + String.format(Locale.US, "%.4f", lastReceivedLocation.getLatitude()) + ", "
                    + String.format(Locale.US, "%.4f", lastReceivedLocation.getLongitude()));
            koordynaty.setTextColor(ContextCompat.getColor(this, R.color.polaczenie_wykryto));
        } else {
            Log.d(TAG, "lastReceivedLocation = " + lastReceivedLocation + ", updateCoordinates()");
            updateMapMarker("hide");
            koordynaty.setText("Koordynaty: brak danych lokalizacyjnych");
            koordynaty.setTextColor(ContextCompat.getColor(this, R.color.brak_blad_wykrycia));
        }
    }

    @SuppressLint("SetTextI18n")
    private void updateGps() {
        if (locationManager == null) {
            Log.d(TAG, "locationManager = null, updateGps()");
            gps_textView.setText("Łączność GPS: brak usługi");
            gps_textView.setTextColor(ContextCompat.getColor(this, R.color.brak_blad_wykrycia));
            return;
        }

        boolean gpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        if (gpsEnabled) {
            Log.d(TAG, "locationManager providerEnabled, updateGps()");
            gps_textView.setText("Łączność GPS: odebrano źródło lokalizacji");
            gps_textView.setTextColor(ContextCompat.getColor(this, R.color.polaczenie_wykryto));
        } else {
            Log.d(TAG, "locationManager providerDisabled, updateGps()");
            gps_textView.setText("Łączność GPS: wyłączony");
            gps_textView.setTextColor(ContextCompat.getColor(this, R.color.brak_blad_wykrycia));
        }
    }

    @SuppressLint("SetTextI18n")
    private void updateInternet() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) {
            Log.d(TAG, "ConnectivityManager = null, updateInternet()");
            internet_textView.setText("Łączność internetu: brak usługi");
            internet_textView.setTextColor(ContextCompat.getColor(this, R.color.brak_blad_wykrycia));
            return;
        }

        Network network = cm.getActiveNetwork();
        if (network == null) {
            Log.d(TAG, "getActiveNetwork() = null, updateInternet()");
            internet_textView.setText("Łączność internetu: brak aktywnego połączenia");
            internet_textView.setTextColor(ContextCompat.getColor(this, R.color.brak_blad_wykrycia));
            return;
        }

        NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);
        if (capabilities == null) {
            Log.d(TAG, "getActiveNetwork() = null, updateInternet()");
            internet_textView.setText("Łączność internetu: brak możliwości odebrania stanu sieci");
            internet_textView.setTextColor(ContextCompat.getColor(this, R.color.brak_blad_wykrycia));
            return;
        }

        boolean hasInternet = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        boolean isValidated = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
        String siec = "nieznana sieć";

        if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
            siec = "Wi-Fi";
        } else if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
            siec = "dane komórkowe";
        } else if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) {
            siec = "Ethernet";
        }

        if (isValidated) {
            Log.d(TAG, "hasCapability VALIDATED, updateInternet()");
            internet_textView.setText("Łączność internetu: połączono (" + siec + ")");
            internet_textView.setTextColor(ContextCompat.getColor(this, R.color.polaczenie_wykryto));
        } else if (hasInternet) {
            Log.d(TAG, "hasCapability INTERNET, updateInternet()");
            internet_textView.setText("Łączność internetu: brak potwierdzonej sieci");
            internet_textView.setTextColor(ContextCompat.getColor(this, R.color.brak_blad_wykrycia));
        } else {
            Log.d(TAG, "hasCapability BRAK, updateInternet()");
            internet_textView.setText("Łączność internetu: brak dostępu do Internetu");
            internet_textView.setTextColor(ContextCompat.getColor(this, R.color.nieznane_niewykryto));
        }
    }

    @SuppressLint("MissingPermission")
    private void initLocationRequests() {
        fineGranted = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        coarseGranted = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;

        Log.d(TAG, "sprawdzanie uprawnień, initLocationRequests()");
        if (!fineGranted && !coarseGranted && !askedForPermissions) {
            Log.d(TAG, "Pytam o uprawnienia, initLocationRequests()");
            try {
                requestPermissions(new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                }, LOCATION_PERMISSION_CODE);
            } finally {
                askedForPermissions = true;
            }
            return;
        }

        updateInternet();
        updateGps();
        updateProvider();
        updateCoordinates();

        try {
            if (currentProvider != null) {
                locationManager.removeUpdates(this);
                locationManager.requestLocationUpdates(currentProvider, 500, 0.5f, this);
                Log.d(TAG, "Uruchomiono aktualizowanie lokalizacji, initLocationRequests(): " + currentProvider);
            } else {
                Log.d(TAG, "Nie uruchomiono aktualizowania lokalizacji, currentProvider: " + currentProvider + ", initLocationRequests()");
            }
        } catch (SecurityException e) {
            Log.e(TAG, "Brak uprawnień, nie uruchomiono aktualizowania lokalizacji, initLocationRequests()", e);
        }
    }

    private void updateMapMarker(String action) {
        if (marker == null) return;

        if ("hide".equals(action)) {
            marker.setVisible(false);
            mapView.invalidate();
            return;
        }

        if ("show".equals(action)) {
            if (lastReceivedLocation == null) {
                marker.setVisible(false);
                mapView.invalidate();
                return;
            }

            GeoPoint position = new GeoPoint(lastReceivedLocation.getLatitude(), lastReceivedLocation.getLongitude());
            marker.setPosition(position);
            marker.setVisible(true);
            mapController.animateTo(position);
            mapView.invalidate();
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
        } else if (id == R.id.menu_main_save_coordinates) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume(), fineGranted: " + fineGranted + ", coarseGranted: " + coarseGranted);
        if (mapView != null) mapView.onResume();
        initLocationRequests();
    }

    @Override
    protected void onPause() {
        Log.d(TAG, "onPause(), fineGranted: " + fineGranted + ", coarseGranted: " + coarseGranted);
        if (locationManager != null) locationManager.removeUpdates(this);
        if (mapView != null) mapView.onPause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        Log.d(TAG, "onDestroy(), fineGranted: " + fineGranted + ", coarseGranted: " + coarseGranted);
        if (mapView != null) {
            mapView.onDetach();
            mapView = null;
        }
        super.onDestroy();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode != LOCATION_PERMISSION_CODE) {
            Log.d(TAG, "Nie chodzi o uprawnienia lokalizacji, @onRequestPermissionsResult()");
            return;
        }

        fineGranted = false;
        coarseGranted = false;
        Log.d(TAG, "Pytam o nadanie uprawnienia do lokalizacji, @onRequestPermissionsResult()");
        for (int i = 0; i < permissions.length && i < grantResults.length; i++) {
            if (grantResults[i] == PackageManager.PERMISSION_GRANTED) {
                if (permissions[i].equals(Manifest.permission.ACCESS_FINE_LOCATION)) {
                    fineGranted = true;
                }
                if (permissions[i].equals(Manifest.permission.ACCESS_COARSE_LOCATION)) {
                    coarseGranted = true;
                }
            }
        }
        askedForPermissions = true;

        if (fineGranted) {
            Log.d(TAG, "Przyznano uprawnienie ACCESS_FINE_LOCATION");
            Toast.makeText(this, "Przyznano uprawnienie do dokładnej lokalizacji", Toast.LENGTH_SHORT).show();
        } else if (coarseGranted) {
            Log.d(TAG, "Przyznano uprawnienie ACCESS_COARSE_LOCATION");
            Toast.makeText(this, "Przyznano uprawnienie do przybliżonej lokalizacji", Toast.LENGTH_SHORT).show();
        } else {
            lastReceivedLocation = null;
            updateMapMarker("hide");
            Log.d(TAG, "Odrzucono oba uprawnienia ACCESS_FINE_LOCATION i ACCESS_COARSE_LOCATION");
            Toast.makeText(this, "Odrzucono uprawnienia do pobierania lokalizacji", Toast.LENGTH_SHORT).show();
            return;
        }

        initLocationRequests();
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onLocationChanged(@NonNull Location location) {
        if (lastReceivedLocation == null || location.getTime() >= lastReceivedLocation.getTime()) {
            lastReceivedLocation = location;
            updateMapMarker("show");

            initLocationRequests();
            nrPomiaru++;
            Log.i(TAG, nrPomiaru + " pomiar: " + location.getProvider() + " " + lastReceivedLocation.getLongitude() + " " + lastReceivedLocation.getLatitude());
        }
    }

    @Override
    public void onProviderEnabled(@NonNull String provider) {
        initLocationRequests();
    }

    @Override
    public void onProviderDisabled(@NonNull String provider) {
        initLocationRequests();
    }

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) { }
}
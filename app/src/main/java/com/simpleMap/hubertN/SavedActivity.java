package com.simpleMap.hubertN;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.transition.AutoTransition;
import androidx.transition.TransitionManager;

import com.google.android.material.navigationrail.NavigationRailView;
import com.simpleMap.hubertN.savedLogic.SavedDatabase;
import com.simpleMap.hubertN.savedLogic.SavedLocationAdapter;
import com.simpleMap.hubertN.savedLogic.SavedLocationDao;
import com.simpleMap.hubertN.savedLogic.SavedLocationEntity;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.CustomZoomButtonsController;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SavedActivity extends AppCompatActivity {
    private static final String TAG = "SavedActivity__DevHN";
    private NavigationRailView navigationRail;
    private boolean railExpanded = false;
    private SavedLocationAdapter savedAdapter;
    private SavedLocationDao savedLocationDao;
    private IMapController mapController;
    private MapView mapView;
    private Marker marker;
    private Long actualSavedId;
    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getApplicationContext().getSharedPreferences(getApplicationContext().getPackageName() + "_preferences", Context.MODE_PRIVATE);
        Configuration.getInstance().load(getApplicationContext(), prefs);

        setContentView(R.layout.activity_saved);
        setSupportActionBar(findViewById(R.id.toolbar_saved));

        initMapView();
        initRecyclerView();
        initNavigationRail();
    }

    private void initMapView() {
        mapView = findViewById(R.id.mapView_saved);
        mapView.setTileSource(TileSourceFactory.MAPNIK);

        mapView.getZoomController().setVisibility(CustomZoomButtonsController.Visibility.NEVER);
        mapView.setMultiTouchControls(true);
        mapView.setVerticalMapRepetitionEnabled(true);
        mapView.setHorizontalMapRepetitionEnabled(true);

        mapController = mapView.getController();
        mapController.setZoom(8.0);
        GeoPoint startPoint = new GeoPoint(52.0, 19.0);
        mapController.setCenter(startPoint);
    }

    private void initRecyclerView() {
        RecyclerView recyclerView = findViewById(R.id.recyclerView_saved);
        LinearLayoutManager recViewLayout = new LinearLayoutManager(this);
        recViewLayout.setOrientation(LinearLayoutManager.HORIZONTAL);
        recyclerView.setLayoutManager(recViewLayout);

        savedAdapter = new SavedLocationAdapter(this::putMarkerOnSavedLocation);
        recyclerView.setAdapter(savedAdapter);

        savedLocationDao = SavedDatabase.getInstance(getApplicationContext()).savedLocationDao();
        savedLocationDao.observeAll().observe(this, locations -> {
            if (locations == null) return;
            savedAdapter.submitList(locations, savedAdapter::removeSelectionsNotInList);

            if (actualSavedId != null) {
                boolean locationExists = false;
                for (SavedLocationEntity location : locations) {
                    if (Objects.equals(location.id, actualSavedId)) {
                        locationExists = true;
                        break;
                    }
                }

                if (!locationExists) {
                    actualSavedId = null;
                    if (marker != null) {
                        marker.closeInfoWindow();
                        marker.setVisible(false);
                        if (mapView != null) {
                            mapView.getOverlays().remove(marker);
                            mapView.invalidate();
                        }
                        marker = null;
                    }
                }
            }
        });
    }

    private void initNavigationRail() {
        navigationRail = findViewById(R.id.navigation_rail_saved);
        View header = navigationRail.getHeaderView();
        if (header != null) {
            ImageButton railExpandButton = header.findViewById(R.id.button_expand_rail_saved);
            railExpandButton.setOnClickListener(v -> toggleNavigationRail());
        }

        navigationRail.setSelectedItemId(R.id.nav_saved);
        navigationRail.collapse();
        railExpanded = false;

        navigationRail.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_map) {
                startActivity(new Intent(this, MainActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_weather) {
                startActivity(new Intent(this, WeatherActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_saved) {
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
        LinearLayout root = findViewById(R.id.layout_saved);
        TransitionManager.beginDelayedTransition(root, new AutoTransition());
        if (railExpanded) {
            navigationRail.collapse();
            railExpanded = false;
        } else {
            navigationRail.expand();
            railExpanded = true;
        }
    }

    private void putMarkerOnSavedLocation(SavedLocationEntity location) {
        try {
            GeoPoint savedPoint = new GeoPoint(Double.parseDouble(location.latitude.trim()), Double.parseDouble(location.longitude.trim()));
            actualSavedId = location.id;

            if (mapView == null) return;
            if (marker != null) {
                marker.closeInfoWindow();
                marker.setVisible(false);
                mapView.getOverlays().remove(marker);
                marker = null;
                mapView.invalidate();
            }

            String markerDetails = "\n\nSzerokość geograficzna: " + location.latitude + "\nDługość geograficzna: " + location.longitude;
            marker = new Marker(mapView);
            marker.setPosition(savedPoint);
            marker.setTitle(location.title);
            marker.setSnippet(markerDetails);
            marker.setSubDescription("\n" + (location.description == null || location.description.isBlank() ? "Brak opisu" : location.description));
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            marker.setIcon(AppCompatResources.getDrawable(this, R.drawable.ic_map_marker_red));
            marker.setVisible(true);

            mapView.getOverlays().add(marker);
            actualSavedId = location.id;

            mapController.animateTo(savedPoint);
            mapView.invalidate();
            mapView.post(() -> {
                if (mapView != null) marker.showInfoWindow();
            });
        } catch (Exception e) {
            Log.e(TAG, "Błąd wyświetlania tej lokalizacji na mapie, putMarkerOnSavedLocation()", e);
            Toast.makeText(this, "Nie udało się wyświetlić tej lokalizacji na mapie.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_saved, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_saved_share) {
            List<SavedLocationEntity> selected = savedAdapter.getSelectedLocations();
            if (selected.isEmpty()) {
                Toast.makeText(this, "Najpierw zaznacz lokalizacje.", Toast.LENGTH_SHORT).show();
                return true;
            }

            StringBuilder shareText = new StringBuilder();
            for (SavedLocationEntity location : selected) {
                shareText.append("\nNazwa: ").append(location.title);
                shareText.append("\nSzerokość: ").append(location.latitude);
                shareText.append("\nDługość: ").append(location.longitude);
                shareText.append("\nOpis: ").append(location.description == null || location.description.isBlank() ? "Brak opisu" : location.description);
                shareText.append("\n____________________\n");
            }

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Udostępnianie zapisanych lokalizacji");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Moje zapisane lokalizacje:\n" + shareText);

            startActivity(Intent.createChooser(shareIntent, "Udostępnij lokalizacje"));
            return true;
        } else if (id == R.id.menu_saved_delete) {
            List<SavedLocationEntity> selected = new ArrayList<>(savedAdapter.getSelectedLocations());
            if (selected.isEmpty()) {
                Toast.makeText(this, "Najpierw zaznacz lokalizacje do usunięcia.", Toast.LENGTH_SHORT).show();
                return true;
            }

            ioExecutor.execute(() -> {
                try {
                    savedLocationDao.delete(selected);
                    runOnUiThread(() -> {
                        savedAdapter.clearSelection();
                        Toast.makeText(this, "Usunięto zaznaczone lokalizacje.", Toast.LENGTH_SHORT).show();
                    });
                } catch (Exception e) {
                    Log.e(TAG, "Błąd usuwania lokalizacji", e);
                    runOnUiThread(() -> Toast.makeText(this, "Nie udało się usunąć lokalizacji.", Toast.LENGTH_SHORT).show());
                }
            });
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mapView != null) mapView.onResume();
    }

    @Override
    protected void onPause() {
        if (mapView != null) mapView.onPause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (mapView != null) {
            mapView.onDetach();
            mapView = null;
        }
        ioExecutor.shutdown();
        super.onDestroy();
    }
}
package com.simpleMap.hubertN;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.navigationrail.NavigationRailView;

import org.osmdroid.views.MapView;

public class MainActivity extends AppCompatActivity {
    private NavigationRailView navigationRail;
    private MapView mapView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setSupportActionBar(findViewById(R.id.toolbar_main));

        initNavigationRail();
        initMapView();
    }

    private void initMapView() {
        mapView = findViewById(R.id.mapView);
    }

    private void initNavigationRail() {
        navigationRail = findViewById(R.id.navigation_rail);
        navigationRail.setSelectedItemId(R.id.nav_map);

        navigationRail.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_map) {
                return true;
            } else if (id == R.id.nav_weather) {
                startActivity(new Intent(this, WeatherActivity.class));
                return true;
            } else if (id == R.id.nav_saved) {
                startActivity(new Intent(this, SavedActivity.class));
                return true;
            } else {
                return false;
            }
        });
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
            return true;
        } else if (id == R.id.menu_main_settings) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
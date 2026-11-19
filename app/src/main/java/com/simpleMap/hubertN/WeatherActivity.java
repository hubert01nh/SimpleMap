package com.simpleMap.hubertN;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.navigationrail.NavigationRailView;

public class WeatherActivity extends AppCompatActivity {
    private NavigationRailView navigationRail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather);
        setSupportActionBar(findViewById(R.id.toolbar_weather));

        initNavigationRail();
    }

    private void initNavigationRail() {
        navigationRail = findViewById(R.id.navigation_rail);
        navigationRail.setSelectedItemId(R.id.nav_weather);

        navigationRail.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_map) {
                startActivity(new Intent(this, MainActivity.class));
                return true;
            } else if (id == R.id.nav_weather) {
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
        getMenuInflater().inflate(R.menu.menu_weather, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_weather_share) {
            return true;
        } else if (id == R.id.menu_weather_default) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
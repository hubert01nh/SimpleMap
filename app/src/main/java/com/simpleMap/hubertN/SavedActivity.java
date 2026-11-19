package com.simpleMap.hubertN;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.navigationrail.NavigationRailView;

public class SavedActivity extends AppCompatActivity {
    private NavigationRailView navigationRail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved);
        setSupportActionBar(findViewById(R.id.toolbar_saved));

        initNavigationRail();
    }

    private void initNavigationRail() {
        navigationRail = findViewById(R.id.navigation_rail);
        navigationRail.setSelectedItemId(R.id.nav_saved);

        navigationRail.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_map) {
                startActivity(new Intent(this, MainActivity.class));
                return true;
            } else if (id == R.id.nav_weather) {
                startActivity(new Intent(this, WeatherActivity.class));
                return true;
            } else if (id == R.id.nav_saved) {
                return true;
            } else {
                return false;
            }
        });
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
            return true;
        } else if (id == R.id.menu_saved_delete) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
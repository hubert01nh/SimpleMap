package com.simpleMap.hubertN;

import android.content.Intent;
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
import androidx.transition.AutoTransition;
import androidx.transition.TransitionManager;

import com.google.android.material.navigationrail.NavigationRailView;

public class SavedActivity extends AppCompatActivity {
    private static final String TAG = "SavedActivity__DevHN";
    private NavigationRailView navigationRail;
    private ImageButton railExpandButton;
    private boolean railExpanded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved);
        setSupportActionBar(findViewById(R.id.toolbar_saved));

        initNavigationRail();
    }

    private void initNavigationRail() {
        navigationRail = findViewById(R.id.navigation_rail_saved);
        View header = navigationRail.getHeaderView();
        if (header != null) {
            railExpandButton = header.findViewById(R.id.button_expand_rail_saved);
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
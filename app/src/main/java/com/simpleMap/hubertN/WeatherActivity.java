package com.simpleMap.hubertN;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.transition.AutoTransition;
import androidx.transition.TransitionManager;

import com.google.android.material.navigationrail.NavigationRailView;
import com.simpleMap.hubertN.weatherLogic.HttpRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WeatherActivity extends AppCompatActivity {
    private static final String TAG = "WeatherActivity__DevHN";
    private NavigationRailView navigationRail;
    private ImageButton railExpandButton;
    private boolean railExpanded = false;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final String PREFS_NAME = "weather_preferences";
    private static final String KEY_DEFAULT_CITY = "default_city";
    private SharedPreferences weatherPreferences;
    private String defaultCity = "Warszawa";
    private String lastWeatherText;
    private String lastWeatherCity;
    private StringBuilder result;
    private String loadedCity;
    private EditText miasto;
    private Button pobierz_Button;
    private TextView dane_textView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather);
        setSupportActionBar(findViewById(R.id.toolbar_weather));

        initNavigationRail();
        initWeatherLayout();
    }

    private void initWeatherLayout() {
        miasto = findViewById(R.id.miasto);
        pobierz_Button = findViewById(R.id.pobierz_dane);
        dane_textView = findViewById(R.id.dane_pogoda);

        weatherPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        defaultCity = weatherPreferences.getString(KEY_DEFAULT_CITY, "Warszawa");

        if (defaultCity.trim().isEmpty()) defaultCity = "Warszawa";
        defaultCity = defaultCity.trim();

        miasto.setText(defaultCity);
        miasto.setHint(defaultCity);
        pobierz_Button.setOnClickListener(view -> loadWeather());
    }

    private void initNavigationRail() {
        navigationRail = findViewById(R.id.navigation_rail_weather);
        View header = navigationRail.getHeaderView();
        if (header != null) {
            railExpandButton = header.findViewById(R.id.button_expand_rail_weather);
            railExpandButton.setOnClickListener(v -> toggleNavigationRail());
        }

        navigationRail.setSelectedItemId(R.id.nav_weather);
        navigationRail.collapse();
        railExpanded = false;

        navigationRail.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_map) {
                startActivity(new Intent(this, MainActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_weather) {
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
        LinearLayout root = findViewById(R.id.layout_weather);
        TransitionManager.beginDelayedTransition(root, new AutoTransition());
        if (railExpanded) {
            navigationRail.collapse();
            railExpanded = false;
        } else {
            navigationRail.expand();
            railExpanded = true;
        }
    }

    @SuppressLint("SetTextI18n")
    private void loadWeather() {
        loadedCity = miasto.getText().toString().trim();
        if (loadedCity.isEmpty()) { Toast.makeText(this, "Nie można pobrać pogody z pustego miasta.", Toast.LENGTH_LONG).show(); return; }

        String apiKey = BuildConfig.OPENWEATHER_API_KEY.trim();
        pobierz_Button.setEnabled(false);
        miasto.setEnabled(false);

        String url = "https://api.openweathermap.org/data/2.5/weather?q=" + Uri.encode(loadedCity) + "&units=metric&lang=pl&appid=" + Uri.encode(apiKey);
        executor.execute(() -> {
            try {
                String response = HttpRequest.executeGet(url);
                String formatted = formatWeather(response);
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    pobierz_Button.setEnabled(true);
                    miasto.setEnabled(true);
                    lastWeatherText = formatted;
                    lastWeatherCity = loadedCity;
                    dane_textView.setText(formatted);
                });
            } catch (Exception exception) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    pobierz_Button.setEnabled(true);
                    miasto.setEnabled(true);
                    dane_textView.setText("Błąd w odczycie danych pogodowych: " + exception.getLocalizedMessage());
                });
            }
        });
    }

    private String formatWeather(String response) throws JSONException {
        JSONObject root = new JSONObject(response);
        JSONObject main = root.getJSONObject("main");
        JSONObject wind = root.optJSONObject("wind");
        JSONObject sys = root.optJSONObject("sys");
        JSONArray weatherArray = root.optJSONArray("weather");

        String description = "Brak ";
        if (weatherArray != null && weatherArray.length() > 0) {
            description = weatherArray.getJSONObject(0).optString("description", description);
        }

        result = new StringBuilder();
        result.append(root.optString("name", loadedCity)).append("\n");
        result.append(description).append("\n\n");

        result.append(String.format(Locale.getDefault(), "Temperatura: %.1f °C\n", main.getDouble("temp")));
        result.append(String.format(Locale.getDefault(), "Odczuwalna: %.1f °C\n", main.optDouble("feels_like", Double.NaN)));
        result.append(String.format(Locale.getDefault(), "Najmniej: %.1f °C\n", main.optDouble("temp_min", Double.NaN)));
        result.append(String.format(Locale.getDefault(), "Najwięcej: %.1f °C\n", main.optDouble("temp_max", Double.NaN)));

        result.append("Wilgotność: ").append(main.optInt("humidity")).append(" %\n");
        result.append("Ciśnienie: ").append(main.optInt("pressure")).append(" hPa\n");

        if (wind != null) {
            result.append(String.format(Locale.getDefault(), "Wiatr: %.1f m/s\n", wind.optDouble("speed", 0.0)));
        }

        if (sys != null) {
            int timezoneOffset = root.optInt("timezone", 0);

            if (sys.has("sunrise")) result.append("Wschód słońca: ").append(formatLocalTime(sys.getLong("sunrise"), timezoneOffset)).append("\n");
            if (sys.has("sunset")) result.append("Zachód słońca: ").append(formatLocalTime(sys.getLong("sunset"), timezoneOffset)).append("\n");
        }

        return result.toString();
    }

    private String formatLocalTime(long utcSeconds, int timezoneOffsetSeconds) {
        SimpleDateFormat formatter = new SimpleDateFormat("HH:mm", Locale.getDefault());
        formatter.setTimeZone(TimeZone.getTimeZone("UTC"));
        return formatter.format(new Date((utcSeconds + timezoneOffsetSeconds) * 1000L));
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
            if (lastWeatherText == null || lastWeatherText.trim().isEmpty()) {
                Toast.makeText(this, "Najpierw pobierz dane pogodowe.", Toast.LENGTH_SHORT).show();
                return true;
            }

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Pogoda - " + lastWeatherCity);
            shareIntent.putExtra(Intent.EXTRA_TEXT, lastWeatherText);
            startActivity(Intent.createChooser(shareIntent, "Udostępnij pogodę"));
            return true;
        } else if (id == R.id.menu_weather_default) {
            View dialogView = getLayoutInflater().inflate(R.layout.setdefaultcity_dialoglayout, null);
            EditText cityInput = dialogView.findViewById(R.id.cityInput);
            cityInput.setText(defaultCity);
            cityInput.setSelection(cityInput.length());

            new AlertDialog.Builder(this)
                    .setTitle("Zmień domyślne miasto")
                    .setMessage("Wpisz nazwę miasta:")
                    .setView(dialogView)
                    .setPositiveButton("Zapisz", (dialog, which) -> {
                        if (cityInput.getText().toString().trim().isEmpty()) {
                            Toast.makeText(this, "Nazwa miasta nie może być pusta.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        defaultCity = cityInput.getText().toString().trim();
                        weatherPreferences.edit().putString(KEY_DEFAULT_CITY, defaultCity).apply();
                        miasto.setText(defaultCity);
                        miasto.setHint(defaultCity);
                        Toast.makeText(this, "Zmieniono domyślne miasto na: " + defaultCity, Toast.LENGTH_SHORT).show();
                    }).setNegativeButton("Anuluj", null).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}
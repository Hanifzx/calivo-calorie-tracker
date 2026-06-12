package com.hanif.calivo;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.hanif.calivo.network.ApiClient;

import java.io.IOException;
import java.util.concurrent.Executors;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    // URL root proxy Render: hanya untuk membangunkan server dari sleep
    private static final String RENDER_WAKE_UP_URL = "https://calivo-proxy.onrender.com/";

    private NavController navController;
    private BottomNavigationView bottomNav;
    private FloatingActionButton fab;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        android.content.SharedPreferences prefs = getSharedPreferences(NutritionCalculator.PREFS_NAME,
                android.content.Context.MODE_PRIVATE);
        int tema = prefs.getInt(NutritionCalculator.KEY_TEMA, 1);
        int nightMode = (tema == 1) ? androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES
                : androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO;
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(nightMode);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        wakeUpRenderServer();

        bottomNav = findViewById(R.id.bottom_nav);
        fab = findViewById(R.id.fab_add);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
            NavigationUI.setupWithNavController(bottomNav, navController);
        }

        fab.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SearchActivity.class);
            startActivity(intent);
        });

        bottomNav.getMenu().findItem(R.id.placeholder_catat).setEnabled(false);
        bottomNav.getMenu().findItem(R.id.placeholder_catat).setVisible(false);

        navController.addOnDestinationChangedListener(
                (controller, destination, arguments) -> fab.setVisibility(View.VISIBLE));
    }

    public void navigateToTab(int tabIndex) {
        if (bottomNav == null)
            return;
        int[] menuIds = { R.id.homeFragment, R.id.journalFragment, R.id.aiFragment, R.id.profileFragment };
        if (tabIndex >= 0 && tabIndex < menuIds.length) {
            bottomNav.setSelectedItemId(menuIds[tabIndex]);
        }
    }

    private void wakeUpRenderServer() {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                OkHttpClient client = new OkHttpClient();
                Request request = new Request.Builder()
                        .url(RENDER_WAKE_UP_URL)
                        .get()
                        .build();
                Response response = client.newCall(request).execute();
                Log.d(TAG, "Server wake-up ping OK: HTTP " + response.code());
                response.close();
            } catch (IOException e) {
                Log.w(TAG, "Server wake-up ping failed (mungkin masih cold start): " + e.getMessage());
            }
        });
    }
}
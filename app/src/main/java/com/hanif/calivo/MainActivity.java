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
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // ── 1. Wake-Up Server Render di background thread ─────────────────────
        wakeUpRenderServer();

        // ── 2. Setup Views ─────────────────────────────────────────────────────
        bottomNav = findViewById(R.id.bottom_nav);
        fab = findViewById(R.id.fab_add);

        // ── 3. Setup Navigation Component ─────────────────────────────────────
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
            NavigationUI.setupWithNavController(bottomNav, navController);
        }

        // ── 4. FAB opens SearchActivity ────────────────────────────────────────
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SearchActivity.class);
            startActivity(intent);
        });

        // ── 5. Hide center placeholder nav item (spacing only) ─────────────────
        bottomNav.getMenu().findItem(R.id.placeholder_catat).setEnabled(false);
        bottomNav.getMenu().findItem(R.id.placeholder_catat).setVisible(false);

        // ── 6. FAB selalu visible di semua destination utama ───────────────────
        navController.addOnDestinationChangedListener(
                (controller, destination, arguments) -> fab.setVisibility(View.VISIBLE));
    }

    /**
     * Mengirim GET request ke server Render secara background (fire-and-forget)
     * agar server keluar dari mode sleep sebelum user membuka SearchActivity.
     */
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
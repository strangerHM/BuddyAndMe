
package com.example.buddyandme;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MapActivity extends AppCompatActivity {

    private WebView webView;

    private FusedLocationProviderClient fusedLocationClient;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    private String mapMode = "MAP_VIEW";

    private long lastSearchTime = 0;

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> {

                        boolean fineGranted = Boolean.TRUE.equals(
                                result.get(Manifest.permission.ACCESS_FINE_LOCATION)
                        );

                        boolean coarseGranted = Boolean.TRUE.equals(
                                result.get(Manifest.permission.ACCESS_COARSE_LOCATION)
                        );

                        if (fineGranted || coarseGranted) {
                            getCurrentLocation();
                        } else {
                            showMessage(
                                    "Location permission denied. Please allow location access."
                            );
                        }
                    }
            );

    @SuppressLint({"SetJavaScriptEnabled", "JavascriptInterface"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        fusedLocationClient =
                LocationServices.getFusedLocationProviderClient(this);

        webView = new WebView(this);
        setContentView(webView);

        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);

        webView.addJavascriptInterface(new MapBridge(), "Android");

        mapMode = getIntent().getStringExtra("MAP_MODE");

        if (mapMode == null) {
            mapMode = "MAP_VIEW";
        }

        webView.setWebViewClient(new WebViewClient() {

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);

                view.evaluateJavascript(
                        "setMode(" + JSONObject.quote(mapMode) + ")",
                        null
                );

                // Automatically request location when Find Location opens.
                if ("CURRENT_LOCATION".equals(mapMode)) {
                    requestCurrentLocationPermission();
                }
            }
        });

        webView.loadUrl("file:///android_asset/map.html");
    }

    private class MapBridge {

        @JavascriptInterface
        public void searchPlace(String placeName) {

            if (placeName == null || placeName.trim().isEmpty()) {
                showMessage("Please enter a place name.");
                return;
            }

            long now = System.currentTimeMillis();

            // Nominatim usage: maximum one request per second.
            if (now - lastSearchTime < 1100) {
                showMessage("Please wait before searching again.");
                return;
            }

            lastSearchTime = now;

            executor.execute(() -> performSearch(placeName.trim()));
        }

        @JavascriptInterface
        public void requestCurrentLocation() {
            mainHandler.post(
                    MapActivity.this::requestCurrentLocationPermission
            );
        }
    }

    private void requestCurrentLocationPermission() {

        boolean fineGranted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;

        boolean coarseGranted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;

        if (fineGranted || coarseGranted) {
            getCurrentLocation();
        } else {
            locationPermissionLauncher.launch(
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    }
            );
        }
    }

    private void getCurrentLocation() {

        boolean fineGranted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;

        boolean coarseGranted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;

        if (!fineGranted && !coarseGranted) {
            showMessage("Location permission is required.");
            return;
        }

        showMessage("Finding your current location...");

        CancellationTokenSource cancellationToken =
                new CancellationTokenSource();

        fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationToken.getToken()
        ).addOnSuccessListener(location -> {

            if (location != null) {

                showCurrentLocation(
                        location.getLatitude(),
                        location.getLongitude(),
                        location.getAccuracy()
                );

            } else {
                showMessage(
                        "Could not get your location. Check that your phone's location is turned on and try again."
                );
            }

        }).addOnFailureListener(error -> {

            showMessage(
                    "Unable to get location. Please try again."
            );

        });
    }

    private void showCurrentLocation(
            double latitude,
            double longitude,
            float accuracy
    ) {

        mainHandler.post(() -> {

            if (webView != null) {

                String javascript =
                        "showCurrentLocation("
                                + latitude + ","
                                + longitude + ","
                                + accuracy
                                + ")";

                webView.evaluateJavascript(javascript, null);
            }
        });
    }

    private void performSearch(String placeName) {

        HttpURLConnection connection = null;

        try {

            String encodedPlace = URLEncoder.encode(
                    placeName,
                    StandardCharsets.UTF_8.name()
            );

            String apiUrl =
                    "https://nominatim.openstreetmap.org/search"
                            + "?format=json&limit=1&q="
                            + encodedPlace;

            URL url = new URL(apiUrl);

            connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("GET");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);

            connection.setRequestProperty(
                    "User-Agent",
                    "BuddyAndMe/1.0 (student Android application)"
            );

            int responseCode = connection.getResponseCode();

            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw new Exception("Server response: " + responseCode);
            }

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                            connection.getInputStream(),
                            StandardCharsets.UTF_8
                    )
            );

            StringBuilder response = new StringBuilder();

            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }

            reader.close();

            JSONArray results = new JSONArray(response.toString());

            if (results.length() == 0) {
                showMessage("No location found. Try another place name.");
                return;
            }

            JSONObject result = results.getJSONObject(0);

            double latitude = Double.parseDouble(
                    result.getString("lat")
            );

            double longitude = Double.parseDouble(
                    result.getString("lon")
            );

            String placeNameResult =
                    result.getString("display_name");

            mainHandler.post(() -> {

                if (webView != null) {

                    webView.evaluateJavascript(
                            "showSearchResult("
                                    + latitude + ","
                                    + longitude + ","
                                    + JSONObject.quote(placeNameResult)
                                    + ")",
                            null
                    );
                }
            });

        } catch (Exception e) {

            showMessage(
                    "Search failed. Check your internet connection and try again."
            );

        } finally {

            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private void showMessage(String message) {

        mainHandler.post(() -> {

            if (webView != null) {

                webView.evaluateJavascript(
                        "showMessage("
                                + JSONObject.quote(message)
                                + ")",
                        null
                );
            }
        });
    }

    @Override
    protected void onDestroy() {

        if (webView != null) {
            webView.removeJavascriptInterface("Android");
            webView.destroy();
            webView = null;
        }

        executor.shutdownNow();

        super.onDestroy();
    }
}

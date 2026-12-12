package com.vansh.smsforwarder;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private static final int PERMISSION_CODE = 101;
    TextView statusText;
    Button btnPermission;
    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusText = findViewById(R.id.statusText);
        btnPermission = findViewById(R.id.btnPermission);
        prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);

        btnPermission.setOnClickListener(v -> requestPermissions());
        checkStatus();
    }

    private void requestPermissions() {
        List<String> permissions = new ArrayList<>();
        permissions.add(Manifest.permission.RECEIVE_SMS);
        permissions.add(Manifest.permission.READ_SMS);
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS);
        }

        ActivityCompat.requestPermissions(this, permissions.toArray(new String[0]), PERMISSION_CODE);
    }

    private void checkStatus() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED) {
            btnPermission.setVisibility(View.GONE);
            
            Intent serviceIntent = new Intent(this, KeepAliveService.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent);
            } else {
                startService(serviceIntent);
            }

            String deviceKey = prefs.getString("device_key", null);
            if (deviceKey == null) {
                statusText.setText("Registering device...");
                registerDevice();
            } else {
                statusText.setText("✅ Active\nKey: " + deviceKey);
                statusText.setTextColor(0xFF00FF41);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_CODE) checkStatus();
    }

    private void registerDevice() {
        new Thread(() -> {
            try {
                // NAYA SERVER URL
                URL url = new URL("https://i2djh5ufk2.apps.bot-hosting.cloud/api/register");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                String postData = "device_name=" + URLEncoder.encode(android.os.Build.MODEL, "UTF-8");
                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes());
                os.close();

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) response.append(line);
                reader.close();

                JSONObject json = new JSONObject(response.toString());
                String key = json.getString("device_key");
                prefs.edit().putString("device_key", key).apply();

                runOnUiThread(() -> {
                    statusText.setText("✅ Active\nKey: " + key);
                    statusText.setTextColor(0xFF00FF41);
                });
            } catch (Exception e) {
                runOnUiThread(() -> statusText.setText("Registration failed! Check internet."));
            }
        }).start();
    }
}

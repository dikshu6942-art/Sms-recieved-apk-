package com.vansh.smsforwarder;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {
    private static final int PERMISSION_CODE = 101;
    TextView statusText;
    Button btnPermission;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusText = findViewById(R.id.statusText);
        btnPermission = findViewById(R.id.btnPermission);

        btnPermission.setOnClickListener(v -> {
            ActivityCompat.requestPermissions(this, new String[]{
                Manifest.permission.RECEIVE_SMS, Manifest.permission.READ_SMS
            }, PERMISSION_CODE);
        });
        
        checkStatus();
    }

    private void checkStatus() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED) {
            btnPermission.setVisibility(View.GONE);
            statusText.setText("✅ Active\nForwarderX is running.");
            statusText.setTextColor(0xFF00FF41);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_CODE) checkStatus();
    }
}

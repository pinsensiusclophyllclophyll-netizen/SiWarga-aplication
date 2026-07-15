package com.example.siwarga;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class EksporLaporanActivity extends AppCompatActivity {

    private ImageView btnBack;
    private CardView cardEksporPDF, cardEksporExcel;
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ekspor_laporan);

        // Init Views
        btnBack = findViewById(R.id.btnBack);
        cardEksporPDF = findViewById(R.id.cardEksporPDF);
        cardEksporExcel = findViewById(R.id.cardEksporExcel);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        // Back Button
        btnBack.setOnClickListener(v -> finish());

        // Ekspor PDF
        cardEksporPDF.setOnClickListener(v -> {
            Toast.makeText(this, "Mengekspor ke PDF...", Toast.LENGTH_SHORT).show();
            // TODO: Implementasi ekspor PDF
        });

        // Ekspor Excel
        cardEksporExcel.setOnClickListener(v -> {
            Toast.makeText(this, "Mengekspor ke Excel...", Toast.LENGTH_SHORT).show();
            // TODO: Implementasi ekspor Excel
        });

        // Bottom Navigation
        setupBottomNavigation();
    }

    private void setupBottomNavigation() {
        if (bottomNavigation != null) {
            bottomNavigation.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();

                if (itemId == R.id.nav_beranda) {
                    Intent intent = new Intent(this, DashboardActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    return true;
                } else if (itemId == R.id.nav_notifikasi) {
                    Intent intent = new Intent(this, NotifikasiActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    return true;
                } else if (itemId == R.id.nav_profil) {
                    Intent intent = new Intent(this, ProfilActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    return true;
                }
                return false;
            });
        }
    }
}
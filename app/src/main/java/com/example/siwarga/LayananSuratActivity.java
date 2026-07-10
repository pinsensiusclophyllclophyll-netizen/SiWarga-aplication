package com.example.siwarga;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Map;

public class LayananSuratActivity extends AppCompatActivity implements SuratAdapter.OnSuratClickListener {

    private ImageView btnBack;
    private RecyclerView rvSurat;
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_layanan_surat);

        btnBack = findViewById(R.id.btnBack);
        rvSurat = findViewById(R.id.rvSurat);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        SuratAdapter adapter = new SuratAdapter(this);
        rvSurat.setLayoutManager(new LinearLayoutManager(this));
        rvSurat.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());
        setupBottomNavigation();
    }

    @Override
    public void onSuratClick(Map<String, String> surat) {
        String namaSurat = surat.get("nama");
        String jenisSurat = surat.get("jenis");

        Intent intent = new Intent(LayananSuratActivity.this, FormSuratActivity.class);
        intent.putExtra("NAMA_SURAT", namaSurat);
        intent.putExtra("JENIS_SURAT", jenisSurat);
        startActivity(intent);
    }

    private void setupBottomNavigation() {
        if (bottomNavigation != null) {
            // HAPUS: bottomNavigation.setSelectedItemId(R.id.nav_layanan);
            // Karena nav_layanan tidak ada di menu lagi

            bottomNavigation.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();

                if (itemId == R.id.nav_beranda) {
                    Intent intent = new Intent(this, DashboardActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    return true;
                } else if (itemId == R.id.nav_notifikasi) {
                    Toast.makeText(this, "Notifikasi - Segera hadir", Toast.LENGTH_SHORT).show();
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
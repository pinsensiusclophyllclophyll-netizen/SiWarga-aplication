package com.example.siwarga;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    // TextView
    private TextView tvSapaan, tvTanggal;
    private TextView tvTotalWarga, tvKepalaKeluarga, tvLakiLaki, tvPerempuan;

    // Card Menu
    private CardView cardDataWarga, cardLayananSurat, cardPeta, cardStatistik, cardLaporan, cardSinkronisasi;

    // Bottom Navigation & Notifikasi
    private BottomNavigationView bottomNavigation;
    private ImageView btnNotifikasi;

    // Database & Preferences
    private DatabaseHelper dbHelper;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Inisialisasi Database & Preferences
        dbHelper = new DatabaseHelper(this);
        prefs = getSharedPreferences("SiWargaPrefs", MODE_PRIVATE);

        // Init TextView
        tvSapaan = findViewById(R.id.tvSapaan);
        tvTanggal = findViewById(R.id.tvTanggal);
        tvTotalWarga = findViewById(R.id.tvTotalWarga);
        tvKepalaKeluarga = findViewById(R.id.tvKepalaKeluarga);
        tvLakiLaki = findViewById(R.id.tvLakiLaki);
        tvPerempuan = findViewById(R.id.tvPerempuan);

        // Init Card Menu
        cardDataWarga = findViewById(R.id.cardDataWarga);
        cardLayananSurat = findViewById(R.id.cardLayananSurat);
        cardPeta = findViewById(R.id.cardPeta);
        cardStatistik = findViewById(R.id.cardStatistik);
        cardLaporan = findViewById(R.id.cardLaporan);
        cardSinkronisasi = findViewById(R.id.cardSinkronisasi);

        // Init Bottom Navigation & Notifikasi
        bottomNavigation = findViewById(R.id.bottomNavigation);
        btnNotifikasi = findViewById(R.id.btnNotifikasi);

        // Setup
        setSapaanDanTanggal();
        updateStatistik();
        setupMenuNavigation();
        setupBottomNavigation();

        // Tombol Notifikasi di Header
        btnNotifikasi.setOnClickListener(v -> {
            Toast.makeText(this, "Notifikasi - Segera hadir", Toast.LENGTH_SHORT).show();
        });
    }

    private void setSapaanDanTanggal() {
        String nama = prefs.getString("nama", "User");
        tvSapaan.setText("Selamat pagi, " + nama);

        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", new Locale("id", "ID"));
        tvTanggal.setText("Per " + sdf.format(calendar.getTime()));
    }

    private void updateStatistik() {
        int totalWarga = dbHelper.getTotalWarga();
        int kepalaKeluarga = dbHelper.getJumlahKepalaKeluarga();
        int lakiLaki = 0;
        int perempuan = 0;

        List<Warga> allWarga = dbHelper.getAllWarga();
        for (Warga warga : allWarga) {
            if ("Laki-laki".equals(warga.getJenisKelamin())) {
                lakiLaki++;
            } else if ("Perempuan".equals(warga.getJenisKelamin())) {
                perempuan++;
            }
        }

        tvTotalWarga.setText(String.valueOf(totalWarga));
        tvKepalaKeluarga.setText(String.valueOf(kepalaKeluarga));
        tvLakiLaki.setText(String.valueOf(lakiLaki));
        tvPerempuan.setText(String.valueOf(perempuan));
    }

    private void setupMenuNavigation() {
        // Data Warga
        cardDataWarga.setOnClickListener(v -> {
            startActivity(new Intent(this, ListWargaActivity.class));
        });

        // Layanan Surat
        cardLayananSurat.setOnClickListener(v -> {
            startActivity(new Intent(this, LayananSuratActivity.class));
        });

        // Peta Wilayah
        cardPeta.setOnClickListener(v -> {
            Toast.makeText(this, "Peta Wilayah - Segera hadir", Toast.LENGTH_SHORT).show();
        });

        // Statistik
        cardStatistik.setOnClickListener(v -> {
            startActivity(new Intent(this, StatistikActivity.class));
        });

        // ✅ LAPORAN (SUDAH DIPERBAIKI - BUKA HALAMAN LAPORAN)
        cardLaporan.setOnClickListener(v -> {
            startActivity(new Intent(this, LaporanActivity.class));
        });

        // Sinkronisasi
        cardSinkronisasi.setOnClickListener(v -> {
            Toast.makeText(this, "Sinkronisasi - Segera hadir", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupBottomNavigation() {
        bottomNavigation.setSelectedItemId(R.id.nav_beranda);

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_beranda) {
                // Sudah di Beranda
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

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data statistik saat kembali ke dashboard
        updateStatistik();
    }
}
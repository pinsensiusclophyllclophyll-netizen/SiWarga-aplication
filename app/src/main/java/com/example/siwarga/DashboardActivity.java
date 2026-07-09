package com.example.siwarga;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    // TextView
    TextView tvSapaan, tvTanggal, tvTotalWarga, tvKepalaKeluarga, tvLakiLaki, tvPerempuan;

    // Card Menu
    CardView cardDataWarga, cardLayananSurat, cardPeta, cardStatistik, cardLaporan, cardSinkronisasi;

    // Bottom Navigation & FAB
    BottomNavigationView bottomNavigation;
    FloatingActionButton fabTambah;

    // Database & Preferences
    DatabaseHelper dbHelper;
    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Inisialisasi Database & Preferences
        dbHelper = new DatabaseHelper(this);
        prefs = getSharedPreferences("SiWargaPrefs", MODE_PRIVATE);

        // Inisialisasi TextView
        tvSapaan = findViewById(R.id.tvSapaan);
        tvTanggal = findViewById(R.id.tvTanggal);
        tvTotalWarga = findViewById(R.id.tvTotalWarga);
        tvKepalaKeluarga = findViewById(R.id.tvKepalaKeluarga);
        tvLakiLaki = findViewById(R.id.tvLakiLaki);
        tvPerempuan = findViewById(R.id.tvPerempuan);

        // Inisialisasi Card Menu
        cardDataWarga = findViewById(R.id.cardDataWarga);
        cardLayananSurat = findViewById(R.id.cardLayananSurat);
        cardPeta = findViewById(R.id.cardPeta);
        cardStatistik = findViewById(R.id.cardStatistik);
        cardLaporan = findViewById(R.id.cardLaporan);
        cardSinkronisasi = findViewById(R.id.cardSinkronisasi);

        // Inisialisasi Bottom Navigation & FAB
        bottomNavigation = findViewById(R.id.bottomNavigation);
        fabTambah = findViewById(R.id.fabTambah);

        // Set sapaan dan tanggal
        setSapaanDanTanggal();

        // Update statistik dari database
        updateStatistikDashboard();

        // Setup navigasi card menu
        setupMenuNavigation();

        // Setup bottom navigation
        setupBottomNavigation();

        // FAB - Tambah Warga
        fabTambah.setOnClickListener(v -> {
            startActivity(new Intent(this, TambahWargaActivity.class));
        });
    }

    private void setSapaanDanTanggal() {
        String nama = prefs.getString("nama", "User");
        tvSapaan.setText("Selamat pagi, " + nama);

        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", new Locale("id", "ID"));
        tvTanggal.setText("Per " + sdf.format(calendar.getTime()));
    }

    private void updateStatistikDashboard() {
        // Ambil data REAL dari database
        int totalWarga = dbHelper.getTotalWarga();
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

        // Update UI
        tvTotalWarga.setText(String.valueOf(totalWarga));
        tvKepalaKeluarga.setText(String.valueOf(totalWarga)); // Sementara sama dengan total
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

        // Laporan
        cardLaporan.setOnClickListener(v -> {
            Toast.makeText(this, "Laporan - Segera hadir", Toast.LENGTH_SHORT).show();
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
                // Sudah di beranda
                return true;
            } else if (itemId == R.id.nav_warga) {
                startActivity(new Intent(this, ListWargaActivity.class));
                return true;
            } else if (itemId == R.id.nav_layanan) {
                startActivity(new Intent(this, LayananSuratActivity.class));
                return true;
            } else if (itemId == R.id.nav_notifikasi) {
                Toast.makeText(this, "Notifikasi - Segera hadir", Toast.LENGTH_SHORT).show();
                return true;
            } else if (itemId == R.id.nav_profil) {
                // TAMPILKAN PROFIL (bukan dialog lagi!)
                startActivity(new Intent(this, ProfilActivity.class));
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data saat kembali dari halaman lain
        updateStatistikDashboard();
    }
}
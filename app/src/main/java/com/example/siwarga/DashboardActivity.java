package com.example.siwarga;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    TextView tvSapaan, tvTanggal, tvTotalWarga, tvKepalaKeluarga, tvLakiLaki, tvPerempuan;
    CardView cardDataWarga, cardLayananSurat, cardPeta, cardStatistik, cardLaporan, cardSinkronisasi;
    BottomNavigationView bottomNavigation;
    FloatingActionButton fabTambah;
    DatabaseHelper dbHelper;
    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        dbHelper = new DatabaseHelper(this);
        prefs = getSharedPreferences("SiWargaPrefs", MODE_PRIVATE);

        // Init TextView
        tvSapaan = findViewById(R.id.tvSapaan);
        tvTanggal = findViewById(R.id.tvTanggal);
        tvTotalWarga = findViewById(R.id.tvTotalWarga);
        tvKepalaKeluarga = findViewById(R.id.tvKepalaKeluarga);
        tvLakiLaki = findViewById(R.id.tvLakiLaki);
        tvPerempuan = findViewById(R.id.tvPerempuan);

        // Init Cards
        cardDataWarga = findViewById(R.id.cardDataWarga);
        cardLayananSurat = findViewById(R.id.cardLayananSurat);
        cardPeta = findViewById(R.id.cardPeta);
        cardStatistik = findViewById(R.id.cardStatistik);
        cardLaporan = findViewById(R.id.cardLaporan);
        cardSinkronisasi = findViewById(R.id.cardSinkronisasi);

        // Init Bottom Nav & FAB
        bottomNavigation = findViewById(R.id.bottomNavigation);
        fabTambah = findViewById(R.id.fabTambah);

        setSapaanDanTanggal();
        updateStatistikDashboard();
        setupMenuNavigation();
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
        // Data dummy seperti di screenshot
        tvTotalWarga.setText("1.250");
        tvKepalaKeluarga.setText("450");
        tvLakiLaki.setText("620");
        tvPerempuan.setText("630");
    }

    private void setupMenuNavigation() {
        cardDataWarga.setOnClickListener(v -> startActivity(new Intent(this, ListWargaActivity.class)));
        cardLayananSurat.setOnClickListener(v -> startActivity(new Intent(this, LayananSuratActivity.class)));
        cardPeta.setOnClickListener(v -> Toast.makeText(this, "Peta Wilayah - Segera hadir", Toast.LENGTH_SHORT).show());
        cardStatistik.setOnClickListener(v -> startActivity(new Intent(this, StatistikActivity.class)));
        cardLaporan.setOnClickListener(v -> Toast.makeText(this, "Laporan - Segera hadir", Toast.LENGTH_SHORT).show());
        cardSinkronisasi.setOnClickListener(v -> Toast.makeText(this, "Sinkronisasi - Segera hadir", Toast.LENGTH_SHORT).show());
    }

    private void setupBottomNavigation() {
        bottomNavigation.setSelectedItemId(R.id.nav_beranda);

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_beranda) {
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
                showProfilOptions();
                return true;
            }
            return false;
        });
    }

    private void showProfilOptions() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Profil")
                .setMessage("Nama: " + prefs.getString("nama", "User") +
                        "\nEmail: " + prefs.getString("username", "-"))
                .setPositiveButton("Logout", (dialog, which) -> {
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.clear();
                    editor.apply();
                    Toast.makeText(this, "Berhasil logout", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatistikDashboard();
    }
}
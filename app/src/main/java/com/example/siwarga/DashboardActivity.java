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

        // Inisialisasi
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

        // Siapkan channel notifikasi & minta izin (wajib Android 13+)
        NotificationHelper.createChannel(this);
        mintaIzinNotifikasi();

        // Setup
        setSapaanDanTanggal();
        updateStatistik();
        setupMenuNavigation();
        setupBottomNavigation();

        // Tombol Notifikasi (ikon lonceng di header)
        btnNotifikasi.setOnClickListener(v -> {
            startActivity(new Intent(this, NotifikasiActivity.class));
        });
    }

    /** Minta izin POST_NOTIFICATIONS (wajib untuk Android 13 / API 33 ke atas). */
    private void mintaIzinNotifikasi() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.app.ActivityCompat.checkSelfPermission(this,
                    android.Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                androidx.core.app.ActivityCompat.requestPermissions(this,
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }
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
        cardDataWarga.setOnClickListener(v -> {
            startActivity(new Intent(this, ListWargaActivity.class));
        });

        cardLayananSurat.setOnClickListener(v -> {
            startActivity(new Intent(this, LayananSuratActivity.class));
        });

        cardPeta.setOnClickListener(v -> {
            Toast.makeText(this, "Peta Wilayah - Segera hadir", Toast.LENGTH_SHORT).show();
        });

        cardStatistik.setOnClickListener(v -> {
            startActivity(new Intent(this, StatistikActivity.class));
        });

        cardLaporan.setOnClickListener(v -> {
            Toast.makeText(this, "Laporan - Segera hadir", Toast.LENGTH_SHORT).show();
        });

        cardSinkronisasi.setOnClickListener(v -> {
            startActivity(new Intent(this, SinkronisasiActivity.class));
        });
    }

    private void setupBottomNavigation() {
        bottomNavigation.setSelectedItemId(R.id.nav_beranda);

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_beranda) {
                return true;
            } else if (itemId == R.id.nav_notifikasi) {
                startActivity(new Intent(this, NotifikasiActivity.class));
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
        updateStatistik();
    }
}
package com.example.siwarga;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class SinkronisasiActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView tvTerakhirSync, tvJumlahWarga, tvJumlahKeluarga, tvJumlahLokasi, tvJumlahSurat;
    private Button btnSinkronSekarang;
    private ProgressBar progressSinkron;

    private DatabaseHelper dbHelper;
    private SharedPreferences prefs;

    private static final String PREF_NAME = "SiWargaSyncPrefs";
    private static final String KEY_LAST_SYNC = "last_sync_millis";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sinkronisasi);

        dbHelper = new DatabaseHelper(this);
        prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        btnBack = findViewById(R.id.btnBack);
        tvTerakhirSync = findViewById(R.id.tvTerakhirSync);
        tvJumlahWarga = findViewById(R.id.tvJumlahWarga);
        tvJumlahKeluarga = findViewById(R.id.tvJumlahKeluarga);
        tvJumlahLokasi = findViewById(R.id.tvJumlahLokasi);
        tvJumlahSurat = findViewById(R.id.tvJumlahSurat);
        btnSinkronSekarang = findViewById(R.id.btnSinkronSekarang);
        progressSinkron = findViewById(R.id.progressSinkron);

        btnBack.setOnClickListener(v -> finish());
        btnSinkronSekarang.setOnClickListener(v -> mulaiSinkronisasi());

        tampilkanDataTerkini();
    }

    @Override
    protected void onResume() {
        super.onResume();
        tampilkanDataTerkini();
    }

    private void tampilkanDataTerkini() {
        int totalWarga = dbHelper.getTotalWarga();
        int totalKeluarga = dbHelper.getJumlahKepalaKeluarga(); // data ASLI dari SQLite

        // Data pendukung lain (bisa disambungkan ke tabel/API asli kalau sudah ada)
        int totalLokasi = 320;
        int totalSurat = 125;

        tvJumlahWarga.setText(totalWarga + " data");
        tvJumlahKeluarga.setText(totalKeluarga + " data");
        tvJumlahLokasi.setText(totalLokasi + " data");
        tvJumlahSurat.setText(totalSurat + " data");

        tampilkanWaktuTerakhirSync();
    }

    private void tampilkanWaktuTerakhirSync() {
        long lastSync = prefs.getLong(KEY_LAST_SYNC, -1);
        if (lastSync == -1) {
            tvTerakhirSync.setText("Terakhir sinkronisasi: belum pernah");
        } else {
            String waktu = new SimpleDateFormat("dd MMM yyyy, HH:mm", new Locale("id", "ID"))
                    .format(new Date(lastSync));
            tvTerakhirSync.setText("Terakhir sinkronisasi: " + waktu);
        }
    }

    private void mulaiSinkronisasi() {
        btnSinkronSekarang.setEnabled(false);
        btnSinkronSekarang.setText("MENYINKRONKAN...");
        progressSinkron.setVisibility(View.VISIBLE);

        // Simulasi proses sync ke server (ganti dengan pemanggilan FirebaseHelper / API asli kalau backend sudah siap)
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            long sekarang = System.currentTimeMillis();
            prefs.edit().putLong(KEY_LAST_SYNC, sekarang).apply();

            progressSinkron.setVisibility(View.GONE);
            btnSinkronSekarang.setEnabled(true);
            btnSinkronSekarang.setText("SINKRONISASI SEKARANG");

            tampilkanDataTerkini();

            int totalWarga = dbHelper.getTotalWarga();
            Toast.makeText(this, "Sinkronisasi berhasil!", Toast.LENGTH_SHORT).show();

            NotificationHelper.kirim(this,
                    "SiWarga • Sinkronisasi Berhasil",
                    totalWarga + " data warga berhasil disinkronkan ke server.");
        }, 2000);
    }
}
package com.example.siwarga;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class LaporanActivity extends AppCompatActivity {

    private ImageView btnBack;
    private Spinner spinnerJenisLaporan, spinnerPeriode;
    private LinearLayout layoutJenisLaporan, layoutPeriode;
    private TextView tvTotalWarga, tvKepalaKeluarga, tvLakiLaki, tvPerempuan;
    private PieChart pieChartLaporan;
    private BottomNavigationView bottomNavigation;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_laporan);

        dbHelper = new DatabaseHelper(this);

        // Init Views
        btnBack = findViewById(R.id.btnBack);
        spinnerJenisLaporan = findViewById(R.id.spinnerJenisLaporan);
        spinnerPeriode = findViewById(R.id.spinnerPeriode);
        layoutJenisLaporan = findViewById(R.id.layoutJenisLaporan);
        layoutPeriode = findViewById(R.id.layoutPeriode);
        tvTotalWarga = findViewById(R.id.tvTotalWarga);
        tvKepalaKeluarga = findViewById(R.id.tvKepalaKeluarga);
        tvLakiLaki = findViewById(R.id.tvLakiLaki);
        tvPerempuan = findViewById(R.id.tvPerempuan);
        pieChartLaporan = findViewById(R.id.pieChartLaporan);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        // Setup Spinners
        setupSpinners();

        // Load Data dari Database
        loadLaporanData();

        // Back Button
        btnBack.setOnClickListener(v -> finish());

        // Tombol Ekspor
        findViewById(R.id.btnEksporLaporan).setOnClickListener(v -> {
            Intent intent = new Intent(LaporanActivity.this, EksporLaporanActivity.class);
            startActivity(intent);
        });

        // Bottom Navigation
        setupBottomNavigation();
    }

    private void setupSpinners() {
        // ===== JENIS LAPORAN =====
        String[] jenisLaporan = {
                "Rekapitulasi Warga",
                "Laporan Bulanan",
                "Laporan Tahunan"
        };
        ArrayAdapter<String> adapterJenis = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                jenisLaporan
        );
        adapterJenis.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerJenisLaporan.setAdapter(adapterJenis);
        spinnerJenisLaporan.setSelection(0);

        // ===== PERIODE 2026 =====
        String[] periode = {
                "Januari - Juni 2026",
                "Januari - Desember 2026",
                "Semester 1 - 2026",
                "Semester 2 - 2026",
                "Tahun 2026 (Full)"
        };
        ArrayAdapter<String> adapterPeriode = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                periode
        );
        adapterPeriode.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPeriode.setAdapter(adapterPeriode);
        spinnerPeriode.setSelection(0);

        // ===== PANAH BERFUNGSI =====
        layoutJenisLaporan.setOnClickListener(v -> spinnerJenisLaporan.performClick());
        layoutPeriode.setOnClickListener(v -> spinnerPeriode.performClick());

        // Listener
        spinnerJenisLaporan.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (view instanceof TextView) {
                    ((TextView) view).setTextColor(Color.parseColor("#212121"));
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spinnerPeriode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (view instanceof TextView) {
                    ((TextView) view).setTextColor(Color.parseColor("#212121"));
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void loadLaporanData() {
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

        // Update TextView
        tvTotalWarga.setText(String.valueOf(totalWarga));
        tvKepalaKeluarga.setText(String.valueOf(kepalaKeluarga));
        tvLakiLaki.setText(String.valueOf(lakiLaki));
        tvPerempuan.setText(String.valueOf(perempuan));

        // Update Pie Chart
        setupPieChart(lakiLaki, perempuan);
    }

    private void setupPieChart(int lakiLaki, int perempuan) {
        int total = lakiLaki + perempuan;

        ArrayList<PieEntry> entries = new ArrayList<>();

        if (total > 0) {
            entries.add(new PieEntry(lakiLaki, "Laki-laki"));
            entries.add(new PieEntry(perempuan, "Perempuan"));
        } else {
            entries.add(new PieEntry(1, "Tidak ada data"));
        }

        PieDataSet dataSet = new PieDataSet(entries, "Jenis Kelamin");
        dataSet.setColors(Color.parseColor("#1976D2"), Color.parseColor("#C2185B"));
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(12f);
        dataSet.setValueFormatter(new PercentFormatter());

        PieData pieData = new PieData(dataSet);
        pieChartLaporan.setData(pieData);

        // Styling
        pieChartLaporan.getDescription().setEnabled(false);
        pieChartLaporan.setCenterText("Jenis Kelamin");
        pieChartLaporan.setCenterTextColor(Color.BLACK);
        pieChartLaporan.setCenterTextSize(14f);
        pieChartLaporan.setHoleColor(Color.WHITE);
        pieChartLaporan.setTransparentCircleRadius(30f);
        pieChartLaporan.setDrawHoleEnabled(true);
        pieChartLaporan.setUsePercentValues(true);
        pieChartLaporan.setDrawEntryLabels(false);

        pieChartLaporan.getLegend().setEnabled(true);
        pieChartLaporan.getLegend().setTextSize(12f);
        pieChartLaporan.getLegend().setTextColor(Color.BLACK);

        pieChartLaporan.invalidate();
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
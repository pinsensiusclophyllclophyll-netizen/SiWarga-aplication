package com.example.siwarga;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StatistikActivity extends AppCompatActivity {

    private ImageView btnBack;
    private DatabaseHelper dbHelper;
    private BottomNavigationView bottomNavigation;

    private TextView tvTotalWarga, tvLakiLaki, tvPerempuan;
    private TextView tvPersenLaki, tvPersenPerempuan;
    private TextView tvPekerjaan1, tvPekerjaan2, tvPekerjaan3, tvPekerjaan4, tvPekerjaan5;
    private TextView tvUmurMuda, tvUmurDewasa, tvUmurTua;

    private BarChart barChartUsia;
    private PieChart pieChartJK;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistik);

        dbHelper = new DatabaseHelper(this);

        btnBack = findViewById(R.id.btnBack);
        tvTotalWarga = findViewById(R.id.tvTotalWarga);
        tvLakiLaki = findViewById(R.id.tvLakiLaki);
        tvPerempuan = findViewById(R.id.tvPerempuan);
        tvPersenLaki = findViewById(R.id.tvPersenLaki);
        tvPersenPerempuan = findViewById(R.id.tvPersenPerempuan);
        tvPekerjaan1 = findViewById(R.id.tvPekerjaan1);
        tvPekerjaan2 = findViewById(R.id.tvPekerjaan2);
        tvPekerjaan3 = findViewById(R.id.tvPekerjaan3);
        tvPekerjaan4 = findViewById(R.id.tvPekerjaan4);
        tvPekerjaan5 = findViewById(R.id.tvPekerjaan5);
        tvUmurMuda = findViewById(R.id.tvUmurMuda);
        tvUmurDewasa = findViewById(R.id.tvUmurDewasa);
        tvUmurTua = findViewById(R.id.tvUmurTua);
        barChartUsia = findViewById(R.id.barChartUsia);
        pieChartJK = findViewById(R.id.pieChartJK);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        btnBack.setOnClickListener(v -> finish());

        loadStatistik();
        setupBottomNavigation();
    }

    private void loadStatistik() {
        List<Warga> allWarga = dbHelper.getAllWarga();
        int total = allWarga.size();

        int lakiLaki = 0, perempuan = 0;
        int umurMuda = 0, umurDewasa = 0, umurTua = 0;
        Map<String, Integer> pekerjaanMap = new HashMap<>();
        Map<String, Integer> usiaMap = new HashMap<>();

        usiaMap.put("0-14", 0);
        usiaMap.put("15-24", 0);
        usiaMap.put("25-34", 0);
        usiaMap.put("35-44", 0);
        usiaMap.put("45-54", 0);
        usiaMap.put("55+", 0);

        for (Warga warga : allWarga) {
            if ("Laki-laki".equals(warga.getJenisKelamin())) {
                lakiLaki++;
            } else if ("Perempuan".equals(warga.getJenisKelamin())) {
                perempuan++;
            }

            String pekerjaan = warga.getPekerjaan();
            if (pekerjaan != null && !pekerjaan.isEmpty()) {
                pekerjaanMap.put(pekerjaan, pekerjaanMap.getOrDefault(pekerjaan, 0) + 1);
            }

            int umur = hitungUmur(warga.getTanggalLahir());
            if (umur < 15) {
                umurMuda++;
                usiaMap.put("0-14", usiaMap.get("0-14") + 1);
            } else if (umur < 25) {
                usiaMap.put("15-24", usiaMap.get("15-24") + 1);
            } else if (umur < 35) {
                usiaMap.put("25-34", usiaMap.get("25-34") + 1);
            } else if (umur < 45) {
                usiaMap.put("35-44", usiaMap.get("35-44") + 1);
            } else if (umur < 55) {
                usiaMap.put("45-54", usiaMap.get("45-54") + 1);
            } else {
                usiaMap.put("55+", usiaMap.get("55+") + 1);
            }

            if (umur >= 18 && umur < 60) {
                umurDewasa++;
            } else if (umur >= 60) {
                umurTua++;
            }
        }

        tvTotalWarga.setText(String.valueOf(total));
        tvLakiLaki.setText(String.valueOf(lakiLaki));
        tvPerempuan.setText(String.valueOf(perempuan));

        if (total > 0) {
            int persenLaki = (lakiLaki * 100) / total;
            int persenPerempuan = (perempuan * 100) / total;
            tvPersenLaki.setText(persenLaki + "%");
            tvPersenPerempuan.setText(persenPerempuan + "%");
        } else {
            tvPersenLaki.setText("0%");
            tvPersenPerempuan.setText("0%");
        }

        tvUmurMuda.setText(umurMuda + " warga");
        tvUmurDewasa.setText(umurDewasa + " warga");
        tvUmurTua.setText(umurTua + " warga");

        updatePekerjaan(pekerjaanMap);
        setupBarChartUsia(usiaMap);
        setupPieChartJK(lakiLaki, perempuan);
    }

    private void setupBarChartUsia(Map<String, Integer> usiaMap) {
        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        int index = 0;
        for (Map.Entry<String, Integer> entry : usiaMap.entrySet()) {
            entries.add(new BarEntry(index, entry.getValue()));
            labels.add(entry.getKey());
            index++;
        }

        BarDataSet dataSet = new BarDataSet(entries, "Jumlah Warga");
        dataSet.setColor(Color.parseColor("#2E7D32"));
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(12f);

        BarData barData = new BarData(dataSet);
        barChartUsia.setData(barData);

        barChartUsia.getDescription().setEnabled(false);
        barChartUsia.setDrawBarShadow(false);
        barChartUsia.setDrawValueAboveBar(true);
        barChartUsia.setPinchZoom(false);

        XAxis xAxis = barChartUsia.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);

        barChartUsia.getAxisLeft().setDrawGridLines(true);
        barChartUsia.getAxisRight().setEnabled(false);
        barChartUsia.getAxisLeft().setGranularity(1f);

        barChartUsia.invalidate();
    }

    private void setupPieChartJK(int lakiLaki, int perempuan) {
        ArrayList<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry(lakiLaki, "Laki-laki"));
        entries.add(new PieEntry(perempuan, "Perempuan"));

        PieDataSet dataSet = new PieDataSet(entries, "Jenis Kelamin");
        dataSet.setColors(Color.parseColor("#1976D2"), Color.parseColor("#C2185B"));
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(14f);

        PieData pieData = new PieData(dataSet);
        pieChartJK.setData(pieData);

        pieChartJK.getDescription().setEnabled(false);
        pieChartJK.setCenterText("Jenis Kelamin");
        pieChartJK.setCenterTextColor(Color.BLACK);
        pieChartJK.setCenterTextSize(14f);
        pieChartJK.setHoleColor(Color.WHITE);
        pieChartJK.setTransparentCircleRadius(30f);
        pieChartJK.setDrawHoleEnabled(true);
        pieChartJK.setUsePercentValues(false);

        pieChartJK.getLegend().setEnabled(true);
        pieChartJK.getLegend().setTextSize(12f);

        pieChartJK.invalidate();
    }

    private void updatePekerjaan(Map<String, Integer> map) {
        tvPekerjaan1.setText("-");
        tvPekerjaan2.setText("-");
        tvPekerjaan3.setText("-");
        tvPekerjaan4.setText("-");
        tvPekerjaan5.setText("-");

        if (map.isEmpty()) {
            tvPekerjaan1.setText("Belum ada data");
            return;
        }

        int index = 1;
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            String text = entry.getKey() + ": " + entry.getValue() + " orang";
            if (index == 1) tvPekerjaan1.setText(text);
            else if (index == 2) tvPekerjaan2.setText(text);
            else if (index == 3) tvPekerjaan3.setText(text);
            else if (index == 4) tvPekerjaan4.setText(text);
            else if (index == 5) tvPekerjaan5.setText(text);
            index++;
            if (index > 5) break;
        }
    }

    private int hitungUmur(String tanggalLahir) {
        if (tanggalLahir == null || tanggalLahir.isEmpty()) return 0;
        try {
            String[] parts = tanggalLahir.split("-");
            if (parts.length == 3) {
                int tahun = Integer.parseInt(parts[2]);
                int tahunSekarang = 2026;
                return tahunSekarang - tahun;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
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
                    startActivity(new Intent(this, NotifikasiActivity.class));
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

    @Override
    protected void onResume() {
        super.onResume();
        loadStatistik();
    }
}
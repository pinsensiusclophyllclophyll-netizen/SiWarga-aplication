package com.example.siwarga;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.util.ArrayList;

public class StatistikActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView tvTotalWarga, tvLakiLaki, tvPerempuan, tvKK;
    private TextView tvPersenLaki, tvPersenPerempuan;
    private BarChart barChartUsia;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistik);

        btnBack = findViewById(R.id.btnBack);
        tvTotalWarga = findViewById(R.id.tvTotalWarga);
        tvLakiLaki = findViewById(R.id.tvLakiLaki);
        tvPerempuan = findViewById(R.id.tvPerempuan);
        tvKK = findViewById(R.id.tvKK);
        tvPersenLaki = findViewById(R.id.tvPersenLaki);
        tvPersenPerempuan = findViewById(R.id.tvPersenPerempuan);
        barChartUsia = findViewById(R.id.barChartUsia);

        loadData();
        setupBarChart();

        btnBack.setOnClickListener(v -> finish());
    }

    private void loadData() {
        tvTotalWarga.setText("1.250");
        tvLakiLaki.setText("620");
        tvPerempuan.setText("630");
        tvKK.setText("450");
        tvPersenLaki.setText("49.6%");
        tvPersenPerempuan.setText("50.4%");
    }

    private void setupBarChart() {
        ArrayList<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(0, 180));  // 0-14
        entries.add(new BarEntry(1, 245));  // 15-24
        entries.add(new BarEntry(2, 320));  // 25-34
        entries.add(new BarEntry(3, 280));  // 35-44
        entries.add(new BarEntry(4, 150));  // 45-54
        entries.add(new BarEntry(5, 75));   // 55-64

        BarDataSet dataSet = new BarDataSet(entries, "Jumlah");
        dataSet.setColor(Color.parseColor("#2E7D32"));
        dataSet.setValueTextColor(Color.parseColor("#424242"));
        dataSet.setValueTextSize(10f);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.6f);

        barChartUsia.setData(barData);

        // X Axis
        XAxis xAxis = barChartUsia.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(
                new String[]{"0-14", "15-24", "25-34", "35-44", "45-54", "55+"}
        ));
        xAxis.setTextSize(10f);
        xAxis.setTextColor(Color.parseColor("#757575"));
        xAxis.setDrawGridLines(false);
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);

        // Y Axis
        barChartUsia.getAxisLeft().setTextColor(Color.parseColor("#757575"));
        barChartUsia.getAxisRight().setEnabled(false);

        // Styling
        barChartUsia.getDescription().setEnabled(false);
        barChartUsia.getLegend().setEnabled(false);
        barChartUsia.setDrawGridBackground(false);
        barChartUsia.setFitBars(true);
        barChartUsia.animateY(1000);
        barChartUsia.invalidate();
    }
}
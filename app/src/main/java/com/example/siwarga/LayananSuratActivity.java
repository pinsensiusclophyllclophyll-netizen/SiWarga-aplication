package com.example.siwarga;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Map;

public class LayananSuratActivity extends AppCompatActivity implements SuratAdapter.OnSuratClickListener {

    private ImageView btnBack;
    private RecyclerView rvSurat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_layanan_surat);

        btnBack = findViewById(R.id.btnBack);
        rvSurat = findViewById(R.id.rvSurat);

        SuratAdapter adapter = new SuratAdapter(this);
        rvSurat.setLayoutManager(new LinearLayoutManager(this));
        rvSurat.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    public void onSuratClick(Map<String, String> surat) {
        // Ambil data dari map
        String namaSurat = surat.get("nama");
        String jenisSurat = surat.get("jenis");

        // Kirim ke FormSuratActivity
        Intent intent = new Intent(LayananSuratActivity.this, FormSuratActivity.class);
        intent.putExtra("NAMA_SURAT", namaSurat);
        intent.putExtra("JENIS_SURAT", jenisSurat);
        startActivity(intent);
    }
}
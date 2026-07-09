package com.example.siwarga;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ListWargaActivity extends AppCompatActivity {

    private ImageView btnBack;
    private EditText etSearch;
    private RecyclerView rvWarga;
    private TextView tvTotalWarga;
    private DatabaseHelper dbHelper;
    private WargaAdapter adapter;
    private List<Warga> allWargaList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_warga);

        dbHelper = new DatabaseHelper(this);

        btnBack = findViewById(R.id.btnBack);
        etSearch = findViewById(R.id.etSearch);
        rvWarga = findViewById(R.id.rvWarga);
        tvTotalWarga = findViewById(R.id.tvTotalWarga);

        // Load semua data
        allWargaList = dbHelper.getAllWarga();
        tvTotalWarga.setText("Total: " + allWargaList.size() + " warga");

        // Setup RecyclerView
        adapter = new WargaAdapter(allWargaList, this);
        rvWarga.setLayoutManager(new LinearLayoutManager(this));
        rvWarga.setAdapter(adapter);

        // Search functionality
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchWarga(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void searchWarga(String keyword) {
        if (keyword.isEmpty()) {
            adapter.updateList(allWargaList);
            tvTotalWarga.setText("Total: " + allWargaList.size() + " warga");
            return;
        }

        List<Warga> hasil = dbHelper.searchWarga(keyword);
        adapter.updateList(hasil);
        tvTotalWarga.setText("Ditemukan: " + hasil.size() + " warga");
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data saat kembali dari tambah warga
        allWargaList = dbHelper.getAllWarga();
        adapter.updateList(allWargaList);
        tvTotalWarga.setText("Total: " + allWargaList.size() + " warga");
    }
}
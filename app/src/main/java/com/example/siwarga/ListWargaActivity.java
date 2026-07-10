package com.example.siwarga;

import android.content.Intent;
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

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class ListWargaActivity extends AppCompatActivity {

    private ImageView btnBack;
    private EditText etSearch;
    private RecyclerView rvWarga;
    private TextView tvTotalWarga;
    private FloatingActionButton fabTambahWarga;
    private BottomNavigationView bottomNavigation;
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
        fabTambahWarga = findViewById(R.id.fabTambahWarga);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        allWargaList = dbHelper.getAllWarga();
        tvTotalWarga.setText("Total: " + allWargaList.size() + " warga");

        adapter = new WargaAdapter(allWargaList, this);
        rvWarga.setLayoutManager(new LinearLayoutManager(this));
        rvWarga.setAdapter(adapter);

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

        // FAB - Buka Form Tambah Warga (Manual)
        fabTambahWarga.setOnClickListener(v -> {
            Intent intent = new Intent(ListWargaActivity.this, TambahWargaActivity.class);
            startActivity(intent);
        });

        setupBottomNavigation();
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
    }

    @Override
    protected void onResume() {
        super.onResume();
        allWargaList = dbHelper.getAllWarga();
        adapter.updateList(allWargaList);
        tvTotalWarga.setText("Total: " + allWargaList.size() + " warga");
    }
}
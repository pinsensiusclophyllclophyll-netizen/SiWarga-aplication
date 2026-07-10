package com.example.siwarga;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ProfilActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profil);

        prefs = getSharedPreferences("SiWargaPrefs", MODE_PRIVATE);

        TextView tvAvatar = findViewById(R.id.tvAvatar);
        TextView tvNama = findViewById(R.id.tvNamaProfil);
        TextView tvEmail = findViewById(R.id.tvEmailProfil);
        ImageView btnBack = findViewById(R.id.btnBack);
        Button btnLogout = findViewById(R.id.btnLogout);
        LinearLayout menuEdit = findViewById(R.id.menuEditProfil);
        LinearLayout menuPassword = findViewById(R.id.menuGantiPassword);
        LinearLayout menuNotif = findViewById(R.id.menuNotifikasi);
        LinearLayout menuTentang = findViewById(R.id.menuTentang);
        LinearLayout menuBantuan = findViewById(R.id.menuBantuan);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        String nama = prefs.getString("nama", "User");
        String email = prefs.getString("username", "user@gmail.com");

        if (nama.length() > 0) {
            tvAvatar.setText(String.valueOf(Character.toUpperCase(nama.charAt(0))));
        } else {
            tvAvatar.setText("U");
        }
        tvNama.setText(nama);
        tvEmail.setText(email);

        btnBack.setOnClickListener(v -> finish());

        menuEdit.setOnClickListener(v -> Toast.makeText(this, "Edit Profil", Toast.LENGTH_SHORT).show());
        menuPassword.setOnClickListener(v -> Toast.makeText(this, "Ganti Password", Toast.LENGTH_SHORT).show());
        menuNotif.setOnClickListener(v -> Toast.makeText(this, "Notifikasi", Toast.LENGTH_SHORT).show());

        menuTentang.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Tentang SiWarga")
                    .setMessage("SiWarga v1.0.0\nSistem Informasi Warga\nDesa Sukamaju")
                    .setPositiveButton("Tutup", null)
                    .show();
        });

        menuBantuan.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Bantuan")
                    .setMessage("Hubungi admin desa untuk bantuan.")
                    .setPositiveButton("Tutup", null)
                    .show();
        });

        btnLogout.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Keluar Akun")
                    .setMessage("Yakin ingin keluar?")
                    .setPositiveButton("Keluar", (dialog, which) -> {
                        prefs.edit().clear().apply();
                        Intent intent = new Intent(ProfilActivity.this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("Batal", null)
                    .show();
        });

        setupBottomNavigation();
    }

    private void setupBottomNavigation() {
        if (bottomNavigation != null) {
            // HAPUS: bottomNavigation.setSelectedItemId(R.id.nav_profil);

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
                    return true;
                }
                return false;
            });
        }
    }
}
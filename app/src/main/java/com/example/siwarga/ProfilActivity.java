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

public class ProfilActivity extends AppCompatActivity {

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profil);

        prefs = getSharedPreferences("SiWargaPrefs", MODE_PRIVATE);

        try {
            // Init views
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

            // Get data
            String nama = prefs.getString("nama", "User");
            String email = prefs.getString("username", "user@gmail.com");

            // Set data
            if (nama.length() > 0) {
                tvAvatar.setText(String.valueOf(Character.toUpperCase(nama.charAt(0))));
            } else {
                tvAvatar.setText("U");
            }
            tvNama.setText(nama);
            tvEmail.setText(email);

            // Back button
            if (btnBack != null) {
                btnBack.setOnClickListener(v -> finish());
            }

            // Menu clicks
            if (menuEdit != null) {
                menuEdit.setOnClickListener(v ->
                        Toast.makeText(this, "Edit Profil", Toast.LENGTH_SHORT).show()
                );
            }

            if (menuPassword != null) {
                menuPassword.setOnClickListener(v ->
                        Toast.makeText(this, "Ganti Password", Toast.LENGTH_SHORT).show()
                );
            }

            if (menuNotif != null) {
                menuNotif.setOnClickListener(v ->
                        Toast.makeText(this, "Notifikasi", Toast.LENGTH_SHORT).show()
                );
            }

            if (menuTentang != null) {
                menuTentang.setOnClickListener(v -> {
                    new AlertDialog.Builder(this)
                            .setTitle("Tentang SiWarga")
                            .setMessage("SiWarga v1.0.0\nSistem Informasi Warga\nDesa Sukamaju")
                            .setPositiveButton("Tutup", null)
                            .show();
                });
            }

            if (menuBantuan != null) {
                menuBantuan.setOnClickListener(v -> {
                    new AlertDialog.Builder(this)
                            .setTitle("Bantuan")
                            .setMessage("Hubungi admin desa untuk bantuan.")
                            .setPositiveButton("Tutup", null)
                            .show();
                });
            }

            // Logout
            if (btnLogout != null) {
                btnLogout.setOnClickListener(v -> {
                    new AlertDialog.Builder(this)
                            .setTitle("Keluar Akun")
                            .setMessage("Yakin ingin keluar?")
                            .setPositiveButton("Keluar", (dialog, which) -> {
                                SharedPreferences.Editor editor = prefs.edit();
                                editor.clear();
                                editor.apply();

                                Intent intent = new Intent(ProfilActivity.this, LoginActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);
                                finish();
                            })
                            .setNegativeButton("Batal", null)
                            .show();
                });
            }

        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }
}
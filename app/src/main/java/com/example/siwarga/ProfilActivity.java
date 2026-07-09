package com.example.siwarga;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class ProfilActivity extends AppCompatActivity {

    private ImageView btnBack; // ← Deklarasi baru
    private TextView tvNamaProfil, tvEmailProfil;
    private MaterialButton btnLogout;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profil);

        prefs = getSharedPreferences("SiWargaPrefs", MODE_PRIVATE);

        // Inisialisasi semua View
        btnBack = findViewById(R.id.btnBack); // ← Ini harus ada!
        tvNamaProfil = findViewById(R.id.tvNamaProfil);
        tvEmailProfil = findViewById(R.id.tvEmailProfil);
        btnLogout = findViewById(R.id.btnLogout);

        // Tampilkan data user
        String nama = prefs.getString("nama", "Petugas Desa");
        String username = prefs.getString("username", "admin");
        tvNamaProfil.setText(nama);
        tvEmailProfil.setText(username + "@siwarga.id");

        // ✅ FIX: Tombol Kembali (pojok kiri atas)
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Kembali ke halaman sebelumnya (Dashboard)
            }
        });

        // Logout
        btnLogout.setOnClickListener(v -> {
            SharedPreferences.Editor editor = prefs.edit();
            editor.clear();
            editor.apply();

            Toast.makeText(this, "Logout berhasil!", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(ProfilActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
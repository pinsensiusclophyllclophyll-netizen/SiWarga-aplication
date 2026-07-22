package com.example.siwarga;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;

public class ProfilActivity extends AppCompatActivity {

    private SharedPreferences prefs;
    private BottomNavigationView bottomNavigation;
    private ImageView ivFotoProfil;
    private TextView tvAvatar;
    private FrameLayout frameFotoProfil;

    // Untuk pilih gambar dari galeri
    private ActivityResultLauncher<Intent> pickImageLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profil);

        prefs = getSharedPreferences("SiWargaPrefs", MODE_PRIVATE);

        // Init Views
        ivFotoProfil = findViewById(R.id.ivFotoProfil);
        tvAvatar = findViewById(R.id.tvAvatar);
        frameFotoProfil = findViewById(R.id.frameFotoProfil);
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

        // Load data profil
        String nama = prefs.getString("nama", "User");
        String email = prefs.getString("username", "user@gmail.com");

        tvNama.setText(nama);
        tvEmail.setText(email);

        // ===== SETUP FOTO PROFIL =====
        setupFotoProfil(nama);

        // Klik foto profil untuk ganti
        frameFotoProfil.setOnClickListener(v -> pilihFotoProfil());

        // Back Button
        btnBack.setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        // ===== AKUN SAYA =====
        menuEdit.setOnClickListener(v -> showEditProfilDialog(nama, email));
        menuPassword.setOnClickListener(v -> showGantiPasswordDialog());

        // ===== PREFERENSI =====
        menuNotif.setOnClickListener(v -> {
            Intent intent = new Intent(this, NotifikasiActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            finish();
        });

        menuTentang.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Tentang SiWarga")
                    .setMessage("SiWarga v1.0.0\n\nSistem Informasi Warga\nAplikasi Manajemen Data Warga untuk Perangkat Desa\n\n© 2026 SiWarga. Semua hak dilindungi.")
                    .setPositiveButton("Tutup", null)
                    .show();
        });

        menuBantuan.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Pusat Bantuan")
                    .setMessage("Hubungi admin desa untuk bantuan:\n\n📧 Email: admin@desasukamaju.id\n📱 WhatsApp: 0812-3456-7890\n\nJam Layanan:\nSenin - Jumat, 08:00 - 16:00")
                    .setPositiveButton("Tutup", null)
                    .show();
        });

        // Logout
        btnLogout.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Keluar Akun")
                    .setMessage("Yakin ingin keluar dari akun?")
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

        // ===== SETUP PICKER GAMBAR =====
        setupPickImageLauncher();

        // Bottom Navigation
        setupBottomNavigation();
    }

    // ===== SETUP FOTO PROFIL =====
    private void setupFotoProfil(String nama) {
        // Cek apakah ada foto yang tersimpan
        File fileFoto = new File(getFilesDir(), "foto_profil.jpg");

        if (fileFoto.exists()) {
            // Tampilkan foto dari file
            try {
                FileInputStream fis = new FileInputStream(fileFoto);
                Bitmap bitmap = BitmapFactory.decodeStream(fis);
                ivFotoProfil.setImageBitmap(bitmap);
                ivFotoProfil.setVisibility(ImageView.VISIBLE);
                tvAvatar.setVisibility(TextView.GONE);
                fis.close();
            } catch (Exception e) {
                e.printStackTrace();
                tampilkanAvatarHuruf(nama);
            }
        } else {
            // Tampilkan huruf pertama nama
            tampilkanAvatarHuruf(nama);
        }
    }

    private void tampilkanAvatarHuruf(String nama) {
        ivFotoProfil.setVisibility(ImageView.GONE);
        tvAvatar.setVisibility(TextView.VISIBLE);

        if (nama != null && nama.length() > 0) {
            tvAvatar.setText(String.valueOf(Character.toUpperCase(nama.charAt(0))));
        } else {
            tvAvatar.setText("U");
        }
    }

    // ===== PILIH FOTO DARI GALERI =====
    private void pilihFotoProfil() {
        // Minta izin jika perlu
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_MEDIA_IMAGES}, 100);
                return;
            }
        } else {
            // Android 12 ke bawah
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 100);
                return;
            }
        }

        // Buka galeri
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        pickImageLauncher.launch(intent);
    }

    // ===== LAUNCHER UNTUK HASIL PILIH GAMBAR =====
    private void setupPickImageLauncher() {
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        if (imageUri != null) {
                            simpanFotoProfil(imageUri);
                        }
                    }
                }
        );
    }

    // ===== SIMPAN FOTO PROFIL =====
    private void simpanFotoProfil(Uri imageUri) {
        try {
            // Decode gambar
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);

            // Resize agar tidak terlalu besar (max 300x300)
            bitmap = Bitmap.createScaledBitmap(bitmap, 300, 300, true);

            // Simpan ke internal storage
            File fileFoto = new File(getFilesDir(), "foto_profil.jpg");
            FileOutputStream fos = new FileOutputStream(fileFoto);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, fos);
            fos.flush();
            fos.close();

            // Tampilkan foto baru
            ivFotoProfil.setImageBitmap(bitmap);
            ivFotoProfil.setVisibility(ImageView.VISIBLE);
            tvAvatar.setVisibility(TextView.GONE);

            Toast.makeText(this, "Foto profil berhasil diperbarui!", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Gagal menyimpan foto!", Toast.LENGTH_SHORT).show();
        }
    }

    // ===== DIALOG EDIT PROFIL =====
    private void showEditProfilDialog(String namaLama, String emailLama) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Profil");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);

        EditText etNama = new EditText(this);
        etNama.setHint("Nama Lengkap");
        etNama.setText(namaLama);
        layout.addView(etNama);

        EditText etEmail = new EditText(this);
        etEmail.setHint("Email");
        etEmail.setText(emailLama);
        etEmail.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        layout.addView(etEmail);

        builder.setView(layout);

        builder.setPositiveButton("Simpan", (dialog, which) -> {
            String namaBaru = etNama.getText().toString().trim();
            String emailBaru = etEmail.getText().toString().trim();

            if (!namaBaru.isEmpty()) {
                prefs.edit()
                        .putString("nama", namaBaru)
                        .putString("username", emailBaru)
                        .apply();

                TextView tvNama = findViewById(R.id.tvNamaProfil);
                TextView tvEmail = findViewById(R.id.tvEmailProfil);
                tvNama.setText(namaBaru);
                tvEmail.setText(emailBaru);

                // Jika tidak ada foto, update huruf avatar
                if (ivFotoProfil.getVisibility() == ImageView.GONE) {
                    tvAvatar.setText(String.valueOf(Character.toUpperCase(namaBaru.charAt(0))));
                }

                Toast.makeText(this, "Profil berhasil diperbarui!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Nama tidak boleh kosong!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Batal", null);
        builder.show();
    }

    // ===== DIALOG GANTI PASSWORD =====
    private void showGantiPasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Ganti Password");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);

        EditText etPasswordLama = new EditText(this);
        etPasswordLama.setHint("Password Lama");
        etPasswordLama.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etPasswordLama);

        EditText etPasswordBaru = new EditText(this);
        etPasswordBaru.setHint("Password Baru");
        etPasswordBaru.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etPasswordBaru);

        EditText etKonfirmasi = new EditText(this);
        etKonfirmasi.setHint("Konfirmasi Password Baru");
        etKonfirmasi.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etKonfirmasi);

        builder.setView(layout);

        builder.setPositiveButton("Simpan", (dialog, which) -> {
            String passLama = etPasswordLama.getText().toString();
            String passBaru = etPasswordBaru.getText().toString();
            String konfirmasi = etKonfirmasi.getText().toString();

            if (passLama.isEmpty() || passBaru.isEmpty() || konfirmasi.isEmpty()) {
                Toast.makeText(this, "Semua field harus diisi!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!passBaru.equals(konfirmasi)) {
                Toast.makeText(this, "Password baru tidak cocok!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (passBaru.length() < 6) {
                Toast.makeText(this, "Password minimal 6 karakter!", Toast.LENGTH_SHORT).show();
                return;
            }

            prefs.edit().putString("password", passBaru).apply();
            Toast.makeText(this, "Password berhasil diubah!", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Batal", null);
        builder.show();
    }

    // ===== BOTTOM NAVIGATION =====
    private void setupBottomNavigation() {
        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(R.id.nav_profil);

            bottomNavigation.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();

                if (itemId == R.id.nav_beranda) {
                    Intent intent = new Intent(this, DashboardActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                    finish();
                    return true;
                } else if (itemId == R.id.nav_notifikasi) {
                    Intent intent = new Intent(this, NotifikasiActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                    finish();
                    return true;
                } else if (itemId == R.id.nav_profil) {
                    return true;
                }
                return false;
            });
        }
    }

    // ===== HANDLE PERMISSION RESULT =====
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                pilihFotoProfil();
            } else {
                Toast.makeText(this, "Izin diperlukan untuk memilih foto!", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
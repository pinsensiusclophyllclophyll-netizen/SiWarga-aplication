package com.example.siwarga;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etUsername, etPassword;
    private CheckBox cbIngatSaya;
    private MaterialButton btnLogin, btnGoogleLogin;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        prefs = getSharedPreferences("SiWargaPrefs", MODE_PRIVATE);

        // Cek jika sudah login sebelumnya - auto redirect ke Dashboard
        if (prefs.getBoolean("isLoggedIn", false)) {
            startActivity(new Intent(this, DashboardActivity.class));
            finish();
            return;
        }

        // Inisialisasi semua View
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        cbIngatSaya = findViewById(R.id.cbIngatSaya);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoogleLogin = findViewById(R.id.btnGoogleLogin);

        // ============================================
        // LOGIN BIASA (Username & Password)
        // ============================================
        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            // Validasi input kosong
            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Username dan password wajib diisi!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Cek kredensial (hardcoded untuk demo)
            if (username.equals("admin") && password.equals("admin123")) {
                simpanSession(username, "Petugas Desa Sukamaju");
                Toast.makeText(this, "Login berhasil! Selamat datang.", Toast.LENGTH_LONG).show();
                startActivity(new Intent(this, DashboardActivity.class));
                finish();
            } else {
                Toast.makeText(this,
                        "Username atau password salah!\n\nGunakan:\nUsername: admin\nPassword: admin123",
                        Toast.LENGTH_LONG).show();
            }
        });

        // ============================================
        // LOGIN GOOGLE (Dialog Estetik)
        // ============================================
        btnGoogleLogin.setOnClickListener(v -> tampilkanDialogGoogleEstetik());
    }

    /**
     * Menampilkan Dialog Login Google yang Estetik
     */
    private void tampilkanDialogGoogleEstetik() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_google_login_beautiful, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        // Buat background dialog transparan agar card terlihat estetik
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        // Inisialisasi View di dalam dialog
        TextInputEditText etEmail = dialogView.findViewById(R.id.etEmailGoogle);
        Button btnLanjut = dialogView.findViewById(R.id.btnLanjut);

        // Tombol "Berikutnya"
        btnLanjut.setOnClickListener(view -> {
            String email = etEmail.getText().toString().trim();

            // Validasi email
            if (email.isEmpty()) {
                etEmail.setError("Email tidak boleh kosong!");
                etEmail.requestFocus();
                return;
            }

            if (!email.contains("@") || !email.contains(".")) {
                etEmail.setError("Masukkan alamat email yang valid!");
                etEmail.requestFocus();
                return;
            }

            if (!email.endsWith("@gmail.com")) {
                etEmail.setError("Gunakan akun Gmail (@gmail.com)");
                etEmail.requestFocus();
                return;
            }

            // Tutup dialog
            dialog.dismiss();

            // Tampilkan loading
            btnGoogleLogin.setEnabled(false);
            btnGoogleLogin.setText("Memproses...");

            // Simulasi proses login (delay 1.5 detik)
            new android.os.Handler().postDelayed(() -> {
                // Ambil nama dari email
                String nama = email.split("@")[0]
                        .replace(".", " ")
                        .replace("_", " ");
                if (nama.length() > 0) {
                    nama = Character.toUpperCase(nama.charAt(0)) + nama.substring(1);
                }

                // Simpan session
                simpanSession(email, nama);

                Toast.makeText(LoginActivity.this,
                        "Berhasil login sebagai " + email,
                        Toast.LENGTH_LONG).show();

                // Pindah ke Dashboard
                Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();

                // Reset tombol
                btnGoogleLogin.setEnabled(true);
                btnGoogleLogin.setText("Login dengan Akun Google");
            }, 1500);
        });

        dialog.show();
    }

    /**
     * Simpan data session ke SharedPreferences
     */
    private void simpanSession(String username, String nama) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean("isLoggedIn", true);
        editor.putString("username", username);
        editor.putString("nama", nama);
        editor.putBoolean("rememberMe", cbIngatSaya.isChecked());
        editor.apply();
    }
}
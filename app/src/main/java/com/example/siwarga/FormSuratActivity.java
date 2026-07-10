package com.example.siwarga;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class FormSuratActivity extends AppCompatActivity {

    EditText etNama, etNIK, etTempatLahir, etTanggalLahir, etAlamat, etRTRW, etKeperluan;
    Button btnProses;
    ImageView btnBack;
    TextView tvJudul;
    String namaSurat, jenisSurat;
    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form_surat);

        prefs = getSharedPreferences("DataSuratPrefs", MODE_PRIVATE);

        // AMBIL DATA DARI INTENT
        if (getIntent() != null) {
            namaSurat = getIntent().getStringExtra("NAMA_SURAT");
            jenisSurat = getIntent().getStringExtra("JENIS_SURAT");
        }

        // Default jika null
        if (namaSurat == null) namaSurat = "Surat Keterangan";
        if (jenisSurat == null) jenisSurat = "Keterangan";

        // Init views
        etNama = findViewById(R.id.etNama);
        etNIK = findViewById(R.id.etNIK);
        etTempatLahir = findViewById(R.id.etTempatLahir);
        etTanggalLahir = findViewById(R.id.etTanggalLahir);
        etAlamat = findViewById(R.id.etAlamat);
        etRTRW = findViewById(R.id.etRTRW);
        etKeperluan = findViewById(R.id.etKeperluan);
        btnProses = findViewById(R.id.btnProses);
        btnBack = findViewById(R.id.btnBack);
        tvJudul = findViewById(R.id.tvJudul);

        // SET JUDUL FORM SESUAI SURAT YANG DIPILIH
        tvJudul.setText("Formulir: " + namaSurat);

        // Load data lama
        etNama.setText(prefs.getString("nama", ""));
        etNIK.setText(prefs.getString("nik", ""));
        etTempatLahir.setText(prefs.getString("tempat_lahir", ""));
        etTanggalLahir.setText(prefs.getString("tanggal_lahir", ""));
        etAlamat.setText(prefs.getString("alamat", ""));
        etRTRW.setText(prefs.getString("rt_rw", ""));
        etKeperluan.setText(prefs.getString("keperluan", ""));

        // Date picker
        etTanggalLahir.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, day) -> {
                etTanggalLahir.setText(day + "-" + (month + 1) + "-" + year);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnBack.setOnClickListener(v -> finish());
        btnProses.setOnClickListener(v -> proses());
    }

    void proses() {
        String nama = etNama.getText().toString().trim();
        String nik = etNIK.getText().toString().trim();
        String tempat = etTempatLahir.getText().toString().trim();
        String tanggal = etTanggalLahir.getText().toString().trim();
        String alamat = etAlamat.getText().toString().trim();
        String rtrw = etRTRW.getText().toString().trim();
        String keperluan = etKeperluan.getText().toString().trim();

        if (nama.isEmpty()) { etNama.setError("Wajib diisi!"); return; }
        if (nik.length() != 16) { etNIK.setError("NIK harus 16 digit!"); return; }
        if (tempat.isEmpty()) { etTempatLahir.setError("Wajib diisi!"); return; }
        if (tanggal.isEmpty()) { etTanggalLahir.setError("Wajib diisi!"); return; }
        if (alamat.isEmpty()) { etAlamat.setError("Wajib diisi!"); return; }

        // Simpan data + NAMA SURAT
        SharedPreferences.Editor e = prefs.edit();
        e.putString("nama", nama);
        e.putString("nik", nik);
        e.putString("tempat_lahir", tempat);
        e.putString("tanggal_lahir", tanggal);
        e.putString("alamat", alamat);
        e.putString("rt_rw", rtrw);
        e.putString("keperluan", keperluan);
        e.putString("nama_surat", namaSurat);  // PENTING!
        e.putString("jenis_surat", jenisSurat); // PENTING!
        e.apply();

        NotificationHelper.kirim(this,
                "SiWarga • Pengajuan Surat Diterima",
                "Pengajuan " + namaSurat + " atas nama " + nama + " sedang diproses.");

        // Kirim ke Preview
        Intent i = new Intent(this, PreviewSuratActivity.class);
        i.putExtra("JENIS_SURAT", jenisSurat);
        i.putExtra("NAMA_SURAT", namaSurat);
        startActivity(i);
        finish();
    }
}
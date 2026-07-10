package com.example.siwarga;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class EditWargaActivity extends AppCompatActivity {

    EditText etNama, etNIK, etTempatLahir, etTanggalLahir, etAlamat, etRTRW, etPekerjaan, etNoHp;
    RadioGroup rgJenisKelamin;
    CheckBox cbKepalaKeluarga;
    Button btnSimpan;
    ImageView btnBack;
    DatabaseHelper dbHelper;
    String wargaId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tambah_warga); // Reuse layout

        dbHelper = new DatabaseHelper(this);
        wargaId = getIntent().getStringExtra("WARGA_ID");

        etNama = findViewById(R.id.etNama);
        etNIK = findViewById(R.id.etNIK);
        etTempatLahir = findViewById(R.id.etTempatLahir);
        etTanggalLahir = findViewById(R.id.etTanggalLahir);
        etAlamat = findViewById(R.id.etAlamat);
        etRTRW = findViewById(R.id.etRTRW);
        etPekerjaan = findViewById(R.id.etPekerjaan);
        etNoHp = findViewById(R.id.etNoHp);
        rgJenisKelamin = findViewById(R.id.rgJenisKelamin);
        cbKepalaKeluarga = findViewById(R.id.cbKepalaKeluarga);
        btnSimpan = findViewById(R.id.btnSimpan);
        btnBack = findViewById(R.id.btnBack);

        setTitle("Edit Data Warga");
        btnSimpan.setText("UPDATE DATA");

        loadDataWarga();

        etTanggalLahir.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, day) -> {
                etTanggalLahir.setText(day + "-" + (month + 1) + "-" + year);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnBack.setOnClickListener(v -> finish());
        btnSimpan.setOnClickListener(v -> updateWarga());
    }

    private void loadDataWarga() {
        if (wargaId == null) {
            Toast.makeText(this, "Data tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Warga warga = dbHelper.getWargaById(wargaId);
        if (warga != null) {
            etNama.setText(warga.getNama());
            etNIK.setText(warga.getNik());
            etTempatLahir.setText(warga.getTempatLahir());
            etTanggalLahir.setText(warga.getTanggalLahir());
            etAlamat.setText(warga.getAlamat());
            etRTRW.setText(warga.getRtRw());
            etPekerjaan.setText(warga.getPekerjaan());
            etNoHp.setText(warga.getNoHp());

            if ("Laki-laki".equals(warga.getJenisKelamin())) {
                rgJenisKelamin.check(R.id.rbLaki);
            } else if ("Perempuan".equals(warga.getJenisKelamin())) {
                rgJenisKelamin.check(R.id.rbPerempuan);
            }

            cbKepalaKeluarga.setChecked(warga.isKepalaKeluarga());
        }
    }

    private void updateWarga() {
        String nama = etNama.getText().toString().trim();
        String nik = etNIK.getText().toString().trim();
        String tempat = etTempatLahir.getText().toString().trim();
        String tanggal = etTanggalLahir.getText().toString().trim();
        String alamat = etAlamat.getText().toString().trim();
        String rtrw = etRTRW.getText().toString().trim();
        String pekerjaan = etPekerjaan.getText().toString().trim();
        String noHp = etNoHp.getText().toString().trim();

        int selectedId = rgJenisKelamin.getCheckedRadioButtonId();
        String jk = "";
        if (selectedId == R.id.rbLaki) jk = "Laki-laki";
        else if (selectedId == R.id.rbPerempuan) jk = "Perempuan";

        boolean isKepalaKeluarga = cbKepalaKeluarga.isChecked();

        if (nama.isEmpty() || nik.isEmpty() || tempat.isEmpty() ||
                tanggal.isEmpty() || alamat.isEmpty()) {
            Toast.makeText(this, "Lengkapi semua data wajib!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (nik.length() != 16) {
            etNIK.setError("NIK harus 16 digit!");
            return;
        }

        Warga warga = new Warga();
        warga.setId(wargaId);
        warga.setNama(nama);
        warga.setNik(nik);
        warga.setTempatLahir(tempat);
        warga.setTanggalLahir(tanggal);
        warga.setAlamat(alamat);
        warga.setRtRw(rtrw);
        warga.setJenisKelamin(jk);
        warga.setPekerjaan(pekerjaan);
        warga.setNoHp(noHp);
        warga.setKepalaKeluarga(isKepalaKeluarga);

        if (dbHelper.updateWarga(warga)) {
            Toast.makeText(this, "Data berhasil diupdate!", Toast.LENGTH_LONG).show();

            NotificationHelper.kirim(this,
                    "SiWarga • Data Warga Diperbarui",
                    "Data warga atas nama " + nama + " berhasil diperbarui.");

            finish();
        } else {
            Toast.makeText(this, "Gagal mengupdate data!", Toast.LENGTH_LONG).show();
        }
    }
}
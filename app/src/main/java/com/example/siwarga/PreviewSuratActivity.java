package com.example.siwarga;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Environment;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PreviewSuratActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView tvJudulSurat, tvJenisSurat, tvNomorSurat;
    private TextView tvNama, tvNIK, tvTempatLahir, tvTanggalLahir;
    private TextView tvAlamat, tvRTRW, tvKeperluan;
    private MaterialButton btnDownload;

    private String jenisSurat, namaSurat;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_preview_surat);

        prefs = getSharedPreferences("DataSuratPrefs", MODE_PRIVATE);

        btnBack = findViewById(R.id.btnBack);
        tvJudulSurat = findViewById(R.id.tvJudulSurat);
        tvJenisSurat = findViewById(R.id.tvJenisSurat);
        tvNomorSurat = findViewById(R.id.tvNomorSurat);
        tvNama = findViewById(R.id.tvNama);
        tvNIK = findViewById(R.id.tvNIK);
        tvTempatLahir = findViewById(R.id.tvTempatLahir);
        tvTanggalLahir = findViewById(R.id.tvTanggalLahir);
        tvAlamat = findViewById(R.id.tvAlamat);
        tvRTRW = findViewById(R.id.tvRTRW);
        tvKeperluan = findViewById(R.id.tvKeperluan);
        btnDownload = findViewById(R.id.btnDownload);

        // AMBIL DATA DARI INTENT
        if (getIntent() != null) {
            jenisSurat = getIntent().getStringExtra("JENIS_SURAT");
            namaSurat = getIntent().getStringExtra("NAMA_SURAT");
        }

        if (jenisSurat == null) jenisSurat = "Keterangan";
        if (namaSurat == null) namaSurat = "Surat Keterangan";

        tampilkanDataSurat();
        generateNomorSurat();

        btnBack.setOnClickListener(v -> finish());
        btnDownload.setOnClickListener(v -> downloadPDF());
    }

    private void tampilkanDataSurat() {
        String nama = prefs.getString("nama", "-");
        String nik = prefs.getString("nik", "-");
        String tempatLahir = prefs.getString("tempat_lahir", "-");
        String tanggalLahir = prefs.getString("tanggal_lahir", "-");
        String alamat = prefs.getString("alamat", "-");
        String rtRw = prefs.getString("rt_rw", "-");
        String keperluan = prefs.getString("keperluan", "Administrasi");

        // SET JUDUL SESUAI SURAT YANG DIPILIH
        tvJudulSurat.setText(namaSurat);
        tvJenisSurat.setText(namaSurat.toUpperCase());

        tvNama.setText(": " + nama);
        tvNIK.setText(": " + nik);
        tvTempatLahir.setText(": " + tempatLahir);
        tvTanggalLahir.setText(": " + tanggalLahir);
        tvAlamat.setText(": " + alamat);
        tvRTRW.setText(": " + rtRw);
        tvKeperluan.setText(": " + keperluan);
    }

    private void generateNomorSurat() {
        SimpleDateFormat sdf = new SimpleDateFormat("MM/yyyy", Locale.getDefault());
        String tanggal = sdf.format(new Date());
        int nomorAcak = (int)(Math.random() * 999) + 1;

        String nomorSurat = "Nomor: 470/" + nomorAcak + "/DSKMA/" + tanggal;
        tvNomorSurat.setText(nomorSurat);
    }

    private void downloadPDF() {
        try {
            File dir = new File(Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS), "SiWarga");
            if (!dir.exists()) dir.mkdirs();

            String fileName = "Surat_" + jenisSurat.replace(" ", "_") + "_" +
                    System.currentTimeMillis() + ".txt";
            File file = new File(dir, fileName);
            FileOutputStream fos = new FileOutputStream(file);

            String isiSurat = buatIsiSurat();
            fos.write(isiSurat.getBytes());
            fos.close();

            Toast.makeText(this, "Surat berhasil diunduh!\n" + fileName,
                    Toast.LENGTH_LONG).show();

            String namaWarga = prefs.getString("nama", "-");
            NotificationHelper.kirim(this,
                    "SiWarga • Surat Berhasil Dibuat",
                    namaSurat + " atas nama " + namaWarga + " telah berhasil dibuat dan diunduh.");

        } catch (IOException e) {
            Toast.makeText(this, "Gagal mengunduh: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private String buatIsiSurat() {
        String nama = prefs.getString("nama", "-");
        String nik = prefs.getString("nik", "-");
        String tempatLahir = prefs.getString("tempat_lahir", "-");
        String tanggalLahir = prefs.getString("tanggal_lahir", "-");
        String alamat = prefs.getString("alamat", "-");
        String rtRw = prefs.getString("rt_rw", "-");
        String keperluan = prefs.getString("keperluan", "Administrasi");

        return "PEMERINTAH KABUPATEN BOGOR\n" +
                "KECAMATAN SUKAMAJU\n" +
                "DESA SUKAMAJU\n" +
                "Jl. Raya Sukamaju No. 01, Sukamaju, Bogor 16910\n\n" +
                namaSurat.toUpperCase() + "\n" +
                tvNomorSurat.getText().toString() + "\n\n" +
                "Yang bertanda tangan di bawah ini, Kepala Desa Sukamaju,\n" +
                "menerangkan bahwa:\n\n" +
                "Nama              : " + nama + "\n" +
                "NIK               : " + nik + "\n" +
                "Tempat, Tgl Lahir : " + tempatLahir + ", " + tanggalLahir + "\n" +
                "Alamat            : " + alamat + "\n" +
                "RT/RW             : " + rtRw + "\n" +
                "Desa              : Sukamaju\n" +
                "Kecamatan         : Sukamaju\n" +
                "Kabupaten         : Bogor\n\n" +
                "Adalah benar penduduk Desa Sukamaju.\n" +
                "Surat ini dibuat untuk keperluan: " + keperluan + "\n" +
                "Demikian surat keterangan ini dibuat.\n\n" +
                "Sukamaju, " + new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
                .format(new Date()) + "\n" +
                "Kepala Desa Sukamaju\n\n\n" +
                "Ahmad Fauzi";
    }
}
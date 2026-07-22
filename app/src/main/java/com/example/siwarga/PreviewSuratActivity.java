package com.example.siwarga;

import android.content.ContentValues;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class PreviewSuratActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView tvJudulSurat, tvJenisSurat, tvNomorSurat;
    private TextView tvNama, tvNIK, tvTempatLahir, tvTanggalLahir, tvAlamat, tvRTRW, tvKeperluan;
    private MaterialButton btnDownload;

    private SharedPreferences prefs;
    private String nama, nik, tempatLahir, tanggalLahir, alamat, rtRw, keperluan, namaSurat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_preview_surat);

        // Inisialisasi View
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

        // Ambil Data
        prefs = getSharedPreferences("DataSuratPrefs", MODE_PRIVATE);
        nama = prefs.getString("nama", "-");
        nik = prefs.getString("nik", "-");
        tempatLahir = prefs.getString("tempat_lahir", "-");
        tanggalLahir = prefs.getString("tanggal_lahir", "-");
        alamat = prefs.getString("alamat", "-");
        rtRw = prefs.getString("rt_rw", "-");
        keperluan = prefs.getString("keperluan", "-");
        namaSurat = prefs.getString("nama_surat", "Surat Keterangan");

        // Tampilkan Data
        tvJudulSurat.setText("Formulir: " + namaSurat);
        tvJenisSurat.setText(namaSurat.toUpperCase());

        Calendar calendar = Calendar.getInstance();
        int tahun = calendar.get(Calendar.YEAR);
        int bulan = calendar.get(Calendar.MONTH) + 1;
        String romawiBulan = getRomawi(bulan);
        String nomorAcak = String.format("%03d", (int)(Math.random() * 900 + 100));
        tvNomorSurat.setText("Nomor: 470/" + nomorAcak + "/DSKMA/" + romawiBulan + "/" + tahun);

        tvNama.setText(": " + nama);
        tvNIK.setText(": " + nik);
        tvTempatLahir.setText(": " + tempatLahir);
        tvTanggalLahir.setText(": " + tanggalLahir);
        tvAlamat.setText(": " + alamat);
        tvRTRW.setText(": " + rtRw);
        tvKeperluan.setText(": " + keperluan);

        // Setup Tombol
        btnBack.setOnClickListener(v -> finish());

        btnDownload.setOnClickListener(v -> {
            btnDownload.setEnabled(false);
            btnDownload.setText("⏳ Sedang Memproses...");
            generatePDF();
        });
    }

    // ===== FUNGSI GENERATE PDF (LANGSUNG DENGAN CANVAS - LEBIH CEPAT & STABIL) =====
    private void generatePDF() {
        new Thread(() -> {
            try {
                PdfDocument pdfDocument = new PdfDocument();
                PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
                PdfDocument.Page page = pdfDocument.startPage(pageInfo);
                Canvas canvas = page.getCanvas();

                Paint paint = new Paint();
                paint.setColor(Color.BLACK);
                paint.setAntiAlias(true);

                // ===== HEADER =====
                paint.setTextAlign(Paint.Align.CENTER);
                paint.setTextSize(14);
                paint.setFakeBoldText(true);
                canvas.drawText("PEMERINTAH KABUPATEN BOGOR", 297, 50, paint);
                canvas.drawText("KECAMATAN SUKAMAJU", 297, 68, paint);
                paint.setTextSize(16);
                canvas.drawText("DESA SUKAMAJU", 297, 88, paint);
                paint.setTextSize(10);
                paint.setFakeBoldText(false);
                canvas.drawText("Jl. Raya Sukamaju No. 01, Sukamaju, Bogor 16910", 297, 105, paint);

                // Garis dobel
                paint.setColor(Color.parseColor("#2E7D32"));
                paint.setStrokeWidth(3);
                canvas.drawLine(50, 120, 545, 120, paint);
                paint.setStrokeWidth(1);
                canvas.drawLine(50, 125, 545, 125, paint);

                // ===== JUDUL SURAT =====
                paint.setColor(Color.BLACK);
                paint.setTextSize(14);
                paint.setTextAlign(Paint.Align.CENTER);
                paint.setFakeBoldText(true);
                canvas.drawText(namaSurat.toUpperCase(), 297, 165, paint);

                paint.setFakeBoldText(false);
                paint.setTextSize(11);
                canvas.drawText(tvNomorSurat.getText().toString(), 297, 182, paint);

                // ===== ISI SURAT =====
                paint.setTextAlign(Paint.Align.LEFT);
                paint.setTextSize(11);
                int y = 220;

                canvas.drawText("Yang bertanda tangan di bawah ini, Kepala Desa Sukamaju,", 60, y, paint);
                y += 16;
                canvas.drawText("Kecamatan Sukamaju, Kabupaten Bogor, menerangkan bahwa:", 60, y, paint);
                y += 30;

                // Data Warga
                paint.setTextSize(11);
                canvas.drawText("Nama", 80, y, paint);
                canvas.drawText(":", 200, y, paint);
                paint.setFakeBoldText(true);
                canvas.drawText(nama, 215, y, paint);
                paint.setFakeBoldText(false);
                y += 20;

                canvas.drawText("NIK", 80, y, paint);
                canvas.drawText(":", 200, y, paint);
                canvas.drawText(nik, 215, y, paint);
                y += 20;

                canvas.drawText("Tempat Lahir", 80, y, paint);
                canvas.drawText(":", 200, y, paint);
                canvas.drawText(tempatLahir, 215, y, paint);
                y += 20;

                canvas.drawText("Tanggal Lahir", 80, y, paint);
                canvas.drawText(":", 200, y, paint);
                canvas.drawText(tanggalLahir, 215, y, paint);
                y += 20;

                canvas.drawText("Alamat", 80, y, paint);
                canvas.drawText(":", 200, y, paint);
                canvas.drawText(alamat, 215, y, paint);
                y += 20;

                canvas.drawText("RT/RW", 80, y, paint);
                canvas.drawText(":", 200, y, paint);
                canvas.drawText(rtRw, 215, y, paint);
                y += 30;

                canvas.drawText("Adalah benar penduduk Desa Sukamaju dan berdomisili di alamat", 60, y, paint);
                y += 16;
                canvas.drawText("tersebut di atas. Surat ini diberikan untuk keperluan:", 60, y, paint);
                y += 20;

                paint.setFakeBoldText(true);
                canvas.drawText("→ " + keperluan, 80, y, paint);
                paint.setFakeBoldText(false);
                y += 25;

                canvas.drawText("Demikian surat keterangan ini dibuat untuk dapat dipergunakan", 60, y, paint);
                y += 16;
                canvas.drawText("sebagaimana mestinya.", 60, y, paint);

                // ===== TANDA TANGAN =====
                String tanggalSekarang = new SimpleDateFormat("dd MMMM yyyy", new Locale("id", "ID")).format(new Date());
                paint.setTextAlign(Paint.Align.RIGHT);
                paint.setTextSize(11);
                canvas.drawText("Sukamaju, " + tanggalSekarang, 470, y + 40, paint);

                paint.setTextSize(11);
                canvas.drawText("Kepala Desa Sukamaju", 470, y + 60, paint);

                // Garis tanda tangan
                Paint linePaint = new Paint();
                linePaint.setColor(Color.BLACK);
                linePaint.setStrokeWidth(1);
                canvas.drawLine(380, y + 120, 545, y + 120, linePaint);

                paint.setTextSize(12);
                paint.setFakeBoldText(true);
                canvas.drawText("AHMAD FAUZI", 470, y + 138, paint);
                paint.setFakeBoldText(false);

                paint.setTextSize(10);
                canvas.drawText("NIP. 196501011990011001", 470, y + 153, paint);

                // ===== FOOTER =====
                paint.setColor(Color.GRAY);
                paint.setTextSize(9);
                paint.setTextAlign(Paint.Align.CENTER);
                canvas.drawText("1 / 1", 297, 820, paint);

                pdfDocument.finishPage(page);

                // ===== SIMPAN FILE =====
                String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
                String fileName = namaSurat.replaceAll("\\s+", "_") + "_" + nama.replaceAll("\\s+", "_") + "_" + timestamp + ".pdf";

                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
                values.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
                values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/SiWarga/Surat/");
                values.put(MediaStore.Downloads.IS_PENDING, 1);

                Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);

                if (uri != null) {
                    FileOutputStream fos = (FileOutputStream) getContentResolver().openOutputStream(uri);
                    pdfDocument.writeTo(fos);
                    fos.close();
                    pdfDocument.close();

                    values.clear();
                    values.put(MediaStore.Downloads.IS_PENDING, 0);
                    getContentResolver().update(uri, values, null, null);

                    // Tampilkan sukses di UI Thread
                    runOnUiThread(() -> {
                        btnDownload.setEnabled(true);
                        btnDownload.setText("UNDUH SURAT");
                        showSuccessDialog(fileName);
                    });
                }

            } catch (IOException e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    btnDownload.setEnabled(true);
                    btnDownload.setText("UNDUH SURAT");
                    Toast.makeText(PreviewSuratActivity.this, "❌ Gagal: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    btnDownload.setEnabled(true);
                    btnDownload.setText("UNDUH SURAT");
                    Toast.makeText(PreviewSuratActivity.this, "❌ Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    private String getRomawi(int bulan) {
        String[] romawi = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII"};
        return romawi[bulan];
    }

    private void showSuccessDialog(String fileName) {
        new AlertDialog.Builder(this)
                .setTitle("✅ Surat Berhasil Disimpan!")
                .setMessage("File PDF tersimpan di:\n\n📁 Download/SiWarga/Surat/" + fileName + "\n\nSilakan cek File Manager Anda.")
                .setPositiveButton("OK", null)
                .show();

        Toast.makeText(this, "📁 Download/SiWarga/Surat/" + fileName, Toast.LENGTH_LONG).show();
        NotificationHelper.kirim(this, "Surat Berhasil", namaSurat + " untuk " + nama + " tersimpan!");
    }
}
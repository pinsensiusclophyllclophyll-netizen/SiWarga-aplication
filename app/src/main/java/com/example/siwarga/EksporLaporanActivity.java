package com.example.siwarga;

import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EksporLaporanActivity extends AppCompatActivity {

    private ImageView btnBack;
    private CardView cardEksporPDF, cardEksporExcel;
    private BottomNavigationView bottomNavigation;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ekspor_laporan);

        dbHelper = new DatabaseHelper(this);

        btnBack = findViewById(R.id.btnBack);
        cardEksporPDF = findViewById(R.id.cardEksporPDF);
        cardEksporExcel = findViewById(R.id.cardEksporExcel);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        btnBack.setOnClickListener(v -> finish());
        cardEksporPDF.setOnClickListener(v -> eksporKePDF());
        cardEksporExcel.setOnClickListener(v -> eksporKeCSV());

        setupBottomNavigation();
    }

    // ===== EKSPOR KE PDF (DESAIN PROFESIONAL) =====
    private void eksporKePDF() {
        try {
            // Ambil data
            int totalWarga = dbHelper.getTotalWarga();
            int kepalaKeluarga = dbHelper.getJumlahKepalaKeluarga();
            int lakiLaki = 0;
            int perempuan = 0;

            List<Warga> allWarga = dbHelper.getAllWarga();
            for (Warga warga : allWarga) {
                if ("Laki-laki".equals(warga.getJenisKelamin())) lakiLaki++;
                else if ("Perempuan".equals(warga.getJenisKelamin())) perempuan++;
            }

            // Buat PDF
            PdfDocument pdfDocument = new PdfDocument();
            PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
            PdfDocument.Page page = pdfDocument.startPage(pageInfo);
            Canvas canvas = page.getCanvas();

            // ===== HEADER DENGAN LOGO =====
            Paint paint = new Paint();

            // Logo (simbol gedung)
            paint.setColor(Color.parseColor("#2E7D32"));
            paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(80, 60, 35, paint);

            paint.setColor(Color.WHITE);
            paint.setTextSize(24);
            paint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("🏛", 80, 68, paint);

            // Judul Pemerintah
            paint.setColor(Color.BLACK);
            paint.setTextSize(16);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawText("PEMERINTAH KABUPATEN BOGOR", 297, 50, paint);

            paint.setTextSize(14);
            canvas.drawText("KECAMATAN SUKAMAJU", 297, 70, paint);

            paint.setTextSize(16);
            paint.setFakeBoldText(true);
            canvas.drawText("DESA SUKAMAJU", 297, 90, paint);
            paint.setFakeBoldText(false);

            paint.setTextSize(11);
            canvas.drawText("Jl. Raya Desa No. 123, Kode Pos 16XXX", 297, 108, paint);

            // Garis dobel
            paint.setColor(Color.parseColor("#2E7D32"));
            paint.setStrokeWidth(3);
            canvas.drawLine(50, 120, 545, 120, paint);

            paint.setColor(Color.parseColor("#4CAF50"));
            paint.setStrokeWidth(1);
            canvas.drawLine(50, 125, 545, 125, paint);

            // ===== JUDUL LAPORAN =====
            paint.setColor(Color.BLACK);
            paint.setTextSize(18);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setFakeBoldText(true);
            canvas.drawText("LAPORAN STATISTIK DATA WARGA", 297, 160, paint);
            canvas.drawText("DESA SUKAMAJU", 297, 182, paint);
            paint.setFakeBoldText(false);

            // Tanggal
            paint.setTextSize(11);
            paint.setTextAlign(Paint.Align.RIGHT);
            String tanggal = new SimpleDateFormat("dd MMMM yyyy", new Locale("id", "ID")).format(new Date());
            canvas.drawText("Dicetak pada: " + tanggal, 545, 210, paint);

            // ===== KOTAK RINGKASAN DATA =====
            int y = 250;

            // Background kotak
            Paint bgPaint = new Paint();
            bgPaint.setColor(Color.parseColor("#E8F5E9"));
            bgPaint.setStyle(Paint.Style.FILL);
            canvas.drawRect(50, y-20, 545, y+110, bgPaint);

            // Border kotak
            Paint borderPaint = new Paint();
            borderPaint.setColor(Color.parseColor("#2E7D32"));
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(2);
            canvas.drawRect(50, y-20, 545, y+110, borderPaint);

            // Judul Ringkasan
            paint.setColor(Color.parseColor("#2E7D32"));
            paint.setTextSize(14);
            paint.setTextAlign(Paint.Align.LEFT);
            paint.setFakeBoldText(true);
            canvas.drawText("📊 RINGKASAN DATA", 70, y, paint);
            paint.setFakeBoldText(false);

            // Data Statistik
            paint.setColor(Color.BLACK);
            paint.setTextSize(13);
            y += 30;

            canvas.drawText("Total Warga", 80, y, paint);
            paint.setColor(Color.parseColor("#2E7D32"));
            paint.setFakeBoldText(true);
            canvas.drawText(": " + totalWarga + " jiwa", 250, y, paint);
            paint.setFakeBoldText(false);
            paint.setColor(Color.BLACK);

            y += 25;
            canvas.drawText("Kepala Keluarga", 80, y, paint);
            paint.setColor(Color.parseColor("#F57C00"));
            paint.setFakeBoldText(true);
            canvas.drawText(": " + kepalaKeluarga + " KK", 250, y, paint);
            paint.setFakeBoldText(false);
            paint.setColor(Color.BLACK);

            y += 25;
            canvas.drawText("Laki-laki", 80, y, paint);
            paint.setColor(Color.parseColor("#1976D2"));
            paint.setFakeBoldText(true);
            canvas.drawText(": " + lakiLaki + " orang", 250, y, paint);
            paint.setFakeBoldText(false);
            paint.setColor(Color.BLACK);

            y += 25;
            canvas.drawText("Perempuan", 80, y, paint);
            paint.setColor(Color.parseColor("#C2185B"));
            paint.setFakeBoldText(true);
            canvas.drawText(": " + perempuan + " orang", 250, y, paint);
            paint.setFakeBoldText(false);

            // ===== TABEL DETAIL WARGA =====
            y += 50;
            paint.setColor(Color.BLACK);
            paint.setTextSize(14);
            paint.setTextAlign(Paint.Align.LEFT);
            paint.setFakeBoldText(true);
            canvas.drawText("📋 DETAIL DATA WARGA", 70, y, paint);
            paint.setFakeBoldText(false);

            // Header Tabel
            y += 25;
            Paint headerBg = new Paint();
            headerBg.setColor(Color.parseColor("#2E7D32"));
            canvas.drawRect(70, y-18, 525, y+5, headerBg);

            paint.setColor(Color.WHITE);
            paint.setTextSize(11);
            paint.setFakeBoldText(true);
            canvas.drawText("No", 85, y, paint);
            canvas.drawText("Nama", 130, y, paint);
            canvas.drawText("NIK", 280, y, paint);
            canvas.drawText("Jenis Kelamin", 400, y, paint);
            paint.setFakeBoldText(false);

            // Garis bawah header
            Paint linePaint = new Paint();
            linePaint.setColor(Color.GRAY);
            linePaint.setStrokeWidth(1);
            canvas.drawLine(70, y+8, 525, y+8, linePaint);

            // Data Warga
            paint.setColor(Color.BLACK);
            paint.setTextSize(10);
            y += 22;

            int maxRows = Math.min(allWarga.size(), 15);
            for (int i = 0; i < maxRows; i++) {
                Warga warga = allWarga.get(i);

                // Warna selang-seling
                if (i % 2 == 0) {
                    canvas.drawRect(70, y-12, 525, y+2, bgPaint);
                }

                canvas.drawText(String.valueOf(i+1), 85, y, paint);
                canvas.drawText(warga.getNama().length() > 18 ?
                        warga.getNama().substring(0, 18) + ".." : warga.getNama(), 130, y, paint);
                canvas.drawText(warga.getNik(), 280, y, paint);
                canvas.drawText(warga.getJenisKelamin(), 400, y, paint);

                y += 18;

                if (y > 750) break;
            }

            // ===== FOOTER & TANDA TANGAN =====
            y += 40;

            paint.setTextAlign(Paint.Align.RIGHT);
            paint.setTextSize(11);
            canvas.drawText("Sukamaju, " + tanggal, 470, y, paint);

            paint.setTextSize(12);
            paint.setFakeBoldText(true);
            canvas.drawText("Kepala Desa Sukamaju", 470, y+45, paint);
            paint.setFakeBoldText(false);

            linePaint.setColor(Color.BLACK);
            linePaint.setStrokeWidth(1);
            canvas.drawLine(380, y+50, 545, y+50, linePaint);

            paint.setTextSize(12);
            paint.setFakeBoldText(true);
            canvas.drawText("Ahmad Fauzi", 470, y+65, paint);
            paint.setFakeBoldText(false);

            paint.setTextSize(9);
            canvas.drawText("NIP. 196501011990011001", 470, y+78, paint);

            // ===== FOOTER PAGE =====
            paint.setColor(Color.GRAY);
            paint.setTextSize(9);
            paint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("Halaman 1 dari 1", 297, 820, paint);

            paint.setColor(Color.parseColor("#2E7D32"));
            paint.setTextSize(8);
            canvas.drawText("✻ Dokumen Resmi Desa Sukamaju ✻", 297, 835, paint);

            pdfDocument.finishPage(page);

            // SIMPAN FILE
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String fileName = "Laporan_Warga_" + timestamp + ".pdf";

            ContentValues values = new ContentValues();
            values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
            values.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
            values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/SiWarga/");
            values.put(MediaStore.Downloads.IS_PENDING, 1);

            Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);

            if (uri != null) {
                OutputStream os = getContentResolver().openOutputStream(uri);
                pdfDocument.writeTo(os);
                os.close();
                pdfDocument.close();

                values.clear();
                values.put(MediaStore.Downloads.IS_PENDING, 0);
                getContentResolver().update(uri, values, null, null);

                new AlertDialog.Builder(this)
                        .setTitle("✅ PDF Berhasil Disimpan!")
                        .setMessage("File tersimpan di:\n\n📁 Download/SiWarga/" + fileName + "\n\nPDF sudah siap dicetak!")
                        .setPositiveButton("OK", null)
                        .show();

                Toast.makeText(this, "📁 Download/SiWarga/" + fileName, Toast.LENGTH_LONG).show();
                NotificationHelper.kirim(this, "Ekspor Berhasil", "Laporan PDF: " + fileName);
            }

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "❌ Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    // ===== EKSPOR KE CSV =====
    private void eksporKeCSV() {
        try {
            List<Warga> allWarga = dbHelper.getAllWarga();

            StringBuilder csvContent = new StringBuilder();
            csvContent.append("No,Nama,NIK,Jenis Kelamin,Tempat Lahir,Tanggal Lahir,Alamat,RT/RW\n");

            for (int i = 0; i < allWarga.size(); i++) {
                Warga warga = allWarga.get(i);
                csvContent.append((i + 1)).append(",");
                csvContent.append("\"").append(warga.getNama()).append("\",");
                csvContent.append(warga.getNik()).append(",");
                csvContent.append(warga.getJenisKelamin()).append(",");
                csvContent.append("\"").append(warga.getTempatLahir() != null ? warga.getTempatLahir() : "-").append("\",");
                csvContent.append(warga.getTanggalLahir() != null ? warga.getTanggalLahir() : "-").append(",");
                csvContent.append("\"").append(warga.getAlamat()).append("\",");
                csvContent.append(warga.getRtRw() != null ? warga.getRtRw() : "-").append("\n");
            }

            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String fileName = "Data_Warga_" + timestamp + ".csv";

            ContentValues values = new ContentValues();
            values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
            values.put(MediaStore.Downloads.MIME_TYPE, "text/csv");
            values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/SiWarga/");
            values.put(MediaStore.Downloads.IS_PENDING, 1);

            Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);

            if (uri != null) {
                OutputStream os = getContentResolver().openOutputStream(uri);
                os.write(csvContent.toString().getBytes());
                os.close();

                values.clear();
                values.put(MediaStore.Downloads.IS_PENDING, 0);
                getContentResolver().update(uri, values, null, null);

                new AlertDialog.Builder(this)
                        .setTitle("✅ CSV Berhasil Disimpan!")
                        .setMessage("File tersimpan di:\n\n📁 Download/SiWarga/" + fileName + "\n\nBisa dibuka dengan Excel/Google Sheets")
                        .setPositiveButton("OK", null)
                        .show();

                Toast.makeText(this, " Download/SiWarga/" + fileName, Toast.LENGTH_LONG).show();
                NotificationHelper.kirim(this, "Ekspor Berhasil", "Data CSV: " + fileName);
            }

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "❌ Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void setupBottomNavigation() {
        if (bottomNavigation != null) {
            bottomNavigation.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();

                if (itemId == R.id.nav_beranda) {
                    startActivity(new Intent(this, DashboardActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
                    return true;
                } else if (itemId == R.id.nav_notifikasi) {
                    startActivity(new Intent(this, NotifikasiActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
                    return true;
                } else if (itemId == R.id.nav_profil) {
                    startActivity(new Intent(this, ProfilActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
                    return true;
                }
                return false;
            });
        }
    }
}
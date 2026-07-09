package com.example.siwarga;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "SiWarga.db";
    private static final int DATABASE_VERSION = 2; // UBAH JADI 2

    private static final String TABLE_WARGA = "warga";
    private static final String KEY_ID = "id";
    private static final String KEY_NAMA = "nama";
    private static final String KEY_NIK = "nik";
    private static final String KEY_TEMPAT_LAHIR = "tempat_lahir";
    private static final String KEY_TANGGAL_LAHIR = "tanggal_lahir";
    private static final String KEY_ALAMAT = "alamat";
    private static final String KEY_RT_RW = "rt_rw";
    private static final String KEY_JENIS_KELAMIN = "jenis_kelamin";
    private static final String KEY_PEKERJAAN = "pekerjaan";
    private static final String KEY_NO_HP = "no_hp";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_WARGA + "("
                + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_NAMA + " TEXT,"
                + KEY_NIK + " TEXT UNIQUE,"
                + KEY_TEMPAT_LAHIR + " TEXT,"
                + KEY_TANGGAL_LAHIR + " TEXT,"
                + KEY_ALAMAT + " TEXT,"
                + KEY_RT_RW + " TEXT,"
                + KEY_JENIS_KELAMIN + " TEXT,"
                + KEY_PEKERJAAN + " TEXT,"
                + KEY_NO_HP + " TEXT" + ")";
        db.execSQL(CREATE_TABLE);

        // Insert data dummy
        insertDataDummy(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WARGA);
        onCreate(db);
    }

    private void insertDataDummy(SQLiteDatabase db) {
        addWarga(db, "Ahmad Fauzi", "3201010101800001", "Bogor", "01-01-1980",
                "Jl. Raya Sukamaju No. 1", "01/01", "Laki-laki", "Petani", "081234567890");
        addWarga(db, "Siti Aminah", "3201010202850002", "Bogor", "02-02-1985",
                "Jl. Melati No. 5", "01/02", "Perempuan", "Guru", "081234567891");
        addWarga(db, "Budi Santoso", "3201010303900003", "Jakarta", "03-03-1990",
                "Jl. Mawar No. 10", "02/01", "Laki-laki", "Wiraswasta", "081234567892");
        addWarga(db, "Dewi Lestari", "3201010404950004", "Bandung", "04-04-1995",
                "Jl. Anggrek No. 15", "02/02", "Perempuan", "Karyawan", "081234567893");
        addWarga(db, "Eko Prasetyo", "3201010505000005", "Bogor", "05-05-2000",
                "Jl. Kenanga No. 20", "03/01", "Laki-laki", "Mahasiswa", "081234567894");
    }

    private void addWarga(SQLiteDatabase db, String nama, String nik, String tempat,
                          String tanggal, String alamat, String rtRw, String jk,
                          String pekerjaan, String noHp) {
        ContentValues values = new ContentValues();
        values.put(KEY_NAMA, nama);
        values.put(KEY_NIK, nik);
        values.put(KEY_TEMPAT_LAHIR, tempat);
        values.put(KEY_TANGGAL_LAHIR, tanggal);
        values.put(KEY_ALAMAT, alamat);
        values.put(KEY_RT_RW, rtRw);
        values.put(KEY_JENIS_KELAMIN, jk);
        values.put(KEY_PEKERJAAN, pekerjaan);
        values.put(KEY_NO_HP, noHp);
        db.insert(TABLE_WARGA, null, values);
    }

    public boolean tambahWarga(Warga warga) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_NAMA, warga.getNama());
        values.put(KEY_NIK, warga.getNik());
        values.put(KEY_TEMPAT_LAHIR, warga.getTempatLahir());
        values.put(KEY_TANGGAL_LAHIR, warga.getTanggalLahir());
        values.put(KEY_ALAMAT, warga.getAlamat());
        values.put(KEY_RT_RW, warga.getRtRw());
        values.put(KEY_JENIS_KELAMIN, warga.getJenisKelamin());
        values.put(KEY_PEKERJAAN, warga.getPekerjaan());
        values.put(KEY_NO_HP, warga.getNoHp());

        long result = db.insert(TABLE_WARGA, null, values);
        db.close();
        return result != -1;
    }

    public List<Warga> getAllWarga() {
        List<Warga> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_WARGA, null);

        if (cursor.moveToFirst()) {
            do {
                Warga warga = new Warga();
                warga.setId(cursor.getInt(0));
                warga.setNama(cursor.getString(1));
                warga.setNik(cursor.getString(2));
                warga.setTempatLahir(cursor.getString(3));
                warga.setTanggalLahir(cursor.getString(4));
                warga.setAlamat(cursor.getString(5));
                warga.setRtRw(cursor.getString(6));
                warga.setJenisKelamin(cursor.getString(7));
                warga.setPekerjaan(cursor.getString(8));
                warga.setNoHp(cursor.getString(9));
                list.add(warga);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public List<Warga> searchWarga(String keyword) {
        List<Warga> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_WARGA +
                " WHERE " + KEY_NAMA + " LIKE '%" + keyword + "%'" +
                " OR " + KEY_NIK + " LIKE '%" + keyword + "%'" +
                " OR " + KEY_ALAMAT + " LIKE '%" + keyword + "%'";

        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                Warga warga = new Warga();
                warga.setId(cursor.getInt(0));
                warga.setNama(cursor.getString(1));
                warga.setNik(cursor.getString(2));
                warga.setTempatLahir(cursor.getString(3));
                warga.setTanggalLahir(cursor.getString(4));
                warga.setAlamat(cursor.getString(5));
                warga.setRtRw(cursor.getString(6));
                warga.setJenisKelamin(cursor.getString(7));
                warga.setPekerjaan(cursor.getString(8));
                warga.setNoHp(cursor.getString(9));
                list.add(warga);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public boolean hapusWarga(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_WARGA, KEY_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }

    public int getTotalWarga() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_WARGA, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }
}
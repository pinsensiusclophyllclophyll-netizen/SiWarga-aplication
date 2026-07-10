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
    private static final int DATABASE_VERSION = 3;  // ← UBAH KE 3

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
    private static final String KEY_IS_KK = "is_kepala_keluarga";  // ← TAMBAH INI

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_WARGA + "("
                + KEY_ID + " TEXT PRIMARY KEY,"
                + KEY_NAMA + " TEXT,"
                + KEY_NIK + " TEXT UNIQUE,"
                + KEY_TEMPAT_LAHIR + " TEXT,"
                + KEY_TANGGAL_LAHIR + " TEXT,"
                + KEY_ALAMAT + " TEXT,"
                + KEY_RT_RW + " TEXT,"
                + KEY_JENIS_KELAMIN + " TEXT,"
                + KEY_PEKERJAAN + " TEXT,"
                + KEY_NO_HP + " TEXT,"
                + KEY_IS_KK + " INTEGER DEFAULT 0" + ")";  // ← TAMBAH INI
        db.execSQL(CREATE_TABLE);

        insertDataDummy(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WARGA);
        onCreate(db);
    }

    private void insertDataDummy(SQLiteDatabase db) {
        // Data dummy dengan isKepalaKeluarga
        addWarga(db, "W001", "Ahmad Fauzi", "3201010101800001", "Bogor", "01-01-1980",
                "Jl. Raya Sukamaju No. 1", "01/01", "Laki-laki", "Petani", "081234567890", true);
        addWarga(db, "W002", "Siti Aminah", "3201010202850002", "Bogor", "02-02-1985",
                "Jl. Melati No. 5", "01/02", "Perempuan", "Guru", "081234567891", false);
        addWarga(db, "W003", "Budi Santoso", "3201010303900003", "Jakarta", "03-03-1990",
                "Jl. Mawar No. 10", "02/01", "Laki-laki", "Wiraswasta", "081234567892", true);
        addWarga(db, "W004", "Dewi Lestari", "3201010404950004", "Bandung", "04-04-1995",
                "Jl. Anggrek No. 15", "02/02", "Perempuan", "Karyawan", "081234567893", false);
        addWarga(db, "W005", "Eko Prasetyo", "3201010505000005", "Bogor", "05-05-2000",
                "Jl. Kenanga No. 20", "03/01", "Laki-laki", "Mahasiswa", "081234567894", false);
    }

    private void addWarga(SQLiteDatabase db, String id, String nama, String nik, String tempat,
                          String tanggal, String alamat, String rtRw, String jk,
                          String pekerjaan, String noHp, boolean isKK) {
        ContentValues values = new ContentValues();
        values.put(KEY_ID, id);
        values.put(KEY_NAMA, nama);
        values.put(KEY_NIK, nik);
        values.put(KEY_TEMPAT_LAHIR, tempat);
        values.put(KEY_TANGGAL_LAHIR, tanggal);
        values.put(KEY_ALAMAT, alamat);
        values.put(KEY_RT_RW, rtRw);
        values.put(KEY_JENIS_KELAMIN, jk);
        values.put(KEY_PEKERJAAN, pekerjaan);
        values.put(KEY_NO_HP, noHp);
        values.put(KEY_IS_KK, isKK ? 1 : 0);  // ← TAMBAH INI
        db.insert(TABLE_WARGA, null, values);
    }

    public boolean tambahWarga(Warga warga) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_ID, warga.getId());
        values.put(KEY_NAMA, warga.getNama());
        values.put(KEY_NIK, warga.getNik());
        values.put(KEY_TEMPAT_LAHIR, warga.getTempatLahir());
        values.put(KEY_TANGGAL_LAHIR, warga.getTanggalLahir());
        values.put(KEY_ALAMAT, warga.getAlamat());
        values.put(KEY_RT_RW, warga.getRtRw());
        values.put(KEY_JENIS_KELAMIN, warga.getJenisKelamin());
        values.put(KEY_PEKERJAAN, warga.getPekerjaan());
        values.put(KEY_NO_HP, warga.getNoHp());
        values.put(KEY_IS_KK, warga.isKepalaKeluarga() ? 1 : 0);  // ← TAMBAH INI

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
                warga.setId(cursor.getString(0));
                warga.setNama(cursor.getString(1));
                warga.setNik(cursor.getString(2));
                warga.setTempatLahir(cursor.getString(3));
                warga.setTanggalLahir(cursor.getString(4));
                warga.setAlamat(cursor.getString(5));
                warga.setRtRw(cursor.getString(6));
                warga.setJenisKelamin(cursor.getString(7));
                warga.setPekerjaan(cursor.getString(8));
                warga.setNoHp(cursor.getString(9));
                warga.setKepalaKeluarga(cursor.getInt(10) == 1);  // ← TAMBAH INI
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
                warga.setId(cursor.getString(0));
                warga.setNama(cursor.getString(1));
                warga.setNik(cursor.getString(2));
                warga.setTempatLahir(cursor.getString(3));
                warga.setTanggalLahir(cursor.getString(4));
                warga.setAlamat(cursor.getString(5));
                warga.setRtRw(cursor.getString(6));
                warga.setJenisKelamin(cursor.getString(7));
                warga.setPekerjaan(cursor.getString(8));
                warga.setNoHp(cursor.getString(9));
                warga.setKepalaKeluarga(cursor.getInt(10) == 1);  // ← TAMBAH INI
                list.add(warga);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public boolean updateWarga(Warga warga) {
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
        values.put(KEY_IS_KK, warga.isKepalaKeluarga() ? 1 : 0);  // ← TAMBAH INI

        int result = db.update(TABLE_WARGA, values, KEY_ID + " = ?",
                new String[]{warga.getId()});
        db.close();
        return result > 0;
    }

    public boolean hapusWarga(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_WARGA, KEY_ID + " = ?",
                new String[]{id});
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

    // ← TAMBAH METHOD INI
    public int getJumlahKepalaKeluarga() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_WARGA +
                        " WHERE " + KEY_IS_KK + " = 1", null);

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    public Warga getWargaById(String id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_WARGA +
                " WHERE " + KEY_ID + " = ?", new String[]{id});

        Warga warga = null;
        if (cursor.moveToFirst()) {
            warga = new Warga();
            warga.setId(cursor.getString(0));
            warga.setNama(cursor.getString(1));
            warga.setNik(cursor.getString(2));
            warga.setTempatLahir(cursor.getString(3));
            warga.setTanggalLahir(cursor.getString(4));
            warga.setAlamat(cursor.getString(5));
            warga.setRtRw(cursor.getString(6));
            warga.setJenisKelamin(cursor.getString(7));
            warga.setPekerjaan(cursor.getString(8));
            warga.setNoHp(cursor.getString(9));
            warga.setKepalaKeluarga(cursor.getInt(10) == 1);  // ← TAMBAH INI
        }
        cursor.close();
        db.close();
        return warga;
    }
}
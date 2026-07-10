package com.example.siwarga;

public class Warga {
    private String id;
    private String nama;
    private String nik;
    private String tempatLahir;
    private String tanggalLahir;
    private String alamat;
    private String rtRw;
    private String jenisKelamin;
    private String pekerjaan;
    private String noHp;
    private boolean isKepalaKeluarga;  // ← TAMBAH INI

    // Constructor kosong untuk Firebase
    public Warga() {}

    // Constructor lengkap
    public Warga(String id, String nama, String nik, String tempatLahir,
                 String tanggalLahir, String alamat, String rtRw,
                 String jenisKelamin, String pekerjaan, String noHp,
                 boolean isKepalaKeluarga) {
        this.id = id;
        this.nama = nama;
        this.nik = nik;
        this.tempatLahir = tempatLahir;
        this.tanggalLahir = tanggalLahir;
        this.alamat = alamat;
        this.rtRw = rtRw;
        this.jenisKelamin = jenisKelamin;
        this.pekerjaan = pekerjaan;
        this.noHp = noHp;
        this.isKepalaKeluarga = isKepalaKeluarga;
    }

    // Getters & Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getNik() { return nik; }
    public void setNik(String nik) { this.nik = nik; }

    public String getTempatLahir() { return tempatLahir; }
    public void setTempatLahir(String tempatLahir) { this.tempatLahir = tempatLahir; }

    public String getTanggalLahir() { return tanggalLahir; }
    public void setTanggalLahir(String tanggalLahir) { this.tanggalLahir = tanggalLahir; }

    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }

    public String getRtRw() { return rtRw; }
    public void setRtRw(String rtRw) { this.rtRw = rtRw; }

    public String getJenisKelamin() { return jenisKelamin; }
    public void setJenisKelamin(String jenisKelamin) { this.jenisKelamin = jenisKelamin; }

    public String getPekerjaan() { return pekerjaan; }
    public void setPekerjaan(String pekerjaan) { this.pekerjaan = pekerjaan; }

    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) { this.noHp = noHp; }

    // Getter & Setter untuk isKepalaKeluarga
    public boolean isKepalaKeluarga() { return isKepalaKeluarga; }
    public void setKepalaKeluarga(boolean kepalaKeluarga) { isKepalaKeluarga = kepalaKeluarga; }
}
package com.example.siwarga;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class FirebaseHelper {

    private DatabaseReference database;

    public FirebaseHelper() {
        database = FirebaseDatabase.getInstance().getReference("warga");
    }

    // Tambah warga
    public void tambahWarga(Warga warga) {
        String id = database.push().getKey();  // ← Generate ID String
        warga.setId(id);  // ← Set ID String ke warga
        database.child(id).setValue(warga);  // ← Simpan dengan ID String
    }

    // Ambil semua warga
    public void getAllWarga(ValueEventListener listener) {
        database.addListenerForSingleValueEvent(listener);
    }

    // Update warga
    public void updateWarga(Warga warga) {
        if (warga.getId() != null) {  // ← Cek String != null
            database.child(warga.getId()).setValue(warga);  // ← Gunakan ID String
        }
    }

    // Hapus warga
    public void hapusWarga(String id) {
        database.child(id).removeValue();  // ← Hapus dengan ID String
    }
}
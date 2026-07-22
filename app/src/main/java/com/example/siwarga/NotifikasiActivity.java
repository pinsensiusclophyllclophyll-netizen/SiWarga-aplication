package com.example.siwarga;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class NotifikasiActivity extends AppCompatActivity {

    private final List<NotifRepository.NotifItem> data = new ArrayList<>();
    private NotifAdapter adapter;
    private TextView tvKosong;
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifikasi);

        NotificationHelper.createChannel(this);
        mintaIzinNotifikasi();

        RecyclerView rv = findViewById(R.id.rvNotifikasi);
        tvKosong = findViewById(R.id.tvKosong);
        Button btn = findViewById(R.id.btnKirimTest);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        adapter = new NotifAdapter(data);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        muatNotifikasi();

        btn.setOnClickListener(v -> {
            NotificationHelper.kirim(this,
                    "SiWarga • Layanan Surat Baru",
                    "Ada permohonan surat baru dari warga. Ketuk untuk membuka.");
            muatNotifikasi();
        });

        // ✅ BAGIAN NAVIGASI (Hanya tambahkan finish())
        if (bottomNavigation != null) {
            // ✅ Set highlight ke Notifikasi (halaman ini)
            bottomNavigation.setSelectedItemId(R.id.nav_notifikasi);

            bottomNavigation.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();

                if (itemId == R.id.nav_beranda) {
                    Intent i = new Intent(this, DashboardActivity.class);
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(i);
                    overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                    finish(); // ✅ Tutup NotifikasiActivity
                    return true;

                } else if (itemId == R.id.nav_notifikasi) {
                    // Sudah di Notifikasi
                    return true;

                } else if (itemId == R.id.nav_profil) {
                    Intent i = new Intent(this, ProfilActivity.class);
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(i);
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    finish(); // ✅ Tutup NotifikasiActivity
                    return true;
                }
                return false;
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        muatNotifikasi();
    }

    private void muatNotifikasi() {
        data.clear();
        data.addAll(NotifRepository.getAll(this));
        adapter.notifyDataSetChanged();
        tvKosong.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void mintaIzinNotifikasi() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }
    }

    // ---------- Adapter (TIDAK DIUBAH) ----------
    static class NotifAdapter extends RecyclerView.Adapter<NotifAdapter.VH> {
        private final List<NotifRepository.NotifItem> list;

        NotifAdapter(List<NotifRepository.NotifItem> list) {
            this.list = list;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_notifikasi, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int pos) {
            NotifRepository.NotifItem n = list.get(pos);
            h.tvJudul.setText(n.judul);
            h.tvPesan.setText(n.pesan);
            h.tvWaktu.setText(n.waktuText);
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            TextView tvJudul, tvPesan, tvWaktu;

            VH(@NonNull View itemView) {
                super(itemView);
                tvJudul = itemView.findViewById(R.id.tvJudul);
                tvPesan = itemView.findViewById(R.id.tvPesan);
                tvWaktu = itemView.findViewById(R.id.tvWaktu);
            }
        }
    }
}
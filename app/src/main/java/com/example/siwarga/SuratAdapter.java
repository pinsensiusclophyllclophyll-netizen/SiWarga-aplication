package com.example.siwarga;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SuratAdapter extends RecyclerView.Adapter<SuratAdapter.SuratViewHolder> {

    private List<Map<String, String>> suratList;
    private OnSuratClickListener listener;

    public interface OnSuratClickListener {
        void onSuratClick(Map<String, String> surat);
    }

    public SuratAdapter(OnSuratClickListener listener) {
        this.listener = listener;
        this.suratList = new ArrayList<>();
        loadDataDummy();
    }

    private void loadDataDummy() {
        // Data lengkap setiap jenis surat
        String[][] data = {
                {"Surat Domisili", "Keterangan Domisili", "Surat keterangan tempat tinggal warga"},
                {"Surat Keterangan Tidak Mampu (SKTM)", "Keterangan Tidak Mampu", "Untuk keperluan beasiswa/bantuan"},
                {"Surat Pengantar", "Pengantar", "Pengantar pembuatan KTP/KK"},
                {"Surat Kelahiran", "Keterangan Kelahiran", "Untuk akta kelahiran bayi"},
                {"Surat Kematian", "Keterangan Kematian", "Untuk keperluan administrasi"},
                {"Surat Keterangan Usaha", "Keterangan Usaha", "Untuk keperluan perizinan usaha"}
        };

        for (String[] item : data) {
            Map<String, String> map = new HashMap<>();
            map.put("nama", item[0]);       // Nama lengkap surat
            map.put("jenis", item[1]);      // Jenis singkat
            map.put("deskripsi", item[2]);  // Deskripsi
            suratList.add(map);
        }
    }

    @NonNull
    @Override
    public SuratViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_surat, parent, false);
        return new SuratViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SuratViewHolder holder, int position) {
        Map<String, String> surat = suratList.get(position);
        holder.tvNama.setText(surat.get("nama"));
        holder.tvDeskripsi.setText(surat.get("deskripsi"));

        holder.laySurat.setOnClickListener(v -> {
            if (listener != null) listener.onSuratClick(surat);
        });
    }

    @Override
    public int getItemCount() {
        return suratList.size();
    }

    class SuratViewHolder extends RecyclerView.ViewHolder {
        LinearLayout laySurat;
        TextView tvNama, tvDeskripsi;
        ImageView ivIcon;

        public SuratViewHolder(@NonNull View itemView) {
            super(itemView);
            laySurat = itemView.findViewById(R.id.laySurat);
            tvNama = itemView.findViewById(R.id.tvNamaSurat);
            tvDeskripsi = itemView.findViewById(R.id.tvDeskripsi);
            ivIcon = itemView.findViewById(R.id.ivIcon);
        }
    }
}
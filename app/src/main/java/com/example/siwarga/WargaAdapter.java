package com.example.siwarga;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class WargaAdapter extends RecyclerView.Adapter<WargaAdapter.WargaViewHolder> {

    private List<Warga> wargaList;
    private final Context context;
    private final DatabaseHelper dbHelper;

    public WargaAdapter(List<Warga> wargaList, Context context) {
        this.wargaList = wargaList;
        this.context = context;
        this.dbHelper = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public WargaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_warga, parent, false);
        return new WargaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WargaViewHolder holder, int position) {
        Warga warga = wargaList.get(position);

        holder.tvNama.setText(warga.getNama());
        holder.tvNIK.setText("NIK: " + warga.getNik());
        holder.tvAlamat.setText("Alamat: " + warga.getAlamat());

        String tempatTanggal = "Tempat, Tanggal Lahir: " +
                warga.getTempatLahir() + ", " +
                warga.getTanggalLahir();
        holder.tvTempatTanggalLahir.setText(tempatTanggal);

        holder.tvRTRW.setText("RT/RW: " + warga.getRtRw());
        holder.tvJenisKelamin.setText(warga.getJenisKelamin());
        holder.tvPekerjaan.setText(warga.getPekerjaan());
        holder.tvNoHp.setText("No. HP: " + warga.getNoHp());

        // Tampilkan Badge Kepala Keluarga
        if (warga.isKepalaKeluarga()) {
            holder.tvBadgeKK.setVisibility(View.VISIBLE);
        } else {
            holder.tvBadgeKK.setVisibility(View.GONE);
        }

        // Tombol Edit
        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditWargaActivity.class);
            intent.putExtra("WARGA_ID", warga.getId());
            context.startActivity(intent);
        });

        holder.btnDelete.setOnClickListener(v -> {
            String namaTerhapus = warga.getNama();
            if (dbHelper.hapusWarga(warga.getId())) {
                wargaList.remove(position);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, wargaList.size());
                Toast.makeText(context, "Data warga dihapus", Toast.LENGTH_SHORT).show();

                NotificationHelper.kirim(context,
                        "SiWarga • Data Warga Dihapus",
                        "Data warga atas nama " + namaTerhapus + " telah dihapus dari sistem.");
            } else {
                Toast.makeText(context, "Gagal menghapus data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return wargaList.size();
    }

    public void updateList(List<Warga> newList) {
        this.wargaList = newList;
        notifyDataSetChanged();
    }

    static class WargaViewHolder extends RecyclerView.ViewHolder {
        TextView tvNama, tvNIK, tvAlamat, tvTempatTanggalLahir, tvRTRW;
        TextView tvJenisKelamin, tvPekerjaan, tvNoHp, tvBadgeKK;
        ImageView btnDelete, btnEdit;

        public WargaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNama = itemView.findViewById(R.id.tvNama);
            tvNIK = itemView.findViewById(R.id.tvNIK);
            tvAlamat = itemView.findViewById(R.id.tvAlamat);
            tvTempatTanggalLahir = itemView.findViewById(R.id.tvTempatTanggalLahir);
            tvRTRW = itemView.findViewById(R.id.tvRTRW);
            tvJenisKelamin = itemView.findViewById(R.id.tvJenisKelamin);
            tvPekerjaan = itemView.findViewById(R.id.tvPekerjaan);
            tvNoHp = itemView.findViewById(R.id.tvNoHp);
            tvBadgeKK = itemView.findViewById(R.id.tvBadgeKK);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnEdit = itemView.findViewById(R.id.btnEdit);
        }
    }
}
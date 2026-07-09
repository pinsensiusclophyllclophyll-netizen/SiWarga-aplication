package com.example.siwarga;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class WargaAdapter extends RecyclerView.Adapter<WargaAdapter.WargaViewHolder> {

    private List<Warga> wargaList;
    private Context context;
    private DatabaseHelper dbHelper;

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
        holder.tvAlamat.setText(warga.getAlamat());
        holder.tvJenisKelamin.setText(warga.getJenisKelamin());
        holder.tvPekerjaan.setText(warga.getPekerjaan());

        // Hapus warga
        holder.btnDelete.setOnClickListener(v -> {
            if (dbHelper.hapusWarga(warga.getId())) {
                wargaList.remove(position);
                notifyItemRemoved(position);
                Toast.makeText(context, "Data warga dihapus", Toast.LENGTH_SHORT).show();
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

    class WargaViewHolder extends RecyclerView.ViewHolder {
        TextView tvNama, tvNIK, tvAlamat, tvJenisKelamin, tvPekerjaan;
        ImageView btnDelete;

        public WargaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNama = itemView.findViewById(R.id.tvNama);
            tvNIK = itemView.findViewById(R.id.tvNIK);
            tvAlamat = itemView.findViewById(R.id.tvAlamat);
            tvJenisKelamin = itemView.findViewById(R.id.tvJenisKelamin);
            tvPekerjaan = itemView.findViewById(R.id.tvPekerjaan);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
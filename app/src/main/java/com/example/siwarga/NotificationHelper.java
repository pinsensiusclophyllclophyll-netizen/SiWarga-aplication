package com.example.siwarga;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class NotificationHelper {

    public static final String CHANNEL_ID = "siwarga_channel";
    public static final String CHANNEL_NAME = "SiWarga Notifikasi";
    private static final String CHANNEL_DESC = "Notifikasi pembaruan data & layanan SiWarga";

    /** Panggil sekali saat aplikasi start (di Activity utama). */
    public static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription(CHANNEL_DESC);
            channel.enableVibration(true);
            channel.enableLights(true);

            NotificationManager nm = context.getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(channel);
        }
    }

    /**
     * PAKAI INI di seluruh aplikasi setiap ada event (tambah warga, edit warga,
     * hapus warga, ajukan surat, surat selesai dibuat, sinkronisasi, dll).
     * Sekaligus: (1) simpan ke daftar notifikasi & (2) tampilkan notifikasi push di layar HP.
     */
    public static void kirim(Context context, String title, String message) {
        NotifRepository.tambah(context, title, message);
        showNotification(context, title, message);
    }

    /** Hanya menampilkan notifikasi push di layar HP (tanpa disimpan ke daftar). */
    public static void showNotification(Context context, String title, String message) {
        Intent intent = new Intent(context, NotifikasiActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher_round)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        NotificationManagerCompat manager = NotificationManagerCompat.from(context);
        int notifId = (int) (System.currentTimeMillis() % Integer.MAX_VALUE);
        try {
            manager.notify(notifId, builder.build());
        } catch (SecurityException ignored) {
            // pengguna menolak izin POST_NOTIFICATIONS
        }
    }
}
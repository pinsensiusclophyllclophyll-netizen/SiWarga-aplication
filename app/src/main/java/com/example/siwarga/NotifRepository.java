package com.example.siwarga;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Penyimpanan notifikasi PERMANEN (tetap ada walau app ditutup/dibuka lagi).
 * Disimpan sebagai JSON array di dalam SharedPreferences.
 */
public class NotifRepository {

    private static final String PREF_NAME = "SiWargaNotifPrefs";
    private static final String KEY_LIST = "notif_list";
    private static final int MAX_NOTIF = 50;

    public static class NotifItem {
        public String judul, pesan, waktuText;
        public long waktuMillis;

        public NotifItem(String judul, String pesan, long waktuMillis) {
            this.judul = judul;
            this.pesan = pesan;
            this.waktuMillis = waktuMillis;
            this.waktuText = new SimpleDateFormat("dd MMM yyyy, HH:mm", new Locale("id", "ID"))
                    .format(new Date(waktuMillis));
        }
    }

    public static synchronized void tambah(Context context, String judul, String pesan) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        try {
            JSONArray arr = new JSONArray(prefs.getString(KEY_LIST, "[]"));
            JSONObject obj = new JSONObject();
            obj.put("judul", judul);
            obj.put("pesan", pesan);
            obj.put("waktu", System.currentTimeMillis());

            JSONArray newArr = new JSONArray();
            newArr.put(obj);
            for (int i = 0; i < arr.length() && i < MAX_NOTIF - 1; i++) {
                newArr.put(arr.get(i));
            }

            prefs.edit().putString(KEY_LIST, newArr.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public static synchronized List<NotifItem> getAll(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        List<NotifItem> list = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs.getString(KEY_LIST, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                list.add(new NotifItem(
                        obj.getString("judul"),
                        obj.getString("pesan"),
                        obj.optLong("waktu", System.currentTimeMillis())
                ));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        Collections.sort(list, (a, b) -> Long.compare(b.waktuMillis, a.waktuMillis));
        return list;
    }

    public static synchronized void hapusSemua(Context context) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit().putString(KEY_LIST, "[]").apply();
    }
}
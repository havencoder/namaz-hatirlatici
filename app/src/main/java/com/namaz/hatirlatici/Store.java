package com.namaz.hatirlatici;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Map;

/** Uygulamanın küçük hafızası: şehir, vakit tablosu, kılınan namazlar. */
public class Store {

    private static SharedPreferences p(Context c) {
        return c.getSharedPreferences("namaz", Context.MODE_PRIVATE);
    }

    public static String city(Context c) {
        return p(c).getString("city", null);
    }

    public static void setCity(Context c, String city) {
        p(c).edit().putString("city", city).commit();
    }

    public static boolean night(Context c) {
        return p(c).getBoolean("night", false);
    }

    public static void setNight(Context c, boolean on) {
        p(c).edit().putBoolean("night", on).commit();
    }

    /** Gün anahtarı yyyy-MM-dd; değer: İmsak, Güneş, Öğle, İkindi, Akşam, Yatsı (HH:mm). */
    public static String[] times(Context c, String date) {
        String s = p(c).getString("t_" + date, null);
        if (s == null) return null;
        String[] parts = s.split(",");
        return parts.length == 6 ? parts : null;
    }

    public static void putTimes(Context c, Map<String, String> days) {
        SharedPreferences.Editor e = p(c).edit();
        for (Map.Entry<String, String> d : days.entrySet()) {
            e.putString("t_" + d.getKey(), d.getValue());
        }
        e.commit();
    }

    /** Şehir değişince eski vakitleri sil. */
    public static void clearTimes(Context c) {
        SharedPreferences.Editor e = p(c).edit();
        for (String k : p(c).getAll().keySet()) {
            if (k.startsWith("t_")) e.remove(k);
        }
        e.commit();
    }

    public static boolean prayed(Context c, String key) {
        return p(c).getBoolean("k_" + key, false);
    }

    public static void setPrayed(Context c, String key) {
        p(c).edit().putBoolean("k_" + key, true).commit();
    }

    public static String nextInfo(Context c) {
        return p(c).getString("next", "");
    }

    public static void setNextInfo(Context c, String s) {
        p(c).edit().putString("next", s).commit();
    }
}

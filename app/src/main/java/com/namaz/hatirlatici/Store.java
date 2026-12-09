package com.namaz.hatirlatici;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Map;

/**
 * Uygulamanın hafızası. Her şey SADECE bu telefonda durur: hiçbir sunucuya,
 * reklam şirketine veya bulut yedeğine gönderilmez (manifestte allowBackup=false).
 */
public class Store {

    private static SharedPreferences p(Context c) {
        return c.getSharedPreferences("namaz", Context.MODE_PRIVATE);
    }

    private static String s(Context c, String k, String def) {
        return p(c).getString(k, def);
    }

    private static boolean b(Context c, String k, boolean def) {
        return p(c).getBoolean(k, def);
    }

    private static int i(Context c, String k, int def) {
        return p(c).getInt(k, def);
    }

    private static void put(Context c, String k, Object v) {
        SharedPreferences.Editor e = p(c).edit();
        if (v == null) e.remove(k);
        else if (v instanceof Boolean) e.putBoolean(k, (Boolean) v);
        else if (v instanceof Integer) e.putInt(k, (Integer) v);
        else if (v instanceof Long) e.putLong(k, (Long) v);
        else e.putString(k, v.toString());
        e.commit();
    }

    // ---- Konum ve hesaplama ----
    public static String city(Context c) { return s(c, "city", null); }
    public static void setCity(Context c, String v) { put(c, "city", v); }

    /** true: yurt dışı (ülke + şehir elle yazılır). */
    public static boolean abroad(Context c) { return b(c, "abroad", false); }
    public static void setAbroad(Context c, boolean v) { put(c, "abroad", v); }
    public static String country(Context c) { return s(c, "country", ""); }
    public static void setCountry(Context c, String v) { put(c, "country", v); }
    public static String abroadCity(Context c) { return s(c, "abroadCity", ""); }
    public static void setAbroadCity(Context c, String v) { put(c, "abroadCity", v); }

    /** İkindi hesabı: 0 = Diyanet standardı, 1 = asr-ı sani. */
    public static int asr(Context c) { return i(c, "asr", 0); }
    public static void setAsr(Context c, int v) { put(c, "asr", v); }

    /** Ekranda ve bildirimde görünen konum adı. */
    public static String placeName(Context c) {
        if (abroad(c)) return abroadCity(c) + ", " + country(c);
        return city(c);
    }

    public static boolean configured(Context c) {
        if (abroad(c)) return !abroadCity(c).isEmpty() && !country(c).isEmpty();
        return city(c) != null;
    }

    // ---- Kişisel ayarlar ----
    /** Dil kodu: auto, tr, en, nl, de, zh, ja */
    public static String lang(Context c) { return s(c, "lang", "auto"); }
    public static void setLang(Context c, String v) { put(c, "lang", v); }
    /** Seçili dili etkinleştir; her ekran ve alarmın başında çağrılır. */
    public static void applyLang(Context c) { L.use(lang(c)); }
    public static int teravihDk(Context c) { return i(c, "teravihDk", 20); }
    public static void setTeravihDk(Context c, int v) { put(c, "teravihDk", v); }
    public static int ton(Context c) { return i(c, "ton", Rules.TON_SAMIMI); }
    public static void setTon(Context c, int v) { put(c, "ton", v); }
    public static boolean ozelGun(Context c) { return b(c, "ozel", false); }
    public static void setOzelGun(Context c, boolean v) { put(c, "ozel", v); }
    public static boolean ramazan(Context c) { return b(c, "ramazan", false); }
    public static void setRamazan(Context c, boolean v) { put(c, "ramazan", v); }
    public static int sahurDk(Context c) { return i(c, "sahurDk", 45); }
    public static void setSahurDk(Context c, int v) { put(c, "sahurDk", v); }
    public static boolean cuma(Context c) { return b(c, "cuma", true); }
    public static void setCuma(Context c, boolean v) { put(c, "cuma", v); }
    public static boolean weekly(Context c) { return b(c, "weekly", true); }
    public static void setWeekly(Context c, boolean v) { put(c, "weekly", v); }
    public static boolean bigText(Context c) { return b(c, "big", false); }
    public static void setBigText(Context c, boolean v) { put(c, "big", v); }
    public static boolean speak(Context c) { return b(c, "speak", false); }
    public static void setSpeak(Context c, boolean v) { put(c, "speak", v); }

    /** Takibin başladığı an; bundan önceki vakitler istatistiğe girmez. */
    public static long since(Context c) { return p(c).getLong("since", 0); }
    public static void ensureSince(Context c) {
        if (since(c) == 0) put(c, "since", System.currentTimeMillis());
    }

    // ---- Vakit tablosu ----
    /** Gün anahtarı yyyy-MM-dd; değer: İmsak, Güneş, Öğle, İkindi, Akşam, Yatsı (HH:mm). */
    public static String[] times(Context c, String date) {
        String v = s(c, "t_" + date, null);
        if (v == null) return null;
        String[] parts = v.split(",");
        return parts.length == 6 ? parts : null;
    }

    public static void putTimes(Context c, Map<String, String> days) {
        SharedPreferences.Editor e = p(c).edit();
        for (Map.Entry<String, String> d : days.entrySet()) e.putString("t_" + d.getKey(), d.getValue());
        e.commit();
    }

    /** Konum veya hesap yöntemi değişince eski vakitleri sil (istatistik kalır). */
    public static void clearTimes(Context c) {
        SharedPreferences.Editor e = p(c).edit();
        for (String k : p(c).getAll().keySet()) if (k.startsWith("t_")) e.remove(k);
        e.commit();
    }

    // ---- Namaz kayıtları ----
    public static boolean prayed(Context c, String key) { return b(c, "k_" + key, false); }
    public static void setPrayed(Context c, String key, boolean v) { put(c, "k_" + key, v ? Boolean.TRUE : null); }
    public static boolean cemaat(Context c, String key) { return b(c, "c_" + key, false); }
    public static void setCemaat(Context c, String key, boolean v) { put(c, "c_" + key, v ? Boolean.TRUE : null); }

    /** Vakit kapanınca yazılan sonuç: P kılındı, M kılınmadı, E muaf (özel gün). */
    public static String status(Context c, String key) { return s(c, "x_" + key, null); }
    public static void setStatus(Context c, String key, String v) { put(c, "x_" + key, v); }

    /** Kaza borcu, vakit adına göre. */
    public static int kaza(Context c, String name) { return i(c, "kz_" + name, 0); }
    public static void setKaza(Context c, String name, int v) { put(c, "kz_" + name, Math.max(0, v)); }

    /** Ramazan: o gün oruç tutuldu mu. */
    public static boolean oruc(Context c, String date) { return b(c, "o_" + date, false); }
    public static void setOruc(Context c, String date, boolean v) { put(c, "o_" + date, v ? Boolean.TRUE : null); }

    public static String nextInfo(Context c) { return s(c, "next", ""); }
    public static void setNextInfo(Context c, String v) { put(c, "next", v); }

    /** "Bütün verilerimi sil" */
    public static void clearAll(Context c) {
        p(c).edit().clear().commit();
    }
}

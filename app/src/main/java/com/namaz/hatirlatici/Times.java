package com.namaz.hatirlatici;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/** Vakitleri AlAdhan servisinden Diyanet yöntemiyle (method=13) aylık olarak çeker. */
public class Times {

    /** Dünden itibaren 8 günün vakitleri hafızada yoksa eksik ayları indirir. */
    public static void ensure(Context c) throws Exception {
        if (!Store.configured(c)) return;
        String city = Store.city(c);
        LocalDate today = LocalDate.now();
        Set<String> months = new LinkedHashSet<>();
        for (int i = -1; i <= 7; i++) {
            LocalDate d = today.plusDays(i);
            if (Store.times(c, d.toString()) == null) {
                months.add(d.getYear() + "-" + d.getMonthValue());
            }
        }
        Exception last = null;
        for (String m : months) {
            String[] ym = m.split("-");
            try {
                fetchMonth(c, city, Integer.parseInt(ym[0]), Integer.parseInt(ym[1]));
            } catch (Exception e) {
                last = e;
            }
        }
        if (Store.times(c, today.toString()) == null) {
            throw last != null ? last : new Exception("Bugünün vakitleri alınamadı");
        }
    }

    private static void fetchMonth(Context c, String city, int year, int month) throws Exception {
        // Sadece şehir adı gönderilir; GPS konumu hiçbir zaman gönderilmez.
        String url;
        if (Store.abroad(c)) {
            // Yurt dışı: yüksek enlemlerde (ör. kuzey Avrupa yazı) yatsı/imsak hesaplanamayınca
            // açı tabanlı düzeltme (latitudeAdjustmentMethod=3) kullanılır.
            url = "https://api.aladhan.com/v1/calendarByCity/" + year + "/" + month
                    + "?city=" + URLEncoder.encode(Cities.ascii(Store.abroadCity(c)), "UTF-8")
                    + "&country=" + URLEncoder.encode(Cities.ascii(Store.country(c)), "UTF-8")
                    + "&method=13&latitudeAdjustmentMethod=3";
        } else {
            url = "https://api.aladhan.com/v1/calendarByCity/" + year + "/" + month
                    + "?city=" + URLEncoder.encode(Cities.ascii(city), "UTF-8")
                    + "&country=Turkey&method=13";
        }
        url += "&school=" + Store.asr(c);
        HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
        con.setConnectTimeout(8000);
        con.setReadTimeout(12000);
        con.setRequestProperty("User-Agent", "NamazHatirlatici/1.0");
        try {
            int code = con.getResponseCode();
            if (code != 200) throw new Exception("Sunucu cevabı: " + code);
            StringBuilder sb = new StringBuilder();
            try (BufferedReader r = new BufferedReader(
                    new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = r.readLine()) != null) sb.append(line);
            }
            JSONArray data = new JSONObject(sb.toString()).getJSONArray("data");
            Map<String, String> days = new HashMap<>();
            for (int i = 0; i < data.length(); i++) {
                JSONObject day = data.getJSONObject(i);
                JSONObject t = day.getJSONObject("timings");
                String g = day.getJSONObject("date").getJSONObject("gregorian").getString("date");
                // g = gg-aa-yyyy  ->  yyyy-aa-gg
                String key = g.substring(6, 10) + "-" + g.substring(3, 5) + "-" + g.substring(0, 2);
                String v = hm(t, "Fajr") + "," + hm(t, "Sunrise") + "," + hm(t, "Dhuhr") + ","
                        + hm(t, "Asr") + "," + hm(t, "Maghrib") + "," + hm(t, "Isha");
                days.put(key, v);
            }
            if (days.isEmpty()) throw new Exception("Vakit bulunamadı");
            Store.putTimes(c, days);
        } finally {
            con.disconnect();
        }
    }

    /** "06:32 (+03)" -> "06:32" */
    private static String hm(JSONObject t, String k) throws Exception {
        return t.getString(k).trim().substring(0, 5);
    }
}

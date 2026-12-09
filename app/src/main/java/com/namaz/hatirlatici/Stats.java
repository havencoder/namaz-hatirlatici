package com.namaz.hatirlatici;

import android.content.Context;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Namaz istatistikleri. Sadece telefonda hesaplanır, hiçbir yere gönderilmez.
 * Kullanıcı isterse raporu kendisi paylaşır (ör. kendi e-postasına).
 */
public class Stats {


    /** Biten vakitlerin sonucunu yazar: kılındı, kılınmadı (kazaya eklenir) veya muaf. */
    public static void close(Context c) {
        long now = System.currentTimeMillis();
        long since = Store.since(c);
        if (since == 0) {
            // 1.0'dan güncelleyenler: takip bu andan itibaren başlar
            if (Store.configured(c)) Store.ensureSince(c);
            return;
        }
        for (Scheduler.Period p : Scheduler.periods(c, LocalDate.now().minusDays(14), 15)) {
            if (p.end > now || p.start < since) continue;
            if (Store.status(c, p.key) != null) continue;
            if (Store.prayed(c, p.key)) {
                Store.setStatus(c, p.key, "P");
            } else if (Store.ozelGun(c)) {
                Store.setStatus(c, p.key, "E");
            } else {
                Store.setStatus(c, p.key, "M");
                Store.setKaza(c, p.name, Store.kaza(c, p.name) + 1);
            }
        }
    }

    /** Bir vaktin durumu: P kılındı, M kılınmadı, E muaf, null henüz belli değil. */
    public static String state(Context c, String key) {
        String s = Store.status(c, key);
        if (s != null) return s;
        return Store.prayed(c, key) ? "P" : null;
    }

    /** Geçmişte "kılınmadı" görünen bir vakti "kıldım" olarak düzelt (veya tersi). */
    public static void fix(Context c, String name, String key, boolean prayed) {
        String old = Store.status(c, key);
        Store.setPrayed(c, key, prayed);
        if (prayed) {
            if ("M".equals(old)) Store.setKaza(c, name, Store.kaza(c, name) - 1);
            if (old != null) Store.setStatus(c, key, "P");
        } else {
            if ("P".equals(old)) {
                Store.setStatus(c, key, "M");
                Store.setKaza(c, name, Store.kaza(c, name) + 1);
            }
            Store.setCemaat(c, key, false);
        }
    }

    public static LocalDate monday(LocalDate d) {
        while (d.getDayOfWeek() != DayOfWeek.MONDAY) d = d.minusDays(1);
        return d;
    }

    /** Bir haftanın özeti (pazartesi - pazar). */
    public static class Week {
        public int[] kilinan = new int[5], toplam = new int[5];
        public int cemaat, muaf;
        public List<String> kacan = new ArrayList<>();     // "09.12 Çarşamba — Akşam"
        public List<String[]> kacanKey = new ArrayList<>(); // {name, key}

        public int kilinanToplam() { int s = 0; for (int v : kilinan) s += v; return s; }
        public int toplamToplam() { int s = 0; for (int v : toplam) s += v; return s; }

        /** En çok kaçan vakit (iç adı, Türkçe), yoksa null. */
        public String enZayif() {
            int best = -1, worst = 0;
            for (int i = 0; i < 5; i++) {
                int miss = toplam[i] - kilinan[i];
                if (miss > worst) { worst = miss; best = i; }
            }
            return best < 0 ? null : Scheduler.NAMES[best];
        }
    }

    public static Week week(Context c, LocalDate monday) {
        Week w = new Week();
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd.MM");
        for (int d = 0; d < 7; d++) {
            LocalDate day = monday.plusDays(d);
            for (int v = 0; v < 5; v++) {
                String name = Scheduler.NAMES[v];
                String key = name + "_" + day;
                String s = state(c, key);
                if (s == null) continue;
                if ("E".equals(s)) { w.muaf++; continue; }
                w.toplam[v]++;
                if ("P".equals(s)) {
                    w.kilinan[v]++;
                    if (Store.cemaat(c, key)) w.cemaat++;
                } else {
                    w.kacan.add(day.format(f) + " " + L.day(d) + " — " + L.prayer(name));
                    w.kacanKey.add(new String[]{name, key});
                }
            }
        }
        return w;
    }

    /** Son 7 günde 10 veya daha fazla vakit kaçtıysa, kızmak yerine cesaret verilir. */
    public static boolean zorlaniyor(Context c) {
        int miss = 0;
        LocalDate today = LocalDate.now();
        for (int d = 1; d <= 7; d++) {
            for (String n : Scheduler.NAMES) {
                if ("M".equals(Store.status(c, n + "_" + today.minusDays(d)))) miss++;
            }
        }
        return miss >= 10;
    }

    /** Excel'in Türkçe ayarlarla doğrudan açtığı CSV (noktalı virgül, UTF-8 BOM). */
    public static String csv(Context c, LocalDate from, LocalDate to) {
        StringBuilder sb = new StringBuilder("﻿");
        sb.append(L.t("c_date")).append(';').append(L.t("c_day"));
        for (String n : Scheduler.NAMES) sb.append(';').append(L.prayer(n));
        sb.append(';').append(L.t("c_prayed")).append(';').append(L.t("c_total"))
                .append(';').append(L.t("c_cem")).append("\r\n");
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            int k = 0, t = 0, cm = 0;
            sb.append(d.format(f)).append(';').append(L.day(d.getDayOfWeek().getValue() - 1));
            for (String n : Scheduler.NAMES) {
                String key = n + "_" + d;
                String s = state(c, key);
                String cell;
                if (s == null) cell = "-";
                else if ("E".equals(s)) cell = L.t("cell_e");
                else {
                    t++;
                    if ("P".equals(s)) {
                        k++;
                        if (Store.cemaat(c, key)) { cm++; cell = L.t("cell_pc"); }
                        else cell = L.t("cell_p");
                    } else cell = L.t("cell_m");
                }
                sb.append(';').append(cell);
            }
            sb.append(';').append(k).append(';').append(t).append(';').append(cm).append("\r\n");
        }
        return sb.toString();
    }
}

package com.namaz.hatirlatici;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Bir sonraki bildirimi bulur ve tek bir alarm kurar. Alarm çalınca bildirim gösterilir
 * ve hemen ardından yine bir sonraki alarm kurulur. Hatırlatma kuralları Rules sınıfındadır.
 */
public class Scheduler {

    public static final String[] NAMES = {"Sabah", "Öğle", "İkindi", "Akşam", "Yatsı"};

    public static class Period {
        public String name, key, startHm, endHm, endName;
        public LocalDate date;
        public long start, end;
    }

    public static class Event {
        public long time;
        public String type; // ENTRY, REMIND, CUMA, SAHUR, TERAVIH, WEEKLY
        public boolean last;
        public Period p;
    }

    private static final long MIN = Rules.MIN;

    public static long ms(LocalDate d, String hm) {
        return d.atTime(LocalTime.parse(hm)).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    private static Period period(String name, LocalDate d, LocalDate endDay, String s, String e, String endName) {
        Period p = new Period();
        p.name = name;
        p.date = d;
        p.key = name + "_" + d;
        p.startHm = s;
        p.endHm = e;
        p.endName = endName;
        p.start = ms(d, s);
        p.end = ms(endDay, e);
        return p;
    }

    /** from gününden başlayarak 'days' gün boyunca bütün vakit aralıkları. */
    public static List<Period> periods(Context c, LocalDate from, int days) {
        List<Period> list = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            LocalDate d = from.plusDays(i);
            String[] t = Store.times(c, d.toString());
            if (t == null) continue;
            list.add(period("Sabah", d, d, t[0], t[1], "Güneş"));
            list.add(period("Öğle", d, d, t[2], t[3], "İkindi"));
            list.add(period("İkindi", d, d, t[3], t[4], "Akşam"));
            list.add(period("Akşam", d, d, t[4], t[5], "Yatsı"));
            String[] tn = Store.times(c, d.plusDays(1).toString());
            if (tn != null) list.add(period("Yatsı", d, d.plusDays(1), t[5], tn[0], "İmsak"));
        }
        return list;
    }

    /** Şu an içinde bulunulan vakit (yoksa null; ör. güneş doğduktan öğleye kadar). */
    public static Period current(Context c) {
        long now = System.currentTimeMillis();
        for (Period p : periods(c, LocalDate.now().minusDays(1), 2)) {
            if (p.start <= now && now < p.end) return p;
        }
        return null;
    }

    private static Event pick(Event best, long t, String type, Period p, boolean last) {
        if (best != null && best.time <= t) return best;
        Event e = new Event();
        e.time = t;
        e.type = type;
        e.p = p;
        e.last = last;
        return e;
    }

    public static Event next(Context c, long now) {
        ZoneId zone = ZoneId.systemDefault();
        boolean ozel = Store.ozelGun(c);
        Event best = null;
        for (Period p : periods(c, LocalDate.now().minusDays(1), 4)) {
            if (!ozel) {
                if (p.start > now) best = pick(best, p.start, "ENTRY", p, false);
                if (p.end > now && !Store.prayed(c, p.key)) {
                    for (Rules.Reminder r : Rules.reminders(p.name, p.date, p.start, p.end, zone)) {
                        if (r.time > now) {
                            best = pick(best, r.time, "REMIND", p, r.last);
                            break;
                        }
                    }
                }
                // Cuma: öğle ezanından 45 dk önce hazırlık hatırlatması
                if (Store.cuma(c) && p.name.equals("Öğle") && p.date.getDayOfWeek() == DayOfWeek.FRIDAY) {
                    long t = p.start - 45 * MIN;
                    if (t > now) best = pick(best, t, "CUMA", p, false);
                }
                // Ramazan: imsaktan önce sahur hatırlatması
                if (Store.ramazan(c) && p.name.equals("Sabah")) {
                    long t = p.start - Store.sahurDk(c) * MIN;
                    if (t > now) best = pick(best, t, "SAHUR", p, false);
                }
                // Ramazan: yatsı ezanından sonra teravih hatırlatması
                if (Store.ramazan(c) && p.name.equals("Yatsı")) {
                    long t = p.start + Store.teravihDk(c) * MIN;
                    if (t > now && t < p.end) best = pick(best, t, "TERAVIH", p, false);
                }
            }
        }
        // Haftalık özet: her pazar 21:30
        if (Store.weekly(c)) {
            LocalDate d = LocalDate.now();
            while (d.getDayOfWeek() != DayOfWeek.SUNDAY) d = d.plusDays(1);
            long t = ms(d, "21:30");
            if (t <= now) t = ms(d.plusDays(7), "21:30");
            best = pick(best, t, "WEEKLY", null, false);
        }
        return best;
    }

    public static void scheduleNext(Context c) {
        if (!Store.configured(c)) return;
        long now = System.currentTimeMillis();
        Event e = next(c, now);
        Intent i = new Intent(c, AlarmReceiver.class);
        long when;
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd.MM HH:mm");
        if (e == null) {
            i.putExtra("type", "RETRY");
            when = now + 60 * MIN;
            Store.setNextInfo(c, L.t("retry"));
        } else {
            when = e.time;
            i.putExtra("type", e.type);
            i.putExtra("last", e.last);
            String what;
            if (e.p != null) {
                Period p = e.p;
                i.putExtra("name", p.name);
                i.putExtra("key", p.key);
                i.putExtra("start", p.start);
                i.putExtra("end", p.end);
                i.putExtra("startHm", p.startHm);
                i.putExtra("endHm", p.endHm);
                i.putExtra("endName", p.endName);
            }
            switch (e.type) {
                case "ENTRY": what = L.t("ev_entry", L.prayer(e.p.name)); break;
                case "REMIND": what = L.t(e.last ? "ev_last" : "ev_remind", L.prayer(e.p.name)); break;
                case "CUMA": what = L.t("ev_cuma"); break;
                case "SAHUR": what = L.t("ev_sahur"); break;
                case "TERAVIH": what = L.t("ev_teravih"); break;
                default: what = L.t("ev_weekly");
            }
            Store.setNextInfo(c, L.t("next", what,
                    Instant.ofEpochMilli(when).atZone(ZoneId.systemDefault()).format(f)));
        }
        PendingIntent pi = PendingIntent.getBroadcast(c, 100, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager am = c.getSystemService(AlarmManager.class);
        if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when, pi);
        } else {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when, pi);
        }
    }

    public static String dur(long ms) {
        return Rules.dur(ms);
    }
}

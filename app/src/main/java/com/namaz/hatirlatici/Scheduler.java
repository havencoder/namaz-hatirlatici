package com.namaz.hatirlatici;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Kurallar (Claude ile kurulan düzenin aynısı):
 * 1) Vakit girince bildirim: vaktin çıkmasına ne kadar kaldı.
 * 2) Kılınmadıysa vakit bitene kadar her saat başı "kıldın mı?" bildirimi.
 * 3) "Kıldım" denince o vakit için hatırlatma biter; sonraki vakitte döngü yeniden başlar.
 */
public class Scheduler {

    public static class Period {
        public String name, key, startHm, endHm, endName;
        public LocalDate date;
        public long start, end;
    }

    public static class Event {
        public long time;
        public String type; // ENTRY veya HOURLY
        public Period p;
    }

    private static final long MIN = 60_000L;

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

    public static Event next(Context c, long now) {
        boolean night = Store.night(c);
        ZoneId zone = ZoneId.systemDefault();
        Event best = null;
        for (Period p : periods(c, LocalDate.now().minusDays(1), 4)) {
            if (p.start > now) best = pick(best, p.start, "ENTRY", p);
            if (p.end <= now || Store.prayed(c, p.key)) continue;
            long base = Math.max(now, p.start);
            ZonedDateTime z = Instant.ofEpochMilli(base).atZone(zone)
                    .truncatedTo(ChronoUnit.HOURS).plusHours(1);
            while (z.toInstant().toEpochMilli() < p.end) {
                long t = z.toInstant().toEpochMilli();
                boolean tooSoon = t - p.start < 20 * MIN;      // ezandan hemen sonra tekrar çalmasın
                boolean quiet = !night && p.name.equals("Yatsı")
                        && (z.getHour() >= 23 || z.toLocalDate().isAfter(p.date));
                if (!tooSoon && !quiet) {
                    best = pick(best, t, "HOURLY", p);
                    break;
                }
                z = z.plusHours(1);
            }
        }
        return best;
    }

    private static Event pick(Event best, long t, String type, Period p) {
        if (best != null && best.time <= t) return best;
        Event e = new Event();
        e.time = t;
        e.type = type;
        e.p = p;
        return e;
    }

    public static void scheduleNext(Context c) {
        if (Store.city(c) == null) return;
        long now = System.currentTimeMillis();
        Event e = next(c, now);
        Intent i = new Intent(c, AlarmReceiver.class);
        long when;
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd.MM HH:mm");
        if (e == null) {
            i.putExtra("type", "RETRY");
            when = now + 60 * MIN;
            Store.setNextInfo(c, "Vakitler alınamadı, 1 saat sonra tekrar denenecek.");
        } else {
            when = e.time;
            Period p = e.p;
            i.putExtra("type", e.type);
            i.putExtra("name", p.name);
            i.putExtra("key", p.key);
            i.putExtra("start", p.start);
            i.putExtra("end", p.end);
            i.putExtra("startHm", p.startHm);
            i.putExtra("endHm", p.endHm);
            i.putExtra("endName", p.endName);
            String what = e.type.equals("ENTRY") ? p.name + " vakti girişi" : p.name + " saatlik hatırlatma";
            Store.setNextInfo(c, "Sıradaki bildirim: " + what + " ("
                    + Instant.ofEpochMilli(when).atZone(ZoneId.systemDefault()).format(f) + ")");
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
        long m = Math.max(0, Math.round(ms / (double) MIN));
        long h = m / 60;
        m = m % 60;
        if (h == 0) return m + " dk";
        if (m == 0) return h + " sa";
        return h + " sa " + m + " dk";
    }
}

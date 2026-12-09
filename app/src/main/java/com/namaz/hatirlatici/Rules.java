package com.namaz.hatirlatici;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Hatırlatma kuralları ve bildirim metinleri. Android'e bağımlı değildir, bu yüzden
 * bilgisayarda test edilebilir (bkz. test/RulesTest.java).
 *
 * Kurallar:
 * - Sabah, Öğle, İkindi: vakit girdikten sonra saat başı hatırlatma.
 * - Akşam: vakit girişinden itibaren 30 dakikada bir.
 * - Yatsı: saat başı, en son 23:59'da. 23:59'dan sonra hatırlatma yok.
 * - Ezandan hemen sonra (20 dk içinde) saat başı hatırlatma çalmaz.
 * - Her vaktin son hatırlatması "Hala kılmadın mı???" diye başlar.
 */
public final class Rules {

    private Rules() {
    }

    public static final long MIN = 60_000L;

    /** Ton seçenekleri. */
    public static final int TON_YUMUSAK = 0, TON_SAMIMI = 1, TON_SERT = 2, TON_COCUK = 3;

    /** Ton adları, seçili dilde. */
    public static String[] tonAdlari() {
        return new String[]{L.t("tone0"), L.t("tone1"), L.t("tone2"), L.t("tone3")};
    }

    /** Bir hatırlatmanın zamanı ve vaktin son hatırlatması olup olmadığı. */
    public static final class Reminder {
        public final long time;
        public final boolean last;

        Reminder(long time, boolean last) {
            this.time = time;
            this.last = last;
        }
    }

    /**
     * Bir vakit için, vakit girişi hariç bütün hatırlatma zamanları (sıralı).
     *
     * @param name  Sabah, Öğle, İkindi, Akşam veya Yatsı
     * @param date  vaktin girdiği gün
     * @param start vakit girişi (epoch ms)
     * @param end   vaktin çıkışı / sonraki vakit (epoch ms)
     */
    public static List<Reminder> reminders(String name, LocalDate date, long start, long end, ZoneId zone) {
        List<Long> times = new ArrayList<>();
        if ("Akşam".equals(name)) {
            for (long t = start + 30 * MIN; t < end; t += 30 * MIN) times.add(t);
        } else {
            long limit = end;
            long cutoff = -1;
            if ("Yatsı".equals(name)) {
                cutoff = date.atTime(LocalTime.of(23, 59)).atZone(zone).toInstant().toEpochMilli();
                if (cutoff > start && cutoff < end) limit = cutoff;
                else cutoff = -1;
            }
            ZonedDateTime z = Instant.ofEpochMilli(start).atZone(zone)
                    .truncatedTo(ChronoUnit.HOURS).plusHours(1);
            while (z.toInstant().toEpochMilli() < limit) {
                long t = z.toInstant().toEpochMilli();
                if (t - start >= 20 * MIN) times.add(t);
                z = z.plusHours(1);
            }
            if (cutoff > 0 && cutoff - start >= 20 * MIN) times.add(cutoff);
        }
        List<Reminder> out = new ArrayList<>();
        for (int i = 0; i < times.size(); i++) {
            out.add(new Reminder(times.get(i), i == times.size() - 1));
        }
        return out;
    }

    /** ms -> "1 sa 25 dk" */
    public static String dur(long ms) {
        long m = Math.max(0, Math.round(ms / (double) MIN));
        long h = m / 60;
        m = m % 60;
        if (h == 0) return L.t("dur_m", m);
        if (m == 0) return L.t("dur_h", h);
        return L.t("dur_hm", h, m);
    }

    /**
     * Hatırlatma metni. {@code [0]} başlık, {@code [1]} gövde.
     *
     * @param zorlaniyor son günlerde çok vakit kaçtıysa true; o zaman ton ne olursa olsun
     *                   kızmak yerine cesaret verilir (kullanıcı uygulamayı bırakmasın diye).
     */
    public static String[] reminderText(int ton, String name, long leftMs, String endName,
                                        String endHm, boolean last, boolean zorlaniyor) {
        String kalan = dur(leftMs);
        String title = L.t(last ? "rem_last" : "rem_title", L.prayer(name), kalan);
        String body;
        if (zorlaniyor && ton != TON_COCUK) {
            body = L.t("restart");
        } else {
            int tn = (ton < 0 || ton > 3) ? TON_SAMIMI : ton;
            body = L.t("t" + tn + (last ? "l" : ""));
        }
        body += L.t("rem_tail", L.prayer(endName), endHm);
        return new String[]{title, body};
    }

    /** Haftalık rapordaki uyarı cümlesi. */
    public static String weeklyNote(int ton, int kilinan, int toplam, String enZayif, boolean zorlaniyor) {
        if (toplam == 0) return L.t("wn_none");
        int yuzde = Math.round(100f * kilinan / toplam);
        if (ton == TON_COCUK) return L.t("wn_child", kilinan);
        if (yuzde == 100) return L.t("wn_full");
        if (zorlaniyor || yuzde < 40) return L.t("wn_hard");
        String zayif = enZayif == null ? "" : L.t("wn_weak", L.prayer(enZayif));
        int tn = ton == TON_YUMUSAK ? 0 : ton == TON_SERT ? 2 : 1;
        return L.t("wn_" + tn, yuzde, zayif);
    }
}

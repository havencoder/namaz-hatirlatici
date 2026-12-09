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

    public static final String[] TON_ADLARI = {
            "Yumuşak", "Samimi (önerilen)", "Sert", "Çocuk modu (kızmaz, yıldız verir)"
    };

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
        if (h == 0) return m + " dk";
        if (m == 0) return h + " sa";
        return h + " sa " + m + " dk";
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
        String title;
        String body;
        if (last) {
            title = "Hala kılmadın mı??? " + name + " vaktinin çıkmasına " + kalan + " kaldı";
        } else {
            title = "⏰ " + name + " vaktinin çıkmasına " + kalan + " kaldı";
        }
        if (zorlaniyor && ton != TON_COCUK) {
            body = "Geçmişe takılma, bu vakitle yeniden başla 🌱";
        } else {
            switch (ton) {
                case TON_YUMUSAK:
                    body = last ? "Vakit daralıyor, fırsat varken kılabilirsin." : "Uygun olduğunda kılmayı unutma.";
                    break;
                case TON_SERT:
                    body = last ? "Son dakikalar! Ertelemeyi bırak, hemen kalk." : "Ertelemeyi bırak, namaz bekliyor.";
                    break;
                case TON_COCUK:
                    body = last ? "Haydi, yıldızını kaçırma! ⭐" : "Namazını kılınca bir yıldız kazanacaksın ⭐";
                    break;
                default:
                    body = last ? "Vakit çıkmak üzere, şimdi kıl." : "Namazını kıldın mı?";
            }
        }
        body += " (" + endName + " " + endHm + ")\nKıldıysan \"Kıldım\"a dokun.";
        return new String[]{title, body};
    }

    /** Haftalık rapordaki uyarı cümlesi. */
    public static String weeklyNote(int ton, int kilinan, int toplam, String enZayif, boolean zorlaniyor) {
        if (toplam == 0) return "Bu hafta için kayıt yok.";
        int yuzde = Math.round(100f * kilinan / toplam);
        if (ton == TON_COCUK) {
            return "Bu hafta " + kilinan + " yıldız topladın ⭐ Aferin! Gelecek hafta daha fazlası için haydi.";
        }
        if (yuzde == 100) return "Maşallah, bu hafta hiç vakit kaçırmadın. Aynen devam!";
        if (zorlaniyor || yuzde < 40) {
            return "Zor bir hafta olmuş. Kendini suçlama; bugün tek bir vakitle yeniden başla 🌱";
        }
        String zayif = enZayif == null ? "" : " En çok " + enZayif + " namazı aksadı.";
        switch (ton) {
            case TON_YUMUSAK:
                return "Bu hafta %" + yuzde + "." + zayif + " Biraz daha gayretle tamamlanır.";
            case TON_SERT:
                return "Bu hafta %" + yuzde + "." + zayif + " Bu kadar aksatma olmaz, gelecek hafta tam istiyorum!";
            default:
                return "Bu hafta %" + yuzde + "." + zayif + " Biraz kızdım ama yapabileceğini biliyorum. Gelecek hafta daha iyisi!";
        }
    }
}

import com.namaz.hatirlatici.Rules;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

/** Çalıştır: test/run.sh */
public class RulesTest {
    static final ZoneId Z = ZoneId.of("Europe/Istanbul");
    static int fail = 0;

    static long at(LocalDate d, String hm) {
        return d.atTime(LocalTime.parse(hm)).atZone(Z).toInstant().toEpochMilli();
    }

    static String hm(long t) {
        return Instant.ofEpochMilli(t).atZone(Z).toLocalTime().toString();
    }

    static void check(String name, LocalDate d, LocalDate endDay, String s, String e, String expected) {
        List<Rules.Reminder> r = Rules.reminders(name, d, at(d, s), at(endDay, e), Z);
        StringBuilder sb = new StringBuilder();
        for (Rules.Reminder x : r) sb.append(hm(x.time)).append(x.last ? "!" : "").append(" ");
        String got = sb.toString().trim();
        boolean ok = got.equals(expected);
        if (!ok) fail++;
        System.out.println((ok ? "OK   " : "HATA ") + name + " " + s + "-" + e + " -> " + got
                + (ok ? "" : "   (beklenen: " + expected + ")"));
    }

    public static void main(String[] a) {
        LocalDate d = LocalDate.of(2026, 12, 9);
        check("Sabah", d, d, "06:38", "08:10", "07:00 08:00!");
        check("Öğle", d, d, "13:01", "15:22", "14:00 15:00!");
        check("İkindi", d, d, "15:22", "17:43", "16:00 17:00!");
        check("Akşam", d, d, "17:43", "19:09", "18:13 18:43!");
        check("Yatsı", d, d.plusDays(1), "19:09", "06:38", "20:00 21:00 22:00 23:00 23:59!");
        // Yaz: ezan saat başına çok yakınsa o saat atlanır
        check("Öğle", d, d, "13:45", "17:00", "15:00 16:00!");
        // Yaz akşamı: uzun akşam vakti
        check("Akşam", d, d, "20:30", "22:10", "21:00 21:30 22:00!");
        // Yatsı geç girerse (yüksek enlem): 23:59 kuralı
        check("Yatsı", d, d.plusDays(1), "23:50", "03:00", "");
        check("Yatsı", d, d.plusDays(1), "22:40", "03:00", "23:00 23:59!");

        String[] t = Rules.reminderText(Rules.TON_SAMIMI, "Akşam", 26 * 60_000L, "Yatsı", "19:09", true, false);
        boolean ok = t[0].startsWith("Hala kılmadın mı???");
        if (!ok) fail++;
        System.out.println((ok ? "OK   " : "HATA ") + "son hatırlatma metni: " + t[0]);
        String[] t2 = Rules.reminderText(Rules.TON_SERT, "Öğle", 60 * 60_000L, "İkindi", "15:22", false, true);
        ok = t2[1].contains("yeniden başla");
        if (!ok) fail++;
        System.out.println((ok ? "OK   " : "HATA ") + "zorlanınca yumuşama: " + t2[1].split("\n")[0]);
        System.out.println(Rules.weeklyNote(Rules.TON_SAMIMI, 31, 39, "akşam", false));
        System.out.println(fail == 0 ? "\nTÜM TESTLER GEÇTİ" : "\n" + fail + " TEST BAŞARISIZ");
        System.exit(fail == 0 ? 0 : 1);
    }
}

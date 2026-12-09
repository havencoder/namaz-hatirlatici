package com.namaz.hatirlatici;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Bütün ekran, bildirim ve rapor metinleri; 6 dil. Android'e bağımlı değildir,
 * test/RulesTest.java eksik veya bozuk çeviri olup olmadığını kontrol eder.
 *
 * Yeni metin eklerken: bir satır ekle, 6 dilin hepsini doldur, yer tutucular (%1$s ...)
 * bütün dillerde aynı olsun.
 */
public final class L {

    private L() {
    }

    public static final String[] CODES = {"tr", "en", "nl", "de", "zh", "ja"};
    public static final String[] NATIVE = {"Türkçe", "English", "Nederlands", "Deutsch", "中文", "日本語"};

    private static int cur = 0;

    /** "auto" ise telefon dili (destekleniyorsa), yoksa Türkçe. */
    public static void use(String code) {
        if (code == null || code.equals("auto")) code = Locale.getDefault().getLanguage();
        cur = 0;
        for (int i = 0; i < CODES.length; i++) if (CODES[i].equals(code)) cur = i;
    }

    public static String code() {
        return CODES[cur];
    }

    /** Sesli okuma ve tarih biçimi için. */
    public static Locale locale() {
        switch (cur) {
            case 1: return Locale.US;
            case 2: return new Locale("nl", "NL");
            case 3: return Locale.GERMANY;
            case 4: return Locale.SIMPLIFIED_CHINESE;
            case 5: return Locale.JAPAN;
            default: return new Locale("tr", "TR");
        }
    }

    public static String t(String key, Object... args) {
        String[] row = MAP.get(key);
        if (row == null) return key;
        String s = row[cur].isEmpty() ? row[0] : row[cur];
        return String.format(Locale.ROOT, s, args);
    }

    /** Vakit adı (iç kayıtlar Türkçe tutulur, ekranda seçili dilde gösterilir). */
    public static String prayer(String trName) {
        return t("p_" + trName);
    }

    public static String prayerShort(String trName) {
        return t("ps_" + trName);
    }

    public static String day(int mondayIs0) {
        return t("d_" + mondayIs0);
    }

    public static String dayShort(int mondayIs0) {
        return t("ds_" + mondayIs0);
    }

    // ------------------------------------------------------------------ tablo
    // {anahtar, tr, en, nl, de, zh, ja}
    static final String[][] ROWS = {
            // Vakit adları
            {"p_İmsak", "İmsak", "Fajr", "Fajr", "Fadschr", "晨礼", "ファジュル"},
            {"p_Güneş", "Güneş", "Sunrise", "Zonsopgang", "Sonnenaufgang", "日出", "日の出"},
            {"p_Sabah", "Sabah", "Fajr", "Fajr", "Fadschr", "晨礼", "ファジュル"},
            {"p_Öğle", "Öğle", "Dhuhr", "Dhuhr", "Dhuhr", "晌礼", "ズフル"},
            {"p_İkindi", "İkindi", "Asr", "Asr", "Asr", "晡礼", "アスル"},
            {"p_Akşam", "Akşam", "Maghrib", "Maghrib", "Maghrib", "昏礼", "マグリブ"},
            {"p_Yatsı", "Yatsı", "Isha", "Isha", "Ischa", "宵礼", "イシャー"},
            {"ps_Sabah", "Sab", "Faj", "Faj", "Fad", "晨", "ファ"},
            {"ps_Öğle", "Öğl", "Dhu", "Dhu", "Dhu", "晌", "ズフ"},
            {"ps_İkindi", "İki", "Asr", "Asr", "Asr", "晡", "アス"},
            {"ps_Akşam", "Akş", "Mag", "Mag", "Mag", "昏", "マグ"},
            {"ps_Yatsı", "Yat", "Ish", "Ish", "Isc", "宵", "イシ"},
            // Günler (pazartesi = 0)
            {"d_0", "Pazartesi", "Monday", "maandag", "Montag", "星期一", "月曜日"},
            {"d_1", "Salı", "Tuesday", "dinsdag", "Dienstag", "星期二", "火曜日"},
            {"d_2", "Çarşamba", "Wednesday", "woensdag", "Mittwoch", "星期三", "水曜日"},
            {"d_3", "Perşembe", "Thursday", "donderdag", "Donnerstag", "星期四", "木曜日"},
            {"d_4", "Cuma", "Friday", "vrijdag", "Freitag", "星期五", "金曜日"},
            {"d_5", "Cumartesi", "Saturday", "zaterdag", "Samstag", "星期六", "土曜日"},
            {"d_6", "Pazar", "Sunday", "zondag", "Sonntag", "星期日", "日曜日"},
            {"ds_0", "Pzt", "Mon", "ma", "Mo", "一", "月"},
            {"ds_1", "Sal", "Tue", "di", "Di", "二", "火"},
            {"ds_2", "Çrş", "Wed", "wo", "Mi", "三", "水"},
            {"ds_3", "Prş", "Thu", "do", "Do", "四", "木"},
            {"ds_4", "Cum", "Fri", "vr", "Fr", "五", "金"},
            {"ds_5", "Cmt", "Sat", "za", "Sa", "六", "土"},
            {"ds_6", "Paz", "Sun", "zo", "So", "日", "日"},
            // Süre
            {"dur_hm", "%1$s sa %2$s dk", "%1$s h %2$s min", "%1$s u %2$s min", "%1$s Std. %2$s Min.", "%1$s小时%2$s分钟", "%1$s時間%2$s分"},
            {"dur_h", "%1$s sa", "%1$s h", "%1$s u", "%1$s Std.", "%1$s小时", "%1$s時間"},
            {"dur_m", "%1$s dk", "%1$s min", "%1$s min", "%1$s Min.", "%1$s分钟", "%1$s分"},

            // Hatırlatma metinleri
            {"rem_title", "⏰ %1$s vaktinin çıkmasına %2$s kaldı", "⏰ %2$s left until %1$s time ends", "⏰ Nog %2$s tot de %1$s-tijd voorbij is", "⏰ Noch %2$s bis die %1$s-Zeit endet", "⏰ 距%1$s时间结束还有%2$s", "⏰ %1$sの時間終了まであと%2$s"},
            {"rem_last", "Hala kılmadın mı??? %1$s vaktinin çıkmasına %2$s kaldı", "Still haven't prayed??? %2$s left until %1$s time ends", "Nog steeds niet gebeden??? Nog %2$s tot de %1$s-tijd voorbij is", "Immer noch nicht gebetet??? Noch %2$s bis die %1$s-Zeit endet", "还没礼拜吗？？？距%1$s时间结束还有%2$s", "まだ礼拝していないの？？？%1$sの時間終了まであと%2$s"},
            {"restart", "Geçmişe takılma, bu vakitle yeniden başla 🌱", "Don't dwell on the past, start again with this prayer 🌱", "Blijf niet hangen in het verleden, begin opnieuw met dit gebed 🌱", "Bleib nicht in der Vergangenheit hängen, fang mit diesem Gebet neu an 🌱", "别纠结过去，从这一次礼拜重新开始 🌱", "過去にとらわれず、この礼拝からまた始めよう 🌱"},
            {"t0", "Uygun olduğunda kılmayı unutma.", "Don't forget to pray when you can.", "Vergeet niet te bidden zodra het kan.", "Vergiss nicht zu beten, sobald es geht.", "方便时别忘了礼拜。", "都合がつき次第、礼拝を忘れずに。"},
            {"t0l", "Vakit daralıyor, fırsat varken kılabilirsin.", "Time is running short, pray while you still can.", "De tijd raakt op, bid nu het nog kan.", "Die Zeit wird knapp, bete, solange es noch geht.", "时间不多了，趁还来得及去礼拜吧。", "時間が迫っています、今のうちに礼拝しましょう。"},
            {"t1", "Namazını kıldın mı?", "Have you prayed?", "Heb je gebeden?", "Hast du gebetet?", "你礼拜了吗？", "礼拝はしましたか？"},
            {"t1l", "Vakit çıkmak üzere, şimdi kıl.", "Time is about to end, pray now.", "De tijd is bijna voorbij, bid nu.", "Die Zeit ist fast vorbei, bete jetzt.", "时间快结束了，现在就去礼拜。", "まもなく時間切れです、今礼拝しましょう。"},
            {"t2", "Ertelemeyi bırak, namaz bekliyor.", "Stop postponing, your prayer is waiting.", "Stop met uitstellen, je gebed wacht.", "Hör auf aufzuschieben, dein Gebet wartet.", "别再拖了，礼拜在等你。", "先延ばしはやめよう、礼拝が待っています。"},
            {"t2l", "Son dakikalar! Ertelemeyi bırak, hemen kalk.", "Last minutes! Stop postponing, get up now.", "Laatste minuten! Stop met uitstellen, sta nu op.", "Letzte Minuten! Hör auf aufzuschieben, steh jetzt auf.", "最后几分钟了！别再拖了，马上起来。", "残りわずか！先延ばしせず、今すぐ立とう。"},
            {"t3", "Namazını kılınca bir yıldız kazanacaksın ⭐", "You'll earn a star when you pray ⭐", "Je verdient een ster als je bidt ⭐", "Du bekommst einen Stern, wenn du betest ⭐", "礼拜后你会得到一颗星星 ⭐", "礼拝したら星がもらえるよ ⭐"},
            {"t3l", "Haydi, yıldızını kaçırma! ⭐", "Come on, don't miss your star! ⭐", "Kom op, mis je ster niet! ⭐", "Los, verpass deinen Stern nicht! ⭐", "加油，别错过你的星星！⭐", "がんばって、星を逃さないで！⭐"},
            {"rem_tail", " (%1$s %2$s)\nKıldıysan \"Kıldım\"a dokun.", " (%1$s %2$s)\nIf you've prayed, tap \"Prayed\".", " (%1$s %2$s)\nGebeden? Tik op \"Gebeden\".", " (%1$s %2$s)\nGebetet? Tippe auf \"Gebetet\".", "（%1$s %2$s）\n礼拜后请点\"已礼拜\"。", "（%1$s %2$s）\n礼拝したら「礼拝した」をタップ。"},

            // Haftalık not
            {"wn_none", "Bu hafta için kayıt yok.", "No records for this week.", "Geen gegevens voor deze week.", "Keine Einträge für diese Woche.", "本周暂无记录。", "今週の記録はありません。"},
            {"wn_child", "Bu hafta %1$s yıldız topladın ⭐ Aferin! Gelecek hafta daha fazlası için haydi.", "You collected %1$s stars this week ⭐ Well done! Let's aim for more next week.", "Je hebt deze week %1$s sterren verzameld ⭐ Goed zo! Volgende week nog meer.", "Du hast diese Woche %1$s Sterne gesammelt ⭐ Super! Nächste Woche noch mehr.", "本周你收集了%1$s颗星星 ⭐ 真棒！下周继续加油。", "今週は星を%1$s個集めたよ ⭐ よくできました！来週はもっと集めよう。"},
            {"wn_full", "Maşallah, bu hafta hiç vakit kaçırmadın. Aynen devam!", "Mashallah, you didn't miss a single prayer this week. Keep it up!", "Masha'Allah, je hebt deze week geen enkel gebed gemist. Ga zo door!", "Maschallah, du hast diese Woche kein Gebet verpasst. Weiter so!", "真主意欲，本周你一次礼拜都没有错过。继续保持！", "マーシャーアッラー、今週は一度も礼拝を逃しませんでした。この調子で！"},
            {"wn_hard", "Zor bir hafta olmuş. Kendini suçlama; bugün tek bir vakitle yeniden başla 🌱", "It's been a hard week. Don't blame yourself; start again today with a single prayer 🌱", "Het was een zware week. Neem het jezelf niet kwalijk; begin vandaag opnieuw met één gebed 🌱", "Es war eine schwere Woche. Mach dir keine Vorwürfe; fang heute mit einem einzigen Gebet neu an 🌱", "这一周不容易。别责怪自己；今天从一次礼拜重新开始 🌱", "大変な一週間でしたね。自分を責めずに、今日ひとつの礼拝からやり直そう 🌱"},
            {"wn_weak", " En çok %1$s namazı aksadı.", " %1$s was missed the most.", " %1$s werd het vaakst gemist.", " %1$s wurde am häufigsten verpasst.", " %1$s错过得最多。", " 一番逃したのは%1$sです。"},
            {"wn_0", "Bu hafta %%%1$s.%2$s Biraz daha gayretle tamamlanır.", "This week: %1$s%%.%2$s A little more effort and you'll get there.", "Deze week: %1$s%%.%2$s Met wat meer inzet lukt het.", "Diese Woche: %1$s %%.%2$s Mit etwas mehr Einsatz schaffst du es.", "本周：%1$s%%。%2$s 再努力一点就能做到。", "今週：%1$s%%。%2$s もう少しがんばれば達成できます。"},
            {"wn_1", "Bu hafta %%%1$s.%2$s Biraz kızdım ama yapabileceğini biliyorum. Gelecek hafta daha iyisi!", "This week: %1$s%%.%2$s I'm a bit upset, but I know you can do it. Better next week!", "Deze week: %1$s%%.%2$s Ik ben een beetje boos, maar ik weet dat je het kunt. Volgende week beter!", "Diese Woche: %1$s %%.%2$s Ich bin ein bisschen sauer, aber ich weiß, dass du es kannst. Nächste Woche besser!", "本周：%1$s%%。%2$s 我有点生气，但我知道你能做到。下周会更好！", "今週：%1$s%%。%2$s ちょっと怒っているけど、あなたならできると知っています。来週はもっと良くしよう！"},
            {"wn_2", "Bu hafta %%%1$s.%2$s Bu kadar aksatma olmaz, gelecek hafta tam istiyorum!", "This week: %1$s%%.%2$s This much missing won't do. I want a full week next time!", "Deze week: %1$s%%.%2$s Zoveel missen kan echt niet. Volgende week wil ik alles!", "Diese Woche: %1$s %%.%2$s So viel Verpassen geht nicht. Nächste Woche will ich alle!", "本周：%1$s%%。%2$s 错过这么多可不行，下周我要看到全勤！", "今週：%1$s%%。%2$s こんなに逃してはだめ、来週は全部欲しい！"},

            // Ton adları
            {"tone0", "Yumuşak", "Gentle", "Zacht", "Sanft", "温和", "やさしく"},
            {"tone1", "Samimi (önerilen)", "Friendly (recommended)", "Vriendelijk (aanbevolen)", "Freundlich (empfohlen)", "亲切（推荐）", "フレンドリー（おすすめ）"},
            {"tone2", "Sert", "Strict", "Streng", "Streng", "严厉", "きびしく"},
            {"tone3", "Çocuk modu (kızmaz, yıldız verir)", "Child mode (no scolding, gives stars)", "Kindermodus (geen boze toon, geeft sterren)", "Kindermodus (schimpft nicht, gibt Sterne)", "儿童模式（不批评，给星星）", "子どもモード（叱らず、星をあげる）"},

            // Ekran
            {"app", "🕌 Namaz Hatırlatıcı", "🕌 Prayer Reminder", "🕌 Gebedsherinnering", "🕌 Gebetserinnerung", "🕌 礼拜提醒", "🕌 礼拝リマインダー"},
            {"welcome", "\nHoş geldin! Aşağıdan konumunu ve tercihlerini seç, sonra \"Kaydet ve başlat\"a dokun.", "\nWelcome! Choose your location and preferences below, then tap \"Save and start\".", "\nWelkom! Kies hieronder je locatie en voorkeuren en tik dan op \"Opslaan en starten\".", "\nWillkommen! Wähle unten deinen Ort und deine Einstellungen und tippe dann auf \"Speichern und starten\".", "\n欢迎！请在下方选择位置和偏好，然后点\"保存并开始\"。", "\nようこそ！下で場所と設定を選び、「保存して開始」をタップしてください。"},
            {"today", "Bugün", "Today", "Vandaag", "Heute", "今天", "今日"},
            {"no_times", "Bugünün vakitleri henüz yok. İnternet açıkken \"Kaydet ve başlat\"a dokun.", "Today's times aren't loaded yet. Tap \"Save and start\" while online.", "De tijden van vandaag zijn nog niet geladen. Tik op \"Opslaan en starten\" met internet.", "Die heutigen Zeiten fehlen noch. Tippe online auf \"Speichern und starten\".", "今天的时间尚未加载。请联网后点\"保存并开始\"。", "今日の時刻はまだありません。オンラインで「保存して開始」をタップしてください。"},
            {"ozel_on", "🌸 Özel gün modu açık: hatırlatmalar duruyor, bu günler istatistikte muaf sayılıyor.", "🌸 Special days mode is on: reminders are paused and these days are excused in your statistics.", "🌸 Speciale-dagenmodus staat aan: herinneringen zijn gepauzeerd en deze dagen tellen als vrijgesteld.", "🌸 Modus für besondere Tage ist an: Erinnerungen pausieren, diese Tage gelten in der Statistik als befreit.", "🌸 特殊日子模式已开启：提醒暂停，这些天在统计中算作豁免。", "🌸 特別な日モードがオン：リマインダーは停止し、この期間は統計で免除扱いになります。"},
            {"now_p", "Şu an: %1$s vakti — kılındı ✅", "Now: %1$s time — prayed ✅", "Nu: %1$s-tijd — gebeden ✅", "Jetzt: %1$s-Zeit — gebetet ✅", "现在：%1$s时间 — 已礼拜 ✅", "現在：%1$sの時間 — 礼拝済み ✅"},
            {"now_n", "Şu an: %1$s vakti — henüz kılınmadı", "Now: %1$s time — not prayed yet", "Nu: %1$s-tijd — nog niet gebeden", "Jetzt: %1$s-Zeit — noch nicht gebetet", "现在：%1$s时间 — 尚未礼拜", "現在：%1$sの時間 — まだ礼拝していません"},
            {"left", "Vaktin çıkmasına %1$s", "%1$s left in this prayer time", "Nog %1$s in deze gebedstijd", "Noch %1$s in dieser Gebetszeit", "本次礼拜时间还剩%1$s", "この礼拝時間の残り%1$s"},
            {"btn_p", "✅ Kıldım", "✅ Prayed", "✅ Gebeden", "✅ Gebetet", "✅ 已礼拜", "✅ 礼拝した"},
            {"btn_c", "🕌 Cemaatle kıldım", "🕌 Prayed in congregation", "🕌 In gemeenschap gebeden", "🕌 In Gemeinschaft gebetet", "🕌 集体礼拜了", "🕌 集団で礼拝した"},
            {"week", "Bu hafta", "This week", "Deze week", "Diese Woche", "本周", "今週"},
            {"private", "Bu istatistik sadece sende görünür, kimseyle paylaşılmaz.", "These statistics are visible only to you and are never shared.", "Deze statistieken zie alleen jij; ze worden nooit gedeeld.", "Diese Statistik siehst nur du; sie wird nie geteilt.", "此统计仅你可见，不会与任何人分享。", "この統計はあなただけに表示され、共有されません。"},
            {"legend", "✓ kılındı  ✗ kılınmadı  ◦ muaf  · bekliyor", "✓ prayed  ✗ missed  ◦ excused  · pending", "✓ gebeden  ✗ gemist  ◦ vrijgesteld  · open", "✓ gebetet  ✗ verpasst  ◦ befreit  · offen", "✓ 已礼拜  ✗ 错过  ◦ 豁免  · 待定", "✓ 礼拝済み  ✗ 逃した  ◦ 免除  · 未定"},
            {"legend_c", "⭐ kılındı · bekliyor ◦ muaf", "⭐ prayed · pending ◦ excused", "⭐ gebeden · open ◦ vrijgesteld", "⭐ gebetet · offen ◦ befreit", "⭐ 已礼拜 · 待定 ◦ 豁免", "⭐ 礼拝済み · 未定 ◦ 免除"},
            {"total", "Toplam: %1$s/%2$s", "Total: %1$s/%2$s", "Totaal: %1$s/%2$s", "Gesamt: %1$s/%2$s", "合计：%1$s/%2$s", "合計：%1$s/%2$s"},
            {"with_c", "  •  Cemaatle: %1$s", "  •  In congregation: %1$s", "  •  In gemeenschap: %1$s", "  •  In Gemeinschaft: %1$s", "  •  集体：%1$s", "  •  集団：%1$s"},
            {"send", "📤 Raporu kendine gönder (Excel/CSV)", "📤 Send the report to yourself (Excel/CSV)", "📤 Stuur het rapport naar jezelf (Excel/CSV)", "📤 Bericht an dich selbst senden (Excel/CSV)", "📤 把报告发给自己（Excel/CSV）", "📤 レポートを自分に送る（Excel/CSV）"},
            {"fix_intro", "\nKıldığın hâlde işaretlemeyi unuttuğun vakit varsa düzelt:", "\nIf you prayed but forgot to mark it, fix it here:", "\nGebeden maar vergeten aan te vinken? Pas het hier aan:", "\nGebetet, aber vergessen zu markieren? Hier korrigieren:", "\n如果礼拜了但忘了标记，请在此更正：", "\n礼拝したのに記録し忘れた場合はここで修正：", },
            {"fix_btn", "↩ %1$s — aslında kıldım", "↩ %1$s — I actually prayed", "↩ %1$s — toch gebeden", "↩ %1$s — doch gebetet", "↩ %1$s — 其实已礼拜", "↩ %1$s — 実は礼拝した"},
            {"fixed", "Düzeltildi, kazadan da düşüldü", "Fixed and removed from make-up prayers", "Aangepast en van de inhaalgebeden afgetrokken", "Korrigiert und von den Nachholgebeten abgezogen", "已更正，并从补礼中扣除", "修正し、補いの礼拝からも減らしました"},
            {"kaza", "Kaza takibi", "Make-up prayers (qada)", "Inhaalgebeden (qada)", "Nachholgebete (Qada)", "补礼（Qada）", "補いの礼拝（カダー）"},
            {"kaza_info", "Kılınmadan geçen her vakit buraya kendiliğinden eklenir. Kaza kıldıkça düşür. Eskiden kalan borcun varsa + ile ekleyebilirsin.", "Every missed prayer is added here automatically. Subtract as you make them up. Use + to add older missed prayers.", "Elk gemist gebed wordt hier automatisch toegevoegd. Trek af zodra je het inhaalt. Gebruik + voor oudere gemiste gebeden.", "Jedes verpasste Gebet wird hier automatisch hinzugefügt. Zieh ab, wenn du nachholst. Mit + kannst du ältere hinzufügen.", "每次错过的礼拜会自动加到这里。补礼后减去。以前欠下的可以用 + 添加。", "逃した礼拝は自動でここに追加されます。補ったら減らしてください。以前の分は＋で追加できます。"},
            {"kaza_minus", "−1 kıldım", "−1 made up", "−1 ingehaald", "−1 nachgeholt", "−1 已补", "−1 補った"},
            {"ramazan", "Ramazan", "Ramadan", "Ramadan", "Ramadan", "斋月", "ラマダン"},
            {"oruc_today", "Bugün oruç tuttum", "I fasted today", "Ik heb vandaag gevast", "Ich habe heute gefastet", "我今天封斋了", "今日断食しました"},
            {"oruc_count", "Son 30 günde tutulan oruç: %1$s", "Fasts in the last 30 days: %1$s", "Vastendagen in de laatste 30 dagen: %1$s", "Fastentage in den letzten 30 Tagen: %1$s", "过去30天封斋天数：%1$s", "過去30日の断食日数：%1$s"},
            {"settings", "Ayarlar", "Settings", "Instellingen", "Einstellungen", "设置", "設定"},
            {"language", "Dil / Language:", "Language:", "Taal:", "Sprache:", "语言：", "言語："},
            {"lang_auto", "Otomatik (telefonun dili)", "Automatic (phone language)", "Automatisch (taal van telefoon)", "Automatisch (Telefonsprache)", "自动（手机语言）", "自動（端末の言語）"},
            {"location", "Konum (GPS kullanılmaz, sadece şehir adı):", "Location (no GPS, only the city name):", "Locatie (geen gps, alleen de stadsnaam):", "Ort (kein GPS, nur der Stadtname):", "位置（不使用GPS，只用城市名）：", "場所（GPS不使用、都市名のみ）："},
            {"abroad", "Yurt dışındayım (ülke ve şehri elle yaz)", "I'm outside Türkiye (type country and city)", "Ik ben buiten Turkije (typ land en stad)", "Ich bin außerhalb der Türkei (Land und Stadt eingeben)", "我在土耳其以外（手动输入国家和城市）", "トルコ国外にいる（国と都市を入力）"},
            {"country_hint", "Ülke (ör. Germany)", "Country (e.g. Germany)", "Land (bijv. Netherlands)", "Land (z. B. Germany)", "国家（例：China）", "国（例：Japan）"},
            {"city_hint", "Şehir (ör. Berlin)", "City (e.g. London)", "Stad (bijv. Rotterdam)", "Stadt (z. B. Berlin)", "城市（例：Beijing）", "都市（例：Tokyo）"},
            {"abroad_info", "Kuzey ülkelerinde yazın yatsı/imsak hesaplanamadığında açı tabanlı düzeltme kullanılır.", "In northern countries, when Isha/Fajr can't be calculated in summer, an angle-based adjustment is used.", "In noordelijke landen wordt in de zomer een hoekcorrectie gebruikt als Isha/Fajr niet te berekenen zijn.", "In nördlichen Ländern wird im Sommer eine winkelbasierte Korrektur genutzt, wenn Ischa/Fadschr nicht berechenbar sind.", "在北方国家夏季无法计算宵礼/晨礼时，使用基于角度的校正。", "北の国で夏にイシャー/ファジュルが計算できない場合、角度による補正を使います。"},
            {"asr_title", "\nİkindi vakti hesabı:", "\nAsr calculation:", "\nBerekening van Asr:", "\nAsr-Berechnung:", "\n晡礼时间计算：", "\nアスルの計算："},
            {"asr0", "Diyanet standardı (asr-ı evvel)", "Diyanet standard (first shadow)", "Diyanet-standaard (eerste schaduw)", "Diyanet-Standard (erster Schatten)", "Diyanet标准（一倍影长）", "ディヤーネト標準（影1倍）"},
            {"asr1", "Asr-ı sani (Hanefi)", "Second shadow (Hanafi)", "Tweede schaduw (Hanafi)", "Zweiter Schatten (Hanafi)", "二倍影长（哈乃斐）", "影2倍（ハナフィー）"},
            {"tone_title", "\nHatırlatma üslubu (\"kızma\" seviyesi):", "\nReminder tone (how strict):", "\nToon van herinneringen (hoe streng):", "\nTon der Erinnerungen (wie streng):", "\n提醒语气（严厉程度）：", "\nリマインダーの口調（きびしさ）："},
            {"tone_info", "Çok vakit kaçırdığın günlerde uygulama kızmak yerine cesaret verir.", "When you've missed many prayers, the app encourages you instead of scolding.", "Als je veel gebeden mist, moedigt de app je aan in plaats van te mopperen.", "Wenn du viele Gebete verpasst, ermutigt dich die App, statt zu schimpfen.", "如果错过很多次，应用会鼓励你而不是批评你。", "たくさん逃した日は、叱る代わりに励まします。"},
            {"ozel", "🌸 Özel gün modu (hatırlatmaları durdur, istatistikte muaf say)", "🌸 Special days mode (pause reminders, mark as excused)", "🌸 Speciale-dagenmodus (herinneringen pauzeren, als vrijgesteld tellen)", "🌸 Modus für besondere Tage (Erinnerungen pausieren, als befreit zählen)", "🌸 特殊日子模式（暂停提醒，统计中算豁免）", "🌸 特別な日モード（リマインダー停止、免除扱い）"},
            {"ozel_info", "Bu bilgi sadece telefonunda durur, hiçbir raporda görünmez.", "This stays only on your phone and never appears in any report.", "Dit blijft alleen op je telefoon en verschijnt in geen enkel rapport.", "Das bleibt nur auf deinem Telefon und erscheint in keinem Bericht.", "此信息只保存在你的手机上，不会出现在任何报告中。", "この情報は端末内だけに保存され、レポートには表示されません。"},
            {"cuma_set", "Cuma günü öğleden 45 dk önce hazırlık hatırlatması", "Friday: reminder to get ready 45 min before Dhuhr", "Vrijdag: herinnering om je klaar te maken 45 min vóór Dhuhr", "Freitag: Erinnerung 45 Min. vor Dhuhr, um sich vorzubereiten", "星期五：晌礼前45分钟提醒准备主麻", "金曜日：ズフルの45分前に準備のリマインダー"},
            {"ramazan_set", "🌙 Ramazan modu (sahur, iftar, teravih, oruç takibi)", "🌙 Ramadan mode (suhoor, iftar, tarawih, fasting log)", "🌙 Ramadanmodus (suhoor, iftar, tarawih, vastenlog)", "🌙 Ramadan-Modus (Suhur, Iftar, Tarawih, Fastenprotokoll)", "🌙 斋月模式（封斋饭、开斋、塔拉威哈、封斋记录）", "🌙 ラマダンモード（スフール、イフタール、タラウィーフ、断食記録）"},
            {"sahur_q", "Sahur hatırlatması imsaktan kaç dakika önce?", "Suhoor reminder: how many minutes before Fajr?", "Suhoor-herinnering: hoeveel minuten vóór Fajr?", "Suhur-Erinnerung: wie viele Minuten vor Fadschr?", "封斋饭提醒：晨礼前几分钟？", "スフールのリマインダー：ファジュルの何分前？"},
            {"teravih_q", "Teravih hatırlatması yatsı ezanından kaç dakika sonra?", "Tarawih reminder: how many minutes after the Isha adhan?", "Tarawih-herinnering: hoeveel minuten na de Isha-adhan?", "Tarawih-Erinnerung: wie viele Minuten nach dem Ischa-Adhan?", "塔拉威哈提醒：宵礼宣礼后几分钟？", "タラウィーフのリマインダー：イシャーのアザーンの何分後？"},
            {"min", "%1$s dk", "%1$s min", "%1$s min", "%1$s Min.", "%1$s分钟", "%1$s分"},
            {"weekly_set", "Her pazar 21:30'da haftalık özet bildirimi", "Weekly summary every Sunday at 21:30", "Wekelijks overzicht elke zondag om 21:30", "Wochenübersicht jeden Sonntag um 21:30", "每周日21:30发送周总结", "毎週日曜21:30に週間まとめ"},
            {"big", "Büyük yazı", "Large text", "Grote tekst", "Große Schrift", "大字体", "大きい文字"},
            {"speak", "🔊 Bildirimleri sesli oku", "🔊 Read notifications aloud", "🔊 Meldingen voorlezen", "🔊 Benachrichtigungen vorlesen", "🔊 朗读通知", "🔊 通知を読み上げる"},
            {"save", "💾 Kaydet ve başlat", "💾 Save and start", "💾 Opslaan en starten", "💾 Speichern und starten", "💾 保存并开始", "💾 保存して開始"},
            {"other", "Diğer", "More", "Meer", "Weiteres", "更多", "その他"},
            {"friend_btn", "🤝 Bir arkadaşına \"kıldın mı?\" diye hatırlat", "🤝 Remind a friend: \"have you prayed?\"", "🤝 Herinner een vriend: \"heb je gebeden?\"", "🤝 Erinnere einen Freund: \"hast du gebetet?\"", "🤝 提醒朋友：\"你礼拜了吗？\"", "🤝 友だちに「礼拝した？」とリマインド"},
            {"friend_msg", "Namaz vakti, kıldın mı? 🕌 (Namaz Hatırlatıcı)", "It's prayer time, have you prayed? 🕌 (Prayer Reminder)", "Het is gebedstijd, heb je gebeden? 🕌 (Gebedsherinnering)", "Es ist Gebetszeit, hast du gebetet? 🕌 (Gebetserinnerung)", "礼拜时间到了，你礼拜了吗？🕌（礼拜提醒）", "礼拝の時間だよ、礼拝した？🕌（礼拝リマインダー）"},
            {"friend_title", "Hatırlat", "Remind", "Herinneren", "Erinnern", "提醒", "リマインド"},
            {"friend_info", "Sadece hatırlatma gider; senin istatistiğin paylaşılmaz.", "Only the reminder is sent; your statistics are never shared.", "Alleen de herinnering wordt verstuurd; je statistieken niet.", "Nur die Erinnerung wird gesendet; deine Statistik nie.", "只发送提醒，不会分享你的统计。", "送られるのはリマインドだけで、統計は共有されません。"},
            {"mosque_btn", "📍 Yakındaki camileri haritada aç", "📍 Show nearby mosques on the map", "📍 Moskeeën in de buurt op de kaart", "📍 Moscheen in der Nähe auf der Karte", "📍 在地图上查看附近清真寺", "📍 近くのモスクを地図で表示"},
            {"mosque_q", "cami", "mosque", "moskee", "Moschee", "清真寺", "モスク"},
            {"no_map", "Harita uygulaması bulunamadı", "No map app found", "Geen kaart-app gevonden", "Keine Karten-App gefunden", "未找到地图应用", "地図アプリが見つかりません"},
            {"battery", "🔋 Pil kısıtlamasını kaldır (önerilir)", "🔋 Remove battery restriction (recommended)", "🔋 Batterijbeperking opheffen (aanbevolen)", "🔋 Akku-Einschränkung aufheben (empfohlen)", "🔋 取消电池限制（推荐）", "🔋 バッテリー制限を解除（推奨）"},
            {"privacy", "Gizlilik ve ilkeler", "Privacy and principles", "Privacy en principes", "Datenschutz und Grundsätze", "隐私与原则", "プライバシーと方針"},
            {"privacy_text",
                    "🔒 GPS konumun hiç kullanılmaz. Vakitleri almak için sadece seçtiğin şehrin adı vakit servisine (AlAdhan) gönderilir. Namaz kayıtların, istatistiğin, kaza listen ve özel gün bilgin sadece bu telefonda durur. Reklam, analiz veya takip yazılımı yoktur; veriler bulut yedeğine de alınmaz. Rapor yalnızca sen \"gönder\" dersen, senin seçtiğin yere gider.\n\n📖 Uygulamada hadis veya dini hüküm yer almaz. İleride eklenirse sadece kaynağı doğrulanmış içerik eklenecek.\n\n💚 Uygulama ücretsiz ve reklamsızdır.",
                    "🔒 Your GPS location is never used. Only the name of the city you choose is sent to the prayer-time service (AlAdhan). Your prayer records, statistics, make-up list and special-days setting stay only on this phone. There are no ads, analytics or trackers, and nothing is backed up to the cloud. A report goes only where you choose, and only when you tap \"send\".\n\n📖 The app contains no hadith or religious rulings. Anything added later will be from verified sources only.\n\n💚 The app is free and ad-free.",
                    "🔒 Je gps-locatie wordt nooit gebruikt. Alleen de naam van de gekozen stad gaat naar de gebedstijdendienst (AlAdhan). Je gebedsregistratie, statistieken, inhaallijst en speciale-dageninstelling blijven alleen op deze telefoon. Geen advertenties, analyse of trackers, en geen cloudback-up. Een rapport gaat alleen naar de plek die jij kiest, als jij op \"versturen\" tikt.\n\n📖 De app bevat geen hadith of religieuze uitspraken. Wat later wordt toegevoegd, komt alleen uit geverifieerde bronnen.\n\n💚 De app is gratis en zonder advertenties.",
                    "🔒 Dein GPS-Standort wird nie verwendet. Nur der Name der gewählten Stadt wird an den Gebetszeiten-Dienst (AlAdhan) gesendet. Deine Gebetseinträge, Statistik, Nachholliste und die Einstellung für besondere Tage bleiben nur auf diesem Telefon. Keine Werbung, Analyse oder Tracker, keine Cloud-Sicherung. Ein Bericht geht nur dorthin, wohin du ihn schickst, und nur wenn du auf \"senden\" tippst.\n\n📖 Die App enthält keine Hadithe oder religiösen Urteile. Spätere Inhalte kommen nur aus geprüften Quellen.\n\n💚 Die App ist kostenlos und werbefrei.",
                    "🔒 从不使用你的GPS位置。只会把你选择的城市名发送给礼拜时间服务（AlAdhan）。你的礼拜记录、统计、补礼清单和特殊日子设置只保存在这部手机上。没有广告、分析或追踪工具，也不会备份到云端。只有你点\"发送\"时，报告才会发到你选择的地方。\n\n📖 应用中不包含圣训或宗教裁决。以后添加的内容只来自经过核实的来源。\n\n💚 本应用免费且无广告。",
                    "🔒 GPSの位置情報は一切使いません。礼拝時刻サービス（AlAdhan）には選んだ都市名だけを送ります。礼拝の記録、統計、補いの礼拝リスト、特別な日の設定はこの端末だけに保存されます。広告、分析、追跡ツールはなく、クラウドへのバックアップもしません。レポートはあなたが「送信」したときだけ、あなたが選んだ場所に送られます。\n\n📖 アプリにはハディースや宗教的な裁定は含まれません。今後追加する内容は、出典が確認されたものだけです。\n\n💚 このアプリは無料で広告もありません。"},
            {"delete_btn", "🗑 Bütün verilerimi sil", "🗑 Delete all my data", "🗑 Al mijn gegevens wissen", "🗑 Alle meine Daten löschen", "🗑 删除我的所有数据", "🗑 すべてのデータを削除"},
            {"delete_title", "Bütün veriler silinsin mi?", "Delete all data?", "Alle gegevens wissen?", "Alle Daten löschen?", "删除所有数据？", "すべてのデータを削除しますか？"},
            {"delete_msg", "Ayarların, namaz kayıtların, istatistiğin ve kaza listen bu telefondan silinir. Geri alınamaz.", "Your settings, prayer records, statistics and make-up list will be deleted from this phone. This can't be undone.", "Je instellingen, gebedsregistratie, statistieken en inhaallijst worden van deze telefoon gewist. Dit kan niet ongedaan worden gemaakt.", "Deine Einstellungen, Gebetseinträge, Statistik und Nachholliste werden von diesem Telefon gelöscht. Das lässt sich nicht rückgängig machen.", "你的设置、礼拜记录、统计和补礼清单将从这部手机删除，无法恢复。", "設定、礼拝の記録、統計、補いの礼拝リストがこの端末から削除されます。元に戻せません。"},
            {"delete_yes", "Sil", "Delete", "Wissen", "Löschen", "删除", "削除"},
            {"cancel", "Vazgeç", "Cancel", "Annuleren", "Abbrechen", "取消", "キャンセル"},
            {"deleted", "Silindi", "Deleted", "Gewist", "Gelöscht", "已删除", "削除しました"},
            {"version", "\nSürüm %1$s", "\nVersion %1$s", "\nVersie %1$s", "\nVersion %1$s", "\n版本 %1$s", "\nバージョン %1$s"},
            {"abroad_err", "Yurt dışı için ülke ve şehir yaz", "Type a country and city", "Typ een land en stad", "Gib Land und Stadt ein", "请输入国家和城市", "国と都市を入力してください"},
            {"loading", "Vakitler alınıyor…", "Loading prayer times…", "Gebedstijden laden…", "Gebetszeiten werden geladen…", "正在获取礼拜时间…", "礼拝時刻を取得中…"},
            {"net_err", "İnternet bağlantısını veya şehir adını kontrol et: %1$s", "Check your internet connection or the city name: %1$s", "Controleer je internetverbinding of de stadsnaam: %1$s", "Prüfe die Internetverbindung oder den Stadtnamen: %1$s", "请检查网络连接或城市名：%1$s", "インターネット接続か都市名を確認してください：%1$s"},
            {"installed", "Hatırlatmalar kuruldu", "Reminders are set", "Herinneringen zijn ingesteld", "Erinnerungen sind eingerichtet", "提醒已设置", "リマインダーを設定しました"},
            {"not_in", "Şu an bir namaz vakti içinde değilsin", "You're not in a prayer time right now", "Je bent nu niet in een gebedstijd", "Gerade ist keine Gebetszeit", "现在不在礼拜时间内", "今は礼拝の時間ではありません"},
            {"accepted", "Allah kabul etsin 🤲", "May Allah accept it 🤲", "Moge Allah het aanvaarden 🤲", "Möge Allah es annehmen 🤲", "愿真主接受 🤲", "アッラーが受け入れてくださいますように 🤲"},
            {"accepted_c", "Aferin! Bir yıldız kazandın ⭐", "Well done! You earned a star ⭐", "Goed zo! Je hebt een ster verdiend ⭐", "Super! Du hast einen Stern verdient ⭐", "真棒！你得到了一颗星星 ⭐", "よくできました！星をひとつゲット ⭐"},
            {"closed", "Bu vakit için hatırlatma kapandı.", "Reminders for this prayer are off.", "Herinneringen voor dit gebed zijn uit.", "Erinnerungen für dieses Gebet sind aus.", "本次礼拜的提醒已关闭。", "この礼拝のリマインダーは終了しました。"},
            {"report_err", "Rapor hazırlanamadı: %1$s", "Couldn't prepare the report: %1$s", "Rapport kon niet worden gemaakt: %1$s", "Bericht konnte nicht erstellt werden: %1$s", "无法生成报告：%1$s", "レポートを作成できませんでした：%1$s"},
            {"share_title", "Raporu kendine gönder", "Send the report to yourself", "Stuur het rapport naar jezelf", "Bericht an dich selbst senden", "把报告发给自己", "レポートを自分に送る"},
            {"r_head", "Namaz takibi: %1$s - %2$s", "Prayer log: %1$s - %2$s", "Gebedslog: %1$s - %2$s", "Gebetsprotokoll: %1$s - %2$s", "礼拜记录：%1$s - %2$s", "礼拝記録：%1$s - %2$s"},
            {"r_week", "Bu hafta %1$s/%2$s vakit kılındı.", "This week %1$s/%2$s prayers were performed.", "Deze week zijn %1$s/%2$s gebeden verricht.", "Diese Woche wurden %1$s/%2$s Gebete verrichtet.", "本周完成了%1$s/%2$s次礼拜。", "今週は%1$s/%2$s回礼拝しました。"},
            {"r_cem", " Cemaatle: %1$s.", " In congregation: %1$s.", " In gemeenschap: %1$s.", " In Gemeinschaft: %1$s.", " 集体：%1$s。", " 集団：%1$s。"},
            {"r_missed", "KILINMAYAN NAMAZLAR", "MISSED PRAYERS", "GEMISTE GEBEDEN", "VERPASSTE GEBETE", "错过的礼拜", "逃した礼拝"},
            {"r_none", "Yok, maşallah!", "None, mashallah!", "Geen, masha'Allah!", "Keine, maschallah!", "没有，真主意欲！", "なし、マーシャーアッラー！"},
            {"r_file", "Ekteki dosya son 4 haftanın tablosudur, Excel ile açılır.", "The attached file is a table of the last 4 weeks and opens in Excel.", "Het bijgevoegde bestand is een tabel van de laatste 4 weken en opent in Excel.", "Die angehängte Datei ist eine Tabelle der letzten 4 Wochen und öffnet sich in Excel.", "附件是最近4周的表格，可用Excel打开。", "添付ファイルは直近4週間の表で、Excelで開けます。"},
            {"r_subject", "Namaz takibi — %1$s", "Prayer log — %1$s", "Gebedslog — %1$s", "Gebetsprotokoll — %1$s", "礼拜记录 — %1$s", "礼拝記録 — %1$s"},
            {"r_file_name", "Namaz_Takibi", "Prayer_Log", "Gebedslog", "Gebetsprotokoll", "Prayer_Log", "Prayer_Log"},
            {"c_date", "Tarih", "Date", "Datum", "Datum", "日期", "日付"},
            {"c_day", "Gün", "Day", "Dag", "Tag", "星期", "曜日"},
            {"c_prayed", "Kılınan", "Prayed", "Gebeden", "Gebetet", "已礼拜", "礼拝済み"},
            {"c_total", "Toplam", "Total", "Totaal", "Gesamt", "合计", "合計"},
            {"c_cem", "Cemaatle", "In congregation", "In gemeenschap", "In Gemeinschaft", "集体", "集団"},
            {"cell_p", "Kılındı", "Prayed", "Gebeden", "Gebetet", "已礼拜", "礼拝済み"},
            {"cell_pc", "Kılındı (cemaat)", "Prayed (congregation)", "Gebeden (gemeenschap)", "Gebetet (Gemeinschaft)", "已礼拜（集体）", "礼拝済み（集団）"},
            {"cell_m", "Kılınmadı", "Missed", "Gemist", "Verpasst", "错过", "逃した"},
            {"cell_e", "Muaf", "Excused", "Vrijgesteld", "Befreit", "豁免", "免除"},

            // Bildirimler
            {"ch_main", "Namaz vakitleri", "Prayer times", "Gebedstijden", "Gebetszeiten", "礼拜时间", "礼拝時刻"},
            {"ch_main_d", "Vakit girişi ve hatırlatmalar", "Prayer start and reminders", "Begin van gebedstijd en herinneringen", "Beginn der Gebetszeit und Erinnerungen", "礼拜开始与提醒", "礼拝時刻の開始とリマインダー"},
            {"ch_info", "Cuma, sahur, teravih ve haftalık özet", "Friday, suhoor, tarawih and weekly summary", "Vrijdag, suhoor, tarawih en weekoverzicht", "Freitag, Suhur, Tarawih und Wochenübersicht", "主麻、封斋饭、塔拉威哈和每周总结", "金曜、スフール、タラウィーフ、週間まとめ"},
            {"iftar_title", "🌙 İftar vakti! Akşam vakti girdi (%1$s)", "🌙 Iftar time! Maghrib has begun (%1$s)", "🌙 Iftartijd! Maghrib is begonnen (%1$s)", "🌙 Iftar-Zeit! Maghrib hat begonnen (%1$s)", "🌙 开斋时间到！昏礼时间开始（%1$s）", "🌙 イフタールの時間！マグリブが始まりました（%1$s）"},
            {"entry_title", "🕌 %1$s vakti girdi (%2$s)", "🕌 %1$s time has begun (%2$s)", "🕌 %1$s-tijd is begonnen (%2$s)", "🕌 %1$s-Zeit hat begonnen (%2$s)", "🕌 %1$s时间开始（%2$s）", "🕌 %1$sの時間になりました（%2$s）"},
            {"entry_text", "Vaktin çıkmasına %1$s var (%2$s %3$s).\nKıldığında \"Kıldım\"a dokun.", "%1$s left in this prayer time (%2$s %3$s).\nTap \"Prayed\" when you've prayed.", "Nog %1$s in deze gebedstijd (%2$s %3$s).\nTik op \"Gebeden\" als je gebeden hebt.", "Noch %1$s in dieser Gebetszeit (%2$s %3$s).\nTippe nach dem Gebet auf \"Gebetet\".", "本次礼拜时间还剩%1$s（%2$s %3$s）。\n礼拜后请点\"已礼拜\"。", "この礼拝時間の残り%1$s（%2$s %3$s）。\n礼拝したら「礼拝した」をタップ。"},
            {"cuma_title", "🕌 Cuma namazına hazırlan", "🕌 Get ready for Jumu'ah", "🕌 Maak je klaar voor het vrijdaggebed", "🕌 Mach dich bereit für das Freitagsgebet", "🕌 准备主麻礼拜", "🕌 金曜礼拝の準備を"},
            {"cuma_text", "Öğle ezanı %1$s. Camiye erken gitmek için hazırlanma vakti.", "Dhuhr adhan at %1$s. Time to get ready and go to the mosque early.", "Dhuhr-adhan om %1$s. Tijd om je klaar te maken en vroeg naar de moskee te gaan.", "Dhuhr-Adhan um %1$s. Zeit, sich fertig zu machen und früh zur Moschee zu gehen.", "晌礼宣礼时间%1$s。该准备早点去清真寺了。", "ズフルのアザーンは%1$s。早めにモスクへ行く準備をしましょう。"},
            {"sahur_title", "🌙 Sahur vakti", "🌙 Suhoor time", "🌙 Suhoortijd", "🌙 Suhur-Zeit", "🌙 封斋饭时间", "🌙 スフールの時間"},
            {"sahur_text", "İmsak %1$s. Sahura kalkma vakti.", "Fajr at %1$s. Time to get up for suhoor.", "Fajr om %1$s. Tijd om op te staan voor suhoor.", "Fadschr um %1$s. Zeit, zum Suhur aufzustehen.", "晨礼时间%1$s。该起来吃封斋饭了。", "ファジュルは%1$s。スフールのために起きる時間です。"},
            {"teravih_title", "🌙 Teravih vakti", "🌙 Tarawih time", "🌙 Tarawihtijd", "🌙 Tarawih-Zeit", "🌙 塔拉威哈时间", "🌙 タラウィーフの時間"},
            {"teravih_text", "Yatsı ezanı %1$s'de okundu. Teravih namazına hazırlanabilirsin.", "The Isha adhan was at %1$s. You can get ready for tarawih.", "De Isha-adhan was om %1$s. Je kunt je klaarmaken voor tarawih.", "Der Ischa-Adhan war um %1$s. Du kannst dich für Tarawih bereit machen.", "宵礼宣礼在%1$s。可以准备塔拉威哈礼拜了。", "イシャーのアザーンは%1$sでした。タラウィーフの準備をしましょう。"},
            {"weekly_title", "📊 Bu hafta %1$s/%2$s vakit kıldın", "📊 This week you prayed %1$s/%2$s", "📊 Deze week heb je %1$s/%2$s gebeden", "📊 Diese Woche hast du %1$s/%2$s gebetet", "📊 本周你完成了%1$s/%2$s次礼拜", "📊 今週は%1$s/%2$s回礼拝しました"},
            {"weekly_missed", "Kılınmayanlar:", "Missed:", "Gemist:", "Verpasst:", "错过的：", "逃した礼拝："},
            {"weekly_open", "Raporu kendine göndermek için uygulamayı aç.", "Open the app to send the report to yourself.", "Open de app om het rapport naar jezelf te sturen.", "Öffne die App, um dir den Bericht zu senden.", "打开应用把报告发给自己。", "アプリを開いてレポートを自分に送れます。"},

            // Sıradaki bildirim bilgisi
            {"next", "Sıradaki bildirim: %1$s (%2$s)", "Next notification: %1$s (%2$s)", "Volgende melding: %1$s (%2$s)", "Nächste Benachrichtigung: %1$s (%2$s)", "下一条通知：%1$s（%2$s）", "次の通知：%1$s（%2$s）"},
            {"ev_entry", "%1$s vakti girişi", "%1$s begins", "begin %1$s", "Beginn %1$s", "%1$s开始", "%1$s開始"},
            {"ev_remind", "%1$s hatırlatması", "%1$s reminder", "herinnering %1$s", "Erinnerung %1$s", "%1$s提醒", "%1$sのリマインダー"},
            {"ev_last", "%1$s son hatırlatma", "last %1$s reminder", "laatste herinnering %1$s", "letzte Erinnerung %1$s", "%1$s最后提醒", "%1$sの最後のリマインダー"},
            {"ev_cuma", "Cuma namazı hazırlığı", "Jumu'ah preparation", "voorbereiding vrijdaggebed", "Vorbereitung Freitagsgebet", "主麻准备", "金曜礼拝の準備"},
            {"ev_sahur", "Sahur", "Suhoor", "Suhoor", "Suhur", "封斋饭", "スフール"},
            {"ev_teravih", "Teravih", "Tarawih", "Tarawih", "Tarawih", "塔拉威哈", "タラウィーフ"},
            {"ev_weekly", "Haftalık özet", "Weekly summary", "Weekoverzicht", "Wochenübersicht", "每周总结", "週間まとめ"},
            {"retry", "Vakitler alınamadı, 1 saat sonra tekrar denenecek.", "Couldn't load prayer times; will retry in 1 hour.", "Gebedstijden niet geladen; over 1 uur opnieuw.", "Gebetszeiten nicht geladen; neuer Versuch in 1 Stunde.", "无法获取礼拜时间，1小时后重试。", "礼拝時刻を取得できません。1時間後に再試行します。"},
            {"err_server", "Sunucu cevabı: %1$s", "Server response: %1$s", "Serverantwoord: %1$s", "Serverantwort: %1$s", "服务器响应：%1$s", "サーバー応答：%1$s"},
            {"err_none", "Vakit bulunamadı", "No prayer times found", "Geen gebedstijden gevonden", "Keine Gebetszeiten gefunden", "未找到礼拜时间", "礼拝時刻が見つかりません"},
            {"err_today", "Bugünün vakitleri alınamadı", "Couldn't load today's times", "De tijden van vandaag zijn niet geladen", "Die heutigen Zeiten konnten nicht geladen werden", "无法获取今天的时间", "今日の時刻を取得できませんでした"},
    };

    private static final Map<String, String[]> MAP = new HashMap<>();

    static {
        for (String[] r : ROWS) {
            String[] v = new String[CODES.length];
            System.arraycopy(r, 1, v, 0, CODES.length);
            MAP.put(r[0], v);
        }
    }
}

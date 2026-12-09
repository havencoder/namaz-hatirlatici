package com.namaz.hatirlatici;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;

import java.time.LocalDate;

public class Notifier {

    private static final String CH = "namaz_vakit";
    private static final String CH_INFO = "namaz_bilgi";
    public static final int ID = 1;
    public static final int ID_INFO = 2;

    private static NotificationManager nm(Context c) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        NotificationChannel ch = new NotificationChannel(CH, L.t("ch_main"),
                NotificationManager.IMPORTANCE_HIGH);
        ch.setDescription(L.t("ch_main_d"));
        ch.enableVibration(true);
        nm.createNotificationChannel(ch);
        NotificationChannel info = new NotificationChannel(CH_INFO, L.t("ch_info"),
                NotificationManager.IMPORTANCE_DEFAULT);
        nm.createNotificationChannel(info);
        return nm;
    }

    /** Vakit girdi bildirimi. Döndürdüğü metin sesli okuma için kullanılır. */
    public static String entry(Context c, Intent i) {
        long left = i.getLongExtra("end", 0) - System.currentTimeMillis();
        String name = i.getStringExtra("name");
        String title;
        if (Store.ramazan(c) && "Akşam".equals(name)) {
            title = L.t("iftar_title", i.getStringExtra("startHm"));
        } else {
            title = L.t("entry_title", L.prayer(name), i.getStringExtra("startHm"));
        }
        String text = L.t("entry_text", Rules.dur(left), L.prayer(i.getStringExtra("endName")),
                i.getStringExtra("endHm"));
        show(c, title, text, i.getStringExtra("key"));
        return title;
    }

    /** Vakit içindeki hatırlatma; son hatırlatma "Hala kılmadın mı???" diye başlar. */
    public static String remind(Context c, Intent i) {
        long left = i.getLongExtra("end", 0) - System.currentTimeMillis();
        String[] t = Rules.reminderText(Store.ton(c), i.getStringExtra("name"), left,
                i.getStringExtra("endName"), i.getStringExtra("endHm"),
                i.getBooleanExtra("last", false), Stats.zorlaniyor(c));
        show(c, t[0], t[1], i.getStringExtra("key"));
        return t[0];
    }

    public static String cuma(Context c, Intent i) {
        String t = L.t("cuma_title");
        info(c, t, L.t("cuma_text", i.getStringExtra("startHm")));
        return t;
    }

    public static String sahur(Context c, Intent i) {
        String t = L.t("sahur_title");
        info(c, t, L.t("sahur_text", i.getStringExtra("startHm")));
        return t;
    }

    public static String teravih(Context c, Intent i) {
        String t = L.t("teravih_title");
        info(c, t, L.t("teravih_text", i.getStringExtra("startHm")));
        return t;
    }

    public static String weekly(Context c) {
        Stats.close(c);
        Stats.Week w = Stats.week(c, Stats.monday(LocalDate.now()));
        String t = L.t("weekly_title", w.kilinanToplam(), w.toplamToplam());
        String note = Rules.weeklyNote(Store.ton(c), w.kilinanToplam(), w.toplamToplam(),
                w.enZayif(), Stats.zorlaniyor(c));
        StringBuilder sb = new StringBuilder(note);
        if (!w.kacan.isEmpty()) {
            sb.append("\n\n").append(L.t("weekly_missed"));
            for (String s : w.kacan) sb.append("\n• ").append(s);
        }
        sb.append("\n\n").append(L.t("weekly_open"));
        info(c, t, sb.toString());
        return t;
    }

    private static PendingIntent openApp(Context c) {
        return PendingIntent.getActivity(c, 1, new Intent(c, MainActivity.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static void show(Context c, String title, String text, String key) {
        NotificationManager nm = nm(c);
        Intent done = new Intent(c, ActionReceiver.class).putExtra("key", key).putExtra("cemaat", false);
        PendingIntent pd = PendingIntent.getBroadcast(c, 2, done,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Intent cem = new Intent(c, ActionReceiver.class).putExtra("key", key).putExtra("cemaat", true);
        PendingIntent pc = PendingIntent.getBroadcast(c, 3, cem,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Icon ic = Icon.createWithResource(c, R.drawable.ic_notif);
        Notification n = new Notification.Builder(c, CH)
                .setSmallIcon(R.drawable.ic_notif)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setContentIntent(openApp(c))
                .setAutoCancel(true)
                .addAction(new Notification.Action.Builder(ic, L.t("btn_p"), pd).build())
                .addAction(new Notification.Action.Builder(ic, L.t("btn_c"), pc).build())
                .build();
        nm.notify(ID, n);
    }

    private static void info(Context c, String title, String text) {
        Notification n = new Notification.Builder(c, CH_INFO)
                .setSmallIcon(R.drawable.ic_notif)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setContentIntent(openApp(c))
                .setAutoCancel(true)
                .build();
        nm(c).notify(ID_INFO, n);
    }

    /** "Kıldım"dan sonra kısa bir teşekkür, birkaç saniyede kaybolur. */
    public static void accepted(Context c) {
        String title = L.t(Store.ton(c) == Rules.TON_COCUK ? "accepted_c" : "accepted");
        Notification n = new Notification.Builder(c, CH)
                .setSmallIcon(R.drawable.ic_notif)
                .setContentTitle(title)
                .setContentText(L.t("closed"))
                .setOnlyAlertOnce(true)
                .setTimeoutAfter(5000)
                .setAutoCancel(true)
                .build();
        nm(c).notify(ID, n);
    }
}

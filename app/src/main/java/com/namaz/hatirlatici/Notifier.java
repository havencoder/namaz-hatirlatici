package com.namaz.hatirlatici;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;

public class Notifier {

    private static final String CH = "namaz_vakit";
    public static final int ID = 1;

    private static NotificationManager nm(Context c) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        NotificationChannel ch = new NotificationChannel(CH, "Namaz vakitleri",
                NotificationManager.IMPORTANCE_HIGH);
        ch.setDescription("Vakit girişi ve saatlik hatırlatmalar");
        ch.enableVibration(true);
        nm.createNotificationChannel(ch);
        return nm;
    }

    /** Vakit girdi bildirimi. */
    public static void entry(Context c, Intent i) {
        long left = i.getLongExtra("end", 0) - System.currentTimeMillis();
        String name = i.getStringExtra("name");
        String title = "🕌 " + name + " vakti girdi (" + i.getStringExtra("startHm") + ")";
        String text = "Vaktin çıkmasına " + Scheduler.dur(left) + " var ("
                + i.getStringExtra("endName") + " " + i.getStringExtra("endHm") + ").\n"
                + "Kıldığında \"Kıldım\"a dokun.";
        show(c, title, text, i.getStringExtra("key"));
    }

    /** Saat başı hatırlatma. */
    public static void hourly(Context c, Intent i) {
        long left = i.getLongExtra("end", 0) - System.currentTimeMillis();
        String name = i.getStringExtra("name");
        String title = "⏰ " + name + " vaktinin çıkmasına " + Scheduler.dur(left) + " kaldı";
        String text = "Namazını kıldın mı? (" + i.getStringExtra("endName") + " "
                + i.getStringExtra("endHm") + ")\nKıldıysan \"Kıldım\"a dokun.";
        show(c, title, text, i.getStringExtra("key"));
    }

    private static void show(Context c, String title, String text, String key) {
        NotificationManager nm = nm(c);
        PendingIntent open = PendingIntent.getActivity(c, 1, new Intent(c, MainActivity.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Intent done = new Intent(c, ActionReceiver.class).putExtra("key", key);
        PendingIntent pd = PendingIntent.getBroadcast(c, 2, done,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Action kildim = new Notification.Action.Builder(
                Icon.createWithResource(c, R.drawable.ic_notif), "✅ Kıldım", pd).build();
        Notification n = new Notification.Builder(c, CH)
                .setSmallIcon(R.drawable.ic_notif)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setContentIntent(open)
                .setAutoCancel(true)
                .addAction(kildim)
                .build();
        nm.notify(ID, n);
    }

    /** "Kıldım"dan sonra kısa bir teşekkür, birkaç saniyede kaybolur. */
    public static void accepted(Context c) {
        Notification n = new Notification.Builder(c, CH)
                .setSmallIcon(R.drawable.ic_notif)
                .setContentTitle("Allah kabul etsin 🤲")
                .setContentText("Bu vakit için hatırlatma kapandı.")
                .setOnlyAlertOnce(true)
                .setTimeoutAfter(5000)
                .setAutoCancel(true)
                .build();
        nm(c).notify(ID, n);
    }
}

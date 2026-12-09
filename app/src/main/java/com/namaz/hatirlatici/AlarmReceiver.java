package com.namaz.hatirlatici;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        final Context c = context.getApplicationContext();
        final PendingResult pr = goAsync();
        new Thread(() -> {
            try {
                Store.applyLang(c);
                String type = intent.getStringExtra("type");
                String key = intent.getStringExtra("key");
                long end = intent.getLongExtra("end", 0);
                boolean stillOn = System.currentTimeMillis() < end;
                boolean ozel = Store.ozelGun(c);
                String said = null;
                if ("ENTRY".equals(type) && stillOn && !ozel) {
                    said = Notifier.entry(c, intent);
                } else if ("REMIND".equals(type) && stillOn && !ozel && !Store.prayed(c, key)) {
                    said = Notifier.remind(c, intent);
                } else if ("CUMA".equals(type) && !ozel) {
                    said = Notifier.cuma(c, intent);
                } else if ("SAHUR".equals(type) && !ozel) {
                    said = Notifier.sahur(c, intent);
                } else if ("TERAVIH".equals(type) && stillOn && !ozel) {
                    said = Notifier.teravih(c, intent);
                } else if ("WEEKLY".equals(type)) {
                    said = Notifier.weekly(c);
                }
                try {
                    Stats.close(c);
                } catch (Exception ignored) {
                }
                try {
                    Times.ensure(c); // ay sonuna yaklaşınca yeni ayı indirir
                } catch (Exception ignored) {
                }
                Scheduler.scheduleNext(c);
                if (said != null && Store.speak(c)) Speaker.say(c, said);
            } finally {
                pr.finish();
            }
        }).start();
    }
}

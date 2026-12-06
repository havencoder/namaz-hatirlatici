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
                String type = intent.getStringExtra("type");
                String key = intent.getStringExtra("key");
                long end = intent.getLongExtra("end", 0);
                boolean stillOn = System.currentTimeMillis() < end;
                if ("ENTRY".equals(type) && stillOn) {
                    Notifier.entry(c, intent);
                } else if ("HOURLY".equals(type) && stillOn && !Store.prayed(c, key)) {
                    Notifier.hourly(c, intent);
                }
                try {
                    Times.ensure(c); // ay sonuna yaklaşınca yeni ayı indirir
                } catch (Exception ignored) {
                }
                Scheduler.scheduleNext(c);
            } finally {
                pr.finish();
            }
        }).start();
    }
}

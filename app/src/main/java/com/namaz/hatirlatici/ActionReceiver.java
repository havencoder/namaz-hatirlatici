package com.namaz.hatirlatici;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Bildirimdeki "Kıldım" ve "Cemaatle kıldım" butonları. */
public class ActionReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        Context c = context.getApplicationContext();
        Store.applyLang(c);
        String key = intent.getStringExtra("key");
        if (key != null) {
            Store.setPrayed(c, key, true);
            if (intent.getBooleanExtra("cemaat", false)) Store.setCemaat(c, key, true);
        }
        Notifier.accepted(c);
        Scheduler.scheduleNext(c);
    }
}

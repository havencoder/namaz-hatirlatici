package com.namaz.hatirlatici;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Bildirimdeki "Kıldım" butonu. */
public class ActionReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        Context c = context.getApplicationContext();
        String key = intent.getStringExtra("key");
        if (key != null) Store.setPrayed(c, key);
        Notifier.accepted(c);
        Scheduler.scheduleNext(c);
    }
}

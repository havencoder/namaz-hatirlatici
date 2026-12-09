package com.namaz.hatirlatici;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Telefon yeniden açılınca veya saat değişince alarmları yeniden kurar. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        Store.applyLang(context.getApplicationContext());
        Scheduler.scheduleNext(context.getApplicationContext());
    }
}

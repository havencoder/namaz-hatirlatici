package com.namaz.hatirlatici;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

public class MainActivity extends Activity {

    private Spinner citySpinner;
    private CheckBox nightBox;
    private TextView info;
    private Button batteryBtn;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);

        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText("🕌 Namaz Hatırlatıcı");
        title.setTextSize(24);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        ll.addView(title);

        TextView l1 = new TextView(this);
        l1.setText("\nŞehrini seç:");
        l1.setTextSize(16);
        ll.addView(l1);

        citySpinner = new Spinner(this);
        ArrayAdapter<String> ad = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, Cities.NAMES);
        citySpinner.setAdapter(ad);
        String saved = Store.city(this);
        int idx = Arrays.asList(Cities.NAMES).indexOf(saved != null ? saved : "İstanbul");
        if (idx >= 0) citySpinner.setSelection(idx);
        ll.addView(citySpinner);

        nightBox = new CheckBox(this);
        nightBox.setText("Yatsıda 23:00'ten sonra da saatlik hatırlat");
        nightBox.setChecked(Store.night(this));
        ll.addView(nightBox);

        Button save = new Button(this);
        save.setText("Kaydet ve başlat");
        save.setOnClickListener(v -> saveAndStart());
        ll.addView(save);

        Button prayed = new Button(this);
        prayed.setText("✅ Şu anki vakti kıldım");
        prayed.setOnClickListener(v -> markCurrent());
        ll.addView(prayed);

        batteryBtn = new Button(this);
        batteryBtn.setText("🔋 Pil kısıtlamasını kaldır (önerilir)");
        batteryBtn.setOnClickListener(v -> askBattery());
        ll.addView(batteryBtn);

        info = new TextView(this);
        info.setTextSize(16);
        info.setPadding(0, pad, 0, 0);
        ll.addView(info);

        ScrollView sv = new ScrollView(this);
        sv.addView(ll);
        setContentView(sv);

        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void saveAndStart() {
        String city = Cities.NAMES[citySpinner.getSelectedItemPosition()];
        if (!city.equals(Store.city(this))) Store.clearTimes(this);
        Store.setCity(this, city);
        Store.setNight(this, nightBox.isChecked());
        info.setText("Vakitler alınıyor…");
        new Thread(() -> {
            String err = null;
            try {
                Times.ensure(getApplicationContext());
            } catch (Exception e) {
                err = e.getMessage();
            }
            Scheduler.scheduleNext(getApplicationContext());
            final String fe = err;
            runOnUiThread(() -> {
                if (fe != null) {
                    Toast.makeText(this, "İnternet bağlantısını kontrol et: " + fe,
                            Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "Hatırlatmalar kuruldu", Toast.LENGTH_SHORT).show();
                }
                refresh();
            });
        }).start();
    }

    private void markCurrent() {
        Scheduler.Period p = Scheduler.current(this);
        if (p == null) {
            Toast.makeText(this, "Şu an bir namaz vakti içinde değilsin", Toast.LENGTH_SHORT).show();
            return;
        }
        Store.setPrayed(this, p.key);
        Scheduler.scheduleNext(this);
        Toast.makeText(this, "Allah kabul etsin 🤲", Toast.LENGTH_SHORT).show();
        refresh();
    }

    private void askBattery() {
        try {
            Intent i = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            i.setData(Uri.parse("package:" + getPackageName()));
            startActivity(i);
        } catch (Exception e) {
            startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
        }
    }

    private void refresh() {
        PowerManager pm = getSystemService(PowerManager.class);
        boolean free = pm != null && pm.isIgnoringBatteryOptimizations(getPackageName());
        batteryBtn.setVisibility(free ? View.GONE : View.VISIBLE);

        String city = Store.city(this);
        if (city == null) {
            info.setText("Şehrini seçip \"Kaydet ve başlat\"a dokun.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        LocalDate today = LocalDate.now();
        sb.append(city).append(" — ")
                .append(today.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))).append("\n\n");
        String[] t = Store.times(this, today.toString());
        if (t == null) {
            sb.append("Bugünün vakitleri henüz yok. İnternet açıkken \"Kaydet ve başlat\"a dokun.\n");
        } else {
            String[] n = {"İmsak", "Güneş", "Öğle", "İkindi", "Akşam", "Yatsı"};
            for (int i = 0; i < 6; i++) sb.append(n[i]).append("\t\t").append(t[i]).append("\n");
        }
        Scheduler.Period p = Scheduler.current(this);
        sb.append("\n");
        if (p != null) {
            sb.append("Şu an: ").append(p.name).append(" vakti — ")
                    .append(Store.prayed(this, p.key) ? "kılındı ✅" : "henüz kılınmadı")
                    .append("\nVaktin çıkmasına ")
                    .append(Scheduler.dur(p.end - System.currentTimeMillis())).append("\n");
        }
        sb.append("\n").append(Store.nextInfo(this));
        info.setText(sb.toString());
    }
}

package com.namaz.hatirlatici;

import android.Manifest;
import android.app.Activity;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.ClipData;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.text.InputType;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

public class MainActivity extends Activity {

    private static final int[] SAHUR_DK = {30, 45, 60, 90};
    private static final int[] TERAVIH_DK = {10, 20, 30, 45};

    private LinearLayout root;
    private float scale = 1f;
    private int pad;

    private Spinner langSpinner, citySpinner, asrSpinner, tonSpinner, sahurSpinner, teravihSpinner;
    private CheckBox abroadBox, ozelBox, ramazanBox, cumaBox, weeklyBox, bigBox, speakBox;
    private EditText countryEdit, abroadCityEdit;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        build();
    }

    // ---------------------------------------------------------------- arayüz yardımcıları

    private TextView tv(String s, float size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size * scale);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(t);
        return t;
    }

    private void section(String title) {
        TextView t = tv("\n" + title, 19, true);
        t.setPadding(0, pad / 2, 0, pad / 4);
    }

    private Button btn(LinearLayout parent, String s, View.OnClickListener l) {
        Button bt = new Button(this);
        bt.setText(s);
        bt.setTextSize(15 * scale);
        bt.setAllCaps(false);
        bt.setOnClickListener(l);
        parent.addView(bt);
        return bt;
    }

    private Button btn(String s, View.OnClickListener l) {
        return btn(root, s, l);
    }

    private CheckBox check(String s, boolean on) {
        CheckBox cb = new CheckBox(this);
        cb.setText(s);
        cb.setTextSize(15 * scale);
        cb.setChecked(on);
        root.addView(cb);
        return cb;
    }

    private Spinner spinner(String[] items, int sel) {
        Spinner sp = new Spinner(this);
        sp.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, items));
        if (sel >= 0 && sel < items.length) sp.setSelection(sel);
        root.addView(sp);
        return sp;
    }

    private EditText edit(String hint, String value) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setText(value);
        e.setTextSize(15 * scale);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        root.addView(e);
        return e;
    }

    private LinearLayout row() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(r);
        return r;
    }

    // ---------------------------------------------------------------- ekran

    private void build() {
        Store.applyLang(this);
        scale = Store.bigText(this) ? 1.3f : 1f;
        pad = (int) (18 * getResources().getDisplayMetrics().density);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad * 2);

        tv(L.t("app"), 24, true);
        try {
            Stats.close(this);
        } catch (Exception ignored) {
        }

        if (Store.configured(this)) {
            buildToday();
            buildWeek();
            buildKaza();
            if (Store.ramazan(this)) buildRamazan();
        } else {
            tv(L.t("welcome"), 16, false);
        }
        buildSettings();
        buildOther();
        buildPrivacy();

        ScrollView sv = new ScrollView(this);
        sv.addView(root);
        setContentView(sv);
    }

    private void buildToday() {
        section(L.t("today"));
        StringBuilder sb = new StringBuilder();
        LocalDate today = LocalDate.now();
        sb.append(Store.placeName(this)).append(" — ")
                .append(today.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))).append("\n\n");
        String[] t = Store.times(this, today.toString());
        if (t == null) {
            sb.append(L.t("no_times")).append("\n");
        } else {
            String[] n = {"İmsak", "Güneş", "Öğle", "İkindi", "Akşam", "Yatsı"};
            for (int i = 0; i < 6; i++) sb.append(L.prayer(n[i])).append("\t\t").append(t[i]).append("\n");
        }
        Scheduler.Period p = Scheduler.current(this);
        if (Store.ozelGun(this)) {
            sb.append("\n").append(L.t("ozel_on")).append("\n");
        } else if (p != null) {
            boolean kildi = Store.prayed(this, p.key);
            sb.append("\n").append(L.t(kildi ? "now_p" : "now_n", L.prayer(p.name)))
                    .append("\n").append(L.t("left", Rules.dur(p.end - System.currentTimeMillis()))).append("\n");
        }
        sb.append("\n").append(Store.nextInfo(this));
        tv(sb.toString(), 16, false);

        if (p != null && !Store.ozelGun(this) && !Store.prayed(this, p.key)) {
            LinearLayout r = row();
            btn(r, L.t("btn_p"), v -> markCurrent(false));
            btn(r, L.t("btn_c"), v -> markCurrent(true));
        }
    }

    private void buildWeek() {
        section(L.t("week"));
        tv(L.t("private"), 13, false);
        boolean cocuk = Store.ton(this) == Rules.TON_COCUK;
        LocalDate mon = Stats.monday(LocalDate.now());
        StringBuilder g = new StringBuilder("    ");
        for (String n : Scheduler.NAMES) g.append(" ").append(pad3(L.prayerShort(n)));
        g.append("\n");
        for (int d = 0; d < 7; d++) {
            LocalDate day = mon.plusDays(d);
            if (day.isAfter(LocalDate.now())) break;
            g.append(pad3(L.dayShort(d))).append(" ");
            for (String n : Scheduler.NAMES) {
                String s = Stats.state(this, n + "_" + day);
                String sym = s == null ? "·" : "P".equals(s) ? (cocuk ? "⭐" : "✓") : "E".equals(s) ? "◦" : "✗";
                g.append("  ").append(sym).append(" ");
            }
            g.append("\n");
        }
        TextView grid = tv(g.toString(), 15, false);
        grid.setTypeface(Typeface.MONOSPACE);
        tv(L.t(cocuk ? "legend_c" : "legend"), 12, false);

        Stats.Week w = Stats.week(this, mon);
        StringBuilder sb = new StringBuilder();
        sb.append("\n").append(L.t("total", w.kilinanToplam(), w.toplamToplam()));
        if (w.cemaat > 0) sb.append(L.t("with_c", w.cemaat));
        sb.append("\n");
        for (int i = 0; i < 5; i++) {
            if (w.toplam[i] > 0) {
                sb.append(L.prayer(Scheduler.NAMES[i])).append(" ").append(w.kilinan[i]).append("/").append(w.toplam[i]).append("   ");
            }
        }
        sb.append("\n\n").append(Rules.weeklyNote(Store.ton(this), w.kilinanToplam(), w.toplamToplam(),
                w.enZayif(), Stats.zorlaniyor(this)));
        tv(sb.toString(), 15, false);

        btn(L.t("send"), v -> shareReport());

        // Kılınmadı görünen ama aslında kılınan vakitleri düzeltme
        Stats.Week prev = Stats.week(this, mon.minusWeeks(1));
        int count = w.kacanKey.size() + prev.kacanKey.size();
        if (count > 0) {
            tv(L.t("fix_intro"), 14, false);
            addFixes(prev);
            addFixes(w);
        }
    }

    private void addFixes(Stats.Week w) {
        for (int i = 0; i < w.kacanKey.size(); i++) {
            final String[] nk = w.kacanKey.get(i);
            btn(L.t("fix_btn", w.kacan.get(i)), v -> {
                Stats.fix(this, nk[0], nk[1], true);
                Toast.makeText(this, L.t("fixed"), Toast.LENGTH_SHORT).show();
                build();
            });
        }
    }

    private void buildKaza() {
        section(L.t("kaza"));
        tv(L.t("kaza_info"), 13, false);
        for (String n : Scheduler.NAMES) {
            LinearLayout r = row();
            TextView t = new TextView(this);
            t.setText(L.prayer(n) + ": " + Store.kaza(this, n) + "   ");
            t.setTextSize(16 * scale);
            t.setMinWidth((int) (110 * getResources().getDisplayMetrics().density));
            r.addView(t);
            btn(r, L.t("kaza_minus"), v -> {
                Store.setKaza(this, n, Store.kaza(this, n) - 1);
                build();
            });
            btn(r, "+1", v -> {
                Store.setKaza(this, n, Store.kaza(this, n) + 1);
                build();
            });
        }
    }

    private void buildRamazan() {
        section(L.t("ramazan"));
        String today = LocalDate.now().toString();
        CheckBox cb = check(L.t("oruc_today"), Store.oruc(this, today));
        cb.setOnCheckedChangeListener((x, on) -> {
            Store.setOruc(this, today, on);
            build();
        });
        int days = 0;
        for (int i = 0; i < 30; i++) if (Store.oruc(this, LocalDate.now().minusDays(i).toString())) days++;
        tv(L.t("oruc_count", days), 14, false);
    }

    private void buildSettings() {
        section(L.t("settings"));

        tv(L.t("language"), 14, false);
        String[] langs = new String[L.CODES.length + 1];
        langs[0] = L.t("lang_auto");
        System.arraycopy(L.NATIVE, 0, langs, 1, L.NATIVE.length);
        langSpinner = spinner(langs, 1 + Arrays.asList(L.CODES).indexOf(Store.lang(this)));

        tv("\n" + L.t("location"), 14, false);
        citySpinner = spinner(Cities.NAMES, Arrays.asList(Cities.NAMES)
                .indexOf(Store.city(this) != null ? Store.city(this) : "İstanbul"));
        abroadCity();

        tv(L.t("asr_title"), 14, false);
        asrSpinner = spinner(new String[]{L.t("asr0"), L.t("asr1")}, Store.asr(this));

        tv(L.t("tone_title"), 14, false);
        tonSpinner = spinner(Rules.tonAdlari(), Store.ton(this));
        tv(L.t("tone_info"), 12, false);

        ozelBox = check(L.t("ozel"), Store.ozelGun(this));
        tv(L.t("ozel_info"), 12, false);
        cumaBox = check(L.t("cuma_set"), Store.cuma(this));
        ramazanBox = check(L.t("ramazan_set"), Store.ramazan(this));
        tv(L.t("sahur_q"), 13, false);
        sahurSpinner = spinner(minutes(SAHUR_DK), indexOf(SAHUR_DK, Store.sahurDk(this), 1));
        tv(L.t("teravih_q"), 13, false);
        teravihSpinner = spinner(minutes(TERAVIH_DK), indexOf(TERAVIH_DK, Store.teravihDk(this), 1));
        weeklyBox = check(L.t("weekly_set"), Store.weekly(this));
        bigText();
        speakBox = check(L.t("speak"), Store.speak(this));

        btn(L.t("save"), v -> saveAndStart());
    }

    private void abroadCity() {
        abroadBox = check(L.t("abroad"), Store.abroad(this));
        countryEdit = edit(L.t("country_hint"), Store.country(this));
        abroadCityEdit = edit(L.t("city_hint"), Store.abroadCity(this));
        tv(L.t("abroad_info"), 12, false);
    }

    private void bigText() {
        bigBox = check(L.t("big"), Store.bigText(this));
    }

    private void buildOther() {
        section(L.t("other"));
        btn(L.t("friend_btn"), v -> {
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("text/plain");
            i.putExtra(Intent.EXTRA_TEXT, L.t("friend_msg"));
            startActivity(Intent.createChooser(i, L.t("friend_title")));
        });
        tv(L.t("friend_info"), 12, false);
        btn(L.t("mosque_btn"), v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(L.t("mosque_q")))));
            } catch (Exception e) {
                Toast.makeText(this, L.t("no_map"), Toast.LENGTH_SHORT).show();
            }
        });
        PowerManager pm = getSystemService(PowerManager.class);
        boolean free = pm != null && pm.isIgnoringBatteryOptimizations(getPackageName());
        if (!free) btn(L.t("battery"), v -> askBattery());
    }

    private void buildPrivacy() {
        section(L.t("privacy"));
        tv(L.t("privacy_text"), 13, false);
        btn(L.t("delete_btn"), v -> new AlertDialog.Builder(this)
                .setTitle(L.t("delete_title"))
                .setMessage(L.t("delete_msg"))
                .setPositiveButton(L.t("delete_yes"), (d, w) -> {
                    cancelAlarm();
                    Store.clearAll(this);
                    Toast.makeText(this, L.t("deleted"), Toast.LENGTH_SHORT).show();
                    build();
                })
                .setNegativeButton(L.t("cancel"), null)
                .show());
        tv(L.t("version", versionName()), 12, false);
    }

    private static String pad3(String s) {
        StringBuilder b = new StringBuilder(s);
        while (b.length() < 3) b.append(' ');
        return b.toString();
    }

    private static String[] minutes(int[] values) {
        String[] out = new String[values.length];
        for (int i = 0; i < values.length; i++) out[i] = L.t("min", values[i]);
        return out;
    }

    private static int indexOf(int[] values, int v, int def) {
        for (int i = 0; i < values.length; i++) if (values[i] == v) return i;
        return def;
    }

    private String versionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "";
        }
    }

    // ---------------------------------------------------------------- işlemler

    private void saveAndStart() {
        boolean abroad = abroadBox.isChecked();
        String country = countryEdit.getText().toString().trim();
        String acity = abroadCityEdit.getText().toString().trim();
        if (abroad && (country.isEmpty() || acity.isEmpty())) {
            Toast.makeText(this, L.t("abroad_err"), Toast.LENGTH_LONG).show();
            return;
        }
        String city = Cities.NAMES[citySpinner.getSelectedItemPosition()];
        int asr = asrSpinner.getSelectedItemPosition();
        boolean placeChanged = !city.equals(Store.city(this)) || abroad != Store.abroad(this)
                || !country.equals(Store.country(this)) || !acity.equals(Store.abroadCity(this))
                || asr != Store.asr(this);
        if (placeChanged) Store.clearTimes(this);
        Store.setCity(this, city);
        Store.setAbroad(this, abroad);
        Store.setCountry(this, country);
        Store.setAbroadCity(this, acity);
        Store.setAsr(this, asr);
        Store.setTon(this, tonSpinner.getSelectedItemPosition());
        Store.setOzelGun(this, ozelBox.isChecked());
        Store.setCuma(this, cumaBox.isChecked());
        Store.setRamazan(this, ramazanBox.isChecked());
        Store.setSahurDk(this, SAHUR_DK[sahurSpinner.getSelectedItemPosition()]);
        Store.setWeekly(this, weeklyBox.isChecked());
        Store.setBigText(this, bigBox.isChecked());
        Store.setSpeak(this, speakBox.isChecked());
        Store.setTeravihDk(this, TERAVIH_DK[teravihSpinner.getSelectedItemPosition()]);
        int li = langSpinner.getSelectedItemPosition();
        Store.setLang(this, li == 0 ? "auto" : L.CODES[li - 1]);
        Store.applyLang(this);
        Store.ensureSince(this);
        Toast.makeText(this, L.t("loading"), Toast.LENGTH_SHORT).show();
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
                    Toast.makeText(this, L.t("net_err", fe), Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, L.t("installed"), Toast.LENGTH_SHORT).show();
                }
                build();
            });
        }).start();
    }

    private void markCurrent(boolean cemaat) {
        Scheduler.Period p = Scheduler.current(this);
        if (p == null) {
            Toast.makeText(this, L.t("not_in"), Toast.LENGTH_SHORT).show();
            return;
        }
        Store.setPrayed(this, p.key, true);
        if (cemaat) Store.setCemaat(this, p.key, true);
        Scheduler.scheduleNext(this);
        Toast.makeText(this, L.t(Store.ton(this) == Rules.TON_COCUK ? "accepted_c" : "accepted"),
                Toast.LENGTH_SHORT).show();
        build();
    }

    private void shareReport() {
        try {
            Stats.close(this);
            LocalDate mon = Stats.monday(LocalDate.now());
            Stats.Week w = Stats.week(this, mon);
            File dir = new File(getCacheDir(), "rapor");
            dir.mkdirs();
            String fn = L.t("r_file_name") + "_" + mon + ".csv";
            try (FileOutputStream out = new FileOutputStream(new File(dir, fn))) {
                out.write(Stats.csv(this, mon.minusWeeks(3), mon.plusDays(6)).getBytes(StandardCharsets.UTF_8));
            }
            DateTimeFormatter f = DateTimeFormatter.ofPattern("dd.MM.yyyy");
            StringBuilder body = new StringBuilder();
            body.append(L.t("r_head", mon.format(f), mon.plusDays(6).format(f)))
                    .append("\n\n").append(L.t("r_week", w.kilinanToplam(), w.toplamToplam()));
            if (w.cemaat > 0) body.append(L.t("r_cem", w.cemaat));
            body.append("\n\n").append(Rules.weeklyNote(Store.ton(this), w.kilinanToplam(), w.toplamToplam(),
                    w.enZayif(), Stats.zorlaniyor(this)));
            body.append("\n\n").append(L.t("r_missed"));
            if (w.kacan.isEmpty()) body.append("\n").append(L.t("r_none"));
            for (String s : w.kacan) body.append("\n• ").append(s);
            body.append("\n\n").append(L.t("r_file"));
            Uri uri = ReportProvider.uri(fn);
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("text/csv");
            i.putExtra(Intent.EXTRA_STREAM, uri);
            i.putExtra(Intent.EXTRA_SUBJECT, L.t("r_subject", mon.format(f)));
            i.putExtra(Intent.EXTRA_TEXT, body.toString());
            i.setClipData(ClipData.newRawUri("rapor", uri));
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(i, L.t("share_title")));
        } catch (Exception e) {
            Toast.makeText(this, L.t("report_err", e.getMessage()), Toast.LENGTH_LONG).show();
        }
    }

    private void cancelAlarm() {
        PendingIntent pi = PendingIntent.getBroadcast(this, 100, new Intent(this, AlarmReceiver.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        getSystemService(AlarmManager.class).cancel(pi);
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
}

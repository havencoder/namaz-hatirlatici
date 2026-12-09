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

    private LinearLayout root;
    private float scale = 1f;
    private int pad;

    private Spinner citySpinner, asrSpinner, tonSpinner, sahurSpinner;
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
        scale = Store.bigText(this) ? 1.3f : 1f;
        pad = (int) (18 * getResources().getDisplayMetrics().density);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad * 2);

        tv("🕌 Namaz Hatırlatıcı", 24, true);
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
            tv("\nHoş geldin! Aşağıdan konumunu ve tercihlerini seç, sonra \"Kaydet ve başlat\"a dokun.", 16, false);
        }
        buildSettings();
        buildOther();
        buildPrivacy();

        ScrollView sv = new ScrollView(this);
        sv.addView(root);
        setContentView(sv);
    }

    private void buildToday() {
        section("Bugün");
        StringBuilder sb = new StringBuilder();
        LocalDate today = LocalDate.now();
        sb.append(Store.placeName(this)).append(" — ")
                .append(today.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))).append("\n\n");
        String[] t = Store.times(this, today.toString());
        if (t == null) {
            sb.append("Bugünün vakitleri henüz yok. İnternet açıkken \"Kaydet ve başlat\"a dokun.\n");
        } else {
            String[] n = {"İmsak", "Güneş", "Öğle", "İkindi", "Akşam", "Yatsı"};
            for (int i = 0; i < 6; i++) sb.append(n[i]).append("\t\t").append(t[i]).append("\n");
        }
        Scheduler.Period p = Scheduler.current(this);
        if (Store.ozelGun(this)) {
            sb.append("\n🌸 Özel gün modu açık: hatırlatmalar duruyor, bu günler istatistikte muaf sayılıyor.\n");
        } else if (p != null) {
            boolean kildi = Store.prayed(this, p.key);
            sb.append("\nŞu an: ").append(p.name).append(" vakti — ")
                    .append(kildi ? "kılındı ✅" : "henüz kılınmadı")
                    .append("\nVaktin çıkmasına ").append(Rules.dur(p.end - System.currentTimeMillis())).append("\n");
        }
        sb.append("\n").append(Store.nextInfo(this));
        tv(sb.toString(), 16, false);

        if (p != null && !Store.ozelGun(this) && !Store.prayed(this, p.key)) {
            LinearLayout r = row();
            btn(r, "✅ Kıldım", v -> markCurrent(false));
            btn(r, "🕌 Cemaatle kıldım", v -> markCurrent(true));
        }
    }

    private void buildWeek() {
        section("Bu hafta");
        tv("Bu istatistik sadece sende görünür, kimseyle paylaşılmaz.", 13, false);
        boolean cocuk = Store.ton(this) == Rules.TON_COCUK;
        LocalDate mon = Stats.monday(LocalDate.now());
        String[] kisa = {"Pzt", "Sal", "Çrş", "Prş", "Cum", "Cmt", "Paz"};
        StringBuilder g = new StringBuilder("      Sab Öğl İki Akş Yat\n");
        for (int d = 0; d < 7; d++) {
            LocalDate day = mon.plusDays(d);
            if (day.isAfter(LocalDate.now())) break;
            g.append(kisa[d]).append("  ");
            for (String n : Scheduler.NAMES) {
                String s = Stats.state(this, n + "_" + day);
                String sym = s == null ? "·" : "P".equals(s) ? (cocuk ? "⭐" : "✓") : "E".equals(s) ? "◦" : "✗";
                g.append("  ").append(sym).append(" ");
            }
            g.append("\n");
        }
        TextView grid = tv(g.toString(), 15, false);
        grid.setTypeface(Typeface.MONOSPACE);
        tv(cocuk ? "⭐ kılındı · bekliyor ◦ muaf" : "✓ kılındı  ✗ kılınmadı  ◦ muaf  · bekliyor", 12, false);

        Stats.Week w = Stats.week(this, mon);
        StringBuilder sb = new StringBuilder();
        sb.append("\nToplam: ").append(w.kilinanToplam()).append("/").append(w.toplamToplam());
        if (w.cemaat > 0) sb.append("  •  Cemaatle: ").append(w.cemaat);
        sb.append("\n");
        for (int i = 0; i < 5; i++) {
            if (w.toplam[i] > 0) {
                sb.append(Scheduler.NAMES[i]).append(" ").append(w.kilinan[i]).append("/").append(w.toplam[i]).append("   ");
            }
        }
        sb.append("\n\n").append(Rules.weeklyNote(Store.ton(this), w.kilinanToplam(), w.toplamToplam(),
                w.enZayif(), Stats.zorlaniyor(this)));
        tv(sb.toString(), 15, false);

        btn("📤 Raporu kendine gönder (Excel/CSV)", v -> shareReport());

        // Kılınmadı görünen ama aslında kılınan vakitleri düzeltme
        Stats.Week prev = Stats.week(this, mon.minusWeeks(1));
        int count = w.kacanKey.size() + prev.kacanKey.size();
        if (count > 0) {
            tv("\nKıldığın hâlde işaretlemeyi unuttuğun vakit varsa düzelt:", 14, false);
            addFixes(prev);
            addFixes(w);
        }
    }

    private void addFixes(Stats.Week w) {
        for (int i = 0; i < w.kacanKey.size(); i++) {
            final String[] nk = w.kacanKey.get(i);
            btn("↩ " + w.kacan.get(i) + " — aslında kıldım", v -> {
                Stats.fix(this, nk[0], nk[1], true);
                Toast.makeText(this, "Düzeltildi, kazadan da düşüldü", Toast.LENGTH_SHORT).show();
                build();
            });
        }
    }

    private void buildKaza() {
        section("Kaza takibi");
        tv("Kılınmadan geçen her vakit buraya kendiliğinden eklenir. Kaza kıldıkça düşür. "
                + "Eskiden kalan borcun varsa + ile ekleyebilirsin.", 13, false);
        for (String n : Scheduler.NAMES) {
            LinearLayout r = row();
            TextView t = new TextView(this);
            t.setText(n + ": " + Store.kaza(this, n) + "   ");
            t.setTextSize(16 * scale);
            t.setMinWidth((int) (110 * getResources().getDisplayMetrics().density));
            r.addView(t);
            btn(r, "−1 kıldım", v -> {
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
        section("Ramazan");
        String today = LocalDate.now().toString();
        CheckBox cb = check("Bugün oruç tuttum", Store.oruc(this, today));
        cb.setOnCheckedChangeListener((x, on) -> {
            Store.setOruc(this, today, on);
            build();
        });
        int days = 0;
        for (int i = 0; i < 30; i++) if (Store.oruc(this, LocalDate.now().minusDays(i).toString())) days++;
        tv("Son 30 günde tutulan oruç: " + days, 14, false);
    }

    private void buildSettings() {
        section("Ayarlar");

        tv("Konum (GPS kullanılmaz, sadece şehir adı):", 14, false);
        citySpinner = spinner(Cities.NAMES, Arrays.asList(Cities.NAMES)
                .indexOf(Store.city(this) != null ? Store.city(this) : "İstanbul"));
        abroadCity();

        tv("\nİkindi vakti hesabı:", 14, false);
        asrSpinner = spinner(new String[]{"Diyanet standardı (asr-ı evvel)", "Asr-ı sani (Hanefi)"}, Store.asr(this));

        tv("\nHatırlatma üslubu (\"kızma\" seviyesi):", 14, false);
        tonSpinner = spinner(Rules.TON_ADLARI, Store.ton(this));
        tv("Çok vakit kaçırdığın günlerde uygulama kızmak yerine cesaret verir.", 12, false);

        ozelBox = check("🌸 Özel gün modu (hatırlatmaları durdur, istatistikte muaf say)", Store.ozelGun(this));
        tv("Bu bilgi sadece telefonunda durur, hiçbir raporda görünmez.", 12, false);
        cumaBox = check("Cuma günü öğleden 45 dk önce hazırlık hatırlatması", Store.cuma(this));
        ramazanBox = check("🌙 Ramazan modu (sahur, iftar, oruç takibi)", Store.ramazan(this));
        tv("Sahur hatırlatması imsaktan kaç dakika önce?", 13, false);
        int si = 1;
        for (int i = 0; i < SAHUR_DK.length; i++) if (SAHUR_DK[i] == Store.sahurDk(this)) si = i;
        sahurSpinner = spinner(new String[]{"30 dk", "45 dk", "60 dk", "90 dk"}, si);
        weeklyBox = check("Her pazar 21:30'da haftalık özet bildirimi", Store.weekly(this));
        bigText();
        speakBox = check("🔊 Bildirimleri sesli oku", Store.speak(this));

        btn("💾 Kaydet ve başlat", v -> saveAndStart());
    }

    private void abroadCity() {
        abroadBox = check("Yurt dışındayım (ülke ve şehri elle yaz)", Store.abroad(this));
        countryEdit = edit("Ülke (ör. Germany)", Store.country(this));
        abroadCityEdit = edit("Şehir (ör. Berlin)", Store.abroadCity(this));
        tv("Kuzey ülkelerinde yazın yatsı/imsak hesaplanamadığında açı tabanlı düzeltme kullanılır.", 12, false);
    }

    private void bigText() {
        bigBox = check("Büyük yazı", Store.bigText(this));
    }

    private void buildOther() {
        section("Diğer");
        btn("🤝 Bir arkadaşına \"kıldın mı?\" diye hatırlat", v -> {
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("text/plain");
            i.putExtra(Intent.EXTRA_TEXT, "Namaz vakti, kıldın mı? 🕌 Hatırlatma için: Namaz Hatırlatıcı uygulaması.");
            startActivity(Intent.createChooser(i, "Hatırlat"));
        });
        tv("Sadece hatırlatma gider; senin istatistiğin paylaşılmaz.", 12, false);
        btn("📍 Yakındaki camileri haritada aç", v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=cami")));
            } catch (Exception e) {
                Toast.makeText(this, "Harita uygulaması bulunamadı", Toast.LENGTH_SHORT).show();
            }
        });
        PowerManager pm = getSystemService(PowerManager.class);
        boolean free = pm != null && pm.isIgnoringBatteryOptimizations(getPackageName());
        if (!free) btn("🔋 Pil kısıtlamasını kaldır (önerilir)", v -> askBattery());
    }

    private void buildPrivacy() {
        section("Gizlilik ve ilkeler");
        tv("🔒 GPS konumun hiç kullanılmaz. Vakitleri almak için sadece seçtiğin şehrin adı vakit "
                + "servisine (AlAdhan) gönderilir. Namaz kayıtların, istatistiğin, kaza listen ve özel gün "
                + "bilgin sadece bu telefonda durur. Reklam, analiz veya takip yazılımı yoktur; veriler bulut "
                + "yedeğine de alınmaz. Rapor yalnızca sen \"gönder\" dersen, senin seçtiğin yere gider.\n\n"
                + "📖 Uygulamada hadis veya dini hüküm yer almaz. İleride eklenirse sadece kaynağı doğrulanmış "
                + "içerik eklenecek.\n\n"
                + "💚 Uygulama ücretsiz ve reklamsızdır.", 13, false);
        btn("🗑 Bütün verilerimi sil", v -> new AlertDialog.Builder(this)
                .setTitle("Bütün veriler silinsin mi?")
                .setMessage("Ayarların, namaz kayıtların, istatistiğin ve kaza listen bu telefondan silinir. Geri alınamaz.")
                .setPositiveButton("Sil", (d, w) -> {
                    cancelAlarm();
                    Store.clearAll(this);
                    Toast.makeText(this, "Silindi", Toast.LENGTH_SHORT).show();
                    build();
                })
                .setNegativeButton("Vazgeç", null)
                .show());
        tv("\nSürüm " + versionName(), 12, false);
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
            Toast.makeText(this, "Yurt dışı için ülke ve şehir yaz", Toast.LENGTH_LONG).show();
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
        Store.ensureSince(this);
        Toast.makeText(this, "Vakitler alınıyor…", Toast.LENGTH_SHORT).show();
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
                    Toast.makeText(this, "İnternet bağlantısını veya şehir adını kontrol et: " + fe,
                            Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "Hatırlatmalar kuruldu", Toast.LENGTH_SHORT).show();
                }
                build();
            });
        }).start();
    }

    private void markCurrent(boolean cemaat) {
        Scheduler.Period p = Scheduler.current(this);
        if (p == null) {
            Toast.makeText(this, "Şu an bir namaz vakti içinde değilsin", Toast.LENGTH_SHORT).show();
            return;
        }
        Store.setPrayed(this, p.key, true);
        if (cemaat) Store.setCemaat(this, p.key, true);
        Scheduler.scheduleNext(this);
        Toast.makeText(this, Store.ton(this) == Rules.TON_COCUK ? "Aferin! Bir yıldız kazandın ⭐"
                : "Allah kabul etsin 🤲", Toast.LENGTH_SHORT).show();
        build();
    }

    private void shareReport() {
        try {
            Stats.close(this);
            LocalDate mon = Stats.monday(LocalDate.now());
            Stats.Week w = Stats.week(this, mon);
            File dir = new File(getCacheDir(), "rapor");
            dir.mkdirs();
            String fn = "Namaz_Takibi_" + mon + ".csv";
            try (FileOutputStream out = new FileOutputStream(new File(dir, fn))) {
                out.write(Stats.csv(this, mon.minusWeeks(3), mon.plusDays(6)).getBytes(StandardCharsets.UTF_8));
            }
            DateTimeFormatter f = DateTimeFormatter.ofPattern("dd.MM.yyyy");
            StringBuilder body = new StringBuilder();
            body.append("Namaz takibi: ").append(mon.format(f)).append(" - ").append(mon.plusDays(6).format(f))
                    .append("\n\nBu hafta ").append(w.kilinanToplam()).append("/").append(w.toplamToplam())
                    .append(" vakit kılındı.");
            if (w.cemaat > 0) body.append(" Cemaatle: ").append(w.cemaat).append(".");
            body.append("\n\n").append(Rules.weeklyNote(Store.ton(this), w.kilinanToplam(), w.toplamToplam(),
                    w.enZayif(), Stats.zorlaniyor(this)));
            body.append("\n\nKILINMAYAN NAMAZLAR");
            if (w.kacan.isEmpty()) body.append("\nYok, maşallah!");
            for (String s : w.kacan) body.append("\n• ").append(s);
            body.append("\n\nEkteki dosya son 4 haftanın tablosudur, Excel ile açılır.");
            Uri uri = ReportProvider.uri(fn);
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("text/csv");
            i.putExtra(Intent.EXTRA_STREAM, uri);
            i.putExtra(Intent.EXTRA_SUBJECT, "Namaz takibi — " + mon.format(f));
            i.putExtra(Intent.EXTRA_TEXT, body.toString());
            i.setClipData(ClipData.newRawUri("rapor", uri));
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(i, "Raporu kendine gönder"));
        } catch (Exception e) {
            Toast.makeText(this, "Rapor hazırlanamadı: " + e.getMessage(), Toast.LENGTH_LONG).show();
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

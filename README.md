# 🕌 Namaz Hatırlatıcı (Android) — sürüm 2.1

Vakit girince bildirim gönderir, namaz kılınana kadar hatırlatır, haftalık istatistik tutar ve aksatınca (istersen) biraz kızar. Bildirimdeki **✅ Kıldım** veya **🕌 Cemaatle kıldım** butonuna dokununca o vakit için hatırlatmalar susar.

## Hatırlatma kuralları

| Vakit | Hatırlatma | Son hatırlatma |
|---|---|---|
| Sabah, Öğle, İkindi | Saat başı | Sıradaki ezandan önceki son saat başı |
| Akşam | Vakit girişinden itibaren 30 dakikada bir | Yatsıdan önceki son 30 dk'lık |
| Yatsı | Saat başı | 23:59 (sonrasında hatırlatma yok) |

Her vaktin son hatırlatması **"Hala kılmadın mı???"** diye başlar. Ezandan sonraki ilk 20 dakikada saat başı hatırlatması çalmaz. Kurallar `Rules.java` içindedir ve `sh test/run.sh` ile bilgisayarda test edilir.

## Özellikler

1. **Gizlilik:** GPS kullanılmaz, sadece şehir adı vakit servisine gider. Bütün kayıtlar telefonda kalır; reklam, analiz, takip yazılımı ve bulut yedeği yoktur. "Bütün verilerimi sil" butonu vardır.
2. **Riyasız istatistik:** Haftalık tablo sadece kullanıcıya görünür; sıralama veya paylaşım rozeti yoktur. "Arkadaşına hatırlat" sadece "kıldın mı?" mesajı gönderir, sayılar paylaşılmaz.
3. **Üslup seçimi:** Yumuşak, Samimi, Sert veya Çocuk modu. Son 7 günde 10+ vakit kaçarsa uygulama kızmak yerine cesaret verir.
4. **Özel gün modu:** Hatırlatmalar durur, o vakitler istatistikte "muaf" sayılır. Bilgi sadece telefonda durur, raporlarda görünmez.
5. **İkindi hesabı ve yurt dışı:** Diyanet standardı veya asr-ı sani. Yurt dışında ülke + şehir yazılır; yüksek enlemlerde açı tabanlı düzeltme kullanılır.
6. **Kaza takibi:** Kılınmadan geçen vakitler kaza listesine kendiliğinden eklenir; kıldıkça düşülür. Yanlışlıkla "kılınmadı" görünen vakit düzeltilebilir.
7. **Cuma, cemaat, Ramazan:** Cuma'da öğleden 45 dk önce hazırlık hatırlatması; cemaatle kılınanlar ayrıca sayılır; yakındaki camiler haritada açılır; Ramazan modunda sahur hatırlatması, iftar bildirimi, teravih hatırlatması (yatsı ezanından 10/20/30/45 dk sonra) ve oruç takibi.
8. **İçerik ilkesi:** Uygulamada hadis veya dini hüküm yoktur. Eklenecek içerik sadece kaynağı doğrulanmış olacaktır.
9. **Erişilebilirlik:** Büyük yazı ve bildirimleri sesli okuma (telefonun Türkçe sesiyle). Çocuk modu kızmaz, yıldız verir.
10. **Ücretsiz ve reklamsız.**
11. **6 dil:** Türkçe, İngilizce, Hollandaca, Almanca, Çince ve Japonca. Varsayılan olarak telefonun dili kullanılır, ayarlardan değiştirilebilir. Bütün metinler `L.java` içindedir; test, eksik veya bozuk çeviri olup olmadığını kontrol eder.

Haftalık rapor: her pazar 21:30'da özet bildirimi gelir. "Raporu kendine gönder" butonu, kılınmayanların listesini ve son 4 haftanın Excel'de açılan tablosunu (CSV) kullanıcının seçtiği yere (ör. kendi e-postası) gönderir.

## APK

Her kod yüklemesinde GitHub Actions önce kural testlerini çalıştırır, sonra APK'yı derleyip **Releases** bölümüne koyar. En güncel APK:

```
https://github.com/havencoder/namaz-hatirlatici/releases/latest/download/NamazHatirlatici.apk
```

## Telefona kurulum

1. Linki telefonda aç ve APK'yı indir.
2. Dosyayı aç. "Bilinmeyen kaynaklardan yükleme" uyarısı çıkarsa izin ver, sonra **Yükle**'ye dokun.
3. Uygulamayı aç, bildirim iznine **İzin ver** de.
4. Konumunu ve tercihlerini seç, **Kaydet ve başlat**'a dokun.
5. **Pil kısıtlamasını kaldır**'a dokunup izin ver. Xiaomi, Samsung ve Huawei gibi telefonlar aksi hâlde bildirimleri geciktirebilir.

Uygulama imzası sabit olduğu için yeni sürümler eski sürümün üzerine kurulur, kayıtlar silinmez.

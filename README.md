# 🕌 Namaz Hatırlatıcı (Android)

Vakit girince bildirim gönderir. Namaz kılınana kadar her saat başı "kıldın mı?" diye sorar. Bildirimdeki **✅ Kıldım** butonuna dokununca o vakit için hatırlatmalar susar ve sonraki vakitte yeniden başlar.

- Vakitler: Diyanet yöntemi (AlAdhan servisi, method=13). Vakitler ayda bir indirilir, arada internet gerekmez.
- 81 il desteklenir.
- Yatsıda saat 23:00'ten sonra varsayılan olarak hatırlatma yapılmaz. Bu, ayarlardan açılabilir.
- Android 8 ve üstünde çalışır. iPhone desteklenmez.

## APK nasıl üretilir

Bu depoya her kod yüklendiğinde GitHub Actions APK'yı kendiliğinden derler ve **Releases** bölümüne koyar. En güncel APK'nın sabit linki:

```
https://github.com/<KULLANICI>/<DEPO>/releases/latest/download/NamazHatirlatici.apk
```

## Telefona kurulum

1. Yukarıdaki linki telefonda aç ve APK'yı indir.
2. Dosyayı aç. "Bilinmeyen kaynaklardan yükleme" uyarısı çıkarsa izin ver, sonra **Yükle**'ye dokun.
3. Uygulamayı aç. Bildirim iznine **İzin ver** de.
4. Şehrini seç ve **Kaydet ve başlat**'a dokun.
5. **Pil kısıtlamasını kaldır**'a dokunup izin ver. Bu adım önemlidir: Xiaomi, Samsung ve Huawei gibi telefonlar pil tasarrufu için uygulamaların bildirimlerini geciktirebilir.

Uygulama imzası sabit olduğu için yeni sürümler eski sürümün üzerine sorunsuz kurulur.

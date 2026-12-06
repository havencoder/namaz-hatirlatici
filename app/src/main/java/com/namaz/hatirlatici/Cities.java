package com.namaz.hatirlatici;

import java.text.Collator;
import java.util.Arrays;
import java.util.Locale;

/** Türkiye'nin 81 ili, alfabetik sırada. */
public class Cities {

    public static final String[] NAMES = {
            "Adana", "Adıyaman", "Afyonkarahisar", "Ağrı", "Amasya", "Ankara", "Antalya", "Artvin",
            "Aydın", "Balıkesir", "Bilecik", "Bingöl", "Bitlis", "Bolu", "Burdur", "Bursa",
            "Çanakkale", "Çankırı", "Çorum", "Denizli", "Diyarbakır", "Edirne", "Elazığ", "Erzincan",
            "Erzurum", "Eskişehir", "Gaziantep", "Giresun", "Gümüşhane", "Hakkari", "Hatay", "Isparta",
            "Mersin", "İstanbul", "İzmir", "Kars", "Kastamonu", "Kayseri", "Kırklareli", "Kırşehir",
            "Kocaeli", "Konya", "Kütahya", "Malatya", "Manisa", "Kahramanmaraş", "Mardin", "Muğla",
            "Muş", "Nevşehir", "Niğde", "Ordu", "Rize", "Sakarya", "Samsun", "Siirt",
            "Sinop", "Sivas", "Tekirdağ", "Tokat", "Trabzon", "Tunceli", "Şanlıurfa", "Uşak",
            "Van", "Yozgat", "Zonguldak", "Aksaray", "Bayburt", "Karaman", "Kırıkkale", "Batman",
            "Şırnak", "Bartın", "Ardahan", "Iğdır", "Yalova", "Karabük", "Kilis", "Osmaniye",
            "Düzce"
    };

    static {
        Arrays.sort(NAMES, Collator.getInstance(new Locale("tr", "TR")));
    }

    /** Servise gönderirken Türkçe harfleri sadeleştir: İstanbul -> Istanbul */
    public static String ascii(String s) {
        return s.replace("ı", "i").replace("İ", "I").replace("ş", "s").replace("Ş", "S")
                .replace("ğ", "g").replace("Ğ", "G").replace("ü", "u").replace("Ü", "U")
                .replace("ö", "o").replace("Ö", "O").replace("ç", "c").replace("Ç", "C");
    }
}

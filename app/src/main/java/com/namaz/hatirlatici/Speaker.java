package com.namaz.hatirlatici;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;

import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/** Bildirimi sesli okur (ayarlardan açılırsa). Telefonun kendi Türkçe sesini kullanır. */
public class Speaker {

    /** Arka plan iş parçacığından çağrılmalı; en fazla ~20 sn bekler. */
    public static void say(Context c, String text) {
        final CountDownLatch ready = new CountDownLatch(1);
        final boolean[] ok = {false};
        final TextToSpeech[] tts = new TextToSpeech[1];
        try {
            tts[0] = new TextToSpeech(c, status -> {
                ok[0] = status == TextToSpeech.SUCCESS;
                ready.countDown();
            });
            ready.await(5, TimeUnit.SECONDS);
            if (!ok[0]) return;
            tts[0].setLanguage(new Locale("tr", "TR"));
            final CountDownLatch done = new CountDownLatch(1);
            tts[0].setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override
                public void onStart(String id) {
                }

                @Override
                public void onDone(String id) {
                    done.countDown();
                }

                @Override
                public void onError(String id) {
                    done.countDown();
                }
            });
            String clean = text.replaceAll("[^\\p{L}\\p{N}\\s.,:?!()]", " ");
            tts[0].speak(clean, TextToSpeech.QUEUE_FLUSH, null, "namaz");
            done.await(15, TimeUnit.SECONDS);
        } catch (Exception ignored) {
        } finally {
            if (tts[0] != null) tts[0].shutdown();
        }
    }
}

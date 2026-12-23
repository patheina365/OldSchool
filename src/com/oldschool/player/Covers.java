package com.oldschool.player;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;

public class Covers {
    private static final int CACHE_SIZE = 24;
    private static final int TARGET = 128;

    private static final LinkedHashMap<String, Bitmap> cache =
            new LinkedHashMap<String, Bitmap>(16, 0.75f, true) {
                protected boolean removeEldestEntry(Map.Entry<String, Bitmap> eldest) {
                    return size() > CACHE_SIZE;
                }
            };

    private static final HashSet<String> tried = new HashSet<String>();

    public static Bitmap peek(Album a) {
        if (a == null) return null;
        synchronized (cache) {
            return cache.get(a.path);
        }
    }

    public static void fetch(final Album a, final Handler h, final Runnable done) {
        if (a == null) return;
        synchronized (tried) {
            if (!tried.add(a.path)) return;
        }
        Bg.run(new Runnable() {
            public void run() {
                get(a);
                if (h != null && done != null) h.post(done);
            }
        });
    }

    public static Bitmap get(Album a) {
        if (a == null) return null;
        synchronized (cache) {
            Bitmap b = cache.get(a.path);
            if (b != null) return b;
        }
        Bitmap b = load(a);
        if (b != null) {
            synchronized (cache) {
                cache.put(a.path, b);
            }
        }
        return b;
    }

    private static Bitmap load(Album a) {
        if (a.coverPath == null) return null;
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(a.coverPath, o);
            int s = 1;
            while (o.outWidth / s > TARGET || o.outHeight / s > TARGET) s *= 2;
            o.inSampleSize = s;
            o.inJustDecodeBounds = false;
            return BitmapFactory.decodeFile(a.coverPath, o);
        } catch (Exception e) {
            return null;
        }
    }
}

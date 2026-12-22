package com.oldschool.player;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Handler;
import android.provider.MediaStore;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Album art lookup: MediaStore album thumbs first, embedded picture as fallback. */
public class AlbumArt {
    private static final int CACHE_SIZE = 8;
    private static final int TARGET = 160; // px — the art view on a 240x320 screen is ~140 px

    /** One worker for the whole app: art loads never run twice at once and never on the UI thread. */
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();

    private static final LinkedHashMap<String, Bitmap> cache =
            new LinkedHashMap<String, Bitmap>(16, 0.75f, true) {
                protected boolean removeEldestEntry(Map.Entry<String, Bitmap> eldest) {
                    return size() > CACHE_SIZE;
                }
            };

    /** Loads art on the worker thread, then runs onDone on the main thread handler h. */
    public static void fetch(final Context ctx, final Track t, final Handler h, final Runnable onDone) {
        WORKER.execute(new Runnable() {
            public void run() {
                get(ctx.getApplicationContext(), t);
                if (h != null && onDone != null) h.post(onDone);
            }
        });
    }

    public static Bitmap get(Context ctx, Track t) {
        if (t == null) return null;
        String key = t.album != null ? t.album : t.path;
        synchronized (cache) {
            Bitmap b = cache.get(key);
            if (b != null) return b;
        }
        Bitmap b = load(ctx, t);
        if (b != null) {
            synchronized (cache) {
                cache.put(key, b);
            }
        }
        return b;
    }

    /** Cached art only — never touches the disk. */
    public static Bitmap peek(Track t) {
        if (t == null) return null;
        String key = t.album != null ? t.album : t.path;
        synchronized (cache) {
            return cache.get(key);
        }
    }

    public static Bitmap scaled(Bitmap src, int size) {
        if (src == null) return null;
        return Bitmap.createScaledBitmap(src, size, size, true);
    }

    private static Bitmap load(Context ctx, Track t) {
        try {
            String artPath = albumArtPath(ctx, t);
            if (artPath != null) {
                Bitmap b = decodeFile(artPath);
                if (b != null) return b;
            }
        } catch (Exception e) {
            // try embedded next
        }
        MediaMetadataRetriever mmr = null;
        try {
            mmr = new MediaMetadataRetriever();
            mmr.setDataSource(t.path);
            byte[] data = mmr.getEmbeddedPicture();
            if (data != null && data.length > 0) {
                return decodeBytes(data);
            }
        } catch (Exception e) {
            // no art
        } finally {
            if (mmr != null) {
                try { mmr.release(); } catch (Exception e) { }
            }
        }
        return null;
    }

    private static String albumArtPath(Context ctx, Track t) {
        if (t.album == null || t.album.length() == 0) return null;
        ContentResolver cr = ctx.getContentResolver();
        Cursor c = null;
        try {
            c = cr.query(MediaStore.Audio.Albums.EXTERNAL_CONTENT_URI,
                    new String[]{MediaStore.Audio.Albums.ALBUM_ART},
                    MediaStore.Audio.Albums.ALBUM + "=?",
                    new String[]{t.album}, null);
            if (c != null && c.moveToFirst()) {
                String p = c.getString(0);
                if (p != null && new File(p).exists()) return p;
            }
        } catch (Exception e) {
            // ignore
        } finally {
            if (c != null) c.close();
        }
        return null;
    }

    private static Bitmap decodeFile(String path) {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, o);
        o.inSampleSize = sample(o.outWidth, o.outHeight);
        o.inJustDecodeBounds = false;
        return BitmapFactory.decodeFile(path, o);
    }

    private static Bitmap decodeBytes(byte[] data) {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(data, 0, data.length, o);
        o.inSampleSize = sample(o.outWidth, o.outHeight);
        o.inJustDecodeBounds = false;
        return BitmapFactory.decodeByteArray(data, 0, data.length, o);
    }

    private static int sample(int w, int h) {
        int s = 1;
        while (w / s > TARGET || h / s > TARGET) s *= 2;
        return s;
    }
}

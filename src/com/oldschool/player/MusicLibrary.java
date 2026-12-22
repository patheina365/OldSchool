package com.oldschool.player;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

/** Reads the track list from the MediaStore index (fast: it is an SQLite table). */
public class MusicLibrary {

    private static ArrayList<Track> cached;

    /** Last scan result, or null when nothing was scanned yet. */
    public static synchronized ArrayList<Track> cached() {
        return cached;
    }

    /** Scans once and caches the result; call from a background thread. */
    public static synchronized ArrayList<Track> get(Context ctx) {
        if (cached == null) cached = scan(ctx);
        return cached;
    }

    public static ArrayList<Track> scan(Context ctx) {
        ArrayList<Track> out = new ArrayList<Track>();
        String root = Environment.getExternalStorageDirectory().getAbsolutePath() + "/Music/";
        ContentResolver cr = ctx.getContentResolver();
        Uri uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        String[] cols = {
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.DATA,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.ALBUM,
                MediaStore.Audio.Media.DURATION
        };
        Cursor c = null;
        try {
            c = cr.query(uri, cols, MediaStore.Audio.Media.DATA + " LIKE ?", new String[]{root + "%"}, null);
            if (c != null) {
                int iId = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID);
                int iData = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA);
                int iTitle = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE);
                int iArtist = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST);
                int iAlbum = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM);
                int iDur = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION);
                while (c.moveToNext()) {
                    String path = c.getString(iData);
                    if (path == null) continue;
                    out.add(new Track(c.getLong(iId), path, c.getString(iTitle), c.getString(iArtist),
                            c.getString(iAlbum), c.getLong(iDur)));
                }
            }
        } catch (Exception e) {
            // fall through: empty list
        } finally {
            if (c != null) c.close();
        }
        if (out.isEmpty()) scanFiles(root, out);
        Collections.sort(out, new Comparator<Track>() {
            public int compare(Track a, Track b) {
                return a.name().compareToIgnoreCase(b.name());
            }
        });
        return out;
    }

    /** Fallback when MediaStore has nothing for /sdcard/Music yet. */
    private static void scanFiles(String root, ArrayList<Track> out) {
        java.io.File dir = new java.io.File(root);
        walk(dir, out);
    }

    private static void walk(java.io.File dir, ArrayList<Track> out) {
        if (dir == null || !dir.isDirectory()) return;
        java.io.File[] files = dir.listFiles();
        if (files == null) return;
        for (int i = 0; i < files.length; i++) {
            java.io.File f = files[i];
            if (f.isDirectory()) {
                walk(f, out);
            } else if (isAudio(f.getName())) {
                out.add(new Track(0, f.getAbsolutePath(), null, null, null, 0));
            }
        }
    }

    private static boolean isAudio(String name) {
        String n = name.toLowerCase();
        return n.endsWith(".mp3") || n.endsWith(".ogg") || n.endsWith(".wav") || n.endsWith(".m4a")
                || n.endsWith(".aac") || n.endsWith(".amr");
    }
}

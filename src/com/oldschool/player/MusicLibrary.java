package com.oldschool.player;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;

public class MusicLibrary {

    private static ArrayList<Track> cached;

    public static synchronized ArrayList<Track> cached() {
        return cached;
    }

    public static synchronized ArrayList<Track> get(Context ctx) {
        if (cached == null) cached = scan(ctx);
        return cached;
    }

    public static ArrayList<Track> scan(Context ctx) {
        ArrayList<Track> out = new ArrayList<Track>();
        HashSet<String> seen = new HashSet<String>();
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
                    if (!seen.add(key(path, root))) continue;
                    out.add(new Track(c.getLong(iId), path, c.getString(iTitle), c.getString(iArtist),
                            c.getString(iAlbum), c.getLong(iDur)));
                }
            }
        } catch (Exception e) {

        } finally {
            if (c != null) c.close();
        }
        walk(new File(root), out, seen, root);
        Collections.sort(out, new Comparator<Track>() {
            public int compare(Track a, Track b) {
                return a.name().compareToIgnoreCase(b.name());
            }
        });
        return out;
    }

    private static String key(String path, String root) {
        if (path.startsWith(root)) return path.substring(root.length());
        int i = path.indexOf("/Music/");
        if (i >= 0) return path.substring(i + 7);
        return path;
    }

    private static void walk(File dir, ArrayList<Track> out, HashSet<String> seen, String root) {
        if (dir == null || !dir.isDirectory()) return;
        File[] files = dir.listFiles();
        if (files == null) return;
        for (int i = 0; i < files.length; i++) {
            File f = files[i];
            if (f.isDirectory()) {
                walk(f, out, seen, root);
            } else if (isAudio(f.getName())) {
                String p = f.getAbsolutePath();
                if (seen.add(key(p, root))) {
                    out.add(new Track(0, p, null, null, null, 0));
                }
            }
        }
    }

    private static boolean isAudio(String name) {
        String n = name.toLowerCase();
        return n.endsWith(".mp3") || n.endsWith(".ogg") || n.endsWith(".oga") || n.endsWith(".wav")
                || n.endsWith(".m4a") || n.endsWith(".m4b") || n.endsWith(".mp4") || n.endsWith(".3gp")
                || n.endsWith(".aac") || n.endsWith(".amr") || n.endsWith(".awb") || n.endsWith(".mid")
                || n.endsWith(".midi") || n.endsWith(".xmf") || n.endsWith(".mxmf") || n.endsWith(".rtttl")
                || n.endsWith(".rtx") || n.endsWith(".ota") || n.endsWith(".imy") || n.endsWith(".smf");
    }
}

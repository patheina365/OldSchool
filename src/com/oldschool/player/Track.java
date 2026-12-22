package com.oldschool.player;

/** One audio file from the media library. */
public class Track {
    public final long id;
    public final String path;
    public final String title;
    public final String artist;
    public final String album;
    public final long duration; // milliseconds

    public Track(long id, String path, String title, String artist, String album, long duration) {
        this.id = id;
        this.path = path;
        this.title = title;
        this.artist = artist;
        this.album = album;
        this.duration = duration;
    }

    /** Title, or the file name when the tag is missing. */
    public String name() {
        if (title != null && title.length() > 0) return title;
        int slash = path.lastIndexOf('/');
        return slash >= 0 ? path.substring(slash + 1) : path;
    }

    public String artistName() {
        if (artist == null || artist.length() == 0 || "<unknown>".equals(artist)) return "Unknown artist";
        return artist;
    }

    public static String time(long ms) {
        long s = ms / 1000;
        long m = s / 60;
        s = s % 60;
        return m + ":" + (s < 10 ? "0" : "") + s;
    }
}

package com.oldschool.player;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;

public class MainActivity extends PlayerActivity {
    private final ArrayList<Album> albums = new ArrayList<Album>();
    private final Handler handler = new Handler();
    private AlbumAdapter adapter;
    private ListView list;
    private TextView empty;
    private LayoutInflater inflater;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        list = (ListView) findViewById(R.id.list);
        empty = (TextView) findViewById(R.id.empty);
        inflater = LayoutInflater.from(this);
        adapter = new AlbumAdapter();
        list.setAdapter(adapter);
        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Album a = albums.get(position);
                Intent i = new Intent(MainActivity.this, AlbumActivity.class);
                i.putExtra(AlbumActivity.EXTRA_ALBUM, a.path);
                startActivity(i);
            }
        });
        load();
    }

    @Override
    protected void onResume() {
        super.onResume();
        svc = PlayerService.get();
    }

    private void load() {
        ArrayList<Album> cachedAlbums = MusicLibrary.albumsCached();
        if (cachedAlbums != null) {
            show(cachedAlbums);
            return;
        }
        Bg.run(new Runnable() {
            public void run() {
                final ArrayList<Album> found = MusicLibrary.albums(MainActivity.this);
                handler.post(new Runnable() {
                    public void run() {
                        show(found);
                    }
                });
            }
        });
    }

    private void show(ArrayList<Album> found) {
        albums.clear();
        albums.addAll(found);
        adapter.notifyDataSetChanged();
        empty.setVisibility(albums.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private class AlbumAdapter extends BaseAdapter {
        public int getCount() { return albums.size(); }
        public Object getItem(int position) { return albums.get(position); }
        public long getItemId(int position) { return position; }

        public View getView(int position, View convertView, ViewGroup parent) {
            Holder h;
            if (convertView == null) {
                convertView = inflater.inflate(R.layout.row_album, parent, false);
                h = new Holder();
                h.cover = (ImageView) convertView.findViewById(R.id.cover);
                h.name = (TextView) convertView.findViewById(R.id.name);
                h.count = (TextView) convertView.findViewById(R.id.count);
                convertView.setTag(h);
            } else {
                h = (Holder) convertView.getTag();
            }
            final Album a = albums.get(position);
            h.name.setText(a.name);
            h.count.setText(a.tracks.size() + (a.tracks.size() == 1 ? " track" : " tracks"));
            Bitmap b = Covers.peek(a);
            if (b != null) {
                h.cover.setImageBitmap(b);
            } else {
                h.cover.setImageDrawable(null);
                Covers.fetch(a, handler, new Runnable() {
                    public void run() {
                        adapter.notifyDataSetChanged();
                    }
                });
            }
            return convertView;
        }
    }

    private static class Holder {
        ImageView cover;
        TextView name;
        TextView count;
    }
}

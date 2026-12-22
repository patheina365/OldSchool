package com.oldschool.player;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;

public class MainActivity extends PlayerActivity {
    private final ArrayList<Track> tracks = new ArrayList<Track>();
    private final Handler handler = new Handler();
    private TrackAdapter adapter;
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
        adapter = new TrackAdapter();
        list.setAdapter(adapter);
        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent i = new Intent(MainActivity.this, PlayerService.class);
                i.setAction(PlayerService.ACTION_PLAY);
                i.putExtra(PlayerService.EXTRA_INDEX, position);
                startService(i);
                startActivity(new Intent(MainActivity.this, NowPlayingActivity.class));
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
        ArrayList<Track> lib = MusicLibrary.cached();
        if (lib != null) {
            show(lib);
            return;
        }
        Bg.run(new Runnable() {
            public void run() {
                final ArrayList<Track> found = MusicLibrary.get(MainActivity.this);
                handler.post(new Runnable() {
                    public void run() {
                        show(found);
                    }
                });
            }
        });
    }

    private void show(ArrayList<Track> found) {
        tracks.clear();
        tracks.addAll(found);
        adapter.notifyDataSetChanged();
        empty.setVisibility(tracks.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private class TrackAdapter extends BaseAdapter {
        public int getCount() { return tracks.size(); }
        public Object getItem(int position) { return tracks.get(position); }
        public long getItemId(int position) { return position; }

        public View getView(int position, View convertView, ViewGroup parent) {
            ViewHolder h;
            if (convertView == null) {
                convertView = inflater.inflate(R.layout.row_track, parent, false);
                h = new ViewHolder();
                h.title = (TextView) convertView.findViewById(R.id.title);
                h.artist = (TextView) convertView.findViewById(R.id.artist);
                convertView.setTag(h);
            } else {
                h = (ViewHolder) convertView.getTag();
            }
            Track t = tracks.get(position);
            h.title.setText(t.name());
            h.artist.setText(t.artistName());
            return convertView;
        }
    }

    private static class ViewHolder {
        TextView title;
        TextView artist;
    }
}

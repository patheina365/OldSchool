package com.oldschool.player;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;

public class NowPlayingActivity extends Activity {
    public static final String EXTRA_LOCKSCREEN = "lockscreen";

    private ImageView art;
    private TextView title, artist, pos, dur;
    private SeekBar seek;
    private ImageButton play;
    private PlayerService svc;
    private Track shown;
    private boolean dragging = false;
    private final Handler handler = new Handler();

    private final BroadcastReceiver stateReceiver = new BroadcastReceiver() {
        public void onReceive(Context c, Intent i) {
            updateUi();
        }
    };

    private final BroadcastReceiver screenOffReceiver = new BroadcastReceiver() {
        public void onReceive(Context c, Intent i) {
            if (Intent.ACTION_SCREEN_OFF.equals(i.getAction())
                    && getIntent().getBooleanExtra(EXTRA_LOCKSCREEN, false)) {
                finish();
            }
        }
    };

    private final Runnable tick = new Runnable() {
        public void run() {
            updateProgress();
            handler.postDelayed(this, 500);
        }
    };

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED);
        setContentView(R.layout.now_playing);
        art = (ImageView) findViewById(R.id.art);
        title = (TextView) findViewById(R.id.title);
        artist = (TextView) findViewById(R.id.artist);
        pos = (TextView) findViewById(R.id.pos);
        dur = (TextView) findViewById(R.id.dur);
        seek = (SeekBar) findViewById(R.id.seek);
        play = (ImageButton) findViewById(R.id.play);

        findViewById(R.id.prev).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (svc != null) svc.prev();
            }
        });
        play.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (svc != null) svc.toggle();
            }
        });
        findViewById(R.id.next).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (svc != null) svc.next();
            }
        });

        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int progress, boolean fromUser) {
                if (fromUser) pos.setText(Track.time(progress));
            }

            public void onStartTrackingTouch(SeekBar s) {
                dragging = true;
            }

            public void onStopTrackingTouch(SeekBar s) {
                dragging = false;
                if (svc != null) svc.seekTo(s.getProgress());
            }
        });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        svc = PlayerService.get();
        registerReceiver(stateReceiver, new IntentFilter(PlayerService.ACTION_STATE));
        registerReceiver(screenOffReceiver, new IntentFilter(Intent.ACTION_SCREEN_OFF));
        updateUi();
        handler.post(tick);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(tick);
        try {
            unregisterReceiver(stateReceiver);
            unregisterReceiver(screenOffReceiver);
        } catch (Exception e) {
            // ignore
        }
    }

    private void updateUi() {
        if (svc == null) svc = PlayerService.get();
        if (svc == null) return;
        Track t = svc.getTrack();
        if (t == null) return;
        title.setText(t.name());
        artist.setText(t.artistName());
        play.setImageResource(svc.isPlaying() ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play);
        int d = svc.getDuration();
        dur.setText(Track.time(d));
        if (seek.getMax() != d) seek.setMax(d);
        if (shown != t) {
            shown = t;
            loadArt(t);
        }
        updateProgress();
    }

    private void updateProgress() {
        if (svc == null || dragging) return;
        int p = svc.getPosition();
        seek.setProgress(p);
        pos.setText(Track.time(p));
    }

    private void loadArt(final Track t) {
        new Thread(new Runnable() {
            public void run() {
                final Bitmap b = AlbumArt.get(getApplicationContext(), t);
                handler.post(new Runnable() {
                    public void run() {
                        if (shown == t) {
                            if (b != null) art.setImageBitmap(b);
                            else art.setImageDrawable(null);
                        }
                    }
                });
            }
        }).start();
    }
}

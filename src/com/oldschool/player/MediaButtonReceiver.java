package com.oldschool.player;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.view.KeyEvent;

/** Headset / bluetooth media button clicks. */
public class MediaButtonReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_MEDIA_BUTTON.equals(intent.getAction())) return;
        KeyEvent ev = (KeyEvent) intent.getParcelableExtra(Intent.EXTRA_KEY_EVENT);
        if (ev == null || ev.getAction() != KeyEvent.ACTION_DOWN) return;
        PlayerService svc = PlayerService.get();
        if (svc != null) {
            svc.onMediaButton(ev.getKeyCode());
        } else {
            Intent i = new Intent(context, PlayerService.class);
            i.setAction(PlayerService.ACTION_TOGGLE);
            context.startService(i);
        }
    }
}

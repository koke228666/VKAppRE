package com.vkontakte.android;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.view.KeyEvent;

import java.security.Key;

/* JADX INFO: loaded from: classes.dex */
public class MediaButtonReceiver extends BroadcastReceiver {
    public static boolean receiveEvents = true;

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        KeyEvent event = (KeyEvent) intent.getParcelableExtra("android.intent.extra.KEY_EVENT");
        Log.d("vk", "MEDIA BUTTON code=" + event.getKeyCode() + "; action=" + event.getAction());
        if (receiveEvents) {
            if (event.getAction() == 0 && AudioPlayerService.sharedInstance != null) {
                switch (event.getKeyCode()) {
                    case 79:
                    case 85:
                        AudioPlayerService.sharedInstance.togglePlayPause();
                        break;
                    case 87:
                        AudioPlayerService.sharedInstance.nextTrack();
                        break;
                    case 88:
                        AudioPlayerService.sharedInstance.prevTrack();
                        break;
                    case KeyEvent.KEYCODE_MEDIA_PLAY /* 126 */:
                        if (!AudioPlayerService.sharedInstance.isPlaying()) {
                            AudioPlayerService.sharedInstance.togglePlayPause();
                        }
                        break;
                    case KeyEvent.KEYCODE_MEDIA_PAUSE /* 127 */:
                        if (AudioPlayerService.sharedInstance.isPlaying()) {
                            AudioPlayerService.sharedInstance.togglePlayPause();
                        }
                        break;
                }
            }
            abortBroadcast();
        }
    }
}

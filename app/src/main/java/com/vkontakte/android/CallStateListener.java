package com.vkontakte.android;

import android.telephony.PhoneStateListener;

/* JADX INFO: loaded from: classes.dex */
public class CallStateListener extends PhoneStateListener {
    boolean wasPlaying = false;

    @Override // android.telephony.PhoneStateListener
    public void onCallStateChanged(int state, String incomingNumber) {
        Log.d("vk", "CALL STATE = " + state);
        if (AudioPlayerService.sharedInstance != null) {
            if (state == 0) {
                MediaButtonReceiver.receiveEvents = true;
                AudioPlayerService.sharedInstance.registerRemoteControl();
                if (this.wasPlaying) {
                    AudioPlayerService.sharedInstance.togglePlayPause();
                    this.wasPlaying = false;
                    return;
                }
                return;
            }
            AudioPlayerService.sharedInstance.unregisterRemoteControl();
            MediaButtonReceiver.receiveEvents = false;
            if (AudioPlayerService.sharedInstance.isPlaying()) {
                AudioPlayerService.sharedInstance.togglePlayPause();
                this.wasPlaying = true;
            }
        }
    }
}

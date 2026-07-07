package com.vkontakte.android.media.audio;

import android.os.Build;
import android.os.Environment;
import android.preference.PreferenceManager;
import com.vkontakte.android.VKApplication;
import java.io.File;

/* JADX INFO: loaded from: classes.dex */
public abstract class AudioPlayer {
    protected CompletionListener completionListener;
    protected ErrorListener errorListener;
    protected PositionListener positionListener;
    protected PreparedListener preparedListener;

    public interface CompletionListener {
        void onEndOfStream();
    }

    public interface ErrorListener {
        boolean onError(int i, int i2);
    }

    public interface PositionListener {
        void onBufferingUpdate(double d);

        void onPositionUpdate(int i);
    }

    public interface PreparedListener {
        void onPrepared();
    }

    public abstract int getDuration();

    public abstract int getPosition();

    public abstract boolean isLooping();

    public abstract boolean isPlaying();

    public abstract void pause();

    public abstract void play();

    public abstract void prepareAsync();

    public abstract void release();

    public abstract void requestCache(boolean z);

    public abstract void seek(int i);

    public abstract void setLooping(boolean z);

    public abstract void setVolume(float f);

    public static AudioPlayer getInstance(int ownerID, int audioID, String url) {
        return (Build.VERSION.SDK_INT < 16 || !PreferenceManager.getDefaultSharedPreferences(VKApplication.context).getBoolean("experimental_player", false) || new File(Environment.getExternalStorageDirectory(), new StringBuilder().append(".vkontakte/cache/audio/").append(ownerID).append("_").append(audioID).toString()).exists()) ? new FrameworkAudioPlayer(url, ownerID, audioID) : new LowLevelAudioPlayer(url, ownerID, audioID);
    }

    public void setPositionListener(PositionListener l) {
        this.positionListener = l;
    }

    public void setCompletionListener(CompletionListener l) {
        this.completionListener = l;
    }

    public void setErrorListener(ErrorListener l) {
        this.errorListener = l;
    }

    public void setPreparedListener(PreparedListener l) {
        this.preparedListener = l;
    }
}

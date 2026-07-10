package com.vkontakte.android.media.audio;

import android.media.MediaPlayer;
import android.os.Environment;
import android.preference.PreferenceManager;
import com.vkontakte.android.AudioPlayerService;
import com.vkontakte.android.Log;
import com.vkontakte.android.NetworkStateReceiver;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.cache.AlbumArtRetriever;
import com.vkontakte.android.cache.AudioCache;
import java.io.File;

/* JADX INFO: loaded from: classes.dex */
public class FrameworkAudioPlayer extends AudioPlayer {
    private static final int PROXY_PORT = 48329;
    private static final String TAG = "vk-framework-player";
    private static boolean buggyPlayer;
    private boolean inited = false;
    private MediaPlayer player = new MediaPlayer();

    static {
        try {
            buggyPlayer = new File("/system/lib/libCedarX.so").exists();
            if (buggyPlayer) {
                Log.w("vk", "Found CedarX, enabling workaround!");
            }
        } catch (Throwable th) {
        }
    }

    public FrameworkAudioPlayer(String url, int oid, int aid) {
        try {
            if ("mounted".equals(Environment.getExternalStorageState())) {
                boolean isCached = AudioCache.isCached(oid, aid);
                isCached = new File(Environment.getExternalStorageDirectory(), new StringBuilder().append(".vkontakte/cache/audio/").append(oid).append("_").append(aid).toString()).exists() ? isCached : false;
                boolean enableCache = PreferenceManager.getDefaultSharedPreferences(VKApplication.context).getBoolean("enableAudioCache", true);
                if (isCached) {
                    AlbumArtRetriever.saveCoversFromFile(oid, aid);
                }
                if (isCached && !buggyPlayer) {
                    AudioCache.updatePlayTime(oid, aid);
                    this.player.setDataSource(new File(Environment.getExternalStorageDirectory(), ".vkontakte/cache/audio/" + oid + "_" + aid).getAbsolutePath());
                } else if (NetworkStateReceiver.isConnected()) {
                    this.player.setDataSource(url);
                /*
                } else if ((enableCache && AudioPlayerService.isEnoughSpaceToCache()) || (buggyPlayer && isCached)) {
                    if (isCached) {
                        this.player.setOnBufferingUpdateListener(null);
                    }
                    String u = url + "___" + oid + "___" + aid;
                    try {
                        this.player.setDataSource("http://127.0.0.1:48329/" + u);
                    } catch (Exception e) {
                    }
                */
                } else {
                    return;
                }
            } else {
                this.player.setDataSource(url);
            }
        } catch (Exception x) {
            Log.w(TAG, "Error setting data source", x);
        }
        this.player.setOnBufferingUpdateListener(new MediaPlayer.OnBufferingUpdateListener() { // from class: com.vkontakte.android.media.audio.FrameworkAudioPlayer.1
            @Override // android.media.MediaPlayer.OnBufferingUpdateListener
            public void onBufferingUpdate(MediaPlayer mediaPlayer, int i) {
                if (FrameworkAudioPlayer.this.positionListener != null) {
                    FrameworkAudioPlayer.this.positionListener.onBufferingUpdate(((double) i) / 100.0d);
                }
            }
        });
        this.player.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { // from class: com.vkontakte.android.media.audio.FrameworkAudioPlayer.2
            @Override // android.media.MediaPlayer.OnCompletionListener
            public void onCompletion(MediaPlayer mediaPlayer) {
                if (FrameworkAudioPlayer.this.completionListener != null) {
                    FrameworkAudioPlayer.this.completionListener.onEndOfStream();
                }
            }
        });
        this.player.setOnPreparedListener(new MediaPlayer.OnPreparedListener() { // from class: com.vkontakte.android.media.audio.FrameworkAudioPlayer.3
            @Override // android.media.MediaPlayer.OnPreparedListener
            public void onPrepared(MediaPlayer mediaPlayer) {
                Log.i(FrameworkAudioPlayer.TAG, "onPrepared");
                FrameworkAudioPlayer.this.inited = true;
                if (FrameworkAudioPlayer.this.preparedListener != null) {
                    FrameworkAudioPlayer.this.preparedListener.onPrepared();
                }
            }
        });
        this.player.setOnErrorListener(new MediaPlayer.OnErrorListener() { // from class: com.vkontakte.android.media.audio.FrameworkAudioPlayer.4
            @Override // android.media.MediaPlayer.OnErrorListener
            public boolean onError(MediaPlayer mediaPlayer, int code, int extra) {
                Log.w(FrameworkAudioPlayer.TAG, "onError(" + code + ", " + extra + ")");
                if (code == -38) {
                    return true;
                }
                if (FrameworkAudioPlayer.this.errorListener != null) {
                    FrameworkAudioPlayer.this.errorListener.onError(code, extra);
                }
                return false;
            }
        });
        this.player.setWakeMode(VKApplication.context, 1);
        new Thread(new Runnable() { // from class: com.vkontakte.android.media.audio.FrameworkAudioPlayer.5
            @Override // java.lang.Runnable
            public void run() {
                while (FrameworkAudioPlayer.this.player != null) {
                    try {
                        if (FrameworkAudioPlayer.this.positionListener != null) {
                            FrameworkAudioPlayer.this.positionListener.onPositionUpdate(FrameworkAudioPlayer.this.player.getCurrentPosition());
                        }
                    } catch (Exception e2) {
                    }
                    try {
                        Thread.sleep(500L);
                    } catch (Exception e3) {
                    }
                }
            }
        }).start();
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer
    public void prepareAsync() {
        this.player.prepareAsync();
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer
    public void play() {
        this.player.start();
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer
    public void pause() {
        this.player.pause();
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer
    public boolean isPlaying() {
        return this.player.isPlaying();
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer
    public int getPosition() {
        return this.player.getCurrentPosition();
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer
    public int getDuration() {
        if (this.inited) {
            return this.player.getDuration();
        }
        return -1;
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer
    public void seek(int position) {
        this.player.seekTo(position);
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer
    public void release() {
        if (this.player != null) {
            this.player.release();
        }
        this.player = null;
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer
    public void requestCache(boolean cache) {
        if (cache) {
            AudioCache.saveCurrent(true);
        }
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer
    public void setVolume(float vol) {
        try {
            this.player.setVolume(vol, vol);
        } catch (Exception e) {
        }
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer
    public void setLooping(boolean loop) {
        try {
            this.player.setLooping(loop);
        } catch (Exception e) {
        }
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer
    public boolean isLooping() {
        try {
            return this.player.isLooping();
        } catch (Exception e) {
            return false;
        }
    }
}

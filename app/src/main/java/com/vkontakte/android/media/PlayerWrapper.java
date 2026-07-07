package com.vkontakte.android.media;

import android.content.Context;
import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.TextureView;
import com.vkontakte.android.Log;

/* JADX INFO: loaded from: classes.dex */
public class PlayerWrapper implements SurfaceHolder.Callback {
    public static final int ERROR_CANT_DECODE = 1;
    public static final int ERROR_CODEC_NOT_FOUND = 2;
    public static final int ERROR_FILE_NOT_FOUND = 3;
    public static final int ERROR_NETWORK = -1;
    public static final int ERROR_UNSUPPORTED_OS = 0;
    private Context context;
    private String dataSource;
    private SurfaceHolder holder;
    private MediaPlayer hwPlayer;
    private PlayerStateListener listener;
    private NativeVideoPlayer nativePlayer;
    private SurfaceTexture surfaceTexture;
    private TextureView textureView;
    private boolean useHWPlayer = false;
    private boolean surfaceReady = false;
    private boolean hwSurfaceSet = false;
    private int prevBufPercent = 0;
    private int seekTo = 0;

    public interface PlayerStateListener {
        void onEndOfBuffer();

        void onError(int i);

        void onPlaybackCompleted();

        void onPlaybackResumed();

        void onPlayerReady(int i, int i2);

        void onUpdateBuffered(int i);

        void onUpdatePlaybackPosition(int i);
    }

    public PlayerWrapper(Context _context, SurfaceHolder _holder) {
        this.context = _context;
        this.holder = _holder;
        this.holder.addCallback(this);
    }

    public PlayerWrapper(Context _context, TextureView tv) {
        this.context = _context;
        this.textureView = tv;
        tv.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() { // from class: com.vkontakte.android.media.PlayerWrapper.1
            @Override // android.view.TextureView.SurfaceTextureListener
            public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) {
                PlayerWrapper.this.surfaceTexture = surface;
                PlayerWrapper.this.hwPlayer.setSurface(new Surface(surface));
            }

            @Override // android.view.TextureView.SurfaceTextureListener
            public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
                if (PlayerWrapper.this.hwPlayer != null) {
                    PlayerWrapper.this.hwPlayer.setSurface(null);
                    return true;
                }
                return true;
            }

            @Override // android.view.TextureView.SurfaceTextureListener
            public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) {
            }

            @Override // android.view.TextureView.SurfaceTextureListener
            public void onSurfaceTextureUpdated(SurfaceTexture surface) {
            }
        });
    }

    public void init(String ds) {
        int apiLevel = Integer.parseInt(Build.VERSION.SDK);
        if (apiLevel < 8 || ds.contains(".flv")) {
            this.useHWPlayer = false;
            if (apiLevel < 11) {
                this.holder.setType(0);
            }
            this.dataSource = ds;
            initNativePlayer(ds);
            return;
        }
        this.useHWPlayer = true;
        if (apiLevel < 11) {
            this.holder.setType(3);
        }
        initHWPlayer(ds);
        this.dataSource = ds;
    }

    private void initHWPlayer(String ds) {
        try {
            this.hwPlayer = new MediaPlayer();
            this.hwPlayer.setDataSource(this.context, Uri.parse(ds));
            this.hwPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() { // from class: com.vkontakte.android.media.PlayerWrapper.2
                @Override // android.media.MediaPlayer.OnPreparedListener
                public void onPrepared(MediaPlayer mp) {
                    PlayerWrapper.this.hwPlayerPrepared();
                }
            });
            this.hwPlayer.setOnBufferingUpdateListener(new MediaPlayer.OnBufferingUpdateListener() { // from class: com.vkontakte.android.media.PlayerWrapper.3
                @Override // android.media.MediaPlayer.OnBufferingUpdateListener
                public void onBufferingUpdate(MediaPlayer mp, int percent) {
                    if (percent - PlayerWrapper.this.prevBufPercent <= 80) {
                        if (PlayerWrapper.this.listener != null) {
                            PlayerWrapper.this.listener.onUpdateBuffered(percent);
                        }
                        PlayerWrapper.this.prevBufPercent = percent;
                    }
                }
            });
            this.hwPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { // from class: com.vkontakte.android.media.PlayerWrapper.4
                @Override // android.media.MediaPlayer.OnCompletionListener
                public void onCompletion(MediaPlayer mp) {
                    if (PlayerWrapper.this.listener != null) {
                        PlayerWrapper.this.listener.onPlaybackCompleted();
                    }
                }
            });
            this.hwPlayer.setOnErrorListener(new MediaPlayer.OnErrorListener() { // from class: com.vkontakte.android.media.PlayerWrapper.5
                @Override // android.media.MediaPlayer.OnErrorListener
                public boolean onError(MediaPlayer mp, int what, int extra) {
                    Log.e("vk", "VPLAYER ERROR " + what + "; " + extra);
                    if (what == 1 && PlayerWrapper.this.listener != null) {
                        PlayerWrapper.this.listener.onError(1);
                    }
                    return true;
                }
            });
            this.hwPlayer.setOnInfoListener(new MediaPlayer.OnInfoListener() { // from class: com.vkontakte.android.media.PlayerWrapper.6
                @Override // android.media.MediaPlayer.OnInfoListener
                public boolean onInfo(MediaPlayer mp, int what, int extra) {
                    if (what == 701 && PlayerWrapper.this.listener != null) {
                        PlayerWrapper.this.listener.onEndOfBuffer();
                    }
                    if (what == 702 && PlayerWrapper.this.listener != null) {
                        PlayerWrapper.this.listener.onPlaybackResumed();
                        return true;
                    }
                    return true;
                }
            });
            if (this.textureView != null && this.textureView.isAvailable() && this.surfaceTexture == null) {
                this.hwPlayer.setSurface(new Surface(this.textureView.getSurfaceTexture()));
            }
            this.hwPlayer.prepareAsync();
        } catch (Exception e) {
        }
    }

    private void initNativePlayer(String ds) {
    }

    public boolean isHardwareAccelerated() {
        return this.useHWPlayer;
    }

    public String getDataSource() {
        return this.dataSource;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hwPlayerPrepared() {
        if (this.listener != null) {
            this.listener.onPlayerReady(this.hwPlayer.getVideoWidth(), this.hwPlayer.getVideoHeight());
        }
        new Thread(new Runnable() { // from class: com.vkontakte.android.media.PlayerWrapper.7
            @Override // java.lang.Runnable
            public void run() {
                while (PlayerWrapper.this.hwPlayer != null) {
                    try {
                        if (PlayerWrapper.this.listener != null) {
                            PlayerWrapper.this.listener.onUpdatePlaybackPosition(PlayerWrapper.this.hwPlayer.getCurrentPosition() / 1000);
                        }
                        Thread.sleep(1000L);
                    } catch (Exception e) {
                    }
                }
            }
        }).start();
        if (this.seekTo > 0) {
            this.hwPlayer.seekTo(this.seekTo);
            this.seekTo = 0;
        }
    }

    public void play() {
        if (this.useHWPlayer) {
            this.hwPlayer.start();
            if (this.surfaceReady) {
                this.hwPlayer.setDisplay(this.holder);
            }
        }
    }

    public void pause() {
        if (!this.useHWPlayer) {
            this.nativePlayer.pause();
        } else {
            this.hwPlayer.pause();
        }
    }

    public void seek(int sec) {
        if (!this.useHWPlayer) {
            this.nativePlayer.seek(sec);
        } else {
            this.hwPlayer.seekTo(sec * 1000);
        }
    }

    public int getPosition() {
        return this.useHWPlayer ? this.hwPlayer.getCurrentPosition() / 1000 : this.nativePlayer.getPosition();
    }

    public void stopAndRelease() {
        if (this.useHWPlayer && this.hwPlayer != null) {
            try {
                this.hwPlayer.stop();
            } catch (Exception e) {
            }
            try {
                this.hwPlayer.release();
            } catch (Exception e2) {
            }
            this.hwPlayer = null;
        }
    }

    public void setListener(PlayerStateListener l) {
        this.listener = l;
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        Log.d("vk", "==== SURFACE CHANGED!!");
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceCreated(SurfaceHolder holder) {
        this.surfaceReady = true;
        Log.d("vk", "==== SURFACE CREATED!!");
        this.holder = holder;
        if (this.hwPlayer != null) {
            boolean p = false;
            try {
                p = this.hwPlayer.isPlaying();
            } catch (Exception e) {
            }
            if (!p) {
                this.hwPlayer.setDisplay(holder);
                return;
            }
            this.seekTo = this.hwPlayer.getCurrentPosition();
            this.hwPlayer.reset();
            initHWPlayer(this.dataSource);
        }
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceDestroyed(SurfaceHolder holder) {
        Log.d("vk", "==== SURFACE DESTROYED!!");
        this.surfaceReady = false;
        this.holder = null;
        if (this.hwPlayer != null) {
            this.hwPlayer.setDisplay(null);
        }
    }
}

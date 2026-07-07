package com.vkontakte.android.media;

import android.content.Context;
import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.net.TrafficStats;
import android.net.Uri;
import android.util.Base64;
import android.util.Log;
import android.view.Surface;
import android.view.TextureView;
import com.vkontakte.android.data.Analytics;
import java.util.Calendar;
import java.util.UUID;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/* JADX INFO: loaded from: classes.dex */
public class NativeVideoPlayer extends AbsVideoPlayer {
    private static final int HEARTBEAT_TIMEOUT = 30;
    private int bufNum;
    private long bufStartTime;
    private Integer bufferPct;
    private volatile int heartbeatTicker;
    private boolean isPaused;
    private boolean isQualityAdviserSupported;
    private MediaPlayer player;
    private int quality;
    private int seekTo;
    private int seqNum;
    private boolean setSurface;
    private String watchId;

    static /* synthetic */ int access$310(NativeVideoPlayer x0) {
        int i = x0.heartbeatTicker;
        x0.heartbeatTicker = i - 1;
        return i;
    }

    static /* synthetic */ int access$504(NativeVideoPlayer x0) {
        int i = x0.seqNum + 1;
        x0.seqNum = i;
        return i;
    }

    static /* synthetic */ int access$704(NativeVideoPlayer x0) {
        int i = x0.bufNum + 1;
        x0.bufNum = i;
        return i;
    }

    public NativeVideoPlayer(Context context, TextureView texView) {
        super(context, texView);
        this.setSurface = false;
    }

    @Override // com.vkontakte.android.media.AbsVideoPlayer
    public void setDataSourceAndPrepare(String url, int _quality) {
        try {
            this.isQualityAdviserSupported = _quality != -1;
            this.isPaused = false;
            this.heartbeatTicker = 0;
            this.watchId = UUID.randomUUID().toString();
            this.quality = _quality;
            this.seqNum = 0;
            this.bufNum = 0;
            this.bufStartTime = 0L;
            this.bufferPct = null;
            this.player = new MediaPlayer();
            this.player.setDataSource(this.context, Uri.parse(url));
            this.player.setOnPreparedListener(new MediaPlayer.OnPreparedListener() { // from class: com.vkontakte.android.media.NativeVideoPlayer.1
                @Override // android.media.MediaPlayer.OnPreparedListener
                public void onPrepared(MediaPlayer mediaPlayer) {
                    String str;
                    Log.i("vk", "player ready");
                    if (NativeVideoPlayer.this.listener != null) {
                        NativeVideoPlayer.this.listener.onPlayerReady(NativeVideoPlayer.this.player.getVideoWidth(), NativeVideoPlayer.this.player.getVideoHeight());
                    }
                    if (NativeVideoPlayer.this.isQualityAdviserSupported && NativeVideoPlayer.this.bufStartTime != 0) {
                        NativeVideoPlayer.this.heartbeatTicker = 30;
                        long currentTime = System.currentTimeMillis();
                        NativeVideoPlayer nativeVideoPlayer = NativeVideoPlayer.this;
                        String str2 = "duration=" + (NativeVideoPlayer.this.player.getDuration() / 1000) + ",quality=" + NativeVideoPlayer.this.quality;
                        StringBuilder sbAppend = new StringBuilder().append("type=buf_stop,seq=").append(NativeVideoPlayer.access$504(NativeVideoPlayer.this)).append(",").append("ts=").append(currentTime).append(",").append("tz=").append(Calendar.getInstance().getTimeZone().getOffset(currentTime) / 1000).append(",").append("pos=").append(NativeVideoPlayer.this.player.getCurrentPosition() / 1000.0f);
                        if (NativeVideoPlayer.this.bufferPct != null) {
                            str = ",buffer=" + NativeVideoPlayer.this.bufferPct;
                        } else {
                            str = "";
                        }
                        nativeVideoPlayer.sendVigoEvent(str2, sbAppend.append(str).append(",").append("bytes=").append(TrafficStats.getTotalRxBytes()).append(",").append("buf_num=").append(NativeVideoPlayer.this.bufNum).append(",").append("buf_time=").append(currentTime - NativeVideoPlayer.this.bufStartTime).toString());
                        NativeVideoPlayer.this.bufStartTime = 0L;
                    }
                    new Thread(new Runnable() { // from class: com.vkontakte.android.media.NativeVideoPlayer.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            String str3;
                            while (NativeVideoPlayer.this.player != null) {
                                try {
                                    if (NativeVideoPlayer.this.listener != null) {
                                        NativeVideoPlayer.this.listener.onUpdatePlaybackPosition(NativeVideoPlayer.this.player.getCurrentPosition() / 1000);
                                    }
                                    if (NativeVideoPlayer.this.isQualityAdviserSupported && NativeVideoPlayer.this.heartbeatTicker > 0) {
                                        NativeVideoPlayer.access$310(NativeVideoPlayer.this);
                                        if (NativeVideoPlayer.this.heartbeatTicker == 0) {
                                            long currentTime2 = System.currentTimeMillis();
                                            NativeVideoPlayer nativeVideoPlayer2 = NativeVideoPlayer.this;
                                            String str4 = "duration=" + (NativeVideoPlayer.this.player.getDuration() / 1000) + ",quality=" + NativeVideoPlayer.this.quality;
                                            StringBuilder sbAppend2 = new StringBuilder().append("type=heartbeat,seq=").append(NativeVideoPlayer.access$504(NativeVideoPlayer.this)).append(",").append("ts=").append(currentTime2).append(",").append("tz=").append(Calendar.getInstance().getTimeZone().getOffset(currentTime2) / 1000).append(",").append("pos=").append(NativeVideoPlayer.this.player.getCurrentPosition() / 1000.0f);
                                            if (NativeVideoPlayer.this.bufferPct != null) {
                                                str3 = ",buffer=" + NativeVideoPlayer.this.bufferPct;
                                            } else {
                                                str3 = "";
                                            }
                                            nativeVideoPlayer2.sendVigoEvent(str4, sbAppend2.append(str3).append(",").append("bytes=").append(TrafficStats.getTotalRxBytes()).append(NativeVideoPlayer.this.bufStartTime != 0 ? ",load_state=buffering" : "").toString());
                                            NativeVideoPlayer.this.heartbeatTicker = 30;
                                        }
                                    }
                                    Thread.sleep(1000L);
                                } catch (Exception e) {
                                }
                            }
                        }
                    }).start();
                    if (NativeVideoPlayer.this.seekTo > 0) {
                        Log.i("vk", "Seek To 1 " + NativeVideoPlayer.this.seekTo);
                        NativeVideoPlayer.this.player.seekTo(NativeVideoPlayer.this.seekTo);
                        NativeVideoPlayer.this.seekTo = 0;
                    }
                }
            });
            this.player.setOnBufferingUpdateListener(new MediaPlayer.OnBufferingUpdateListener() { // from class: com.vkontakte.android.media.NativeVideoPlayer.2
                @Override // android.media.MediaPlayer.OnBufferingUpdateListener
                public void onBufferingUpdate(MediaPlayer mediaPlayer, int i) {
                    if (NativeVideoPlayer.this.listener != null) {
                        NativeVideoPlayer.this.listener.onUpdateBuffered(i);
                    }
                    if (NativeVideoPlayer.this.isQualityAdviserSupported) {
                        if ((NativeVideoPlayer.this.bufferPct == null && NativeVideoPlayer.this.seqNum > 0) || (i >= 100 && (NativeVideoPlayer.this.bufferPct == null || NativeVideoPlayer.this.bufferPct.intValue() < 100))) {
                            NativeVideoPlayer.this.heartbeatTicker = 30;
                            long currentTime = System.currentTimeMillis();
                            NativeVideoPlayer.this.sendVigoEvent("duration=" + (NativeVideoPlayer.this.player.getDuration() / 1000) + ",quality=" + NativeVideoPlayer.this.quality, "type=heartbeat,seq=" + NativeVideoPlayer.access$504(NativeVideoPlayer.this) + ",ts=" + currentTime + ",tz=" + (Calendar.getInstance().getTimeZone().getOffset(currentTime) / 1000) + ",pos=" + (NativeVideoPlayer.this.player.getCurrentPosition() / 1000.0f) + ",buffer=" + i + ",bytes=" + TrafficStats.getTotalRxBytes() + (NativeVideoPlayer.this.bufStartTime != 0 ? ",load_state=buffering" : ""));
                        }
                        NativeVideoPlayer.this.bufferPct = Integer.valueOf(i);
                    }
                }
            });
            this.player.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { // from class: com.vkontakte.android.media.NativeVideoPlayer.3
                @Override // android.media.MediaPlayer.OnCompletionListener
                public void onCompletion(MediaPlayer mediaPlayer) {
                    String str;
                    if (NativeVideoPlayer.this.listener != null) {
                        NativeVideoPlayer.this.listener.onPlaybackCompleted();
                    }
                    if (NativeVideoPlayer.this.isQualityAdviserSupported) {
                        NativeVideoPlayer.this.isPaused = true;
                        NativeVideoPlayer.this.heartbeatTicker = 30;
                        long currentTime = System.currentTimeMillis();
                        NativeVideoPlayer nativeVideoPlayer = NativeVideoPlayer.this;
                        String str2 = "duration=" + (NativeVideoPlayer.this.player.getDuration() / 1000) + ",quality=" + NativeVideoPlayer.this.quality;
                        StringBuilder sbAppend = new StringBuilder().append("type=pause,seq=").append(NativeVideoPlayer.access$504(NativeVideoPlayer.this)).append(",").append("ts=").append(currentTime).append(",").append("tz=").append(Calendar.getInstance().getTimeZone().getOffset(currentTime) / 1000).append(",").append("pos=").append(NativeVideoPlayer.this.player.getCurrentPosition() / 1000.0f);
                        if (NativeVideoPlayer.this.bufferPct != null) {
                            str = ",buffer=" + NativeVideoPlayer.this.bufferPct;
                        } else {
                            str = "";
                        }
                        nativeVideoPlayer.sendVigoEvent(str2, sbAppend.append(str).append(",").append("bytes=").append(TrafficStats.getTotalRxBytes()).append(NativeVideoPlayer.this.bufStartTime != 0 ? ",load_state=buffering" : "").toString());
                    }
                }
            });
            this.player.setOnErrorListener(new MediaPlayer.OnErrorListener() { // from class: com.vkontakte.android.media.NativeVideoPlayer.4
                @Override // android.media.MediaPlayer.OnErrorListener
                public boolean onError(MediaPlayer mp, int what, int extra) {
                    Log.e("vk", "VPLAYER ERROR " + what + "; " + extra);
                    if ((what == 1 || what == -1007 || what == -1010) && NativeVideoPlayer.this.listener != null) {
                        NativeVideoPlayer.this.listener.onError(extra == Integer.MIN_VALUE ? -1 : 1);
                    }
                    if ((what == -1004 || what == 100 || what == -110) && NativeVideoPlayer.this.listener != null) {
                        NativeVideoPlayer.this.listener.onError(-1);
                    }
                    return true;
                }
            });
            this.player.setOnInfoListener(new MediaPlayer.OnInfoListener() { // from class: com.vkontakte.android.media.NativeVideoPlayer.5
                @Override // android.media.MediaPlayer.OnInfoListener
                public boolean onInfo(MediaPlayer mp, int what, int extra) {
                    String str;
                    String str2;
                    if (what == 701) {
                        if (NativeVideoPlayer.this.listener != null) {
                            NativeVideoPlayer.this.listener.onEndOfBuffer();
                        }
                        if (NativeVideoPlayer.this.isQualityAdviserSupported) {
                            NativeVideoPlayer.this.heartbeatTicker = 30;
                            long currentTime = System.currentTimeMillis();
                            NativeVideoPlayer.this.bufStartTime = currentTime;
                            NativeVideoPlayer nativeVideoPlayer = NativeVideoPlayer.this;
                            String str3 = "duration=" + (NativeVideoPlayer.this.player.getDuration() / 1000) + ",quality=" + NativeVideoPlayer.this.quality;
                            StringBuilder sbAppend = new StringBuilder().append("type=buf_start,seq=").append(NativeVideoPlayer.access$504(NativeVideoPlayer.this)).append(",").append("ts=").append(currentTime).append(",").append("tz=").append(Calendar.getInstance().getTimeZone().getOffset(currentTime) / 1000).append(",").append("pos=").append(NativeVideoPlayer.this.player.getCurrentPosition() / 1000.0f);
                            if (NativeVideoPlayer.this.bufferPct != null) {
                                str2 = ",buffer=" + NativeVideoPlayer.this.bufferPct;
                            } else {
                                str2 = "";
                            }
                            nativeVideoPlayer.sendVigoEvent(str3, sbAppend.append(str2).append(",").append("bytes=").append(TrafficStats.getTotalRxBytes()).append(",").append("buf_num=").append(NativeVideoPlayer.access$704(NativeVideoPlayer.this)).toString());
                        }
                    }
                    if (what == 702) {
                        if (NativeVideoPlayer.this.listener != null) {
                            NativeVideoPlayer.this.listener.onPlaybackResumed();
                        }
                        if (NativeVideoPlayer.this.isQualityAdviserSupported) {
                            NativeVideoPlayer.this.heartbeatTicker = 30;
                            long currentTime2 = System.currentTimeMillis();
                            NativeVideoPlayer nativeVideoPlayer2 = NativeVideoPlayer.this;
                            String str4 = "duration=" + (NativeVideoPlayer.this.player.getDuration() / 1000) + ",quality=" + NativeVideoPlayer.this.quality;
                            StringBuilder sbAppend2 = new StringBuilder().append("type=buf_stop,seq=").append(NativeVideoPlayer.access$504(NativeVideoPlayer.this)).append(",").append("ts=").append(currentTime2).append(",").append("tz=").append(Calendar.getInstance().getTimeZone().getOffset(currentTime2) / 1000).append(",").append("pos=").append(NativeVideoPlayer.this.player.getCurrentPosition() / 1000.0f);
                            if (NativeVideoPlayer.this.bufferPct != null) {
                                str = ",buffer=" + NativeVideoPlayer.this.bufferPct;
                            } else {
                                str = "";
                            }
                            nativeVideoPlayer2.sendVigoEvent(str4, sbAppend2.append(str).append(",").append("bytes=").append(TrafficStats.getTotalRxBytes()).append(",").append("buf_num=").append(NativeVideoPlayer.this.bufNum).append(",").append("buf_time=").append(NativeVideoPlayer.this.bufStartTime != 0 ? currentTime2 - NativeVideoPlayer.this.bufStartTime : 0L).toString());
                            NativeVideoPlayer.this.bufStartTime = 0L;
                            return true;
                        }
                        return true;
                    }
                    return true;
                }
            });
            if (this.textureView.isAvailable() && !this.setSurface) {
                this.player.setSurface(new Surface(this.textureView.getSurfaceTexture()));
            }
            if (this.isQualityAdviserSupported) {
                this.heartbeatTicker = 30;
                long currentTime = System.currentTimeMillis();
                String str = "quality=" + this.quality;
                StringBuilder sbAppend = new StringBuilder().append("type=play,seq=");
                int i = this.seqNum + 1;
                this.seqNum = i;
                sendVigoEvent(str, sbAppend.append(i).append(",").append("ts=").append(currentTime).append(",").append("tz=").append(Calendar.getInstance().getTimeZone().getOffset(currentTime) / 1000).append(",").append("pos=").append(this.player.getCurrentPosition() / 1000.0f).append(this.bufferPct != null ? ",buffer=" + this.bufferPct : "").append(",").append("bytes=").append(TrafficStats.getTotalRxBytes()).append(this.bufStartTime != 0 ? ",load_state=buffering" : "").toString());
                this.bufStartTime = currentTime;
                String str2 = "quality=" + this.quality;
                StringBuilder sbAppend2 = new StringBuilder().append("type=buf_start,seq=");
                int i2 = this.seqNum + 1;
                this.seqNum = i2;
                StringBuilder sbAppend3 = sbAppend2.append(i2).append(",").append("ts=").append(currentTime).append(",").append("tz=").append(Calendar.getInstance().getTimeZone().getOffset(currentTime) / 1000).append(",").append("pos=").append(this.player.getCurrentPosition() / 1000.0f).append(this.bufferPct != null ? ",buffer=" + this.bufferPct : "").append(",").append("bytes=").append(TrafficStats.getTotalRxBytes()).append(",").append("buf_num=");
                int i3 = this.bufNum + 1;
                this.bufNum = i3;
                sendVigoEvent(str2, sbAppend3.append(i3).toString());
            }
            this.player.prepareAsync();
        } catch (Exception x) {
            Log.w("vk", x);
        }
    }

    @Override // com.vkontakte.android.media.AbsVideoPlayer
    public void play() {
        if (this.isQualityAdviserSupported && this.isPaused) {
            this.isPaused = false;
            this.heartbeatTicker = 30;
            long currentTime = System.currentTimeMillis();
            String str = "duration=" + (this.player.getDuration() / 1000) + ",quality=" + this.quality;
            StringBuilder sbAppend = new StringBuilder().append("type=resume,seq=");
            int i = this.seqNum + 1;
            this.seqNum = i;
            sendVigoEvent(str, sbAppend.append(i).append(",").append("ts=").append(currentTime).append(",").append("tz=").append(Calendar.getInstance().getTimeZone().getOffset(currentTime) / 1000).append(",").append("pos=").append(this.player.getCurrentPosition() / 1000.0f).append(this.bufferPct != null ? ",buffer=" + this.bufferPct : "").append(",").append("bytes=").append(TrafficStats.getTotalRxBytes()).append(this.bufStartTime != 0 ? ",load_state=buffering" : "").toString());
        }
        this.player.start();
    }

    @Override // com.vkontakte.android.media.AbsVideoPlayer
    public void pause() {
        if (this.isQualityAdviserSupported) {
            this.isPaused = true;
            this.heartbeatTicker = 0;
            long currentTime = System.currentTimeMillis();
            String str = "duration=" + (this.player.getDuration() / 1000) + ",quality=" + this.quality;
            StringBuilder sbAppend = new StringBuilder().append("type=pause,seq=");
            int i = this.seqNum + 1;
            this.seqNum = i;
            sendVigoEvent(str, sbAppend.append(i).append(",").append("ts=").append(currentTime).append(",").append("tz=").append(Calendar.getInstance().getTimeZone().getOffset(currentTime) / 1000).append(",").append("pos=").append(this.player.getCurrentPosition() / 1000.0f).append(this.bufferPct != null ? ",buffer=" + this.bufferPct : "").append(",").append("bytes=").append(TrafficStats.getTotalRxBytes()).append(this.bufStartTime != 0 ? ",load_state=buffering" : "").toString());
        }
        this.player.pause();
    }

    @Override // com.vkontakte.android.media.AbsVideoPlayer
    public void seek(int offset) {
        if (this.isQualityAdviserSupported && this.player.isPlaying()) {
            if (this.isPaused) {
                this.bufferPct = null;
            } else {
                this.heartbeatTicker = 30;
                long currentTime = System.currentTimeMillis();
                String str = "duration=" + (this.player.getDuration() / 1000) + ",quality=" + this.quality;
                StringBuilder sbAppend = new StringBuilder().append("type=heartbeat,seq=");
                int i = this.seqNum + 1;
                this.seqNum = i;
                sendVigoEvent(str, sbAppend.append(i).append(",").append("ts=").append(currentTime).append(",").append("tz=").append(Calendar.getInstance().getTimeZone().getOffset(currentTime) / 1000).append(",").append("pos=").append(this.player.getCurrentPosition() / 1000.0f).append(this.bufferPct != null ? ",buffer=" + this.bufferPct : "").append(",").append("bytes=").append(TrafficStats.getTotalRxBytes()).append(this.bufStartTime != 0 ? ",load_state=buffering" : "").toString());
                this.bufferPct = null;
                String str2 = "duration=" + (this.player.getDuration() / 1000) + ",quality=" + this.quality;
                StringBuilder sbAppend2 = new StringBuilder().append("type=seek,seq=");
                int i2 = this.seqNum + 1;
                this.seqNum = i2;
                sendVigoEvent(str2, sbAppend2.append(i2).append(",").append("ts=").append(currentTime).append(",").append("tz=").append(Calendar.getInstance().getTimeZone().getOffset(currentTime) / 1000).append(",").append("pos=").append(offset / 1000.0f).append(",").append("bytes=").append(TrafficStats.getTotalRxBytes()).append(this.bufStartTime != 0 ? ",load_state=buffering" : "").toString());
            }
        }
        this.player.seekTo(offset);
    }

    @Override // com.vkontakte.android.media.AbsVideoPlayer
    public void stopAndRelease() {
        try {
            if (this.isQualityAdviserSupported) {
                this.heartbeatTicker = 0;
                long currentTime = System.currentTimeMillis();
                String str = "duration=" + (this.player.getDuration() / 1000) + ",quality=" + this.quality;
                StringBuilder sbAppend = new StringBuilder().append("type=stop,seq=");
                int i = this.seqNum + 1;
                this.seqNum = i;
                sendVigoEvent(str, sbAppend.append(i).append(",").append("ts=").append(currentTime).append(",").append("tz=").append(Calendar.getInstance().getTimeZone().getOffset(currentTime) / 1000).append(",").append("pos=").append(this.player.getCurrentPosition() / 1000.0f).append(this.bufferPct != null ? ",buffer=" + this.bufferPct : "").append(",").append("bytes=").append(TrafficStats.getTotalRxBytes()).append(this.bufStartTime != 0 ? ",load_state=buffering" : "").toString());
            }
            this.player.stop();
        } catch (Exception e) {
        }
        try {
            this.player.release();
        } catch (Exception e2) {
        }
        this.player = null;
    }

    @Override // com.vkontakte.android.media.AbsVideoPlayer
    protected void surfaceTextureReady(SurfaceTexture texture) {
        Log.i("vk", "surface texture ready, " + texture + ", player=" + this.player);
        if (this.player != null) {
            this.player.setSurface(new Surface(texture));
            this.setSurface = true;
        }
    }

    @Override // com.vkontakte.android.media.AbsVideoPlayer
    protected void surfaceTextureDestroyed(SurfaceTexture texture) {
        if (this.player != null) {
            this.player.setSurface(null);
        }
    }

    @Override // com.vkontakte.android.media.AbsVideoPlayer
    public int getPosition() {
        if (this.player != null) {
            return this.player.getCurrentPosition();
        }
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendVigoEvent(String content, String event) {
        try {
            Cipher aes = Cipher.getInstance("AES/CBC/PKCS5Padding");
            aes.init(1, new SecretKeySpec(new byte[]{39, 59, 109, 108, 126, 115, 68, 52, 73, 118, 62, 85, 49, 49, 70, 126}, "AES"), new IvParameterSpec(new byte[16]));
            Uri reqUri = Vigo.fillUrlParams(Uri.parse("http://api.vigo.ru/uxzoom/1/notify").buildUpon()).appendQueryParameter("wid", this.watchId).appendQueryParameter("ev", Base64.encodeToString(aes.doFinal(event.getBytes("UTF-8")), 11)).appendQueryParameter("co", Base64.encodeToString(aes.doFinal(content.getBytes("UTF-8")), 11)).build();
            Analytics.trackExternal(reqUri.toString());
        } catch (Exception x) {
            Log.w("vk", "Error sending vigo event", x);
        }
    }
}

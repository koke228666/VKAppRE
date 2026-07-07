package com.vkontakte.android.media.audio;

import android.annotation.TargetApi;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioTrack;
import android.media.MediaCodec;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.support.v4.view.MotionEventCompat;
import com.google.android.gms.games.GamesStatusCodes;
import com.squareup.okhttp.Call;
import com.squareup.okhttp.Request;
import com.squareup.okhttp.Response;
import com.vkontakte.android.AudioFile;
import com.vkontakte.android.AudioPlayerService;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIController;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.audio.AudioGetById;
import com.vkontakte.android.cache.AudioCache;
import com.vkontakte.android.media.audio.MediaBuffer;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import net.hockeyapp.android.Strings;
import org.acra.ACRAConstants;

/* JADX INFO: loaded from: classes.dex */
@TargetApi(16)
public class LowLevelAudioPlayer extends AudioPlayer {
    public static final int ID3_MAX_SIZE = 1024000;
    private int aid;
    private FileMediaBuffer buffer;
    private MediaCodec codec;
    private Call currentRequest;
    private int dataSize;
    private Thread decoderThread;
    private Runnable delayedDownload;
    private Thread downloaderThread;
    private float duration;
    private int fileSize;
    private int frameCount;
    private int oid;
    private boolean requestCanceled;
    private byte[] seekTable;
    private AudioTrack track;
    private String url;
    private static final int[][] SAMPLE_RATE_TABLE = {new int[]{11025, 12000, GamesStatusCodes.STATUS_MILESTONE_CLAIMED_PREVIOUSLY}, new int[0], new int[]{22050, 24000, 16000}, new int[]{44100, 48000, 32000}};
    private static final int[][][] BITRATE_TABLE = {new int[][]{new int[0], new int[]{-1, 8, 16, 24, 32, 40, 48, 56, 64, 80, 96, 112, 128, 144, 160}, new int[]{-1, 8, 16, 24, 32, 40, 48, 56, 64, 80, 96, 112, 128, 144, 160}, new int[]{-1, 32, 48, 56, 64, 80, 96, 112, 128, 144, 160, 176, 192, 224, 256}}, new int[0][], new int[][]{new int[0], new int[]{-1, 8, 16, 24, 32, 40, 48, 56, 64, 80, 96, 112, 128, 144, 160}, new int[]{-1, 8, 16, 24, 32, 40, 48, 56, 64, 80, 96, 112, 128, 144, 160}, new int[]{-1, 32, 48, 56, 64, 80, 96, 112, 128, 144, 160, 176, 192, 224, 256}}, new int[][]{new int[0], new int[]{-1, 32, 40, 48, 56, 64, 80, 96, 112, 128, 160, 192, 224, 256, 320}, new int[]{-1, 32, 48, 56, 64, 80, 96, 112, 128, 160, 192, 224, 256, 320, 384}, new int[]{-1, 32, 64, 96, 128, 160, 192, 224, 256, 288, 320, 352, 384, 416, 448}}};
    private static final int[][] SAMPLE_COUNT_TABLE = {new int[]{0, 576, 1152, 384}, new int[0], new int[]{0, 576, 1152, 384}, new int[]{0, 1152, 1152, 384}};
    private static final int[][] SAMPLES_COEFFS = {new int[]{0, 72, 144, 12}, new int[0], new int[]{0, 72, 144, 12}, new int[]{0, 144, 144, 12}};
    private static final int[] SLOT_SIZES = {0, 1, 1, 4};
    private static final int[] BACKOFF_DELAYS = {1000, 2500, ACRAConstants.DEFAULT_SOCKET_TIMEOUT, 10000, 10000, 15000, 15000, 30000};
    private int lastTimestamp = 0;
    private boolean onPreparedCallbackCalled = false;
    private Handler mainHandler = new Handler(Looper.getMainLooper());
    private boolean paused = true;
    private final Object pauseLock = new Object();
    private boolean released = false;
    private int needSeekTo = -1;
    private boolean loop = false;
    private boolean cacheRequested = false;
    private int downloadOffset = 0;
    private int downloadRetries = 0;
    private BroadcastReceiver receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.media.audio.LowLevelAudioPlayer.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if ("android.net.conn.CONNECTIVITY_CHANGE".equals(intent.getAction()) && !intent.getBooleanExtra("noConnectivity", false)) {
                LowLevelAudioPlayer.this.cancelDelayedRetry();
                LowLevelAudioPlayer.this.downloadMissingRanges();
            }
        }
    };

    static /* synthetic */ int access$1408(LowLevelAudioPlayer x0) {
        int i = x0.downloadRetries;
        x0.downloadRetries = i + 1;
        return i;
    }

    public LowLevelAudioPlayer(String url, int oid, int aid) {
        this.oid = oid;
        this.aid = aid;
        try {
            File dir = new File(Environment.getExternalStorageDirectory(), ".vkontakte/cache/audio/");
            if (!dir.exists()) {
                dir.mkdirs();
            }
            this.buffer = new FileMediaBuffer(new File(dir, oid + "_" + aid));
        } catch (Exception e) {
        }
        this.url = url;
        this.downloaderThread = new Thread(new Downloader(), "LLP_Downloader");
        this.decoderThread = new Thread(new Decoder(), "LLP_Decoder");
        new Thread(new Runnable() { // from class: com.vkontakte.android.media.audio.LowLevelAudioPlayer.2
            @Override // java.lang.Runnable
            public void run() {
                while (!LowLevelAudioPlayer.this.released) {
                    try {
                        if (LowLevelAudioPlayer.this.positionListener != null) {
                            LowLevelAudioPlayer.this.positionListener.onPositionUpdate(LowLevelAudioPlayer.this.needSeekTo == -1 ? LowLevelAudioPlayer.this.lastTimestamp : LowLevelAudioPlayer.this.needSeekTo);
                            if (LowLevelAudioPlayer.this.fileSize > 0) {
                                LowLevelAudioPlayer.this.positionListener.onBufferingUpdate(((double) LowLevelAudioPlayer.this.buffer.getMaxBufferedPosition()) / ((double) LowLevelAudioPlayer.this.fileSize));
                            }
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
        VKApplication.context.registerReceiver(this.receiver, new IntentFilter("android.net.conn.CONNECTIVITY_CHANGE"));
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer
    public void prepareAsync() {
        this.downloaderThread.start();
        this.decoderThread.start();
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer
    public void play() {
        this.paused = false;
        synchronized (this.pauseLock) {
            this.pauseLock.notify();
        }
        if (this.track != null) {
            this.track.play();
        }
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer
    public void pause() {
        this.paused = true;
        if (this.track != null) {
            this.track.pause();
        }
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer
    public boolean isPlaying() {
        return !this.paused;
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer
    public int getPosition() {
        return this.lastTimestamp;
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer
    public int getDuration() {
        return Math.round(this.duration * 1000.0f);
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer
    public void seek(int position) {
        this.needSeekTo = position;
        if (this.onPreparedCallbackCalled) {
            this.decoderThread.interrupt();
        }
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer
    public void release() {
        try {
            VKApplication.context.unregisterReceiver(this.receiver);
        } catch (Exception e) {
        }
        this.released = true;
        try {
            this.requestCanceled = true;
            this.currentRequest.cancel();
        } catch (Exception e2) {
        }
        this.decoderThread.interrupt();
        if (this.track != null) {
            this.track.release();
            this.track = null;
        }
        if (this.codec != null) {
            this.codec.release();
            this.codec = null;
        }
        if (this.buffer != null) {
            this.buffer.release(this.cacheRequested ? false : true);
            this.buffer = null;
        }
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer
    public void requestCache(boolean cache) {
        this.cacheRequested = cache;
        if (cache) {
            AudioFile f = AudioPlayerService.sharedInstance.getCurrentFile();
            f.fileSize = this.fileSize;
            AudioCache.saveFile(true, f);
            downloadMissingRanges();
            return;
        }
        AudioCache.deleteCurrent();
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer
    public void setVolume(float vol) {
        if (this.track != null) {
            try {
                this.track.setStereoVolume(vol, vol);
            } catch (Exception e) {
            }
        }
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer
    public void setLooping(boolean loop) {
        this.loop = loop;
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer
    public boolean isLooping() {
        return this.loop;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void seekNetStream(int offset) throws InterruptedException {
        if (this.currentRequest != null) {
            this.requestCanceled = true;
            this.currentRequest.cancel();
            this.currentRequest = null;
        }
        if (this.downloaderThread != null) {
            this.downloaderThread.join();
        }
        this.downloadOffset = offset;
        Log.i("vk", "Will download from offset " + this.downloadOffset);
        this.downloaderThread = new Thread(new Downloader(), "LLP_Downloader");
        this.downloaderThread.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void downloadMissingRanges() {
        if (this.downloaderThread == null && this.buffer != null && !this.buffer.isFullyLoaded()) {
            ArrayList<MediaBuffer.ByteRange> neededRanges = this.buffer.getNeededRanges();
            MediaBuffer.ByteRange toDownload = null;
            Iterator<MediaBuffer.ByteRange> it2 = neededRanges.iterator();
            while (true) {
                if (!it2.hasNext()) {
                    break;
                }
                MediaBuffer.ByteRange r = it2.next();
                if (r.start >= this.buffer.getReadOffset()) {
                    toDownload = r;
                    break;
                }
            }
            if (toDownload == null && this.cacheRequested) {
                MediaBuffer.ByteRange toDownload2 = neededRanges.get(0);
                toDownload = toDownload2;
            }
            this.downloadOffset = toDownload != null ? toDownload.start : 0;
            this.downloaderThread = new Thread(new Downloader(), "LLP_Downloader");
            this.downloaderThread.start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void retryDownloadDelayed(int delay) {
        if (this.delayedDownload != null) {
            this.mainHandler.removeCallbacks(this.delayedDownload);
        }
        this.delayedDownload = new Runnable() { // from class: com.vkontakte.android.media.audio.LowLevelAudioPlayer.3
            @Override // java.lang.Runnable
            public void run() {
                LowLevelAudioPlayer.this.downloadMissingRanges();
            }
        };
        this.mainHandler.postDelayed(this.delayedDownload, delay);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void cancelDelayedRetry() {
        if (this.delayedDownload != null) {
            this.mainHandler.removeCallbacks(this.delayedDownload);
            this.delayedDownload = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void callErrorCallback(final int code, final int ext) {
        this.mainHandler.post(new Runnable() { // from class: com.vkontakte.android.media.audio.LowLevelAudioPlayer.4
            @Override // java.lang.Runnable
            public void run() {
                LowLevelAudioPlayer.this.errorListener.onError(code, ext);
            }
        });
    }

    private class Downloader implements Runnable {
        private Downloader() {
        }

        @Override // java.lang.Runnable
        public void run() {
            try {
                AudioFile file = AudioPlayerService.sharedInstance.getCurrentFile();
                Request.Builder bldr = new Request.Builder().url(LowLevelAudioPlayer.this.url).header("User-Agent", APIController.USER_AGENT);
                if (LowLevelAudioPlayer.this.downloadOffset != 0) {
                    Log.i("vk", "Downloading from offset " + LowLevelAudioPlayer.this.downloadOffset);
                    int loaded = LowLevelAudioPlayer.this.buffer.getLoadedOffsetAfter(LowLevelAudioPlayer.this.downloadOffset);
                    bldr.header("Range", "bytes=" + LowLevelAudioPlayer.this.downloadOffset + "-" + (loaded == Integer.MAX_VALUE ? "" : Integer.valueOf(loaded)));
                    LowLevelAudioPlayer.this.buffer.setWriteOffset(LowLevelAudioPlayer.this.downloadOffset);
                }
                Request req = bldr.build();
                LowLevelAudioPlayer.this.currentRequest = Global.httpclient.newCall(req);
                Response resp = LowLevelAudioPlayer.this.currentRequest.execute();
                if (resp.code() != 404) {
                    LowLevelAudioPlayer.this.downloadRetries = 0;
                    if (LowLevelAudioPlayer.this.fileSize == 0) {
                        LowLevelAudioPlayer.this.fileSize = (int) resp.body().contentLength();
                        if (LowLevelAudioPlayer.this.buffer instanceof FileMediaBuffer) {
                            LowLevelAudioPlayer.this.buffer.setFileSize(LowLevelAudioPlayer.this.fileSize);
                        }
                    }
                    InputStream in = resp.body().byteStream();
                    byte[] buf = new byte[10240];
                    while (true) {
                        int read = in.read(buf);
                        if (read <= 0) {
                            break;
                        } else {
                            LowLevelAudioPlayer.this.buffer.write(buf, 0, read);
                        }
                    }
                    in.close();
                    resp.body().close();
                    LowLevelAudioPlayer.this.downloaderThread = null;
                    LowLevelAudioPlayer.this.currentRequest = null;
                    if (!LowLevelAudioPlayer.this.buffer.isFullyLoaded()) {
                        LowLevelAudioPlayer.this.downloadMissingRanges();
                        return;
                    } else {
                        if (LowLevelAudioPlayer.this.cacheRequested || LowLevelAudioPlayer.this.oid == Global.uid) {
                            file.fileSize = LowLevelAudioPlayer.this.fileSize;
                            AudioCache.saveFile(true, file);
                            return;
                        }
                        return;
                    }
                }
                resp.body().close();
                new AudioGetById(Arrays.asList(file.oid + "_" + file.aid)).setCallback(new Callback<ArrayList<AudioFile>>() { // from class: com.vkontakte.android.media.audio.LowLevelAudioPlayer.Downloader.1
                    @Override // com.vkontakte.android.api.Callback
                    public void success(ArrayList<AudioFile> result) {
                        LowLevelAudioPlayer.this.downloaderThread = null;
                        if (result.size() != 1) {
                            LowLevelAudioPlayer.this.callErrorCallback(0, 0);
                            return;
                        }
                        LowLevelAudioPlayer.this.url = result.get(0).url;
                        LowLevelAudioPlayer.this.downloadMissingRanges();
                    }

                    @Override // com.vkontakte.android.api.Callback
                    public void fail(APIRequest.ErrorResponse error) {
                        LowLevelAudioPlayer.this.downloaderThread = null;
                        LowLevelAudioPlayer.this.callErrorCallback(0, 0);
                    }
                }).execSync();
            } catch (Exception x) {
                Log.w("vk", x);
                LowLevelAudioPlayer.this.downloaderThread = null;
                if (LowLevelAudioPlayer.this.requestCanceled) {
                    LowLevelAudioPlayer.this.requestCanceled = false;
                    return;
                }
                if (x instanceof IOException) {
                    LowLevelAudioPlayer.this.downloadOffset = LowLevelAudioPlayer.this.buffer.getWriteOffset();
                    if (LowLevelAudioPlayer.this.downloadRetries >= LowLevelAudioPlayer.BACKOFF_DELAYS.length) {
                        LowLevelAudioPlayer.this.callErrorCallback(0, 0);
                        return;
                    } else {
                        LowLevelAudioPlayer.this.retryDownloadDelayed(LowLevelAudioPlayer.BACKOFF_DELAYS[LowLevelAudioPlayer.access$1408(LowLevelAudioPlayer.this)]);
                        return;
                    }
                }
                if (!LowLevelAudioPlayer.this.released && LowLevelAudioPlayer.this.errorListener != null) {
                    LowLevelAudioPlayer.this.callErrorCallback(0, 0);
                }
            }
        }
    }

    private class Decoder implements Runnable {
        private Decoder() {
        }

        /* JADX WARN: Removed duplicated region for block: B:203:0x03d7 A[SYNTHETIC] */
        /* JADX WARN: Removed duplicated region for block: B:205:0x0263 A[SYNTHETIC] */
        @Override // java.lang.Runnable
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public void run() {
            /*
                Method dump skipped, instruction units count: 2224
                To view this dump change 'Code comments level' option to 'DEBUG'
            */
            throw new UnsupportedOperationException("Method not decompiled: com.vkontakte.android.media.audio.LowLevelAudioPlayer.Decoder.run():void");
        }

        private int crc16(byte[] bytes, int offset, int count) {
            int[] table = {0, 49345, 49537, 320, 49921, 960, 640, 49729, 50689, 1728, 1920, 51009, Strings.LOGIN_HEADLINE_TEXT_ID, 50625, 50305, 1088, 52225, 3264, 3456, 52545, 3840, 53185, 52865, 3648, 2560, 51905, 52097, 2880, 51457, 2496, 2176, 51265, 55297, 6336, 6528, 55617, 6912, 56257, 55937, 6720, 7680, 57025, 57217, GamesStatusCodes.STATUS_MILESTONE_CLAIMED_PREVIOUSLY, 56577, 7616, 7296, 56385, 5120, 54465, 54657, 5440, 55041, 6080, 5760, 54849, 53761, 4800, 4992, 54081, 4352, 53697, 53377, 4160, 61441, 12480, 12672, 61761, 13056, 62401, 62081, 12864, 13824, 63169, 63361, 14144, 62721, 13760, 13440, 62529, 15360, 64705, 64897, 15680, 65281, 16320, 16000, 65089, 64001, 15040, 15232, 64321, 14592, 63937, 63617, 14400, 10240, 59585, 59777, 10560, 60161, 11200, 10880, 59969, 60929, 11968, 12160, 61249, 11520, 60865, 60545, 11328, 58369, 9408, 9600, 58689, 9984, 59329, 59009, 9792, 8704, 58049, 58241, 9024, 57601, 8640, 8320, 57409, 40961, 24768, 24960, 41281, 25344, 41921, 41601, 25152, 26112, 42689, 42881, 26432, 42241, 26048, 25728, 42049, 27648, 44225, 44417, 27968, 44801, 28608, 28288, 44609, 43521, 27328, 27520, 43841, 26880, 43457, 43137, 26688, 30720, 47297, 47489, 31040, 47873, 31680, 31360, 47681, 48641, 32448, 32640, 48961, 32000, 48577, 48257, 31808, 46081, 29888, 30080, 46401, 30464, 47041, 46721, 30272, 29184, 45761, 45953, 29504, 45313, 29120, 28800, 45121, 20480, 37057, 37249, 20800, 37633, 21440, 21120, 37441, 38401, 22208, 22400, 38721, 21760, 38337, 38017, 21568, 39937, 23744, 23936, 40257, 24320, 40897, 40577, 24128, 23040, 39617, 39809, 23360, 39169, 22976, 22656, 38977, 34817, 18624, 18816, 35137, 19200, 35777, 35457, 19008, 19968, 36545, 36737, 20288, 36097, 19904, 19584, 35905, 17408, 33985, 34177, 17728, 34561, 18368, 18048, 34369, 33281, 17088, 17280, 33601, 16640, 33217, 32897, 16448};
            int crc = 0;
            for (int i = offset; i < offset + count; i++) {
                crc = (crc >>> 8) ^ table[(bytes[i] ^ crc) & MotionEventCompat.ACTION_MASK];
            }
            return crc;
        }
    }
}

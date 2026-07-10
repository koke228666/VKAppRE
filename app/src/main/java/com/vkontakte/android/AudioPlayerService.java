package com.vkontakte.android;

import android.annotation.TargetApi;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.appwidget.AppWidgetManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.media.AudioManager;
import android.media.RemoteControlClient;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Parcelable;
import android.os.StatFs;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.widget.RemoteViews;
import android.widget.Toast;
import com.facebook.android.Facebook;
import com.google.android.gms.drive.DriveFile;
import com.google.android.gms.wallet.WalletConstants;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.audio.AudioSetBroadcast;
import com.vkontakte.android.cache.AlbumArtRetriever;
import com.vkontakte.android.cache.AudioCache;
import com.vkontakte.android.data.Analytics;
import com.vkontakte.android.media.audio.AudioPlayer;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.Vector;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class AudioPlayerService extends Service implements AudioPlayer.PositionListener, AudioPlayer.CompletionListener, AudioPlayer.ErrorListener {
    public static final int ACTION_NEW_FILE = 1;
    public static final int ACTION_NEW_PLAYLIST = 2;
    public static final int ACTION_NEXT_TRACK = 5;
    public static final int ACTION_PAUSE_IF_PLAYING = 7;
    public static final int ACTION_PLAY_IF_PAUSED = 8;
    public static final int ACTION_PLAY_PAUSE = 3;
    public static final int ACTION_PREV_TRACK = 6;
    public static final String ACTION_SERVICE_STOPPING = "com.vkontakte.android.SERVICE_STOPPING";
    public static final int ACTION_SHOW_PLAYER = 4;
    public static final int ACTION_STOP_SERVICE = 11;
    public static final int ACTION_TOGGLE_REPEAT = 9;
    public static final int ACTION_TOGGLE_SHUFFLE = 10;
    public static final String ACTION_UPDATE_AUDIO_LISTS = "com.vkontakte.android.UPDATE_AUDIO_LISTS";
    public static final String ACTION_UPDATE_PLAYING = "com.vkontakte.android.PLAYER_PLAYING";
    public static final String B_ACTION_PLAYER_CONTROL = "com.vkontakte.android.PLAYER_CONTROL";
    private static final int ID_NOTIFICATION = 300;
    private static final long MIN_SPACE_TO_CACHE = 52428800;
    private static final long PLAYER_RELEASE_DELAY = 60000;
    private static final long SERVICE_STOP_DELAY = 1800000;
    public static final int STATE_INITING = 3;
    public static final int STATE_PAUSED = 2;
    public static final int STATE_PLAYING = 1;
    public static final int STATE_STOPPED = 0;
    private static AudioCache.Proxy cacheProxy;
    public static ArrayList<AudioFile> listToPlay;
    private static PendingIntent notificationContentIntent;
    public static AudioPlayerService sharedInstance;
    private final AudioManager.OnAudioFocusChangeListener audioFocusListener;
    private boolean error;
    private NotificationManager nm;
    private Notification notification;
    private PlayerCallback playerCallback;
    private Timer playerStopTimer;
    private BroadcastReceiver receiver;
    private String referer;
    private RemoteControlClient remoteControlClient;
    private Timer serviceStopTimer;
    private boolean useCustomNotification;
    private WifiManager.WifiLock wifiLock;
    private static ArrayList<AttachViewCallback> attachCallbacks = new ArrayList<>();
    private static ArrayList<ProgressCallback> progressCallbacks = new ArrayList<>();
    private static boolean pauseAfterInit = false;
    private AudioPlayer player = null;
    private Timer timer = null;
    private double nBuffered = 0.0d;
    private AudioFile currentFile = null;
    private ArrayList<AudioFile> currentPlaylist = new ArrayList<>();
    private ArrayList<AudioFile> randomPlaylist = new ArrayList<>();
    private int playlistPosition = -1;
    public boolean initing = false;
    private Vector<AudioAttachView> attachViews = new Vector<>();
    private boolean loop = false;
    private boolean random = false;
    private boolean cacheCurrent = false;
    private boolean pausedBySystem = false;
    private int errorRetries = 5;
    private int statusUserID = 0;
    private boolean cancelReleaseWifiLock = false;
    private TelephonyManager telManager = null;
    private boolean pausedByCall = false;
    private CallStateReceiver callStateReceiver = new CallStateReceiver();
    private boolean buggyPlayer = false;
    private boolean headsetPlugState = false;
    private boolean haveAudioFocus = false;
    private int needSeekTo = 0;
    private boolean startAfterCall = true;

    public interface AttachViewCallback {
        void onPlayStateChanged(int i, int i2, int i3);
    }

    public interface PlayerCallback {
        void displayInfo(AudioFile audioFile);

        void setBuffered(int i);

        void setNumber(int i, int i2);

        void setPlaying(boolean z);

        void setPosition(int i, long j);
    }

    public interface ProgressCallback {
        void onBufferProgressChanged(int i, int i2, int i3);

        void onPlayProgressChanged(int i, int i2, int i3);
    }

    public AudioPlayerService() {
        this.useCustomNotification = Build.VERSION.SDK_INT >= 14;
        this.error = false;
        this.referer = "";
        this.receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.AudioPlayerService.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                if (AudioPlayerService.B_ACTION_PLAYER_CONTROL.equals(intent.getAction())) {
                    int act = intent.getIntExtra("action", -1);
                    Log.d("vk", "action=" + act);
                    switch (act) {
                        case 1:
                            AudioPlayerService.this.currentPlaylist = null;
                            AudioPlayerService.this.statusUserID = intent.getIntExtra("act_uid", 0);
                            AudioPlayerService.this.playNewFile((AudioFile) intent.getParcelableExtra("file"));
                            AudioPlayerService.this.referer = intent.getStringExtra("referer");
                            break;
                        case 2:
                            Parcelable[] pa = intent.getParcelableArrayExtra("list");
                            AudioFile[] af = new AudioFile[pa.length];
                            System.arraycopy(pa, 0, af, 0, pa.length);
                            AudioPlayerService.this.statusUserID = intent.getIntExtra("act_uid", 0);
                            AudioPlayerService.this.playNewPlaylist(af, intent.getIntExtra("position", 0));
                            AudioPlayerService.this.referer = intent.getStringExtra("referer");
                            break;
                        case 3:
                            AudioPlayerService.this.togglePlayPause();
                            break;
                        case 4:
                            AudioPlayerService.this.showPlayer(!intent.hasExtra("no_anim"), intent.hasExtra("from_notify"));
                            break;
                        case 5:
                            AudioPlayerService.this.nextTrack();
                            break;
                        case 6:
                            AudioPlayerService.this.prevTrack();
                            break;
                        case 7:
                            if (AudioPlayerService.this.isPlaying()) {
                                AudioPlayerService.this.pausedBySystem = true;
                                AudioPlayerService.this.togglePlayPause();
                            }
                            break;
                        case 8:
                            if (!AudioPlayerService.this.isPlaying() && AudioPlayerService.this.pausedBySystem) {
                                AudioPlayerService.this.togglePlayPause();
                            }
                            break;
                        case 9:
                            AudioPlayerService.this.setLoop(!AudioPlayerService.this.isLoop());
                            break;
                        case 10:
                            AudioPlayerService.this.setRandom(!AudioPlayerService.this.isRandom());
                            break;
                        case 11:
                            AudioPlayerService.this.stopSelf();
                            break;
                    }
                }
                if ("android.intent.action.HEADSET_PLUG".equals(intent.getAction())) {
                    boolean newPlugState = intent.getIntExtra("state", 0) == 1;
                    AudioPlayerService.this.processHeadsetPlugState(newPlugState);
                }
                if ("android.media.AUDIO_BECOMING_NOISY".equals(intent.getAction())) {
                    AudioPlayerService.this.processHeadsetPlugState(false);
                }
                if (AudioCache.ACTION_ALBUM_ART_AVAILABLE.equals(intent.getAction())) {
                    int aid = intent.getIntExtra(Facebook.ATTRIBUTION_ID_COLUMN_NAME, 0);
                    int oid = intent.getIntExtra("oid", 0);
                    Log.d("vk", "PS Cover available: " + aid + "_" + oid);
                    if (AudioPlayerService.this.currentFile != null && AudioPlayerService.this.currentFile.aid == aid && AudioPlayerService.this.currentFile.oid == oid) {
                        AudioPlayerService.this.getCoverForWidgets();
                        AudioPlayerService.this.updateNotification();
                    }
                }
            }
        };
        this.audioFocusListener = new AudioManager.OnAudioFocusChangeListener() { // from class: com.vkontakte.android.AudioPlayerService.2
            @Override // android.media.AudioManager.OnAudioFocusChangeListener
            public void onAudioFocusChange(int focusChange) {
                if (focusChange == 1) {
                    Log.d("vk", "AUDIOFOCUS_GAIN, paused by system=" + AudioPlayerService.this.pausedBySystem + ", paused by call=" + AudioPlayerService.this.pausedByCall);
                    if (AudioPlayerService.this.startAfterCall && AudioPlayerService.this.player != null && !AudioPlayerService.this.haveAudioFocus) {
                        if (!AudioPlayerService.this.isPlaying()) {
                            if (AudioPlayerService.this.pausedBySystem) {
                                AudioPlayerService.this.pausedBySystem = false;
                                AudioPlayerService.this.togglePlayPause();
                            }
                        } else {
                            AudioPlayerService.this.fadeIn(0.2f);
                        }
                    }
                    AudioPlayerService.this.startAfterCall = true;
                    AudioPlayerService.this.haveAudioFocus = true;
                }
                if (focusChange == -1) {
                    Log.d("vk", "AUDIOFOCUS_LOSS");
                    if (AudioPlayerService.this.player != null && AudioPlayerService.this.haveAudioFocus) {
                        try {
                            if (AudioPlayerService.this.player.isPlaying()) {
                                AudioPlayerService.this.togglePlayPause();
                                AudioPlayerService.this.pausedBySystem = true;
                            }
                        } catch (Exception e) {
                        }
                    }
                    AudioPlayerService.this.haveAudioFocus = false;
                }
                if (focusChange == -2) {
                    Log.d("vk", "AUDIOFOCUS_LOSS_TRANSIENT");
                    if (AudioPlayerService.this.player != null) {
                        try {
                            if (AudioPlayerService.this.player.isPlaying()) {
                                AudioPlayerService.this.pausedBySystem = true;
                                AudioPlayerService.this.togglePlayPause();
                            }
                        } catch (Exception e2) {
                        }
                    }
                    AudioPlayerService.this.haveAudioFocus = false;
                }
                if (focusChange == -3) {
                    Log.d("vk", "AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK");
                    if (AudioPlayerService.this.player != null) {
                        try {
                            if (AudioPlayerService.this.player.isPlaying()) {
                                AudioPlayerService.this.fadeOut(0.2f);
                            }
                        } catch (Exception e3) {
                        }
                    }
                    AudioPlayerService.this.haveAudioFocus = false;
                }
            }
        };
    }

    public static void addAttachViewCallback(AttachViewCallback c) {
        attachCallbacks.add(c);
    }

    public static void removeAttachViewCallback(AttachViewCallback c) {
        attachCallbacks.remove(c);
    }

    public static void addProgressCallback(ProgressCallback c) {
        progressCallbacks.add(c);
    }

    public static void removeProgressCallback(ProgressCallback c) {
        progressCallbacks.remove(c);
    }

    @Override // android.app.Service
    public IBinder onBind(Intent arg0) {
        return null;
    }

    @Override // android.app.Service
    public void onCreate() {
        sharedInstance = this;
        this.nm = (NotificationManager) getSystemService("notification");
        this.notification = new Notification(R.drawable.ic_stat_notify_play, null, 0L);
        this.notification.flags |= 34;
        Intent intent = new Intent(this, getClass());
        intent.putExtra("action", 4);
        intent.putExtra("from_notify", true);
        PendingIntent pintent = PendingIntent.getService(this, 0, intent, DriveFile.MODE_READ_ONLY);
        notificationContentIntent = pintent;
        this.notification.contentIntent = pintent;
        if (Build.VERSION.SDK_INT >= 16) {
            this.notification.priority = 2;
        }
        if (Build.VERSION.SDK_INT >= 21) {
            this.notification.visibility = 1;
        }
        if (cacheProxy != null) {
            cacheProxy.stop();
        }
        cacheProxy = new AudioCache.Proxy(getApplicationContext());
        cacheProxy.start();
        if (this.wifiLock == null) {
            WifiManager mgr = (WifiManager) getSystemService("wifi");
            this.wifiLock = mgr.createWifiLock("vk_audio_streaming_player");
        }
        if (this.telManager == null) {
            this.telManager = (TelephonyManager) getSystemService("phone");
            this.telManager.listen(this.callStateReceiver, 32);
        }
        try {
            this.buggyPlayer = new File("/system/lib/libCedarX.so").exists();
            if (this.buggyPlayer) {
                Log.w("vk", "Found CedarX, enabling workaround!");
            }
        } catch (Throwable th) {
        }
    }

    @Override // android.app.Service
    public void onStart(Intent intent, int startId) {
        onStartCommand(intent, 0, startId);
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int flags, int startId) {
        int act = intent.getIntExtra("action", -1);
        switch (act) {
            case 1:
                this.currentPlaylist = null;
                this.statusUserID = intent.getIntExtra("act_uid", 0);
                this.currentPlaylist = new ArrayList<>();
                this.currentPlaylist.add((AudioFile) intent.getParcelableExtra("file"));
                playNewFile((AudioFile) intent.getParcelableExtra("file"));
                this.referer = intent.getStringExtra("referer");
                break;
            case 2:
                if (intent.hasExtra("list_al")) {
                    ArrayList<AudioFile> files = intent.getParcelableArrayListExtra("list_al");
                    if (files.size() == 0) {
                        playNewPlaylist((AudioFile[]) listToPlay.toArray(new AudioFile[0]), intent.getIntExtra("position", 0));
                    } else {
                        playNewPlaylist((AudioFile[]) files.toArray(new AudioFile[0]), intent.getIntExtra("position", 0));
                    }
                } else {
                    Parcelable[] pa = intent.getParcelableArrayExtra("list");
                    this.statusUserID = intent.getIntExtra("act_uid", 0);
                    if (pa.length != 0) {
                        AudioFile[] af = new AudioFile[pa.length];
                        System.arraycopy(pa, 0, af, 0, pa.length);
                        playNewPlaylist(af, intent.getIntExtra("position", 0));
                    }
                }
                this.referer = intent.getStringExtra("referer");
                break;
            case 3:
                togglePlayPause(intent.hasExtra("from_notify") ? false : true);
                break;
            case 4:
                showPlayer(intent.hasExtra("no_anim") ? false : true, intent.hasExtra("from_notify"));
                break;
            case 5:
                nextTrack();
                break;
            case 6:
                prevTrack();
                break;
            case 9:
                setLoop(isLoop() ? false : true);
                break;
            case 10:
                setRandom(isRandom() ? false : true);
                break;
            case 11:
                stopSelf();
                break;
        }
        IntentFilter filter = new IntentFilter();
        filter.addAction(B_ACTION_PLAYER_CONTROL);
        filter.addAction("android.intent.action.HEADSET_PLUG");
        filter.addAction(AudioCache.ACTION_ALBUM_ART_AVAILABLE);
        filter.addAction("android.media.ACTION_SCO_AUDIO_STATE_UPDATED");
        filter.addAction("android.media.AUDIO_BECOMING_NOISY");
        registerReceiver(this.receiver, filter);
        return 2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void processHeadsetPlugState(boolean newPlugState) {
        if (!newPlugState && this.headsetPlugState) {
            if (isPlaying()) {
                togglePlayPause();
            } else if (this.pausedByCall) {
                this.startAfterCall = false;
            }
        }
        this.headsetPlugState = newPlugState;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void playNewFile(final AudioFile f) {
        this.needSeekTo = 0;
        Log.d("vk", "New file " + f);
        if (f != null) {
            if (this.currentFile != null) {
                AudioCache.endPlayback(this.currentFile.oid, this.currentFile.aid, this.currentFile.oldOid, this.currentFile.oldAid);
                broadcastPlayStateChanged(false);
            }
            this.currentFile = f;
            registerRemoteControl();
            broadcastPlayStateChanged(false);
            Thread t = new Thread(new Runnable() { // from class: com.vkontakte.android.AudioPlayerService.3
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        Thread.sleep(2000L);
                    } catch (Exception e) {
                    }
                    if (AudioPlayerService.this.currentFile != null && f.oid == AudioPlayerService.this.currentFile.oid && f.aid == AudioPlayerService.this.currentFile.aid) {
                        AudioPlayerService.this.updateBroadcast();
                        try {
                            Thread.sleep(8000L);
                        } catch (Exception e2) {
                        }
                        if (AudioPlayerService.this.currentFile != null && f.oid == AudioPlayerService.this.currentFile.oid && f.aid == AudioPlayerService.this.currentFile.aid) {
                            Analytics.track("audio_play").addParam("audio_id", f.oid + "_" + f.aid).addParam("source", AudioPlayerService.this.referer).sendNow();
                        }
                    }
                }
            });
            t.setPriority(1);
            t.start();
            this.attachViews.clear();
            if (this.playerCallback != null) {
                this.playerCallback.setPosition(0, 0L);
                this.playerCallback.setBuffered(0);
                this.playerCallback.displayInfo(f);
                if (this.currentPlaylist != null) {
                    this.playerCallback.setNumber(this.playlistPosition + 1, this.currentPlaylist.size());
                }
            }
            this.initing = true;
            updateNotification();
            for (AttachViewCallback c : attachCallbacks) {
                c.onPlayStateChanged(this.currentFile.oid, this.currentFile.aid, 3);
            }
            new Thread(new Runnable() { // from class: com.vkontakte.android.AudioPlayerService.4
                @Override // java.lang.Runnable
                public void run() {
                    boolean unused = AudioPlayerService.pauseAfterInit = false;
                    if (AudioPlayerService.this.currentFile.url != null || AudioCache.isCached(AudioPlayerService.this.currentFile.oid, AudioPlayerService.this.currentFile.aid)) {
                        AudioPlayerService.this.doStartPlayer();
                    } else {
                        new APIRequest("execute").param("code", "return API.audio.getById({\"audios\":\"" + AudioPlayerService.this.currentFile.oid + "_" + AudioPlayerService.this.currentFile.aid + "\"})[0].url;").setCallback(new Callback<JSONObject>() { // from class: com.vkontakte.android.AudioPlayerService.4.1
                            @Override // com.vkontakte.android.api.Callback
                            public void success(JSONObject result) {
                                try {
                                    AudioPlayerService.this.currentFile.url = result.getString("response");
                                    AudioPlayerService.this.doStartPlayer();
                                } catch (Exception e) {
                                }
                            }

                            @Override // com.vkontakte.android.api.Callback
                            public void fail(APIRequest.ErrorResponse error) {
                                Log.w("vk", "error getting file url " + error);
                                AudioPlayerService.this.onError(1, -1004);
                            }
                        }).execSync();
                    }
                }
            }).start();
            updateWidgets();
        }
    }

    public static boolean isEnoughSpaceToCache() {
        return getExternalFreeSpace() > MIN_SPACE_TO_CACHE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doStartPlayer() {
        if (this.player != null) {
            this.player.release();
            this.player = null;
        }
        synchronized (this) {
            try {
                if (this.player != null) {
                    this.player.release();
                }
                Log.d("vk", "player starting");
                this.initing = true;
                this.nBuffered = 0.0d;
                this.error = false;
                if (AudioCache.isCached(this.currentFile.oid, this.currentFile.aid)) {
                    AudioCache.checkFileSize(this.currentFile.url, this.currentFile.oid, this.currentFile.aid);
                }
                this.player = AudioPlayer.getInstance(this.currentFile.oid, this.currentFile.aid, this.currentFile.url);
                this.player.setPositionListener(this);
                this.player.setCompletionListener(this);
                this.player.setErrorListener(this);
                Log.d("vk", "player preparing");
                this.player.setPreparedListener(new AudioPlayer.PreparedListener() { // from class: com.vkontakte.android.AudioPlayerService.5
                    @Override // com.vkontakte.android.media.audio.AudioPlayer.PreparedListener
                    public void onPrepared() {
                        try {
                            if (AudioPlayerService.this.needSeekTo != 0) {
                                AudioPlayerService.this.player.seek(AudioPlayerService.this.needSeekTo);
                                AudioPlayerService.this.needSeekTo = 0;
                            }
                            AudioPlayerService.this.player.setLooping(AudioPlayerService.this.loop);
                            if (!AudioPlayerService.pauseAfterInit) {
                                AudioPlayerService.this.player.play();
                            }
                            if (AudioPlayerService.this.playerCallback != null) {
                                AudioPlayerService.this.errorRetries = 5;
                                try {
                                    AudioPlayerService.this.playerCallback.displayInfo(AudioPlayerService.this.currentFile);
                                    AudioPlayerService.this.playerCallback.setPlaying(AudioPlayerService.this.player.isPlaying());
                                } catch (Exception e) {
                                }
                            }
                            AudioPlayerService.this.initing = false;
                            Log.d("vk", "player started");
                            if (AudioPlayerService.this.playerStopTimer != null) {
                                try {
                                    AudioPlayerService.this.playerStopTimer.cancel();
                                } catch (Exception e2) {
                                }
                            }
                            AudioPlayerService.this.playerStopTimer = null;
                            if (AudioPlayerService.this.serviceStopTimer != null) {
                                try {
                                    AudioPlayerService.this.serviceStopTimer.cancel();
                                } catch (Exception e3) {
                                }
                            }
                            AudioPlayerService.this.serviceStopTimer = null;
                            if (!AudioPlayerService.pauseAfterInit) {
                                AudioPlayerService.this.broadcastPlayStateChanged(true);
                            }
                            boolean unused = AudioPlayerService.pauseAfterInit = false;
                        } catch (Exception e4) {
                        }
                    }
                });
                this.player.prepareAsync();
            } catch (Exception x) {
                Log.w("vk", x);
                if (x instanceof IOException) {
                    onError(0, 0);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void playNewPlaylist(AudioFile[] files, int startPos) {
        this.currentPlaylist.clear();
        this.currentPlaylist.addAll(Arrays.asList(files));
        if (this.random) {
            this.randomPlaylist.clear();
            this.randomPlaylist.addAll(this.currentPlaylist);
            Collections.shuffle(this.randomPlaylist);
        }
        this.playlistPosition = startPos;
        playNewFile(files[startPos]);
    }

    public void togglePlayPause() {
        togglePlayPause(true);
    }

    public void togglePlayPause(boolean cancelNotify) {
        if (this.currentFile != null) {
            if (this.currentFile.url == null && !isPlaying() && !AudioCache.isCached(this.currentFile.oid, this.currentFile.aid)) {
                playNewFile(this.currentFile);
                return;
            }
            if (this.initing) {
                pauseAfterInit = !pauseAfterInit;
                broadcastPlayStateChanged(!pauseAfterInit);
                if (this.playerCallback != null) {
                    this.playerCallback.setPlaying(pauseAfterInit ? false : true);
                }
                updateWidgets();
                return;
            }
            if (this.player == null) {
                if (this.serviceStopTimer != null) {
                    try {
                        this.serviceStopTimer.cancel();
                    } catch (Exception e) {
                    }
                }
                this.serviceStopTimer = null;
                doStartPlayer();
                updateNotification();
                return;
            }
            try {
                if (this.player.isPlaying()) {
                    this.player.pause();
                    this.needSeekTo = this.player.getPosition();
                    if (cancelNotify) {
                        stopForeground(true);
                    } else {
                        updateNotification();
                    }
                    if (this.playerStopTimer != null) {
                        try {
                            this.playerStopTimer.cancel();
                        } catch (Exception e2) {
                        }
                    }
                    this.playerStopTimer = new Timer();
                    this.playerStopTimer.schedule(new ReleasePlayerRunnable(), PLAYER_RELEASE_DELAY);
                    if (this.serviceStopTimer != null) {
                        try {
                            this.serviceStopTimer.cancel();
                        } catch (Exception e3) {
                        }
                    }
                    this.serviceStopTimer = new Timer();
                    this.serviceStopTimer.schedule(new StopServiceRunnable(), SERVICE_STOP_DELAY);
                    broadcastPlayStateChanged(false);
                } else {
                    if (this.playerStopTimer != null) {
                        try {
                            this.playerStopTimer.cancel();
                        } catch (Exception e4) {
                        }
                    }
                    this.playerStopTimer = null;
                    if (this.serviceStopTimer != null) {
                        try {
                            this.serviceStopTimer.cancel();
                        } catch (Exception e5) {
                        }
                    }
                    this.serviceStopTimer = null;
                    this.pausedBySystem = false;
                    this.player.play();
                    updateNotification();
                    broadcastPlayStateChanged(true);
                    if (!this.haveAudioFocus) {
                        registerRemoteControl();
                    }
                }
                if (this.playerCallback != null) {
                    this.playerCallback.setPlaying(this.player.isPlaying());
                }
                updateWidgets();
            } catch (Exception e6) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void broadcastPlayStateChanged(boolean state) {
        if (this.currentFile != null) {
            Log.i("vk", "Broadcast play state " + state);
            Intent intent2 = new Intent(ACTION_UPDATE_AUDIO_LISTS);
            sendBroadcast(intent2);
            if (this.remoteControlClient != null) {
                if (Build.VERSION.SDK_INT >= 18) {
                    long ppos = 0;
                    try {
                        if (this.player != null) {
                            ppos = this.player.getPosition();
                        }
                    } catch (Exception e) {
                    }
                    this.remoteControlClient.setPlaybackState(state ? 3 : 2, ppos, 1.0f);
                } else {
                    this.remoteControlClient.setPlaybackState(state ? 3 : 2);
                }
            }
            for (AttachViewCallback c : attachCallbacks) {
                c.onPlayStateChanged(this.currentFile.oid, this.currentFile.aid, state ? 1 : 2);
            }
            try {
                if (state) {
                    if (!this.wifiLock.isHeld()) {
                        this.wifiLock.acquire();
                    } else {
                        this.cancelReleaseWifiLock = true;
                    }
                    Log.d("vk", "acquired wifi lock");
                    return;
                }
                new Thread(new Runnable() { // from class: com.vkontakte.android.AudioPlayerService.6
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            Thread.sleep(5000L);
                        } catch (Exception e2) {
                        }
                        if (AudioPlayerService.this.cancelReleaseWifiLock) {
                            AudioPlayerService.this.cancelReleaseWifiLock = false;
                            return;
                        }
                        try {
                            if (AudioPlayerService.this.wifiLock.isHeld()) {
                                AudioPlayerService.this.wifiLock.release();
                            }
                            Log.d("vk", "released wifi lock");
                        } catch (Exception e3) {
                        }
                    }
                }).start();
            } catch (Exception e2) {
            }
        }
    }

    public AudioFile getCurrentFile() {
        return this.currentFile;
    }

    public void saveCurrent() {
        this.player.requestCache(true);
    }

    public boolean isPlaying() {
        if (this.error) {
            return false;
        }
        if (this.player == null) {
            return this.initing && !pauseAfterInit;
        }
        try {
            if (!this.initing) {
                if (!this.player.isPlaying()) {
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            return this.initing;
        }
    }

    public void registerPlayerView(PlayerCallback a) {
        this.playerCallback = a;
        if (this.currentFile != null && a != null) {
            a.displayInfo(this.currentFile);
            a.setBuffered((int) Math.round(this.nBuffered * 1000.0d));
            a.setPlaying(isPlaying());
            if (this.currentPlaylist != null) {
                a.setNumber(this.playlistPosition + 1, this.currentPlaylist.size());
            }
        }
    }

    public void unregisterPlayerView(PlayerCallback a) {
        if (this.playerCallback != null && this.playerCallback.equals(a)) {
            this.playerCallback = null;
        }
    }

    public void seek(int p) {
        if (this.player != null) {
            try {
                this.player.seek((int) ((this.player.getDuration() / 1000.0f) * p));
            } catch (Exception e) {
            }
        }
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer.PositionListener
    public void onBufferingUpdate(double percent) {
        this.nBuffered = percent;
        if (this.playerCallback != null) {
            this.playerCallback.setBuffered((int) Math.round(percent * 1000.0d));
        }
        if (this.currentFile != null) {
            for (ProgressCallback pc : progressCallbacks) {
                pc.onBufferProgressChanged(this.currentFile.oid, this.currentFile.aid, (int) Math.round(percent * 1000.0d));
            }
        }
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer.PositionListener
    public void onPositionUpdate(int position) {
        float p = (float) position / (float) this.player.getDuration();
        if (this.playerCallback != null && this.playerCallback != null) {
            this.playerCallback.setPosition((int) (p * 1000.0f), position);
        }
        try {
            if (this.currentFile != null) {
                for (ProgressCallback pc : progressCallbacks) {
                    pc.onPlayProgressChanged(this.currentFile.oid, this.currentFile.aid, (int) (p * 1000.0f));
                }
            }
        } catch (ConcurrentModificationException e) {
        }
    }

    public void nextTrack() {
        if (this.currentPlaylist != null) {
            if (this.currentPlaylist.size() <= 1) {
                stopForeground(true);
                return;
            }
            if (this.statusUserID == 0) {
                this.playlistPosition++;
                if (this.playlistPosition >= this.currentPlaylist.size()) {
                    this.playlistPosition = 0;
                }
                playNewFile(this.random ? this.randomPlaylist.get(this.playlistPosition) : this.currentPlaylist.get(this.playlistPosition));
                return;
            }
            new APIRequest("status.get").param("user_id", this.statusUserID).setCallback(new Callback<JSONObject>() { // from class: com.vkontakte.android.AudioPlayerService.7
                @Override // com.vkontakte.android.api.Callback
                public void success(JSONObject r) {
                    try {
                        JSONObject audio = r.getJSONObject("response").optJSONObject("audio");
                        if (audio != null) {
                            AudioFile f = new AudioFile(audio);
                            AudioPlayerService.this.currentPlaylist.add(f);
                            AudioPlayerService.this.playNewFile((AudioFile) AudioPlayerService.this.currentPlaylist.get(AudioPlayerService.this.playlistPosition));
                        }
                    } catch (Exception x) {
                        Log.w("vk", x);
                    }
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse error) {
                }
            }).exec();
        }
    }

    public void prevTrack() {
        if (this.currentPlaylist != null && this.currentPlaylist.size() > 1) {
            this.playlistPosition--;
            if (this.playlistPosition < 0) {
                this.playlistPosition = this.currentPlaylist.size() - 1;
            }
            playNewFile((this.random && this.statusUserID == 0) ? this.randomPlaylist.get(this.playlistPosition) : this.currentPlaylist.get(this.playlistPosition));
        }
    }

    public void jumpToTrack(int pos) {
        if (this.currentPlaylist != null) {
            this.playlistPosition = pos;
            if (this.playlistPosition < 0) {
                this.playlistPosition = this.currentPlaylist.size() - 1;
            }
            playNewFile((this.random && this.statusUserID == 0) ? this.randomPlaylist.get(this.playlistPosition) : this.currentPlaylist.get(this.playlistPosition));
        }
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer.CompletionListener
    public void onEndOfStream() {
        for (AudioAttachView av : this.attachViews) {
            av.setPlaying(false);
        }
        broadcastPlayStateChanged(false);
        if (this.currentPlaylist != null) {
            if (this.errorRetries > 0) {
                nextTrack();
            }
            if (this.errorRetries <= 0) {
                this.errorRetries = 5;
                return;
            }
            return;
        }
        stopForeground(true);
        if (this.playerCallback != null) {
            this.playerCallback.setPlaying(false);
            this.playerCallback.setPosition(0, 0L);
            this.playerCallback.setBuffered(0);
        }
    }

    public void showPlayer(boolean animate, boolean fromNotification) {
        if (this.playerCallback == null) {
            Intent intent = new Intent(getApplicationContext(), (Class<?>) AudioPlayerActivity.class);
            intent.addFlags(1484783616);
            intent.putExtra("class", "AudioPlayerFragment");
            intent.putExtra("args", new Bundle());
            intent.putExtra("overlaybar", true);
            startActivity(intent);
        }
    }

    public boolean isViewShown() {
        return this.playerCallback != null;
    }

    public int getOid() {
        if (this.currentFile != null) {
            return this.currentFile.oid;
        }
        return -1;
    }

    public int getAid() {
        if (this.currentFile != null) {
            return this.currentFile.aid;
        }
        return -1;
    }

    public void addAttachView(AudioAttachView v) {
        this.attachViews.add(v);
        v.setPlaying(isPlaying());
    }

    public void removeAttachView(AudioAttachView v) {
        this.attachViews.remove(v);
    }

    @Override // com.vkontakte.android.media.audio.AudioPlayer.ErrorListener
    public boolean onError(int what, int extra) {
        Log.e("vk", "MediaPlayer error: " + what + ", " + extra);
        this.error = true;
        this.initing = false;
        if (what != -38 && AudioCache.isCached(this.currentFile.oid, this.currentFile.aid)) {
            AudioCache.deleteCurrent();
            AudioCache.endPlayback(this.currentFile.oid, this.currentFile.aid, this.currentFile.oldOid, this.currentFile.oldAid);
            playNewFile(this.currentFile);
            return true;
        }
        if (what == 1 && extra == -1004 && !this.currentFile.retried) {
            Log.d("vk", "404 not found");
            Toast.makeText(getApplicationContext(), R.string.audio_play_error, 0).show();
            try {
                if (this.playerStopTimer != null) {
                    this.playerStopTimer.cancel();
                    this.playerStopTimer = null;
                }
                this.player.release();
                this.player = null;
            } catch (Exception x) {
                Log.w("vk", x);
            }
            broadcastPlayStateChanged(false);
            stopForeground(true);
            return true;
        }
        if (what == -38) {
            return true;
        }
        new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: com.vkontakte.android.AudioPlayerService.8
            @Override // java.lang.Runnable
            public void run() {
                Toast.makeText(AudioPlayerService.this.getApplicationContext(), R.string.audio_play_error, 0).show();
            }
        });
        this.errorRetries--;
        return false;
    }

    public void registerRemoteControl() {
        AudioManager am = (AudioManager) getSystemService("audio");
        try {
            am.registerMediaButtonEventReceiver(new ComponentName(this, (Class<?>) MediaButtonReceiver.class));
            Intent mediaButtonIntent = new Intent("android.intent.action.MEDIA_BUTTON");
            mediaButtonIntent.setComponent(new ComponentName(this, (Class<?>) MediaButtonReceiver.class));
            PendingIntent mediaPendingIntent = PendingIntent.getBroadcast(getApplicationContext(), 0, mediaButtonIntent, 0);
            if (!this.haveAudioFocus) {
                Log.d("vk", "Request audio focus. " + this.haveAudioFocus);
                am.requestAudioFocus(this.audioFocusListener, 3, 1);
            }
            if (Build.VERSION.SDK_INT >= 14) {
                this.remoteControlClient = new RemoteControlClient(mediaPendingIntent);
                am.registerRemoteControlClient(this.remoteControlClient);
                this.remoteControlClient.setPlaybackState(3);
                this.remoteControlClient.setTransportControlFlags(WalletConstants.ERROR_CODE_MERCHANT_ACCOUNT_ERROR);
                this.remoteControlClient.editMetadata(true).putString(2, this.currentFile.artist).putString(13, this.currentFile.artist).putString(7, this.currentFile.title).putBitmap(100, (Bitmap) null).putLong(9, ((long) this.currentFile.duration) * 1000).apply();
                if (Build.VERSION.SDK_INT >= 18) {
                    this.remoteControlClient.setOnGetPlaybackPositionListener(new RemoteControlClient.OnGetPlaybackPositionListener() { // from class: com.vkontakte.android.AudioPlayerService.9
                        @Override // android.media.RemoteControlClient.OnGetPlaybackPositionListener
                        public long onGetPlaybackPosition() {
                            if (AudioPlayerService.this.player != null) {
                                try {
                                    int p = AudioPlayerService.this.player.getPosition();
                                    return p;
                                } catch (Exception e) {
                                }
                            }
                            return 0L;
                        }
                    });
                    this.remoteControlClient.setPlaybackPositionUpdateListener(new RemoteControlClient.OnPlaybackPositionUpdateListener() { // from class: com.vkontakte.android.AudioPlayerService.10
                        @Override // android.media.RemoteControlClient.OnPlaybackPositionUpdateListener
                        @TargetApi(18)
                        public void onPlaybackPositionUpdate(long newPositionMs) {
                            if (AudioPlayerService.this.player != null) {
                                try {
                                    AudioPlayerService.this.player.seek((int) newPositionMs);
                                    long ppos = AudioPlayerService.this.player.getPosition();
                                    AudioPlayerService.this.remoteControlClient.setPlaybackState(AudioPlayerService.this.player.isPlaying() ? 3 : 2, ppos, 1.0f);
                                } catch (Exception e) {
                                }
                            }
                        }
                    });
                }
            }
            getCoverForWidgets();
            Log.d("vk", "registered...");
        } catch (Exception x) {
            Log.w("vk", x);
        }
    }

    private void updateRemoteControl(Bitmap cover) {
    }

    public void setVolume(float vol) {
        if (this.player != null) {
            this.player.setVolume(vol);
        }
    }

    public void unregisterRemoteControl() {
        AudioManager am = (AudioManager) getSystemService("audio");
        try {
            am.unregisterMediaButtonEventReceiver(new ComponentName(this, (Class<?>) MediaButtonReceiver.class));
            am.abandonAudioFocus(this.audioFocusListener);
            this.haveAudioFocus = false;
            if (Build.VERSION.SDK_INT >= 14) {
                am.unregisterRemoteControlClient(this.remoteControlClient);
            }
        } catch (Exception x) {
            Log.w("vk", x);
        }
    }

    public boolean removeCurrentFile() {
        if (this.currentFile.oid == Global.uid && this.currentPlaylist != null) {
            AudioFile[] list = new AudioFile[this.currentPlaylist.size() - 1];
            if (list.length == 0) {
                try {
                    stopForeground(true);
                    for (AudioAttachView av : this.attachViews) {
                        av.setPlaying(false);
                    }
                    this.player = null;
                    this.currentFile = null;
                    this.currentPlaylist = null;
                    updateWidgets();
                    this.player.release();
                    return true;
                } catch (Exception e) {
                    return true;
                }
            }
            this.currentPlaylist.remove(this.currentFile);
            if (this.playlistPosition >= this.currentPlaylist.size()) {
                this.playlistPosition = 0;
            }
            playNewFile(this.currentPlaylist.get(this.playlistPosition));
            return false;
        }
        return false;
    }

    public int getPlaylistPosition() {
        return this.playlistPosition;
    }

    public int getPlaylistLength() {
        if (this.currentPlaylist != null) {
            return this.currentPlaylist.size();
        }
        return 1;
    }

    public AudioFile getPlaylistItem(int index) {
        if (this.currentPlaylist != null && index >= 0 && index < this.currentPlaylist.size()) {
            return (this.random && this.statusUserID == 0) ? this.randomPlaylist.get(index) : this.currentPlaylist.get(index);
        }
        return null;
    }

    public void getPlaylist(List<AudioFile> output) {
        if (this.random) {
            output.addAll(this.randomPlaylist);
        } else {
            output.addAll(this.currentPlaylist);
        }
    }

    public void swapPlaylistItems(int first, int second) {
        ArrayList<AudioFile> pl = this.random ? this.randomPlaylist : this.currentPlaylist;
        AudioFile tmp = pl.get(first);
        pl.set(first, pl.get(second));
        pl.set(second, tmp);
        if (first == this.playlistPosition) {
            this.playlistPosition = second;
            if (this.playerCallback != null) {
                this.playerCallback.setNumber(this.playlistPosition + 1, this.currentPlaylist.size());
                return;
            }
            return;
        }
        if (second == this.playlistPosition) {
            this.playlistPosition = first;
            if (this.playerCallback != null) {
                this.playerCallback.setNumber(this.playlistPosition + 1, this.currentPlaylist.size());
            }
        }
    }

    public void removePlaylistItem(int pos) {
        if (!this.random) {
            this.currentPlaylist.remove(pos);
        } else {
            this.currentPlaylist.remove(this.randomPlaylist.remove(pos));
        }
        if (this.playlistPosition > pos) {
            this.playlistPosition--;
        }
        if (this.playerCallback != null) {
            this.playerCallback.setNumber(this.playlistPosition + 1, this.currentPlaylist.size());
        }
    }

    public boolean enqueue(AudioFile f) {
        if (canEnqueue(f)) {
            return false;
        }
        this.currentPlaylist.add(f);
        if (this.random) {
            this.randomPlaylist.add(f);
        }
        if (this.playerCallback != null) {
            this.playerCallback.setNumber(this.playlistPosition + 1, this.currentPlaylist.size());
        }
        return true;
    }

    public boolean canEnqueue(AudioFile f) {
        for (AudioFile af : this.currentPlaylist) {
            if (af.oid == f.oid && af.aid == f.aid) {
                return false;
            }
        }
        return true;
    }

    @Override // android.app.Service
    public void onDestroy() {
        if (this.player != null) {
            try {
                this.player.release();
            } catch (Exception e) {
            }
            this.player = null;
        }
        if (this.currentFile != null) {
            AudioCache.endPlayback(this.currentFile.oid, this.currentFile.aid, this.currentFile.oldOid, this.currentFile.oldAid);
        }
        this.currentFile = null;
        unregisterReceiver(this.receiver);
        updateWidgets();
        if (this.telManager != null) {
            this.telManager.listen(this.callStateReceiver, 0);
        }
        stopForeground(true);
        sharedInstance = null;
        if (cacheProxy != null) {
            cacheProxy.stop();
            cacheProxy = null;
        }
        unregisterRemoteControl();
        sendBroadcast(new Intent(ACTION_SERVICE_STOPPING), "com.vkontakte.android.permission.ACCESS_DATA");
        super.onDestroy();
    }

    public void setCurrentFileIDs(int oid, int aid) {
        Log.d("vk", "Set current file ids " + oid + "_" + aid);
        if (this.currentFile.oldAid == 0) {
            this.currentFile.oldAid = this.currentFile.aid;
            this.currentFile.oldOid = this.currentFile.oid;
            Log.d("vk", "Saved old ids " + this.currentFile.oldOid + "_" + this.currentFile.oldAid);
        }
        this.currentFile.oid = oid;
        this.currentFile.aid = aid;
    }

    public void resetCurrentFileIDs() {
        if (this.currentFile.oldAid != 0) {
            this.currentFile.aid = this.currentFile.oldAid;
            this.currentFile.oid = this.currentFile.oldOid;
            AudioFile audioFile = this.currentFile;
            this.currentFile.oldOid = 0;
            audioFile.oldAid = 0;
            Log.d("vk", "Reset file id to " + this.currentFile.oid + "_" + this.currentFile.aid);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateWidgets() {
        AppWidgetManager awm = AppWidgetManager.getInstance(this);
        int[] ids = awm.getAppWidgetIds(new ComponentName(this, (Class<?>) PlayerWidget.class));
        if (ids != null && ids.length > 0) {
            PlayerWidget.update(this, awm);
        }
        int[] ids2 = awm.getAppWidgetIds(new ComponentName(this, (Class<?>) PlayerBigWidget.class));
        if (ids2 != null && ids2.length > 0) {
            PlayerBigWidget.update(this, awm);
        }
    }

    public boolean isLoop() {
        return this.loop;
    }

    public void setLoop(boolean loop) {
        this.loop = loop;
        if (this.player != null) {
            try {
                this.player.setLooping(loop);
            } catch (Exception e) {
            }
        }
        updateWidgets();
    }

    public boolean isRandom() {
        return this.random;
    }

    public void setRandom(boolean random) {
        this.random = random;
        if (random && this.currentPlaylist != null) {
            this.randomPlaylist.clear();
            this.randomPlaylist.addAll(this.currentPlaylist);
            Collections.shuffle(this.randomPlaylist);
            this.randomPlaylist.remove(this.currentFile);
            this.randomPlaylist.add(this.playlistPosition, this.currentFile);
        }
        updateWidgets();
    }

    public void cacheCurrentFile() {
        AudioCache.saveCurrent(true);
    }

    private static long getExternalFreeSpace() {
        StatFs stat = new StatFs(Environment.getExternalStorageDirectory().getAbsolutePath());
        return ((long) stat.getAvailableBlocks()) * ((long) stat.getBlockSize());
    }

    public void setCurrentFile(AudioFile f) {
        this.currentFile = f;
        this.currentPlaylist = null;
    }

    public void setBroadcast(ArrayList<Integer> targets) {
        if (this.currentFile != null) {
            ArrayList<Integer> prev = getBroadcastTargets();
            ArrayList<Integer> enable = new ArrayList<>();
            ArrayList<Integer> disable = new ArrayList<>();
            Iterator<Integer> it2 = targets.iterator();
            while (it2.hasNext()) {
                int id = it2.next().intValue();
                if (!prev.contains(Integer.valueOf(id))) {
                    enable.add(Integer.valueOf(id));
                }
            }
            Iterator<Integer> it3 = prev.iterator();
            while (it3.hasNext()) {
                int id2 = it3.next().intValue();
                if (!targets.contains(Integer.valueOf(id2))) {
                    disable.add(Integer.valueOf(id2));
                }
            }
            Log.i("vk", "Set broadcast: enable=" + enable + ", disable=" + disable);
            getSharedPreferences(null, 0).edit().putString("audio_broadcast", TextUtils.join(",", targets)).commit();
            if (enable.size() > 0) {
                new AudioSetBroadcast(this.currentFile, enable).exec();
            }
            if (disable.size() > 0) {
                new AudioSetBroadcast(null, disable).exec();
            }
        }
    }

    public void updateBroadcast() {
        ArrayList<Integer> t = getBroadcastTargets();
        if (t.size() != 0) {
            new AudioSetBroadcast(this.currentFile, t).exec();
        }
    }

    public ArrayList<Integer> getBroadcastTargets() {
        ArrayList<Integer> result = new ArrayList<>();
        String s = getSharedPreferences(null, 0).getString("audio_broadcast", "");
        String[] ss = s.split(",");
        for (String id : ss) {
            try {
                result.add(Integer.valueOf(Integer.parseInt(id)));
            } catch (Exception e) {
            }
        }
        return result;
    }

    public boolean isBroadcast() {
        return getBroadcastTargets().size() > 0;
    }

    public void fadeIn() {
        new Thread(new Runnable() { // from class: com.vkontakte.android.AudioPlayerService.11
            @Override // java.lang.Runnable
            public void run() {
                for (int i = 1; i <= 100; i++) {
                    float vol = i / 100.0f;
                    try {
                        AudioPlayerService.this.player.setVolume(vol);
                        try {
                            Thread.sleep(20L);
                        } catch (Exception e) {
                        }
                    } catch (Exception e2) {
                        return;
                    }
                }
            }
        }).start();
    }

    public void fadeIn(final float from) {
        new Thread(new Runnable() { // from class: com.vkontakte.android.AudioPlayerService.12
            @Override // java.lang.Runnable
            public void run() {
                for (int i = 1; i <= 50; i++) {
                    try {
                        float vol = from + ((i / 50.0f) * (1.0f - from));
                        AudioPlayerService.this.player.setVolume(vol);
                        try {
                            Thread.sleep(10L);
                        } catch (Exception e) {
                        }
                    } catch (Exception e2) {
                        return;
                    }
                }
            }
        }).start();
    }

    public void fadeOut(final float to) {
        new Thread(new Runnable() { // from class: com.vkontakte.android.AudioPlayerService.13
            @Override // java.lang.Runnable
            public void run() {
                for (int i = 50; i >= 1; i--) {
                    try {
                        float vol = to + ((i / 50.0f) * (1.0f - to));
                        AudioPlayerService.this.player.setVolume(vol);
                        try {
                            Thread.sleep(10L);
                        } catch (Exception e) {
                        }
                    } catch (Exception e2) {
                        return;
                    }
                }
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateNotification() {
        Runnable r = new Runnable() { // from class: com.vkontakte.android.AudioPlayerService.14
            @Override // java.lang.Runnable
            public void run() {
                if (AudioPlayerService.this.useCustomNotification) {
                    Intent playpause = new Intent(AudioPlayerService.this, (Class<?>) AudioPlayerService.class);
                    playpause.setAction("PlayPauseN");
                    playpause.putExtra("action", 3);
                    playpause.putExtra("from_notify", true);
                    PendingIntent pendingPlaypause = PendingIntent.getService(AudioPlayerService.this, 0, playpause, DriveFile.MODE_READ_ONLY);
                    Intent next = new Intent(AudioPlayerService.this, (Class<?>) AudioPlayerService.class);
                    next.setAction("NextN");
                    next.putExtra("action", 5);
                    PendingIntent pendingNext = PendingIntent.getService(AudioPlayerService.this, 0, next, DriveFile.MODE_READ_ONLY);
                    Intent prev = new Intent(AudioPlayerService.this, (Class<?>) AudioPlayerService.class);
                    prev.setAction("PrevN");
                    prev.putExtra("action", 6);
                    PendingIntent pendingPrev = PendingIntent.getService(AudioPlayerService.this, 0, prev, DriveFile.MODE_READ_ONLY);
                    Intent stop = new Intent(AudioPlayerService.this, (Class<?>) AudioPlayerService.class);
                    stop.setAction("StopN");
                    stop.putExtra("action", 11);
                    PendingIntent pendingStop = PendingIntent.getService(AudioPlayerService.this, 0, stop, DriveFile.MODE_READ_ONLY);
                    RemoteViews views = new RemoteViews(AudioPlayerService.this.getPackageName(), R.layout.audio_notification);
                    views.setTextViewText(R.id.title, AudioPlayerService.this.currentFile.title);
                    views.setTextViewText(R.id.content, AudioPlayerService.this.currentFile.artist);
                    views.setImageViewResource(R.id.cover, R.drawable.aplayer_cover_placeholder);
                    views.setImageViewResource(R.id.playpause, AudioPlayerService.this.isPlaying() ? R.drawable.ic_audio_panel_pause : R.drawable.ic_audio_panel_play);
                    views.setOnClickPendingIntent(R.id.playpause, pendingPlaypause);
                    views.setOnClickPendingIntent(R.id.next, pendingNext);
                    views.setOnClickPendingIntent(R.id.stop, pendingStop);
                    int bgRes = 0;
                    if (Build.VERSION.SDK_INT < 21) {
                        bgRes = Resources.getSystem().getIdentifier("notification_bg", "drawable", "android");
                        Resources.getSystem().getIdentifier("notification_template_icon_bg", "drawable", "android");
                    }
                    if (bgRes != 0) {
                        views.setInt(R.id.notification_root, "setBackgroundResource", bgRes);
                    }
                    AudioPlayerService.this.notification.contentView = views;
                    if (Build.VERSION.SDK_INT >= 16) {
                        RemoteViews xviews = new RemoteViews(AudioPlayerService.this.getPackageName(), R.layout.audio_notification_expanded);
                        xviews.setTextViewText(R.id.title, AudioPlayerService.this.currentFile.title);
                        xviews.setTextViewText(R.id.content, AudioPlayerService.this.currentFile.artist);
                        xviews.setImageViewResource(R.id.cover, R.drawable.aplayer_cover_placeholder);
                        xviews.setImageViewResource(R.id.playpause, AudioPlayerService.this.isPlaying() ? R.drawable.ic_audio_panel_pause : R.drawable.ic_audio_panel_play);
                        xviews.setOnClickPendingIntent(R.id.playpause, pendingPlaypause);
                        xviews.setOnClickPendingIntent(R.id.next, pendingNext);
                        xviews.setOnClickPendingIntent(R.id.prev, pendingPrev);
                        xviews.setOnClickPendingIntent(R.id.stop, pendingStop);
                        if (bgRes != 0) {
                            xviews.setInt(R.id.notification_root, "setBackgroundResource", bgRes);
                        }
                        AudioPlayerService.this.notification.bigContentView = xviews;
                    }
                    AlbumArtRetriever.getCoverImage(AudioPlayerService.this.currentFile.aid, AudioPlayerService.this.currentFile.oid, 0, new AlbumArtRetriever.ImageLoadCallback() { // from class: com.vkontakte.android.AudioPlayerService.14.1
                        @Override // com.vkontakte.android.cache.AlbumArtRetriever.ImageLoadCallback
                        public void onImageLoaded(Bitmap _bmp, int oid, int aid) {
                            if (oid == AudioPlayerService.this.currentFile.oid && aid == AudioPlayerService.this.currentFile.aid && AudioPlayerService.this.notification != null && AudioPlayerService.this.useCustomNotification) {
                                try {
                                    Bitmap bmp = Bitmap.createScaledBitmap(_bmp, Global.scale(130.0f), Global.scale(130.0f), true);
                                    AudioPlayerService.this.notification.contentView.setImageViewBitmap(R.id.cover, bmp);
                                    if (Build.VERSION.SDK_INT >= 16) {
                                        AudioPlayerService.this.notification.bigContentView.setImageViewBitmap(R.id.cover, bmp);
                                    }
                                } catch (Exception e) {
                                }
                                AudioPlayerService.this.startForeground(300, AudioPlayerService.this.notification);
                            }
                        }

                        @Override // com.vkontakte.android.cache.AlbumArtRetriever.ImageLoadCallback
                        public void notAvailable(int oid, int aid) {
                        }
                    });
                }
                AudioPlayerService.this.startForeground(300, AudioPlayerService.this.notification);
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            new Thread(r).start();
        } else {
            r.run();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getCoverForWidgets() {
        Log.d("vk", "Before get cover image");
        AlbumArtRetriever.getCoverImage(this.currentFile.aid, this.currentFile.oid, 0, new AlbumArtRetriever.ImageLoadCallback() { // from class: com.vkontakte.android.AudioPlayerService.15
            @Override // com.vkontakte.android.cache.AlbumArtRetriever.ImageLoadCallback
            public void onImageLoaded(Bitmap bmp, int oid, int aid) {
                Log.d("vk", "Image loaded");
                if (oid == AudioPlayerService.this.currentFile.oid && aid == AudioPlayerService.this.currentFile.aid) {
                    AudioPlayerService.this.updateWidgets();
                    if (AudioPlayerService.this.remoteControlClient != null) {
                        Log.d("vk", "Before apply");
                        AudioPlayerService.this.remoteControlClient.editMetadata(false).putBitmap(100, bmp).apply();
                        Log.d("vk", "Apply");
                    }
                }
            }

            @Override // com.vkontakte.android.cache.AlbumArtRetriever.ImageLoadCallback
            public void notAvailable(int oid, int aid) {
                Log.w("vk", "Image failed!");
                if (AudioPlayerService.this.remoteControlClient != null && oid == AudioPlayerService.this.currentFile.oid && aid == AudioPlayerService.this.currentFile.aid) {
                    AudioPlayerService.this.remoteControlClient.editMetadata(false).putBitmap(100, (Bitmap) null).apply();
                }
            }
        });
    }

    private class CallStateReceiver extends PhoneStateListener {
        private CallStateReceiver() {
        }

        @Override // android.telephony.PhoneStateListener
        public void onCallStateChanged(int state, String incomingNumber) {
            if (!AudioPlayerService.this.pausedByCall && state != 0 && AudioPlayerService.this.isPlaying() && AudioPlayerService.this.player != null) {
                AudioPlayerService.this.pausedByCall = true;
                if (AudioPlayerService.this.player != null && AudioPlayerService.this.isPlaying()) {
                    AudioPlayerService.this.togglePlayPause();
                }
            }
            if (AudioPlayerService.this.pausedByCall && state == 0) {
                AudioPlayerService.this.pausedByCall = false;
                if (AudioPlayerService.this.startAfterCall && !AudioPlayerService.this.isPlaying()) {
                    AudioPlayerService.this.togglePlayPause();
                    AudioPlayerService.this.fadeIn();
                }
            }
        }
    }

    private class ReleasePlayerRunnable extends TimerTask {
        private ReleasePlayerRunnable() {
        }

        @Override // java.util.TimerTask, java.lang.Runnable
        public void run() {
            if (AudioPlayerService.this.player != null) {
                try {
                    AudioPlayerService.this.player.release();
                    AudioPlayerService.this.player = null;
                    AudioPlayerService.this.playerStopTimer = null;
                    Log.d("vk", "Player released.");
                } catch (Exception e) {
                }
            }
        }
    }

    private class StopServiceRunnable extends TimerTask {
        private StopServiceRunnable() {
        }

        @Override // java.util.TimerTask, java.lang.Runnable
        public void run() {
            AudioPlayerService.this.stopSelf();
            AudioPlayerService.this.serviceStopTimer = null;
        }
    }
}

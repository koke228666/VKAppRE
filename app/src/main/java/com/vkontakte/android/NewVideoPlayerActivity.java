package com.vkontakte.android;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.graphics.BitmapFactory;
import android.graphics.Point;
import android.graphics.Rect;
import android.hardware.Camera;
import android.media.CamcorderProfile;
import android.net.TrafficStats;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.support.v4.view.ViewCompat;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.DecelerateInterpolator;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import com.squareup.okhttp.OkHttpClient;
import com.squareup.okhttp.Request;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.VideoFile;
import com.vkontakte.android.api.video.VideoAdd;
import com.vkontakte.android.api.video.VideoGetById;
import com.vkontakte.android.api.wall.WallDelete;
import com.vkontakte.android.data.Analytics;
import com.vkontakte.android.media.AbsVideoPlayer;
import com.vkontakte.android.media.Vigo;
import com.vkontakte.android.ui.CircularProgressBar;
import com.vkontakte.android.ui.Fonts;
import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.TimeUnit;
import org.acra.ACRAConstants;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class NewVideoPlayerActivity extends Activity implements AbsVideoPlayer.PlayerStateListener, SeekBar.OnSeekBarChangeListener {
    public static final String[] QUALITY_OPTIONS = {"240", "360", "480", "720", "1080"};
    private View actionBarView;
    private Animation animBottomHide;
    private Animation animBottomShow;
    private Animation animTopHide;
    private Animation animTopShow;
    private View endMenu;
    private WebView externalWebView;
    private VideoFile file;
    private int height;
    private int numComments;
    private int numLikes;
    private AbsVideoPlayer player;
    private boolean playing;
    private ProgressBar progress;
    private PopupMenu qualityMenu;
    private SeekBar seekBar;
    private boolean seeking;
    private View statusBG;
    private TextureView texView;
    private ImageView thumb;
    private Timer timer;
    private Runnable trackRunnable;
    private PowerManager.WakeLock wakelock;
    private int width;
    private boolean uiVisible = true;
    private boolean fillScreen = false;
    private boolean ready = false;
    private boolean ignoreNextVisibilityChange = false;
    private boolean pausedByCall = false;
    private CallStateReceiver callStateReceiver = new CallStateReceiver();
    private boolean isLiked = false;
    private boolean canLike = true;
    private boolean needRestartPlayer = false;
    private boolean completed = false;
    private int uiVisibility = 1;
    private boolean firstResize = true;
    private int curQuality = -1;
    private int playedTime = 0;
    private boolean incViewSent = false;
    private int addedID = 0;
    private boolean adding = false;
    private int statusBarHeight = 0;
    private String referer = "";
    private int needSeekTo = -1;
    private boolean useVigo = false;
    long t = System.currentTimeMillis();

    @Override // android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        setRequestedOrientation(Build.VERSION.SDK_INT >= 9 ? 6 : 0);
        setVolumeControlStream(3);
        getWindow().setFlags(1024, 1024);
        getWindow().addFlags(67108864);
        requestWindowFeature(9);
        setContentView(R.layout.video_player);
        findViewById(R.id.video_root).setBackgroundColor(ViewCompat.MEASURED_STATE_MASK);
        int abId = Resources.getSystem().getIdentifier("action_bar_container", "id", "android");
        this.actionBarView = findViewById(abId);
        if (getIntent().hasExtra("thumb")) {
            this.thumb = new ImageView(this);
            Rect r = new Rect();
            getWindow().getDecorView().getGlobalVisibleRect(r);
            this.thumb.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
            this.thumb.setScaleType(ImageView.ScaleType.FIT_CENTER);
            this.thumb.setBackgroundColor(ViewCompat.MEASURED_STATE_MASK);
            byte[] d = getIntent().getByteArrayExtra("thumb");
            this.thumb.setImageBitmap(BitmapFactory.decodeByteArray(d, 0, d.length));
            ((ViewGroup) findViewById(R.id.video_root)).addView(this.thumb, 0);
            if (Build.VERSION.SDK_INT >= 5) {
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        }
        if (getIntent().hasExtra("referer")) {
            this.referer = getIntent().getStringExtra("referer");
        }
        this.progress = (ProgressBar) findViewById(R.id.video_progress);
        this.seekBar = (SeekBar) findViewById(R.id.video_seekbar);
        this.file = (VideoFile) getIntent().getParcelableExtra("file");
        ActivityUtils.setBeamLink(this, "video" + this.file.oid + "_" + this.file.vid);
        this.animBottomHide = AnimationUtils.loadAnimation(this, R.anim.slide_bottom_out);
        this.animBottomHide.setDuration(300L);
        this.animTopHide = AnimationUtils.loadAnimation(this, R.anim.slide_top_out);
        this.animTopHide.setDuration(300L);
        this.animBottomShow = AnimationUtils.loadAnimation(this, R.anim.slide_bottom_in);
        this.animBottomShow.setDuration(300L);
        this.animTopShow = AnimationUtils.loadAnimation(this, R.anim.slide_top_in);
        this.animTopShow.setDuration(300L);
        this.seekBar.setOnSeekBarChangeListener(this);
        findViewById(R.id.video_btn).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.NewVideoPlayerActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (NewVideoPlayerActivity.this.player != null && NewVideoPlayerActivity.this.ready) {
                    if (NewVideoPlayerActivity.this.completed) {
                        NewVideoPlayerActivity.this.replay();
                        return;
                    }
                    NewVideoPlayerActivity.this.hideUI(ACRAConstants.DEFAULT_SOCKET_TIMEOUT);
                    if (NewVideoPlayerActivity.this.endMenu != null && NewVideoPlayerActivity.this.endMenu.getParent() != null) {
                        ((ViewGroup) NewVideoPlayerActivity.this.endMenu.getParent()).removeView(NewVideoPlayerActivity.this.endMenu);
                    }
                    if (NewVideoPlayerActivity.this.playing) {
                        NewVideoPlayerActivity.this.player.pause();
                        ((ImageView) NewVideoPlayerActivity.this.findViewById(R.id.video_btn)).setImageResource(R.drawable.ic_video_play);
                    } else {
                        NewVideoPlayerActivity.this.player.play();
                        ((ImageView) NewVideoPlayerActivity.this.findViewById(R.id.video_btn)).setImageResource(R.drawable.ic_video_pause);
                    }
                    NewVideoPlayerActivity.this.playing = !NewVideoPlayerActivity.this.playing;
                }
            }
        });
        findViewById(R.id.video_click).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.NewVideoPlayerActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (NewVideoPlayerActivity.this.ready) {
                    if (NewVideoPlayerActivity.this.uiVisible) {
                        NewVideoPlayerActivity.this.hideUI();
                    } else {
                        NewVideoPlayerActivity.this.showUI();
                    }
                }
            }
        });
        findViewById(R.id.video_resize).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.NewVideoPlayerActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (NewVideoPlayerActivity.this.ready) {
                    NewVideoPlayerActivity.this.hideUI(ACRAConstants.DEFAULT_SOCKET_TIMEOUT);
                    NewVideoPlayerActivity.this.fillScreen = !NewVideoPlayerActivity.this.fillScreen;
                    ((ImageView) NewVideoPlayerActivity.this.findViewById(R.id.video_resize)).setImageResource(NewVideoPlayerActivity.this.fillScreen ? R.drawable.ic_video_shrink : R.drawable.ic_video_expand);
                    NewVideoPlayerActivity.this.resize();
                }
            }
        });
        setTitle(this.file.title);
        if (this.file.duration < 3600) {
            ((TextView) findViewById(R.id.video_time2)).setText(String.format("%d:%02d", Integer.valueOf(this.file.duration / 60), Integer.valueOf(this.file.duration % 60)));
        } else {
            ((TextView) findViewById(R.id.video_time2)).setText(String.format("%d:%02d:%02d", Integer.valueOf(this.file.duration / 3600), Integer.valueOf((this.file.duration / 60) % 60), Integer.valueOf(this.file.duration % 60)));
        }
        this.seekBar.setMax(this.file.duration);
        PowerManager pm = (PowerManager) getSystemService("power");
        this.wakelock = pm.newWakeLock(10, "VkVideoPlayer");
        this.wakelock.acquire();
        Intent intent = new Intent(AudioPlayerService.B_ACTION_PLAYER_CONTROL);
        intent.putExtra("action", 7);
        sendBroadcast(intent);
        if (Integer.parseInt(Build.VERSION.SDK) >= 11) {
            final View root = findViewById(R.id.video_root);
            root.post(new Runnable() { // from class: com.vkontakte.android.NewVideoPlayerActivity.4
                @Override // java.lang.Runnable
                public void run() {
                    root.setOnSystemUiVisibilityChangeListener(new View.OnSystemUiVisibilityChangeListener() { // from class: com.vkontakte.android.NewVideoPlayerActivity.4.1
                        @Override // android.view.View.OnSystemUiVisibilityChangeListener
                        public void onSystemUiVisibilityChange(int visibility) {
                            NewVideoPlayerActivity.this.uiVisibility = visibility;
                            Log.i("vk", "onSystemUiVisibilityChange " + visibility);
                            if (Integer.parseInt(Build.VERSION.SDK) >= 14) {
                                NewVideoPlayerActivity.this.resize();
                            }
                            if (NewVideoPlayerActivity.this.ignoreNextVisibilityChange) {
                                NewVideoPlayerActivity.this.ignoreNextVisibilityChange = false;
                            } else if (visibility == 0) {
                                NewVideoPlayerActivity.this.showUI();
                            }
                        }
                    });
                }
            });
        }
        TelephonyManager telManager = (TelephonyManager) getSystemService("phone");
        telManager.listen(this.callStateReceiver, 32);
        this.endMenu = View.inflate(this, R.layout.video_end_menu, null);
        this.endMenu.findViewById(R.id.vbtn_replay).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.NewVideoPlayerActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                NewVideoPlayerActivity.this.replay();
            }
        });
        ((TextView) findViewById(R.id.video_time1)).setTypeface(Fonts.getRobotoLightItalic());
        ((TextView) findViewById(R.id.video_time2)).setTypeface(Fonts.getRobotoLightItalic());
        this.qualityMenu = new PopupMenu(this, findViewById(R.id.video_quality_btn));
        this.qualityMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() { // from class: com.vkontakte.android.NewVideoPlayerActivity.6
            @Override // android.widget.PopupMenu.OnMenuItemClickListener
            public boolean onMenuItemClick(MenuItem item) {
                String netType = NetworkStateReceiver.getNetworkType();
                NewVideoPlayerActivity.this.getSharedPreferences(null, 0).edit().putInt("video_quality_" + netType, item.getItemId()).commit();
                NewVideoPlayerActivity.this.switchQuality(item.getItemId());
                return true;
            }
        });
        findViewById(R.id.video_quality_btn).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.NewVideoPlayerActivity.7
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                NewVideoPlayerActivity.this.qualityMenu.show();
            }
        });
        if ((this.file.url240 == null || this.file.url240.length() == 0) && (this.file.urlExternal == null || this.file.urlExternal.length() == 0)) {
            findViewById(R.id.video_bottombar).setVisibility(8);
            if (this.actionBarView != null) {
                this.actionBarView.setVisibility(8);
            } else {
                getActionBar().hide();
            }
            this.uiVisible = false;
            new VideoGetById(this.file.oid, this.file.vid, this.file.accessKey).setCallback(new Callback<VideoFile>() { // from class: com.vkontakte.android.NewVideoPlayerActivity.8
                @Override // com.vkontakte.android.api.Callback
                public void success(VideoFile video) {
                    Log.i("vk", "Video file = " + video);
                    if (video != null) {
                        NewVideoPlayerActivity.this.file = video;
                        NewVideoPlayerActivity.this.setTitle(NewVideoPlayerActivity.this.file.title);
                        if (NewVideoPlayerActivity.this.findViewById(R.id.video_root) != null) {
                            if (NewVideoPlayerActivity.this.file.duration < 3600) {
                                ((TextView) NewVideoPlayerActivity.this.findViewById(R.id.video_time2)).setText(String.format("%d:%02d", Integer.valueOf(NewVideoPlayerActivity.this.file.duration / 60), Integer.valueOf(NewVideoPlayerActivity.this.file.duration % 60)));
                            } else {
                                ((TextView) NewVideoPlayerActivity.this.findViewById(R.id.video_time2)).setText(String.format("%d:%02d:%02d", Integer.valueOf(NewVideoPlayerActivity.this.file.duration / 3600), Integer.valueOf((NewVideoPlayerActivity.this.file.duration / 60) % 60), Integer.valueOf(NewVideoPlayerActivity.this.file.duration % 60)));
                            }
                            NewVideoPlayerActivity.this.seekBar.setMax(NewVideoPlayerActivity.this.file.duration);
                            NewVideoPlayerActivity.this.showUI();
                            NewVideoPlayerActivity.this.cancelHideUI();
                        }
                        NewVideoPlayerActivity.this.startFile();
                        return;
                    }
                    Toast.makeText(NewVideoPlayerActivity.this, R.string.post_not_found, 0).show();
                    NewVideoPlayerActivity.this.finish();
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse error) {
                    NewVideoPlayerActivity.this.onError(-1);
                }
            }).exec(this);
        } else {
            startFile();
        }
        getActionBar().setDisplayHomeAsUpEnabled(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void replay() {
        this.completed = false;
        if (this.thumb != null && this.thumb.getParent() != null) {
            ((ViewGroup) this.thumb.getParent()).removeView(this.thumb);
        }
        if (this.player != null && this.ready) {
            hideUI(ACRAConstants.DEFAULT_SOCKET_TIMEOUT);
            if (this.seekBar.getProgress() == this.seekBar.getMax()) {
                this.seekBar.setProgress(0);
                this.player.seek(0);
            }
            if (this.endMenu != null && this.endMenu.getParent() != null) {
                ((ViewGroup) this.endMenu.getParent()).removeView(this.endMenu);
            }
            Analytics.track("video_play").addParam("video_id", this.file.oid + "_" + this.file.vid).addParam("quality", Integer.valueOf(this.curQuality)).addParam("position", "start").addParam("source", this.referer).sendNow();
            this.needRestartPlayer = false;
            this.player.play();
            ((ImageView) findViewById(R.id.video_btn)).setImageResource(R.drawable.ic_video_pause);
            this.playing = true;
            this.incViewSent = false;
        }
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.video_player, menu);
        menu.findItem(R.id.add).setVisible(this.file.oid != Global.uid);
        menu.findItem(R.id.add).setIcon(this.addedID != 0 ? R.drawable.ic_ab_done : R.drawable.ic_ab_add);
        menu.findItem(R.id.report).setVisible(this.file.oid != Global.uid);
        return true;
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 16908332) {
            onBackPressed();
            return true;
        }
        if (item.getItemId() == R.id.add && !this.adding) {
            addVideo();
        }
        if (item.getItemId() == R.id.report) {
            Intent intent = new Intent(this, (Class<?>) ReportContentActivity.class);
            intent.putExtra("itemID", this.file.vid);
            intent.putExtra("ownerID", this.file.oid);
            intent.putExtra("type", "video");
            startActivity(intent);
        }
        return super.onOptionsItemSelected(item);
    }

    private void addVideo() {
        this.adding = true;
        cancelHideUI();
        if (this.addedID == 0) {
            new VideoAdd(this.file.oid, this.file.vid).setCallback(new SimpleCallback<Integer>(this) { // from class: com.vkontakte.android.NewVideoPlayerActivity.9
                @Override // com.vkontakte.android.api.Callback
                public void success(Integer vid) {
                    NewVideoPlayerActivity.this.addedID = vid.intValue();
                    NewVideoPlayerActivity.this.invalidateOptionsMenu();
                    NewVideoPlayerActivity.this.hideUI(1000);
                    NewVideoPlayerActivity.this.adding = false;
                }

                @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse error) {
                    super.fail(error);
                    NewVideoPlayerActivity.this.hideUI(1000);
                    NewVideoPlayerActivity.this.adding = false;
                }
            }).exec(this);
        } else {
            new WallDelete(Global.uid, this.addedID, 2).setCallback(new ResultlessCallback(this) { // from class: com.vkontakte.android.NewVideoPlayerActivity.10
                @Override // com.vkontakte.android.api.ResultlessCallback
                public void success() {
                    NewVideoPlayerActivity.this.addedID = 0;
                    NewVideoPlayerActivity.this.invalidateOptionsMenu();
                    NewVideoPlayerActivity.this.hideUI(1000);
                    NewVideoPlayerActivity.this.adding = false;
                }

                @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse err) {
                    super.fail(err);
                    NewVideoPlayerActivity.this.hideUI(1000);
                    NewVideoPlayerActivity.this.adding = false;
                }
            }).exec(this);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startFile() {
        if (this.file.url240 == null && this.file.url360 == null && this.file.url480 == null) {
            if (this.file.urlExternal != null && this.file.urlExternal.startsWith("http://www.youtube.com/")) {
                openYoutubeApp(this.file.urlExternal);
                return;
            }
            if (this.file.urlExternal == null) {
                finish();
                return;
            }
            Log.i("vk", "ext=" + this.file.urlExternal + "; embed=" + this.file.urlEmbed);
            if (this.file.urlEmbed != null) {
                playExternal(this.file.urlEmbed);
                return;
            } else {
                Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(this.file.urlExternal));
                startActivityForResult(intent, 100500);
                return;
            }
        }
        int mq = getMaxQuality();
        int n = this.file.url360 != null ? 1 + 1 : 1;
        if (this.file.url480 != null && mq >= 480) {
            n++;
        }
        if (this.file.url720 != null && mq >= 720) {
            n++;
        }
        if (this.file.url1080 != null && mq >= 1080) {
            n++;
        }
        if (n > 1) {
            this.qualityMenu.getMenu().clear();
            for (int i = 0; i < n; i++) {
                this.qualityMenu.getMenu().add(0, i, i, QUALITY_OPTIONS[i]);
            }
            final int maxQuality = n;
            if (getSharedPreferences(null, 0).getBoolean("use_vigo", false)) {
                new Thread(new Runnable() { // from class: com.vkontakte.android.NewVideoPlayerActivity.11
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            Uri.Builder bldr = Uri.parse("http://api.vigo.ru/uxzoom/1/network_status").buildUpon();
                            Vigo.fillUrlParams(bldr);
                            bldr.appendQueryParameter("bytes", TrafficStats.getTotalRxBytes() + "");
                            for (int i2 = 1; i2 <= maxQuality; i2++) {
                                bldr.appendQueryParameter("quality", (i2 + 1) + "");
                            }
                            String url = bldr.build().toString();
                            Log.d("vk", url);
                            Request req = new Request.Builder().url(url).build();
                            OkHttpClient client = Global.httpclient.clone();
                            client.setConnectTimeout(NewVideoPlayerActivity.this.getSharedPreferences(null, 0).getInt("vigo_connect_timeout", 1000), TimeUnit.MILLISECONDS);
                            client.setReadTimeout(NewVideoPlayerActivity.this.getSharedPreferences(null, 0).getInt("vigo_read_timeout", 1000), TimeUnit.MILLISECONDS);
                            client.setWriteTimeout(1000L, TimeUnit.MILLISECONDS);
                            String res = client.newCall(req).execute().body().string();
                            Log.i("vk", res);
                            JSONObject o = new JSONObject(res);
                            NewVideoPlayerActivity.this.useVigo = o.getBoolean("supported");
                            int q = o.getJSONObject("load_info").getInt("quality");
                            if (q < 2 || q >= maxQuality + 2) {
                                NewVideoPlayerActivity.this.setQualityByNetwork(maxQuality);
                            } else {
                                NewVideoPlayerActivity.this.switchQuality(q - 2);
                            }
                        } catch (Exception x) {
                            NewVideoPlayerActivity.this.useVigo = true;
                            Log.w("vk", "error sending quality request", x);
                            NewVideoPlayerActivity.this.setQualityByNetwork(maxQuality);
                        }
                    }
                }).start();
                return;
            } else {
                setQualityByNetwork(maxQuality);
                return;
            }
        }
        findViewById(R.id.video_quality_btn).setVisibility(8);
        initPlayer(this.file.url240);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setQualityByNetwork(int n) {
        int defQuality;
        String netType = NetworkStateReceiver.getNetworkType();
        if ("edge".equals(netType)) {
            defQuality = 0;
        } else if ("3g".equals(netType)) {
            defQuality = 2;
        } else if ("wifi".equals(netType) || "ethernet".equals(netType)) {
            defQuality = 99;
        } else if ("lte".equals(netType)) {
            defQuality = 3;
        } else {
            defQuality = 1;
        }
        switchQuality(Math.min(getSharedPreferences(null, 0).getInt("video_quality_" + netType, defQuality), n - 1));
    }

    private int getMaxQuality() {
        if (Build.VERSION.SDK_INT < 9) {
            return 360;
        }
        if (Camera.getNumberOfCameras() == 0) {
            return 720;
        }
        Camera.CameraInfo info = new Camera.CameraInfo();
        boolean hasBack = false;
        int i = 0;
        while (true) {
            if (i >= Camera.getNumberOfCameras()) {
                break;
            }
            Camera.getCameraInfo(i, info);
            if (info.facing != 0) {
                i++;
            } else {
                hasBack = true;
                break;
            }
        }
        int fromCamera = 0;
        if (hasBack) {
            try {
                CamcorderProfile profile = CamcorderProfile.get(1);
                fromCamera = Math.max(profile.videoFrameHeight, profile.videoFrameWidth) >= 1080 ? 1080 : Math.max(profile.videoFrameHeight, profile.videoFrameWidth) >= 720 ? 720 : Math.max(profile.videoFrameHeight, profile.videoFrameWidth) >= 480 ? 480 : 360;
            } catch (Exception e) {
            }
        }
        int fromScreen = 360;
        DisplayMetrics dm = getResources().getDisplayMetrics();
        int screenSize = Math.max(dm.widthPixels, dm.heightPixels);
        if (screenSize >= 1024) {
            fromScreen = 1080;
        }
        if (screenSize >= 800) {
            fromScreen = 720;
        } else if (screenSize > 480) {
            fromScreen = 480;
        }
        return Math.max(fromCamera, fromScreen);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void switchQuality(final int q) {
        if (this.curQuality != q) {
            runOnUiThread(new Runnable() { // from class: com.vkontakte.android.NewVideoPlayerActivity.12
                @Override // java.lang.Runnable
                public void run() {
                    NewVideoPlayerActivity.this.curQuality = q;
                    if (NewVideoPlayerActivity.this.player != null) {
                        NewVideoPlayerActivity.this.needSeekTo = NewVideoPlayerActivity.this.player.getPosition();
                        NewVideoPlayerActivity.this.player.stopAndRelease();
                        NewVideoPlayerActivity.this.player = null;
                    }
                    ((TextView) NewVideoPlayerActivity.this.findViewById(R.id.video_quality_text)).setText(NewVideoPlayerActivity.QUALITY_OPTIONS[q]);
                    String url = NewVideoPlayerActivity.this.file.url240;
                    switch (q) {
                        case 0:
                            url = NewVideoPlayerActivity.this.file.url240;
                            break;
                        case 1:
                            url = NewVideoPlayerActivity.this.file.url360;
                            break;
                        case 2:
                            url = NewVideoPlayerActivity.this.file.url480;
                            break;
                        case 3:
                            url = NewVideoPlayerActivity.this.file.url720;
                            break;
                        case 4:
                            url = NewVideoPlayerActivity.this.file.url1080;
                            break;
                    }
                    NewVideoPlayerActivity.this.findViewById(R.id.video_progress_wrap).setVisibility(0);
                    NewVideoPlayerActivity.this.initPlayer(url);
                }
            });
        }
    }

    public void initPlayer(String url) {
        if (Uri.parse(url).getPath().endsWith(".flv") && !getIntent().hasExtra("_flv")) {
            Intent intent = new Intent(this, (Class<?>) VideoPlayerProxyActivity.class);
            intent.putExtras(getIntent());
            intent.putExtra("_flv", true);
            startActivity(intent);
            finish();
            return;
        }
        if (this.texView == null) {
            this.texView = new TextureView(this);
            this.texView.setScaleX(1.000001f);
            ((ViewGroup) findViewById(R.id.video_root)).addView(this.texView, 0);
        }
        this.player = AbsVideoPlayer.createPlayer(this, this.texView, url);
        if (this.player == null) {
            onError(1);
        } else {
            this.player.setPlayerStateListener(this);
            this.player.setDataSourceAndPrepare(url, this.useVigo ? this.curQuality + 2 : -1);
        }
    }

    @Override // com.vkontakte.android.media.AbsVideoPlayer.PlayerStateListener
    public void onPlayerReady(int w, int h) {
        this.width = w;
        this.height = h;
        if (this.needSeekTo != -1) {
            this.player.seek(this.needSeekTo);
            this.needSeekTo = -1;
        }
        runOnUiThread(new Runnable() { // from class: com.vkontakte.android.NewVideoPlayerActivity.13
            @Override // java.lang.Runnable
            public void run() {
                if (NewVideoPlayerActivity.this.thumb != null && NewVideoPlayerActivity.this.thumb.getParent() != null) {
                    ((ViewGroup) NewVideoPlayerActivity.this.thumb.getParent()).removeView(NewVideoPlayerActivity.this.thumb);
                }
                Log.i("vk", "VIDEO SIZE = " + NewVideoPlayerActivity.this.width + "x" + NewVideoPlayerActivity.this.height);
                NewVideoPlayerActivity.this.resize();
                NewVideoPlayerActivity.this.findViewById(R.id.video_progress_wrap).setVisibility(8);
                NewVideoPlayerActivity.this.player.play();
                Log.i("vk", "t = " + (System.currentTimeMillis() - NewVideoPlayerActivity.this.t));
                Analytics.track("video_play").addParam("video_id", NewVideoPlayerActivity.this.file.oid + "_" + NewVideoPlayerActivity.this.file.vid).addParam("quality", Integer.valueOf(NewVideoPlayerActivity.this.curQuality)).addParam("position", "start").addParam("source", NewVideoPlayerActivity.this.referer).sendNow();
                ((ImageView) NewVideoPlayerActivity.this.findViewById(R.id.video_btn)).setImageResource(R.drawable.ic_video_pause);
                NewVideoPlayerActivity.this.showUI();
                NewVideoPlayerActivity.this.hideUI(3000);
                NewVideoPlayerActivity.this.playing = true;
            }
        });
        this.ready = true;
        this.player.play();
    }

    public void resize() {
        int realScrW;
        int realScrH;
        float scaleY;
        float scaleX;
        if (this.texView != null) {
            int visibleW = getResources().getDisplayMetrics().widthPixels;
            int visibleH = getResources().getDisplayMetrics().heightPixels;
            if (Build.VERSION.SDK_INT >= 17) {
                Point size = new Point();
                ((WindowManager) getSystemService("window")).getDefaultDisplay().getRealSize(size);
                realScrW = size.x;
                realScrH = size.y;
            } else {
                try {
                    WindowManager wm = (WindowManager) getSystemService("window");
                    Method mGetRawW = Display.class.getMethod("getRawWidth", new Class[0]);
                    Method mGetRawH = Display.class.getMethod("getRawHeight", new Class[0]);
                    realScrW = ((Integer) mGetRawW.invoke(wm.getDefaultDisplay(), new Object[0])).intValue();
                    realScrH = ((Integer) mGetRawH.invoke(wm.getDefaultDisplay(), new Object[0])).intValue();
                } catch (Exception e) {
                    realScrW = visibleW;
                    realScrH = visibleH;
                }
            }
            if (this.firstResize) {
                this.texView.setLayoutParams(new FrameLayout.LayoutParams(realScrW, realScrH));
            }
            float sratio = visibleW / visibleH;
            float vratio = this.width / this.height;
            if (!this.fillScreen ? vratio < sratio : vratio > sratio) {
                float k = realScrH / this.height;
                float w = this.width * k;
                scaleY = 1.0f;
                scaleX = w / realScrW;
            } else {
                float k2 = realScrW / this.width;
                float h = this.height * k2;
                scaleY = h / realScrH;
                scaleX = 1.0f;
            }
            Log.i("vk", "Video scale: " + scaleX + ", " + scaleY);
            if (this.firstResize) {
                this.texView.setTranslationX(0.0f);
                this.texView.setTranslationY(0.0f);
                this.texView.setScaleX(scaleX);
                this.texView.setScaleY(scaleY);
                this.firstResize = false;
                return;
            }
            ObjectAnimator animX = ObjectAnimator.ofFloat(this.texView, "scaleX", scaleX);
            ObjectAnimator animY = ObjectAnimator.ofFloat(this.texView, "scaleY", scaleY);
            AnimatorSet set = new AnimatorSet();
            AnimatorSet.Builder bldr = set.play(animX).with(animY);
            if (0.0f != 0.0f) {
                ObjectAnimator animTX = ObjectAnimator.ofFloat(this.texView, "translationX", 0.0f);
                bldr.with(animTX);
            }
            if (this.texView.getTranslationX() != 0.0f && 0.0f == 0.0f) {
                ObjectAnimator animTX2 = ObjectAnimator.ofFloat(this.texView, "translationX", 0.0f);
                bldr.with(animTX2);
            }
            if (0.0f != 0.0f) {
                ObjectAnimator animTY = ObjectAnimator.ofFloat(this.texView, "translationY", 0.0f);
                bldr.with(animTY);
            }
            if (this.texView.getTranslationY() != 0.0f && 0.0f == 0.0f) {
                ObjectAnimator animTY2 = ObjectAnimator.ofFloat(this.texView, "translationY", 0.0f);
                bldr.with(animTY2);
            }
            set.setDuration(300L);
            set.setInterpolator(new DecelerateInterpolator());
            set.start();
        }
    }

    @Override // com.vkontakte.android.media.AbsVideoPlayer.PlayerStateListener
    public void onUpdatePlaybackPosition(final int sec) {
        this.playedTime++;
        if (this.playedTime >= 5 && !this.incViewSent) {
            this.incViewSent = true;
            Analytics.track("video_play").addParam("video_id", this.file.oid + "_" + this.file.vid).addParam("quality", Integer.valueOf(this.curQuality)).addParam("position", "5s").addParam("source", this.referer).sendNow();
        }
        runOnUiThread(new Runnable() { // from class: com.vkontakte.android.NewVideoPlayerActivity.14
            @Override // java.lang.Runnable
            public void run() {
                if (!NewVideoPlayerActivity.this.seeking) {
                    NewVideoPlayerActivity.this.seekBar.setProgress(sec);
                }
                if (NewVideoPlayerActivity.this.file.duration < 3600) {
                    ((TextView) NewVideoPlayerActivity.this.findViewById(R.id.video_time1)).setText(String.format("%d:%02d", Integer.valueOf(sec / 60), Integer.valueOf(sec % 60)));
                } else {
                    ((TextView) NewVideoPlayerActivity.this.findViewById(R.id.video_time1)).setText(String.format("%d:%02d:%02d", Integer.valueOf(sec / 3600), Integer.valueOf((sec / 60) % 60), Integer.valueOf(sec % 60)));
                }
            }
        });
    }

    private void openYoutubeApp(String url) {
        Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(url));
        List<ResolveInfo> info = getPackageManager().queryIntentActivities(intent, 65536);
        Iterator<ResolveInfo> it2 = info.iterator();
        while (true) {
            if (!it2.hasNext()) {
                break;
            }
            ResolveInfo ri = it2.next();
            if (ri.activityInfo.packageName.equals("com.google.android.youtube")) {
                intent.setClassName(ri.activityInfo.packageName, ri.activityInfo.name);
                break;
            }
        }
        startActivityForResult(intent, 100500);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        trackExternalView();
    }

    private void playExternal(String url) {
        final FrameLayout webWrap = new FrameLayout(this);
        final WebView wv = new WebView(this);
        final CircularProgressBar progress = new CircularProgressBar(this);
        final boolean[] canShowProgress = {true};
        this.externalWebView = wv;
        wv.setWebViewClient(new WebViewClient() { // from class: com.vkontakte.android.NewVideoPlayerActivity.15
            boolean allowLoading = true;

            @Override // android.webkit.WebViewClient
            public boolean shouldOverrideUrlLoading(WebView view, String url2) {
                Uri uri = Uri.parse(url2);
                Uri origUri = Uri.parse(NewVideoPlayerActivity.this.file.urlExternal);
                if (!uri.getHost().equals(origUri.getHost()) || !this.allowLoading) {
                    NewVideoPlayerActivity.this.startActivity(new Intent("android.intent.action.VIEW", uri));
                } else {
                    canShowProgress[0] = true;
                    view.loadUrl(url2);
                }
                return true;
            }

            @Override // android.webkit.WebViewClient
            public void onPageFinished(WebView view, String url2) {
                super.onPageFinished(view, url2);
                this.allowLoading = false;
            }
        });
        wv.setWebChromeClient(new WebChromeClient() { // from class: com.vkontakte.android.NewVideoPlayerActivity.16
            WebChromeClient.CustomViewCallback customCallback;
            View customView;

            @Override // android.webkit.WebChromeClient
            public void onShowCustomView(View view, WebChromeClient.CustomViewCallback callback) {
                Log.d("vk", "on show custom view");
                if (this.customView != null) {
                    callback.onCustomViewHidden();
                    return;
                }
                this.customView = view;
                this.customCallback = callback;
                wv.setVisibility(8);
                webWrap.addView(this.customView, new FrameLayout.LayoutParams(-1, -1));
            }

            @Override // android.webkit.WebChromeClient
            public void onHideCustomView() {
                Log.d("vk", "On hide custom view");
                if (this.customView != null && this.customCallback != null) {
                    webWrap.removeView(this.customView);
                    this.customCallback.onCustomViewHidden();
                    this.customView = null;
                    this.customCallback = null;
                    wv.setVisibility(0);
                }
            }

            @Override // android.webkit.WebChromeClient
            public void onProgressChanged(WebView view, int progr) {
                if (progr == 100 && progress.getVisibility() == 0) {
                    ViewUtils.setVisibilityAnimated(progress, 8);
                    canShowProgress[0] = false;
                } else if (progress.getVisibility() == 8 && canShowProgress[0]) {
                    ViewUtils.setVisibilityAnimated(progress, 0);
                }
                progress.setProgress(((double) progr) / 100.0d);
            }

            @Override // android.webkit.WebChromeClient
            public View getVideoLoadingProgressView() {
                ProgressBar progr = new ProgressBar(NewVideoPlayerActivity.this);
                progr.setIndeterminateDrawable(NewVideoPlayerActivity.this.getResources().getDrawable(R.drawable.progress_light));
                progr.setBackgroundResource(R.drawable.video_btn_bg_up);
                progr.setPadding(Global.scale(10.0f), Global.scale(10.0f), Global.scale(10.0f), Global.scale(10.0f));
                return progr;
            }
        });
        wv.getSettings().setJavaScriptEnabled(true);
        wv.getSettings().setPluginState(WebSettings.PluginState.ON);
        wv.setBackgroundColor(ViewCompat.MEASURED_STATE_MASK);
        webWrap.setBackgroundColor(ViewCompat.MEASURED_STATE_MASK);
        setContentView(webWrap);
        webWrap.addView(wv, new FrameLayout.LayoutParams(-1, -1));
        webWrap.addView(progress, new FrameLayout.LayoutParams(Global.scale(70.0f), Global.scale(70.0f), 17));
        progress.setVisibility(8);
        wv.loadUrl(url);
        getActionBar().hide();
        trackExternalView();
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public boolean dispatchKeyEvent(KeyEvent ev) {
        if (ev.getKeyCode() != 4) {
            return super.dispatchKeyEvent(ev);
        }
        if (ev.getAction() != 1) {
            return true;
        }
        onBackPressed();
        return true;
    }

    @Override // android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, Intent intent) {
        finish();
    }

    @Override // android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        this.wakelock.release();
        if (this.player != null) {
            this.player.stopAndRelease();
        }
        if (this.externalWebView != null) {
            this.externalWebView.destroy();
            this.externalWebView = null;
        }
        Intent intent = new Intent(AudioPlayerService.B_ACTION_PLAYER_CONTROL);
        intent.putExtra("action", 8);
        sendBroadcast(intent);
        if (getIntent().hasExtra("_flv")) {
            Timer timer = new Timer();
            timer.schedule(new TimerTask() { // from class: com.vkontakte.android.NewVideoPlayerActivity.17
                @Override // java.util.TimerTask, java.lang.Runnable
                public void run() {
                    System.exit(0);
                }
            }, 200L);
        }
        TelephonyManager telManager = (TelephonyManager) getSystemService("phone");
        telManager.listen(this.callStateReceiver, 0);
        if (this.trackRunnable != null) {
            getWindow().getDecorView().removeCallbacks(this.trackRunnable);
            this.trackRunnable = null;
        }
    }

    @Override // android.widget.SeekBar.OnSeekBarChangeListener
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
    }

    @Override // android.widget.SeekBar.OnSeekBarChangeListener
    public void onStartTrackingTouch(SeekBar seekBar) {
        if (this.ready) {
            this.seeking = true;
            cancelHideUI();
        }
    }

    @Override // android.widget.SeekBar.OnSeekBarChangeListener
    public void onStopTrackingTouch(SeekBar seekBar) {
        if (this.ready) {
            this.seeking = false;
            this.player.seek(seekBar.getProgress() * 1000);
            hideUI(ACRAConstants.DEFAULT_SOCKET_TIMEOUT);
        }
    }

    @Override // com.vkontakte.android.media.AbsVideoPlayer.PlayerStateListener
    public void onPlaybackCompleted() {
        if (this.file.repeat) {
            this.player.seek(0);
            this.player.play();
        } else {
            this.playing = false;
            this.completed = true;
            runOnUiThread(new Runnable() { // from class: com.vkontakte.android.NewVideoPlayerActivity.18
                @Override // java.lang.Runnable
                public void run() {
                    ((ImageView) NewVideoPlayerActivity.this.findViewById(R.id.video_btn)).setImageResource(R.drawable.ic_video_play);
                    NewVideoPlayerActivity.this.showUI();
                    NewVideoPlayerActivity.this.cancelHideUI();
                    FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-2, -2);
                    lp.gravity = 17;
                    NewVideoPlayerActivity.this.endMenu.setLayoutParams(lp);
                    if (NewVideoPlayerActivity.this.thumb != null) {
                        try {
                            if (NewVideoPlayerActivity.this.thumb.getParent() != null) {
                                ((ViewGroup) NewVideoPlayerActivity.this.thumb.getParent()).removeView(NewVideoPlayerActivity.this.thumb);
                            }
                            ((ViewGroup) NewVideoPlayerActivity.this.findViewById(R.id.video_root)).addView(NewVideoPlayerActivity.this.thumb, 2);
                        } catch (Exception e) {
                        }
                    }
                    if (NewVideoPlayerActivity.this.endMenu.getParent() == null) {
                        ((ViewGroup) NewVideoPlayerActivity.this.findViewById(R.id.video_root)).addView(NewVideoPlayerActivity.this.endMenu);
                    }
                    AlphaAnimation aa = new AlphaAnimation(0.0f, 1.0f);
                    aa.setDuration(350L);
                    NewVideoPlayerActivity.this.endMenu.startAnimation(aa);
                }
            });
        }
    }

    @Override // com.vkontakte.android.media.AbsVideoPlayer.PlayerStateListener
    public void onError(final int errCode) {
        runOnUiThread(new Runnable() { // from class: com.vkontakte.android.NewVideoPlayerActivity.19
            @Override // java.lang.Runnable
            public void run() {
                int stringR = -1;
                switch (errCode) {
                    case -1:
                        stringR = R.string.video_err_network;
                        break;
                    case 0:
                        stringR = R.string.video_err_os;
                        break;
                    case 1:
                        stringR = R.string.video_err_decode;
                        break;
                }
                if (stringR != -1) {
                    new VKAlertDialog.Builder(NewVideoPlayerActivity.this).setTitle(R.string.error).setMessage(stringR).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.NewVideoPlayerActivity.19.2
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog, int which) {
                            NewVideoPlayerActivity.this.finish();
                        }
                    }).setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vkontakte.android.NewVideoPlayerActivity.19.1
                        @Override // android.content.DialogInterface.OnCancelListener
                        public void onCancel(DialogInterface dialog) {
                            NewVideoPlayerActivity.this.finish();
                        }
                    }).show();
                }
            }
        });
    }

    @Override // com.vkontakte.android.media.AbsVideoPlayer.PlayerStateListener
    public void onUpdateBuffered(int percent) {
        this.seekBar.setSecondaryProgress((int) ((percent / 100.0f) * this.file.duration));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hideUI() {
        if (this.timer != null) {
            this.timer.cancel();
        }
        this.timer = null;
        if (this.uiVisible) {
            this.uiVisible = false;
            findViewById(R.id.video_bottombar).startAnimation(this.animBottomHide);
            if (this.actionBarView != null) {
                this.actionBarView.startAnimation(this.animTopHide);
                if (this.statusBG != null) {
                    this.statusBG.startAnimation(this.animTopHide);
                }
            } else {
                getActionBar().hide();
            }
            findViewById(R.id.video_root).postDelayed(new Runnable() { // from class: com.vkontakte.android.NewVideoPlayerActivity.20
                @Override // java.lang.Runnable
                public void run() {
                    NewVideoPlayerActivity.this.findViewById(R.id.video_bottombar).setVisibility(4);
                    if (NewVideoPlayerActivity.this.actionBarView != null) {
                        NewVideoPlayerActivity.this.actionBarView.setVisibility(4);
                    }
                    if (NewVideoPlayerActivity.this.statusBG != null) {
                        NewVideoPlayerActivity.this.statusBG.setVisibility(4);
                    }
                }
            }, 300L);
            if (Integer.parseInt(Build.VERSION.SDK) >= 14) {
                findViewById(R.id.video_root).postDelayed(new Runnable() { // from class: com.vkontakte.android.NewVideoPlayerActivity.21
                    @Override // java.lang.Runnable
                    public void run() {
                        NewVideoPlayerActivity.this.ignoreNextVisibilityChange = true;
                        try {
                            View.class.getMethod("setSystemUiVisibility", Integer.TYPE).invoke(NewVideoPlayerActivity.this.findViewById(R.id.video_root), 2);
                        } catch (Exception e) {
                        }
                        NewVideoPlayerActivity.this.resize();
                    }
                }, 300L);
            } else if (Integer.parseInt(Build.VERSION.SDK) >= 11) {
                this.ignoreNextVisibilityChange = false;
                try {
                    View.class.getMethod("setSystemUiVisibility", Integer.TYPE).invoke(findViewById(R.id.video_root), 1);
                } catch (Exception e) {
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hideUI(int delay) {
        if (this.timer != null) {
            this.timer.cancel();
        }
        this.timer = new Timer();
        this.timer.schedule(new TimerTask() { // from class: com.vkontakte.android.NewVideoPlayerActivity.22
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                NewVideoPlayerActivity.this.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.NewVideoPlayerActivity.22.1
                    @Override // java.lang.Runnable
                    public void run() {
                        NewVideoPlayerActivity.this.hideUI();
                    }
                });
            }
        }, delay);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void cancelHideUI() {
        if (this.timer != null) {
            this.timer.cancel();
        }
        this.timer = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showUI() {
        if (!this.uiVisible) {
            this.uiVisible = true;
            findViewById(R.id.video_bottombar).setVisibility(0);
            findViewById(R.id.video_bottombar).startAnimation(this.animBottomShow);
            if (this.actionBarView != null) {
                this.actionBarView.setVisibility(0);
                this.actionBarView.startAnimation(this.animTopShow);
            } else {
                getActionBar().show();
            }
            if (Integer.parseInt(Build.VERSION.SDK) >= 11) {
                this.ignoreNextVisibilityChange = true;
                try {
                    View.class.getMethod("setSystemUiVisibility", Integer.TYPE).invoke(findViewById(R.id.video_root), 0);
                } catch (Exception e) {
                }
            }
            hideUI(ACRAConstants.DEFAULT_SOCKET_TIMEOUT);
        }
    }

    @Override // android.app.Activity
    public void onPause() {
        super.onPause();
        if (this.completed) {
            this.needRestartPlayer = true;
        }
        if (this.playing) {
            this.player.pause();
            ((ImageView) findViewById(R.id.video_btn)).setImageResource(R.drawable.ic_video_play);
            this.playing = false;
            showUI();
            cancelHideUI();
        }
        if (this.externalWebView != null) {
            this.externalWebView.onPause();
        }
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        if (this.externalWebView != null) {
            this.externalWebView.onResume();
        }
    }

    private class CallStateReceiver extends PhoneStateListener {
        private CallStateReceiver() {
        }

        @Override // android.telephony.PhoneStateListener
        public void onCallStateChanged(int state, String incomingNumber) {
            Log.i("vk", "call state is " + state + "; " + NewVideoPlayerActivity.this.playing);
            if (!NewVideoPlayerActivity.this.pausedByCall && state != 0 && NewVideoPlayerActivity.this.playing) {
                NewVideoPlayerActivity.this.pausedByCall = true;
                NewVideoPlayerActivity.this.player.pause();
            }
            if (NewVideoPlayerActivity.this.pausedByCall && state == 0) {
                NewVideoPlayerActivity.this.pausedByCall = false;
                NewVideoPlayerActivity.this.player.play();
            }
        }
    }

    @Override // com.vkontakte.android.media.AbsVideoPlayer.PlayerStateListener
    public void onEndOfBuffer() {
        runOnUiThread(new Runnable() { // from class: com.vkontakte.android.NewVideoPlayerActivity.23
            @Override // java.lang.Runnable
            public void run() {
                NewVideoPlayerActivity.this.findViewById(R.id.video_progress_wrap).setVisibility(0);
            }
        });
    }

    @Override // com.vkontakte.android.media.AbsVideoPlayer.PlayerStateListener
    public void onPlaybackResumed() {
        runOnUiThread(new Runnable() { // from class: com.vkontakte.android.NewVideoPlayerActivity.24
            @Override // java.lang.Runnable
            public void run() {
                NewVideoPlayerActivity.this.findViewById(R.id.video_progress_wrap).setVisibility(8);
            }
        });
    }

    private void trackExternalView() {
        this.trackRunnable = new Runnable() { // from class: com.vkontakte.android.NewVideoPlayerActivity.25
            @Override // java.lang.Runnable
            public void run() {
                NewVideoPlayerActivity.this.trackRunnable = null;
                Analytics.track("video_play").addParam("video_id", NewVideoPlayerActivity.this.file.oid + "_" + NewVideoPlayerActivity.this.file.vid).addParam("position", "5s").addParam("source", NewVideoPlayerActivity.this.referer).sendNow();
            }
        };
        getWindow().getDecorView().postDelayed(this.trackRunnable, 5000L);
    }
}

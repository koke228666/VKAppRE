package com.vkontakte.android;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.FragmentTransaction;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.TransitionDrawable;
import android.os.Build;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.support.v4.view.PagerAdapter;
import android.support.v4.view.ViewCompat;
import android.support.v4.view.ViewPager;
import android.support.v4.widget.ExploreByTouchHelper;
import android.text.method.ScrollingMovementMethod;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import com.facebook.android.Facebook;
import com.vkontakte.android.AudioPlayerService;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.Group;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.audio.AudioAdd;
import com.vkontakte.android.api.audio.AudioDelete;
import com.vkontakte.android.api.audio.AudioGetLyrics;
import com.vkontakte.android.cache.AlbumArtRetriever;
import com.vkontakte.android.cache.AudioCache;
import com.vkontakte.android.data.Groups;
import com.vkontakte.android.fragments.AudioPlaylistFragment;
import com.vkontakte.android.ui.AlbumScrollView;
import com.vkontakte.android.ui.DepthPageTransformer;
import com.vkontakte.android.ui.Fonts;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

/* JADX INFO: loaded from: classes.dex */
public class AudioPlayerActivity extends VKFragmentActivity implements AudioPlayerService.PlayerCallback {
    private static Drawable pauseIcon;
    private static Drawable playIcon;
    ImageView addBtn;
    private View aview;
    private int coverAid;
    private int coverOid;
    AudioFile file;
    private int viewPagerScrollState;
    boolean wasTouching;
    boolean canUpdateProgress = true;
    public boolean isRegistered = false;
    private HashMap<Integer, View> coverViews = new HashMap<>();
    private boolean firstInfoUpdate = true;
    private String animArtist = "";
    private String animTitle = "";
    private APIRequest addRequest = null;
    private BroadcastReceiver receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.AudioPlayerActivity.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            AudioFile file;
            if (AudioCache.ACTION_ALBUM_ART_AVAILABLE.equals(intent.getAction())) {
                int oid = intent.getIntExtra("oid", 0);
                int aid = intent.getIntExtra(Facebook.ATTRIBUTION_ID_COLUMN_NAME, 0);
                if (AudioPlayerService.sharedInstance != null && (file = AudioPlayerService.sharedInstance.getCurrentFile()) != null && file.aid == aid && file.oid == oid) {
                    AudioPlayerActivity.this.forceUpdateCover();
                }
                AudioPlayerActivity.this.updatePager();
                return;
            }
            if (AudioPlayerService.ACTION_UPDATE_AUDIO_LISTS.equals(intent.getAction())) {
                AudioPlayerActivity.this.invalidateOptionsMenu();
                AudioPlayerActivity.this.updatePager();
            } else if (AudioPlayerService.ACTION_SERVICE_STOPPING.equals(intent.getAction())) {
                AudioPlayerActivity.this.finish();
            }
        }
    };

    @Override // com.vkontakte.android.VKFragmentActivity, android.app.Activity
    public void onCreate(Bundle b) {
        requestWindowFeature(9);
        super.onCreate(b);
        if (Build.VERSION.SDK_INT >= 21) {
            ViewUtils.setNavigationBarColor(getWindow(), 0);
            ViewUtils.setStatusBarColor(getWindow(), ViewCompat.MEASURED_STATE_MASK);
        } else if (Build.VERSION.SDK_INT >= 19) {
            getWindow().addFlags(134217728);
        }
        getWindow().getDecorView().setBackgroundResource(R.drawable.bg_audio_player);
        getActionBar().setBackgroundDrawable(getResources().getDrawable(R.drawable.bg_actionbar_black_transparent));
        getActionBar().setDisplayHomeAsUpEnabled(true);
        getActionBar().setHomeButtonEnabled(true);
        setTitle(R.string.now_playing);
        IntentFilter filter = new IntentFilter();
        filter.addAction(AudioCache.ACTION_ALBUM_ART_AVAILABLE);
        filter.addAction(AudioPlayerService.ACTION_UPDATE_AUDIO_LISTS);
        filter.addAction(AudioPlayerService.ACTION_SERVICE_STOPPING);
        VKApplication.context.registerReceiver(this.receiver, filter, "com.vkontakte.android.permission.ACCESS_DATA", null);
        this.viewPagerScrollState = 0;
        this.aview = View.inflate(this, R.layout.audio_player, null);
        this.aview.setLayoutParams(new LinearLayout.LayoutParams(-1, -1));
        this.aview.post(new Runnable() { // from class: com.vkontakte.android.AudioPlayerActivity.2
            @Override // java.lang.Runnable
            public void run() {
            }
        });
        this.aview.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() { // from class: com.vkontakte.android.AudioPlayerActivity.3
            @Override // android.view.ViewTreeObserver.OnPreDrawListener
            public boolean onPreDraw() {
                int id = R.id.aplayer_cover_pager;
                AudioPlayerActivity.this.aview.getViewTreeObserver().removeOnPreDrawListener(this);
                int add = 0;
                if (AudioPlayerActivity.this.findViewById(R.id.aplayer_cover_pager) == null) {
                    ((ViewGroup) AudioPlayerActivity.this.findViewById(R.id.audio_player_cover_scroll)).getChildAt(0).setPadding(0, AudioPlayerActivity.this.getActionBar().getHeight() + Global.scale(8.0f), 0, 0);
                    RelativeLayout.LayoutParams lp = (RelativeLayout.LayoutParams) AudioPlayerActivity.this.findViewById(R.id.audio_player_cover_scroll).getLayoutParams();
                    lp.width = (AudioPlayerActivity.this.aview.getHeight() - AudioPlayerActivity.this.getActionBar().getHeight()) - Global.scale(Build.VERSION.SDK_INT < 19 ? 0.0f : 16.0f);
                    AudioPlayerActivity.this.findViewById(R.id.audio_player_cover_scroll).setLayoutParams(lp);
                    AudioPlayerActivity.this.aview.forceLayout();
                }
                if (AudioPlayerActivity.this.findViewById(R.id.padder) != null) {
                    if (Build.VERSION.SDK_INT < 19) {
                        ViewGroup.LayoutParams lp2 = AudioPlayerActivity.this.findViewById(R.id.padder).getLayoutParams();
                        lp2.height = AudioPlayerActivity.this.getActionBar().getHeight();
                        AudioPlayerActivity.this.findViewById(R.id.padder).setLayoutParams(lp2);
                    }
                    add = Global.scale(8.0f);
                }
                if (Build.VERSION.SDK_INT >= 19) {
                    if (AudioPlayerActivity.this.findViewById(R.id.aplayer_cover_pager) == null) {
                        id = R.id.audio_player_cover_scroll;
                    }
                    RelativeLayout.LayoutParams lp3 = (RelativeLayout.LayoutParams) AudioPlayerActivity.this.findViewById(id).getLayoutParams();
                    lp3.topMargin = -(AudioPlayerActivity.this.getActionBar().getHeight() + add);
                    AudioPlayerActivity.this.findViewById(id).setLayoutParams(lp3);
                    return true;
                }
                return true;
            }
        });
        setContentView(this.aview);
        ((ViewGroup) this.aview).setClipToPadding(false);
        if (Build.VERSION.SDK_INT >= 19) {
            this.aview.setFitsSystemWindows(true);
        }
        findViewById(R.id.aplayer_play).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.AudioPlayerActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (AudioPlayerService.sharedInstance != null) {
                    if (AudioPlayerService.sharedInstance.isPlaying()) {
                        AudioPlayerService.sharedInstance.unregisterRemoteControl();
                    } else {
                        AudioPlayerService.sharedInstance.registerRemoteControl();
                    }
                    AudioPlayerService.sharedInstance.togglePlayPause();
                }
            }
        });
        findViewById(R.id.aplayer_next).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.AudioPlayerActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (AudioPlayerActivity.this.viewPagerScrollState == 0) {
                    AudioPlayerService.sharedInstance.nextTrack();
                }
            }
        });
        findViewById(R.id.aplayer_prev).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.AudioPlayerActivity.6
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (AudioPlayerActivity.this.viewPagerScrollState == 0) {
                    AudioPlayerService.sharedInstance.prevTrack();
                }
            }
        });
        ((SeekBar) findViewById(R.id.aplayer_progress)).setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.vkontakte.android.AudioPlayerActivity.7
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar) {
                AudioPlayerService.sharedInstance.seek(seekBar.getProgress());
                AudioPlayerActivity.this.canUpdateProgress = true;
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar) {
                AudioPlayerActivity.this.canUpdateProgress = false;
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
            }
        });
        ((TextView) findViewById(R.id.aplayer_artist)).setText("");
        ((TextView) findViewById(R.id.aplayer_title)).setText("");
        if (AudioPlayerService.sharedInstance != null) {
            findViewById(R.id.aplayer_repeat).setSelected(AudioPlayerService.sharedInstance.isLoop());
            findViewById(R.id.aplayer_shuffle).setSelected(AudioPlayerService.sharedInstance.isRandom());
        }
        findViewById(R.id.aplayer_repeat).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.AudioPlayerActivity.8
            @Override // android.view.View.OnClickListener
            public void onClick(View arg0) {
                if (AudioPlayerService.sharedInstance != null) {
                    AudioPlayerService.sharedInstance.setLoop(!AudioPlayerService.sharedInstance.isLoop());
                    AudioPlayerActivity.this.findViewById(R.id.aplayer_repeat).setSelected(AudioPlayerService.sharedInstance.isLoop());
                }
            }
        });
        findViewById(R.id.aplayer_shuffle).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.AudioPlayerActivity.9
            @Override // android.view.View.OnClickListener
            public void onClick(View arg0) {
                if (AudioPlayerService.sharedInstance != null) {
                    AudioPlayerService.sharedInstance.setRandom(!AudioPlayerService.sharedInstance.isRandom());
                    AudioPlayerActivity.this.findViewById(R.id.aplayer_shuffle).setSelected(AudioPlayerService.sharedInstance.isRandom());
                }
            }
        });
        findViewById(R.id.aplayer_broadcast).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.AudioPlayerActivity.10
            @Override // android.view.View.OnClickListener
            public void onClick(View arg0) {
                if (AudioPlayerService.sharedInstance != null) {
                    AudioPlayerActivity.this.showBroadcastDialog();
                }
            }
        });
        if (playIcon == null) {
            playIcon = getResources().getDrawable(R.drawable.ic_aplayer_play);
            pauseIcon = getResources().getDrawable(R.drawable.ic_aplayer_pause);
        }
        ((TextView) findViewById(R.id.aplayer_artist)).setTypeface(Fonts.getRobotoLight());
        ((TextView) findViewById(R.id.aplayer_title)).setTypeface(Fonts.getRobotoLight());
        boolean isTouchWiz = new File("/system/app/SecLauncher2.apk").exists() || new File("/system/app/SecLauncher3.apk").exists();
        if (isTouchWiz) {
            ((TextView) findViewById(R.id.aplayer_artist)).setMovementMethod(new ScrollingMovementMethod());
            ((TextView) findViewById(R.id.aplayer_title)).setMovementMethod(new ScrollingMovementMethod());
        } else {
            findViewById(R.id.aplayer_artist).setSelected(true);
            findViewById(R.id.aplayer_title).setSelected(true);
        }
        ((TextView) findViewById(R.id.aplayer_time)).setTypeface(Fonts.getRobotoLightItalic());
        ((TextView) findViewById(R.id.aplayer_duration)).setTypeface(Fonts.getRobotoLightItalic());
        if (AudioPlayerService.sharedInstance != null) {
            findViewById(R.id.aplayer_broadcast).setSelected(AudioPlayerService.sharedInstance.isBroadcast());
        }
        this.coverOid = 0;
        this.coverAid = 0;
        ViewPager pager = (ViewPager) this.aview.findViewById(R.id.aplayer_cover_pager);
        if (pager != null) {
            pager.setAdapter(new CoverPagerAdapter());
            if (AudioPlayerService.sharedInstance != null) {
                pager.setCurrentItem(AudioPlayerService.sharedInstance.getPlaylistPosition() + 1, false);
            }
            pager.setOnPageChangeListener(new AnonymousClass11(pager));
            if (Build.VERSION.SDK_INT >= 14) {
                pager.setPageTransformer(true, new DepthPageTransformer());
            }
        }
        this.aview.post(new Runnable() { // from class: com.vkontakte.android.AudioPlayerActivity.12
            @Override // java.lang.Runnable
            public void run() {
                AudioPlayerActivity.this.aview.setBackgroundColor(0);
            }
        });
    }

    /* JADX INFO: renamed from: com.vkontakte.android.AudioPlayerActivity$11, reason: invalid class name */
    class AnonymousClass11 implements ViewPager.OnPageChangeListener {
        int curPage;
        int lastState;
        final /* synthetic */ ViewPager val$pager;

        AnonymousClass11(ViewPager viewPager) {
            this.val$pager = viewPager;
        }

        @Override // android.support.v4.view.ViewPager.OnPageChangeListener
        public void onPageSelected(int pos) {
        }

        @Override // android.support.v4.view.ViewPager.OnPageChangeListener
        public void onPageScrolled(int page, float offset, int offsetPx) {
            if (this.lastState != 0 && AudioPlayerActivity.this.wasTouching) {
                if (page < this.curPage) {
                    offset = 1.0f - offset;
                }
                if ((offset != 0.0f || page == this.curPage || this.lastState != 2) && offset >= 0.0f) {
                    AudioPlayerService.sharedInstance.setVolume(1.0f - offset);
                }
            }
        }

        @Override // android.support.v4.view.ViewPager.OnPageChangeListener
        public void onPageScrollStateChanged(int state) {
            int realPos;
            Log.i("vk", "state changed " + state);
            AudioPlayerActivity.this.viewPagerScrollState = state;
            this.lastState = state;
            if (state == 0) {
                int pos = this.val$pager.getCurrentItem();
                if (pos <= 0) {
                    realPos = AudioPlayerService.sharedInstance.getPlaylistLength() - 1;
                } else {
                    realPos = pos > AudioPlayerService.sharedInstance.getPlaylistLength() ? 0 : pos - 1;
                }
                AudioPlayerActivity.this.wasTouching = false;
                if (pos == 0) {
                    this.val$pager.postDelayed(new Runnable() { // from class: com.vkontakte.android.AudioPlayerActivity.11.1
                        @Override // java.lang.Runnable
                        public void run() {
                            AnonymousClass11.this.val$pager.postInvalidate();
                            AnonymousClass11.this.onPageScrollStateChanged(0);
                            AnonymousClass11.this.val$pager.setAdapter(AnonymousClass11.this.val$pager.getAdapter());
                            AnonymousClass11.this.val$pager.setCurrentItem(AnonymousClass11.this.val$pager.getAdapter().getCount() - 2, false);
                        }
                    }, 10L);
                }
                if (pos >= this.val$pager.getAdapter().getCount() - 1) {
                    this.val$pager.postDelayed(new Runnable() { // from class: com.vkontakte.android.AudioPlayerActivity.11.2
                        @Override // java.lang.Runnable
                        public void run() {
                            AnonymousClass11.this.val$pager.postInvalidate();
                            AnonymousClass11.this.onPageScrollStateChanged(0);
                            AnonymousClass11.this.val$pager.setAdapter(AnonymousClass11.this.val$pager.getAdapter());
                            AnonymousClass11.this.val$pager.setCurrentItem(1, false);
                        }
                    }, 10L);
                }
                if (AudioPlayerService.sharedInstance.getPlaylistPosition() != realPos && pos - 1 == realPos) {
                    AudioPlayerService.sharedInstance.jumpToTrack(realPos);
                }
            }
            if (state == 1) {
                this.curPage = this.val$pager.getCurrentItem();
                AudioPlayerActivity.this.wasTouching = true;
            }
        }
    }

    @Override // android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        try {
            VKApplication.context.unregisterReceiver(this.receiver);
        } catch (Exception e) {
        }
    }

    @Override // com.vkontakte.android.VKFragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        setVolumeControlStream(3);
        if (AudioPlayerService.sharedInstance == null || AudioPlayerService.sharedInstance.getCurrentFile() == null) {
            finish();
        } else {
            AudioPlayerService.sharedInstance.registerPlayerView(this);
        }
    }

    @Override // com.vkontakte.android.VKFragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
        setVolumeControlStream(ExploreByTouchHelper.INVALID_ID);
        if (AudioPlayerService.sharedInstance != null) {
            if (this.viewPagerScrollState != 0) {
                AudioPlayerService.sharedInstance.setVolume(1.0f);
            }
            AudioPlayerService.sharedInstance.unregisterPlayerView(this);
        }
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.audio, menu);
        return true;
    }

    @Override // android.app.Activity
    public boolean onPrepareOptionsMenu(Menu menu) {
        AudioFile f;
        if (AudioPlayerService.sharedInstance != null && (f = AudioPlayerService.sharedInstance.getCurrentFile()) != null) {
            boolean cached = AudioCache.isCached(f.oid, f.aid) || AudioCache.isCached(f.oldOid, f.oldAid);
            Log.i("vk", "IS CACHED = " + cached);
            menu.findItem(R.id.audio_cache).setIcon(cached ? R.drawable.ic_aplayer_cache_active : R.drawable.ic_aplayer_cache_normal);
            menu.findItem(R.id.audio_cache).setChecked(cached);
            menu.findItem(R.id.audio_cache).setEnabled(PreferenceManager.getDefaultSharedPreferences(this).getBoolean("enableAudioCache", true) || cached);
            if (f.oid == Global.uid) {
                menu.findItem(R.id.audio_add).setVisible(f.oldAid != 0);
                if (f.oldAid != 0) {
                    menu.findItem(R.id.audio_add).setIcon(R.drawable.ic_aplayer_added);
                }
                menu.findItem(R.id.audio_delete).setVisible(f.fromAttachment ? false : true);
            } else {
                menu.findItem(R.id.audio_add).setVisible(true);
                menu.findItem(R.id.audio_add).setIcon(R.drawable.ic_ab_add);
                menu.findItem(R.id.audio_delete).setVisible(false);
            }
            menu.findItem(R.id.audio_lyrics).setEnabled(haveLyrics());
            Log.i("vk", "lyrics enabled=" + menu.findItem(R.id.audio_lyrics).isEnabled());
        }
        return true;
    }

    @Override // com.vkontakte.android.VKFragmentActivity, android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                if (isTaskRoot()) {
                    Intent intent = new Intent(this, (Class<?>) MainActivity.class);
                    intent.putExtra("class", "AudioListFragment");
                    intent.putExtra("args", new Bundle());
                    intent.addFlags(67108864);
                    startActivity(intent);
                    finish();
                    return true;
                }
                break;
            case R.id.audio_add /* 2131231391 */:
                addCurrent();
                return true;
            case R.id.audio_list /* 2131231392 */:
                AudioPlaylistFragment pf = new AudioPlaylistFragment();
                FragmentTransaction ft = getFragmentManager().beginTransaction();
                ft.addToBackStack(null);
                pf.show(ft, "dialog");
                return true;
            case R.id.audio_cache /* 2131231393 */:
                toggleCachedState();
                return true;
            case R.id.audio_lyrics /* 2131231394 */:
                showLyrics();
                return true;
            case R.id.audio_delete /* 2131231395 */:
                confirmAndDelete();
                return true;
            case R.id.audio_search_artist /* 2131231396 */:
                searchArtist();
                return true;
            case R.id.send_to_friend /* 2131231397 */:
                NewsEntry e = new NewsEntry();
                e.attachments = new ArrayList<>();
                e.attachments.add(new AudioAttachment(AudioPlayerService.sharedInstance.getCurrentFile()));
                e.type = -1;
                Intent intent2 = new Intent(this, (Class<?>) RepostActivity.class);
                intent2.putExtra("post", e);
                intent2.putExtra("msg", true);
                startActivity(intent2);
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override // android.app.Activity
    public boolean onNavigateUp() {
        finish();
        return true;
    }

    private void toggleCachedState() {
        if (AudioPlayerService.sharedInstance != null) {
            AudioPlayerService audioPlayerService = AudioPlayerService.sharedInstance;
            if (!AudioPlayerService.isEnoughSpaceToCache()) {
                Toast.makeText(this, R.string.no_space_to_cache, 0).show();
                return;
            }
            AudioFile file = AudioPlayerService.sharedInstance.getCurrentFile();
            if (file != null) {
                if (AudioCache.isCached(file.oid, file.aid)) {
                    AudioCache.deleteCurrent();
                } else {
                    AudioPlayerService.sharedInstance.saveCurrent();
                }
                invalidateOptionsMenu();
            }
        }
    }

    private void addCurrent() {
        if (AudioPlayerService.sharedInstance != null && this.addRequest == null) {
            final AudioFile file = AudioPlayerService.sharedInstance.getCurrentFile();
            if (file.oid == Global.uid) {
                deleteFile(file, false);
            } else if (file != null) {
                this.addRequest = new AudioAdd(file.oid, file.aid, 0).setCallback(new Callback<Integer>() { // from class: com.vkontakte.android.AudioPlayerActivity.13
                    @Override // com.vkontakte.android.api.Callback
                    public void success(Integer id) {
                        Toast.makeText(AudioPlayerActivity.this, R.string.audio_added, 0).show();
                        Intent intent = new Intent(AudioCache.ACTION_FILE_ADDED);
                        AudioPlayerService.sharedInstance.setCurrentFileIDs(Global.uid, id.intValue());
                        file.oid = Global.uid;
                        file.aid = id.intValue();
                        intent.putExtra("file", file);
                        AudioPlayerActivity.this.sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
                        AudioPlayerActivity.this.invalidateOptionsMenu();
                        AudioPlayerActivity.this.addRequest = null;
                    }

                    @Override // com.vkontakte.android.api.Callback
                    public void fail(APIRequest.ErrorResponse error) {
                        Toast.makeText(AudioPlayerActivity.this, R.string.audio_add_error, 0).show();
                        AudioPlayerActivity.this.addRequest = null;
                    }
                }).exec(this);
            }
        }
    }

    private void confirmAndDelete() {
        final AudioFile file;
        if (AudioPlayerService.sharedInstance != null && (file = AudioPlayerService.sharedInstance.getCurrentFile()) != null) {
            new VKAlertDialog.Builder(this).setTitle(R.string.confirm).setMessage(R.string.delete_audio_confirm_profile).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.AudioPlayerActivity.14
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    AudioPlayerActivity.this.deleteFile(file, true);
                }
            }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteFile(final AudioFile f, final boolean updateCover) {
        new AudioDelete(f.oid, f.aid).setCallback(new ResultlessCallback(this) { // from class: com.vkontakte.android.AudioPlayerActivity.15
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                Toast.makeText(AudioPlayerActivity.this, R.string.audio_deleted, 0).show();
                Intent intent = new Intent(AudioCache.ACTION_FILE_DELETED);
                intent.putExtra(Facebook.ATTRIBUTION_ID_COLUMN_NAME, f.aid);
                AudioPlayerActivity.this.sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
                if (f.oldAid != 0) {
                    AudioPlayerService.sharedInstance.resetCurrentFileIDs();
                } else {
                    AudioPlayerService.sharedInstance.removeCurrentFile();
                }
                AudioPlayerActivity.this.invalidateOptionsMenu();
                if (updateCover) {
                    AudioPlayerActivity.this.invalidatePager();
                }
            }
        }).exec(this);
    }

    private void searchArtist() {
        AudioFile file;
        if (AudioPlayerService.sharedInstance != null && (file = AudioPlayerService.sharedInstance.getCurrentFile()) != null) {
            Bundle args = new Bundle();
            args.putCharSequence("search", file.artist);
            Navigate.to("AudioListFragment", args, this);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public View getCurrentCoverScroller() {
        ViewPager pager = (ViewPager) this.aview.findViewById(R.id.aplayer_cover_pager);
        return (pager == null || AudioPlayerService.sharedInstance == null) ? this.aview.findViewById(R.id.audio_player_cover_scroll) : this.coverViews.get(Integer.valueOf(AudioPlayerService.sharedInstance.getPlaylistPosition()));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean usePager() {
        return this.aview.findViewById(R.id.aplayer_cover_pager) != null;
    }

    public void updatePager() {
        ViewPager pager = (ViewPager) this.aview.findViewById(R.id.aplayer_cover_pager);
        if (pager != null) {
            pager.getAdapter().notifyDataSetChanged();
        }
    }

    public void invalidatePager() {
        ViewPager pager = (ViewPager) this.aview.findViewById(R.id.aplayer_cover_pager);
        if (pager != null) {
            pager.setAdapter(pager.getAdapter());
        }
    }

    /* JADX INFO: renamed from: com.vkontakte.android.AudioPlayerActivity$16, reason: invalid class name */
    class AnonymousClass16 implements Runnable {
        final /* synthetic */ AudioFile val$f;

        AnonymousClass16(AudioFile audioFile) {
            this.val$f = audioFile;
        }

        @Override // java.lang.Runnable
        public void run() {
            int realPos;
            AudioPlayerActivity.this.file = this.val$f;
            if (Build.VERSION.SDK_INT < 14 || AudioPlayerActivity.this.firstInfoUpdate) {
                ((TextView) AudioPlayerActivity.this.findViewById(R.id.aplayer_artist)).setText(this.val$f.artist);
                ((TextView) AudioPlayerActivity.this.findViewById(R.id.aplayer_title)).setText(this.val$f.title);
                AudioPlayerActivity.this.firstInfoUpdate = false;
            } else {
                final TextView artist = (TextView) AudioPlayerActivity.this.findViewById(R.id.aplayer_artist);
                final TextView title = (TextView) AudioPlayerActivity.this.findViewById(R.id.aplayer_title);
                String curArtist = artist.getText().toString();
                String curTitle = title.getText().toString();
                if ((!curArtist.equals(this.val$f.artist) || !curTitle.equals(this.val$f.title)) && (!this.val$f.artist.equals(AudioPlayerActivity.this.animArtist) || !this.val$f.title.equals(AudioPlayerActivity.this.animTitle))) {
                    AudioPlayerActivity.this.animArtist = this.val$f.artist;
                    AudioPlayerActivity.this.animTitle = this.val$f.title;
                    AnimatorListenerAdapter listener = new AnimatorListenerAdapter() { // from class: com.vkontakte.android.AudioPlayerActivity.16.1
                        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                        public void onAnimationRepeat(Animator animation) {
                            artist.setText(AnonymousClass16.this.val$f.artist);
                            title.setText(AnonymousClass16.this.val$f.title);
                        }
                    };
                    ArrayList<Animator> anims = new ArrayList<>();
                    if (!curArtist.equals(this.val$f.artist)) {
                        ObjectAnimator oa = ObjectAnimator.ofFloat(artist, "alpha", 1.0f, 0.0f);
                        oa.setDuration(200L);
                        oa.setRepeatMode(2);
                        oa.setRepeatCount(1);
                        oa.addListener(listener);
                        anims.add(oa);
                    }
                    if (!curTitle.equals(this.val$f.title)) {
                        ObjectAnimator oa2 = ObjectAnimator.ofFloat(title, "alpha", 1.0f, 0.0f);
                        oa2.setDuration(200L);
                        oa2.setRepeatMode(2);
                        oa2.setRepeatCount(1);
                        if (curArtist.equals(this.val$f.artist)) {
                            oa2.addListener(listener);
                        }
                        anims.add(oa2);
                    }
                    AnimatorSet set = new AnimatorSet();
                    set.playTogether(anims);
                    set.start();
                }
            }
            ((TextView) AudioPlayerActivity.this.findViewById(R.id.aplayer_duration)).setText(String.format("%d:%02d", Integer.valueOf(this.val$f.duration / 60), Integer.valueOf(this.val$f.duration % 60)));
            AudioPlayerActivity.this.findViewById(R.id.aplayer_artist).setSelected(true);
            AudioPlayerActivity.this.findViewById(R.id.aplayer_title).setSelected(true);
            final ViewPager pager = (ViewPager) AudioPlayerActivity.this.aview.findViewById(R.id.aplayer_cover_pager);
            if (pager != null) {
                pager.setEnabled(AudioPlayerService.sharedInstance.getPlaylistLength() > 1);
                int position = pager.getCurrentItem();
                if (position <= 0) {
                    realPos = AudioPlayerService.sharedInstance.getPlaylistLength() - 1;
                } else {
                    realPos = position > AudioPlayerService.sharedInstance.getPlaylistLength() ? 0 : position - 1;
                }
                if (AudioPlayerActivity.this.viewPagerScrollState == 0 && realPos != AudioPlayerService.sharedInstance.getPlaylistPosition()) {
                    AudioPlayerActivity.this.aview.postDelayed(new Runnable() { // from class: com.vkontakte.android.AudioPlayerActivity.16.2
                        @Override // java.lang.Runnable
                        public void run() {
                            int d = Math.abs((AudioPlayerService.sharedInstance.getPlaylistPosition() + 1) - pager.getCurrentItem());
                            if (d <= 1) {
                                pager.setCurrentItem(AudioPlayerService.sharedInstance.getPlaylistPosition() + 1, true);
                                return;
                            }
                            pager.setAdapter(pager.getAdapter());
                            pager.setCurrentItem(AudioPlayerService.sharedInstance.getPlaylistPosition() + 1, false);
                            pager.postDelayed(new Runnable() { // from class: com.vkontakte.android.AudioPlayerActivity.16.2.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    AudioPlayerActivity.this.forceUpdateCover();
                                }
                            }, 100L);
                        }
                    }, 300L);
                }
            }
            AudioPlayerActivity.this.updateCover(false);
            AudioPlayerActivity.this.updateLyrics();
        }
    }

    @Override // com.vkontakte.android.AudioPlayerService.PlayerCallback
    public void displayInfo(AudioFile f) {
        runOnUiThread(new AnonymousClass16(f));
    }

    public void forceUpdateCover() {
        this.coverOid = 0;
        this.coverAid = 0;
        updateCover(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showBroadcastDialog() {
        ArrayList<Group> grps = new ArrayList<>();
        Groups.getAdminedGroups(grps);
        ArrayList<String> items = new ArrayList<>();
        final ArrayList<Integer> ids = new ArrayList<>();
        ArrayList<Integer> targets = AudioPlayerService.sharedInstance.getBroadcastTargets();
        items.add(getResources().getString(R.string.my_page));
        Iterator<Group> it2 = grps.iterator();
        while (it2.hasNext()) {
            items.add(it2.next().name);
        }
        final boolean[] checked = new boolean[items.size()];
        checked[0] = targets.contains(Integer.valueOf(Global.uid));
        ids.add(Integer.valueOf(Global.uid));
        int i = 1;
        for (Group g : grps) {
            checked[i] = targets.contains(Integer.valueOf(-g.id));
            ids.add(Integer.valueOf(-g.id));
            i++;
        }
        new VKAlertDialog.Builder(this).setTitle(R.string.audio_broadcast).setMultiChoiceItems((CharSequence[]) items.toArray(new String[0]), checked, new DialogInterface.OnMultiChoiceClickListener() { // from class: com.vkontakte.android.AudioPlayerActivity.18
            @Override // android.content.DialogInterface.OnMultiChoiceClickListener
            public void onClick(DialogInterface dialog, int which, boolean isChecked) {
                checked[which] = isChecked;
            }
        }).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.AudioPlayerActivity.17
            /* JADX WARN: Multi-variable type inference failed */
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                ArrayList arrayList = new ArrayList();
                for (int i2 = 0; i2 < checked.length; i2++) {
                    if (checked[i2]) {
                        arrayList.add(ids.get(i2));
                    }
                }
                if (AudioPlayerService.sharedInstance != null) {
                    AudioPlayerService.sharedInstance.setBroadcast(arrayList);
                }
                AudioPlayerActivity.this.findViewById(R.id.aplayer_broadcast).setSelected(arrayList.size() > 0);
            }
        }).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).show();
    }

    public void updateCover(boolean force) {
        if (this.file != null) {
            Log.d("vk", "updateCover " + force + " " + this.coverAid + "==" + this.file.aid + ", " + this.coverOid + "==" + this.file.oid);
        }
        if (this.file != null) {
            if (this.coverAid != this.file.aid || this.coverOid != this.file.oid) {
                this.coverAid = this.file.aid;
                this.coverOid = this.file.oid;
                doUpdateCover(force);
            }
        }
    }

    /* JADX INFO: renamed from: com.vkontakte.android.AudioPlayerActivity$19, reason: invalid class name */
    class AnonymousClass19 implements AlbumArtRetriever.ImageLoadCallback {
        final /* synthetic */ boolean val$force;

        AnonymousClass19(boolean z) {
            this.val$force = z;
        }

        @Override // com.vkontakte.android.cache.AlbumArtRetriever.ImageLoadCallback
        public void onImageLoaded(final Bitmap bmp, int oid, int aid) {
            if ((AudioPlayerActivity.this.file.aid == aid && AudioPlayerActivity.this.file.oid == oid) || (AudioPlayerActivity.this.file.oldAid == aid && AudioPlayerActivity.this.file.oldOid == oid)) {
                AudioPlayerActivity.this.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.AudioPlayerActivity.19.1
                    @Override // java.lang.Runnable
                    public void run() {
                        Drawable bg = AudioPlayerActivity.this.getWindow().getDecorView().getBackground();
                        CoverBgDrawable bd = new CoverBgDrawable(bmp);
                        AudioPlayerActivity.this.getWindow().getDecorView().setBackgroundDrawable(bd);
                        bd.fadeIn(bg);
                        if (Build.VERSION.SDK_INT >= 19) {
                            AudioPlayerActivity.this.aview.setFitsSystemWindows(true);
                        }
                        if ((AnonymousClass19.this.val$force || !AudioPlayerActivity.this.usePager()) && AudioPlayerActivity.this.getCurrentCoverScroller() != null) {
                            ImageView iv = (ImageView) AudioPlayerActivity.this.getCurrentCoverScroller().findViewById(R.id.audio_player_cover);
                            if (iv.getDrawable() instanceof ColorDrawable) {
                                iv.setImageResource(R.drawable.aplayer_cover_placeholder);
                            }
                            if (Build.VERSION.SDK_INT < 15) {
                                AudioPlayerActivity.this.updateCoverImage();
                            } else {
                                iv.animate().alpha(0.0f).setDuration(300L).setListener(new AnimatorListenerAdapter() { // from class: com.vkontakte.android.AudioPlayerActivity.19.1.1
                                    boolean canceled = false;

                                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                                    public void onAnimationCancel(Animator anim) {
                                        this.canceled = true;
                                    }

                                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                                    public void onAnimationEnd(Animator animation) {
                                        animation.removeListener(this);
                                        if (!this.canceled) {
                                            AudioPlayerActivity.this.updateCoverImage();
                                        }
                                    }
                                }).start();
                            }
                        }
                    }
                });
            }
        }

        @Override // com.vkontakte.android.cache.AlbumArtRetriever.ImageLoadCallback
        public void notAvailable(int oid, int aid) {
            if (AudioPlayerActivity.this.file.aid == aid && AudioPlayerActivity.this.file.oid == oid) {
                if (!AudioPlayerActivity.this.usePager()) {
                    AudioPlayerActivity.this.updateCoverImage();
                }
                final Drawable bg = AudioPlayerActivity.this.getWindow().getDecorView().getBackground();
                if (!(bg instanceof LayerDrawable)) {
                    AudioPlayerActivity.this.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.AudioPlayerActivity.19.2
                        @Override // java.lang.Runnable
                        public void run() {
                            if (Global.isTouchwiz()) {
                                AudioPlayerActivity.this.getWindow().getDecorView().setBackgroundResource(R.drawable.bg_audio_player);
                            } else {
                                Drawable[] drawableArr = new Drawable[2];
                                drawableArr[0] = bg != null ? bg : AudioPlayerActivity.this.getResources().getDrawable(R.drawable.bg_audio_player);
                                drawableArr[1] = AudioPlayerActivity.this.getResources().getDrawable(R.drawable.bg_audio_player);
                                TransitionDrawable td = new NoPaddingTransitionDrawable(drawableArr);
                                td.setCrossFadeEnabled(false);
                                AudioPlayerActivity.this.getWindow().getDecorView().setBackgroundDrawable(td);
                                td.startTransition(1000);
                            }
                            if (Build.VERSION.SDK_INT >= 19) {
                                AudioPlayerActivity.this.aview.setFitsSystemWindows(true);
                            }
                        }
                    });
                }
            }
        }
    }

    private void doUpdateCover(boolean force) {
        AlbumArtRetriever.getCoverImage(this.file.aid, this.file.oid, this.file.oldAid, this.file.oldAid, 2, new AnonymousClass19(force));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateCoverImage() {
        AlbumArtRetriever.getCoverImage(this.file.aid, this.file.oid, 0, new AlbumArtRetriever.ImageLoadCallback() { // from class: com.vkontakte.android.AudioPlayerActivity.20
            @Override // com.vkontakte.android.cache.AlbumArtRetriever.ImageLoadCallback
            public void onImageLoaded(final Bitmap bmp, final int oid, final int aid) {
                AudioPlayerActivity.this.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.AudioPlayerActivity.20.1
                    @Override // java.lang.Runnable
                    public void run() {
                        View scroller;
                        ImageView iv;
                        if (AudioPlayerActivity.this.file.aid == aid && AudioPlayerActivity.this.file.oid == oid && (scroller = AudioPlayerActivity.this.getCurrentCoverScroller()) != null && (iv = (ImageView) scroller.findViewById(R.id.audio_player_cover)) != null) {
                            iv.setImageBitmap(bmp);
                            if (Build.VERSION.SDK_INT >= 14) {
                                iv.animate().alpha(1.0f).setDuration(300L).start();
                            }
                        }
                    }
                });
            }

            @Override // com.vkontakte.android.cache.AlbumArtRetriever.ImageLoadCallback
            public void notAvailable(final int oid, final int aid) {
                AudioPlayerActivity.this.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.AudioPlayerActivity.20.2
                    @Override // java.lang.Runnable
                    public void run() {
                        if (AudioPlayerActivity.this.file.aid == aid && AudioPlayerActivity.this.file.oid == oid && AudioPlayerActivity.this.getCurrentCoverScroller() != null) {
                            ImageView iv = (ImageView) AudioPlayerActivity.this.getCurrentCoverScroller().findViewById(R.id.audio_player_cover);
                            iv.setImageResource(R.drawable.aplayer_cover_placeholder);
                            if (Build.VERSION.SDK_INT >= 14) {
                                iv.animate().alpha(1.0f).setDuration(300L).start();
                            }
                        }
                    }
                });
            }
        });
    }

    public void updateLyrics() {
        final View cur = getCurrentCoverScroller();
        if (cur == null) {
            this.aview.postDelayed(new Runnable() { // from class: com.vkontakte.android.AudioPlayerActivity.21
                @Override // java.lang.Runnable
                public void run() {
                    AudioPlayerActivity.this.updateLyrics();
                }
            }, 10L);
            return;
        }
        ((ScrollView) cur.findViewById(R.id.audio_player_cover_scroll)).scrollTo(0, 0);
        cur.findViewById(R.id.audio_player_cover_scroll).setEnabled(false);
        if (this.file.lyricsID > 0) {
            String l = AudioCache.getLyrics(this.file.oid, this.file.aid);
            if (l != null) {
                ((TextView) cur.findViewById(R.id.audio_player_lyrics)).setText(l);
                cur.findViewById(R.id.audio_player_cover_scroll).setEnabled(true);
                invalidateOptionsMenu();
                return;
            }
            new AudioGetLyrics(this.file.lyricsID).setCallback(new Callback<AudioGetLyrics.Result>() { // from class: com.vkontakte.android.AudioPlayerActivity.22
                @Override // com.vkontakte.android.api.Callback
                public void success(AudioGetLyrics.Result res) {
                    if (AudioPlayerActivity.this.file.lyricsID == res.id) {
                        ((TextView) cur.findViewById(R.id.audio_player_lyrics)).setText(res.text);
                        cur.findViewById(R.id.audio_player_cover_scroll).setEnabled(true);
                        AudioCache.saveLyrics(AudioPlayerActivity.this.file.oid, AudioPlayerActivity.this.file.aid, res.text);
                        AudioPlayerActivity.this.invalidateOptionsMenu();
                    }
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse error) {
                }
            }).exec(this);
        }
    }

    public boolean haveLyrics() {
        View cur = getCurrentCoverScroller();
        if (cur == null) {
            return false;
        }
        return cur.findViewById(R.id.audio_player_cover_scroll).isEnabled();
    }

    public void showLyrics() {
        View cur = getCurrentCoverScroller();
        ScrollView sv = (ScrollView) cur.findViewById(R.id.audio_player_cover_scroll);
        if (sv.getScrollY() < sv.getHeight() / 2) {
            sv.smoothScrollTo(0, sv.getHeight() / 2);
        }
    }

    public void enableBroadcast(final boolean enable) {
        runOnUiThread(new Runnable() { // from class: com.vkontakte.android.AudioPlayerActivity.23
            @Override // java.lang.Runnable
            public void run() {
                AudioPlayerActivity.this.findViewById(R.id.aplayer_broadcast).setSelected(enable);
            }
        });
    }

    public void enableControlButtons(boolean enable) {
        findViewById(R.id.aplayer_play).setEnabled(enable);
        findViewById(R.id.aplayer_next).setEnabled(enable);
        findViewById(R.id.aplayer_prev).setEnabled(enable);
    }

    @Override // com.vkontakte.android.AudioPlayerService.PlayerCallback
    public void setNumber(final int current, final int total) {
        runOnUiThread(new Runnable() { // from class: com.vkontakte.android.AudioPlayerActivity.24
            @Override // java.lang.Runnable
            public void run() {
                AudioPlayerActivity.this.getActionBar().setSubtitle(AudioPlayerActivity.this.getResources().getString(R.string.player_num, Integer.valueOf(current), Integer.valueOf(total)));
                AudioPlayerActivity.this.updatePager();
            }
        });
    }

    @Override // com.vkontakte.android.AudioPlayerService.PlayerCallback
    public void setPlaying(final boolean playing) {
        runOnUiThread(new Runnable() { // from class: com.vkontakte.android.AudioPlayerActivity.25
            @Override // java.lang.Runnable
            public void run() {
                AudioPlayerActivity.this.updatePager();
                ((ImageView) AudioPlayerActivity.this.findViewById(R.id.aplayer_play)).setImageDrawable(playing ? AudioPlayerActivity.pauseIcon : AudioPlayerActivity.playIcon);
            }
        });
    }

    @Override // com.vkontakte.android.AudioPlayerService.PlayerCallback
    public void setPosition(final int progr, final long ms) {
        if (this.canUpdateProgress && this.aview != null) {
            runOnUiThread(new Runnable() { // from class: com.vkontakte.android.AudioPlayerActivity.26
                @Override // java.lang.Runnable
                public void run() {
                    ((SeekBar) AudioPlayerActivity.this.aview.findViewById(R.id.aplayer_progress)).setProgress(progr);
                    ((TextView) AudioPlayerActivity.this.aview.findViewById(R.id.aplayer_time)).setText(String.format("%d:%02d", Long.valueOf((ms / 1000) / 60), Long.valueOf((ms / 1000) % 60)));
                }
            });
        }
    }

    @Override // com.vkontakte.android.AudioPlayerService.PlayerCallback
    public void setBuffered(final int progr) {
        runOnUiThread(new Runnable() { // from class: com.vkontakte.android.AudioPlayerActivity.27
            @Override // java.lang.Runnable
            public void run() {
                ((SeekBar) AudioPlayerActivity.this.aview.findViewById(R.id.aplayer_progress)).setSecondaryProgress(progr);
            }
        });
    }

    private static class NoPaddingTransitionDrawable extends TransitionDrawable {
        public NoPaddingTransitionDrawable(Drawable[] layers) {
            super(layers);
        }

        @Override // android.graphics.drawable.LayerDrawable, android.graphics.drawable.Drawable
        public boolean getPadding(Rect pad) {
            pad.set(0, 0, 0, 0);
            return false;
        }
    }

    private class CoverPagerAdapter extends PagerAdapter {
        private CoverPagerAdapter() {
        }

        @Override // android.support.v4.view.PagerAdapter
        public int getCount() {
            if (AudioPlayerService.sharedInstance != null) {
                return AudioPlayerService.sharedInstance.getPlaylistLength() + 2;
            }
            return 0;
        }

        @Override // android.support.v4.view.PagerAdapter
        public boolean isViewFromObject(View view, Object object) {
            return view == object;
        }

        @Override // android.support.v4.view.PagerAdapter
        public Object instantiateItem(ViewGroup container, int position) {
            int realPos;
            Log.i("vk", "instantiate " + position);
            if (position <= 0) {
                realPos = AudioPlayerService.sharedInstance.getPlaylistLength() - 1;
            } else {
                realPos = position > AudioPlayerService.sharedInstance.getPlaylistLength() ? 0 : position - 1;
            }
            final View v = View.inflate(AudioPlayerActivity.this, R.layout.audio_player_cover_scroll, null);
            container.addView(v);
            AudioPlayerActivity.this.coverViews.put(Integer.valueOf(position - 1), v);
            AudioFile file = AudioPlayerService.sharedInstance.getPlaylistItem(realPos);
            if (file == null) {
                file = new AudioFile();
            }
            ((AlbumScrollView) v).setEnabled(false);
            AlbumArtRetriever.getCoverImage(file.aid, file.oid, 0, new AlbumArtRetriever.ImageLoadCallback() { // from class: com.vkontakte.android.AudioPlayerActivity.CoverPagerAdapter.1
                @Override // com.vkontakte.android.cache.AlbumArtRetriever.ImageLoadCallback
                public void onImageLoaded(final Bitmap bmp, int oid, int aid) {
                    AudioPlayerActivity.this.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.AudioPlayerActivity.CoverPagerAdapter.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            ((ImageView) v.findViewById(R.id.audio_player_cover)).setImageBitmap(bmp);
                        }
                    });
                }

                @Override // com.vkontakte.android.cache.AlbumArtRetriever.ImageLoadCallback
                public void notAvailable(int oid, int aid) {
                    AudioPlayerActivity.this.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.AudioPlayerActivity.CoverPagerAdapter.1.2
                        @Override // java.lang.Runnable
                        public void run() {
                            ((ImageView) v.findViewById(R.id.audio_player_cover)).setImageResource(R.drawable.aplayer_cover_placeholder);
                        }
                    });
                }
            });
            if (AudioPlayerActivity.this.getActionBar().getHeight() == 0) {
                v.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() { // from class: com.vkontakte.android.AudioPlayerActivity.CoverPagerAdapter.2
                    @Override // android.view.ViewTreeObserver.OnPreDrawListener
                    public boolean onPreDraw() {
                        v.getViewTreeObserver().removeOnPreDrawListener(this);
                        ((ViewGroup) v.findViewById(R.id.audio_player_cover_scroll)).getChildAt(0).setPadding(0, AudioPlayerActivity.this.getActionBar().getHeight() + Global.scale(5.0f), 0, 0);
                        return true;
                    }
                });
            } else {
                ((ViewGroup) v.findViewById(R.id.audio_player_cover_scroll)).getChildAt(0).setPadding(0, AudioPlayerActivity.this.getActionBar().getHeight() + Global.scale(5.0f), 0, 0);
            }
            return v;
        }

        @Override // android.support.v4.view.PagerAdapter
        public void destroyItem(ViewGroup container, int position, Object object) {
            Log.i("vk", "destroy " + position);
            View v = (View) object;
            AudioPlayerActivity.this.coverViews.remove(Integer.valueOf(position - 1));
            container.removeView(v);
        }
    }

    private class CoverInfoHolder {
        Bitmap cover;
        String lyrics;

        private CoverInfoHolder() {
        }
    }
}

package com.vkontakte.android;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Rect;
import android.os.Build;
import android.support.v4.view.ViewCompat;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import com.vkontakte.android.AudioPlayerService;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.ui.IndeterminateHorizontalDrawable;
import java.lang.reflect.Field;

/* JADX INFO: loaded from: classes.dex */
public class AudioAttachView extends ViewGroup implements View.OnClickListener, AudioPlayerService.AttachViewCallback, AudioPlayerService.ProgressCallback, View.OnLongClickListener {
    public static final int AUDIO_ATTACH_VIEW_ID = 10;
    String artist;
    private boolean canUpdateProgress;
    int duration;
    int id;
    boolean isPlaying;
    boolean isPressed;
    int oid;
    private ImageView playButton;
    public AudioFile[] playlist;
    public int playlistPos;
    public String referer;
    private SeekBar seekbar;
    private TextView text1;
    private TextView text2;
    private TextView timeText;
    String title;

    public AudioAttachView(Context context) {
        super(context);
        this.isPlaying = false;
        this.isPressed = false;
        this.playlist = null;
        this.playlistPos = 0;
        this.canUpdateProgress = true;
        this.referer = "";
        init();
    }

    public AudioAttachView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.isPlaying = false;
        this.isPressed = false;
        this.playlist = null;
        this.playlistPos = 0;
        this.canUpdateProgress = true;
        this.referer = "";
        init();
    }

    private void init() {
        this.text1 = new TextView(getContext());
        this.text1.setEllipsize(TextUtils.TruncateAt.MARQUEE);
        this.text1.setSingleLine();
        this.text1.setTextColor(ViewCompat.MEASURED_STATE_MASK);
        this.text1.setTextSize(1, 17.0f);
        this.text1.setLines(1);
        addView(this.text1);
        this.text2 = new TextView(getContext());
        this.text2.setEllipsize(TextUtils.TruncateAt.MARQUEE);
        this.text2.setSingleLine();
        this.text2.setTextColor(getResources().getColorStateList(R.color.hint));
        this.text2.setTextSize(1, 15.0f);
        this.text2.setLines(1);
        addView(this.text2);
        this.timeText = new TextView(getContext());
        this.timeText.setTextColor(getResources().getColorStateList(R.color.hint));
        this.timeText.setTextSize(1, 15.0f);
        this.timeText.setSingleLine();
        addView(this.timeText);
        this.playButton = new ImageView(getContext());
        this.playButton.setImageResource(R.drawable.attach_audio_play);
        addView(this.playButton);
        this.seekbar = new SeekBar(getContext());
        this.seekbar.setMax(1000);
        this.seekbar.setProgressDrawable(getResources().getDrawable(R.drawable.progress_audio_attach));
        this.seekbar.setThumb(getResources().getDrawable(R.drawable.audio_slider));
        this.seekbar.setPadding(Global.scale(11.0f), 0, Global.scale(11.0f), 0);
        this.seekbar.setMinimumHeight(Global.scale(5.0f));
        this.seekbar.setThumbOffset(Global.scale(11.0f));
        try {
            Field fld = ProgressBar.class.getDeclaredField("mMaxHeight");
            fld.setAccessible(true);
            fld.set(this.seekbar, Integer.valueOf(Global.scale(3.0f)));
            Field fld2 = ProgressBar.class.getDeclaredField("mMinHeight");
            fld2.setAccessible(true);
            fld2.set(this.seekbar, Integer.valueOf(Global.scale(3.0f)));
        } catch (Exception x) {
            Log.w("vk", x);
        }
        addView(this.seekbar);
        this.seekbar.setIndeterminateDrawable(new IndeterminateHorizontalDrawable());
        this.seekbar.setVisibility(4);
        this.timeText.setGravity(53);
        if (Build.VERSION.SDK_INT < 11) {
            this.seekbar.setPadding(this.seekbar.getPaddingLeft(), Global.scale(9.0f), this.seekbar.getPaddingRight(), Global.scale(10.0f));
        }
    }

    @Override // android.view.View
    public void onFinishInflate() {
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        AudioPlayerService.addAttachViewCallback(this);
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        AudioPlayerService.removeAttachViewCallback(this);
        AudioPlayerService.removeProgressCallback(this);
    }

    @Override // android.view.View
    public void onMeasure(int w, int h) {
        int pad = Global.scale(5.0f);
        new Rect(Global.scale(43.0f) + pad, View.MeasureSpec.getSize(h) - Global.scale(22.0f), (View.MeasureSpec.getSize(w) + Global.scale(11.0f)) - pad, View.MeasureSpec.getSize(h));
        setMeasuredDimension(View.MeasureSpec.getSize(w), Global.scale(54.0f));
    }

    public void setData(String artist, String title, int _oid, int _aid, int duration) {
        this.text1.setText(artist);
        this.text2.setText(title);
        this.timeText.setText(String.format("%d:%02d", Integer.valueOf(duration / 60), Integer.valueOf(duration % 60)));
        this.seekbar.setVisibility(4);
        AudioPlayerService.removeProgressCallback(this);
        setOnClickListener(this);
        this.playButton.setOnClickListener(this);
        setOnLongClickListener(this);
        this.playButton.setOnLongClickListener(this);
        this.oid = _oid;
        this.id = _aid;
        this.artist = artist;
        this.title = title;
        this.duration = duration;
        if (AudioPlayerService.sharedInstance != null && AudioPlayerService.sharedInstance.getOid() == this.oid && AudioPlayerService.sharedInstance.getAid() == this.id) {
            if (AudioPlayerService.sharedInstance.isPlaying()) {
                this.isPlaying = true;
                replaceIcon(R.drawable.attach_audio_pause);
            }
            AudioPlayerService.addProgressCallback(this);
            this.seekbar.setVisibility(0);
            this.seekbar.setFocusable(false);
            this.seekbar.setFocusableInTouchMode(false);
        } else {
            this.isPlaying = false;
            replaceIcon(R.drawable.attach_audio_play);
        }
        this.seekbar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.vkontakte.android.AudioAttachView.1
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar seekBar) {
                AudioPlayerService.sharedInstance.seek(seekBar.getProgress());
                AudioAttachView.this.canUpdateProgress = true;
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar seekBar) {
                AudioAttachView.this.canUpdateProgress = false;
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
            }
        });
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        if (AudioPlayerService.sharedInstance != null && AudioPlayerService.sharedInstance.getOid() == this.oid && AudioPlayerService.sharedInstance.getAid() == this.id) {
            Intent intent = new Intent(getContext(), (Class<?>) AudioPlayerService.class);
            intent.putExtra("action", 3);
            getContext().startService(intent);
            return;
        }
        if (Auth.ensureLoggedIn((Activity) getContext())) {
            if (AudioPlayerService.sharedInstance == null || AudioPlayerService.sharedInstance.getOid() != this.oid || AudioPlayerService.sharedInstance.getAid() != this.id || !AudioPlayerService.sharedInstance.initing) {
                if (this.playlist == null) {
                    Intent intent2 = new Intent(getContext(), (Class<?>) AudioPlayerService.class);
                    intent2.putExtra("action", 1);
                    AudioFile af = new AudioFile(this.id, this.oid, this.artist, this.title, this.duration, null);
                    intent2.putExtra("file", af);
                    intent2.putExtra("referer", this.referer);
                    getContext().startService(intent2);
                    return;
                }
                for (AudioFile file : this.playlist) {
                    file.fromAttachment = true;
                }
                Intent intent3 = new Intent(getContext(), (Class<?>) AudioPlayerService.class);
                intent3.putExtra("action", 2);
                intent3.putExtra("list", this.playlist);
                intent3.putExtra("position", this.playlistPos);
                intent3.putExtra("referer", this.referer);
                getContext().startService(intent3);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void replaceIcon(int resID) {
        this.playButton.setImageResource(resID);
    }

    public void setPlaying(final boolean p) {
        if (getParent() != null) {
            post(new Runnable() { // from class: com.vkontakte.android.AudioAttachView.2
                @Override // java.lang.Runnable
                public void run() {
                    AudioAttachView.this.isPlaying = p;
                    AudioAttachView.this.replaceIcon(AudioAttachView.this.isPlaying ? R.drawable.attach_audio_pause : R.drawable.attach_audio_play);
                }
            });
            if (p) {
                AudioPlayerService.addProgressCallback(this);
            } else {
                AudioPlayerService.removeProgressCallback(this);
            }
        }
    }

    @Override // com.vkontakte.android.AudioPlayerService.AttachViewCallback
    public void onPlayStateChanged(final int oid, final int aid, final int state) {
        post(new Runnable() { // from class: com.vkontakte.android.AudioAttachView.3
            @Override // java.lang.Runnable
            public void run() {
                if (oid != AudioAttachView.this.oid || aid != AudioAttachView.this.id) {
                    if (AudioAttachView.this.seekbar.getVisibility() == 0) {
                        AudioAttachView.this.seekbar.setVisibility(4);
                        AudioAttachView.this.text1.setSelected(false);
                        AudioAttachView.this.text2.setSelected(false);
                        return;
                    }
                    return;
                }
                AudioAttachView.this.setPlaying(state == 1 || state == 3);
                if (AudioAttachView.this.seekbar.getVisibility() != 0) {
                    AudioAttachView.this.seekbar.setVisibility(0);
                }
                AudioAttachView.this.text1.setSelected(true);
                AudioAttachView.this.text2.setSelected(true);
                AudioAttachView.this.seekbar.setIndeterminate(state == 3);
                AudioAttachView.this.seekbar.setEnabled(state != 3);
                AudioAttachView.this.seekbar.setFocusable(false);
                AudioAttachView.this.seekbar.setFocusableInTouchMode(false);
            }
        });
    }

    @Override // com.vkontakte.android.AudioPlayerService.ProgressCallback
    public void onPlayProgressChanged(int oid, int aid, final int played) {
        if (this.canUpdateProgress) {
            post(new Runnable() { // from class: com.vkontakte.android.AudioAttachView.4
                @Override // java.lang.Runnable
                public void run() {
                    AudioAttachView.this.seekbar.setProgress(played);
                }
            });
        }
    }

    @Override // com.vkontakte.android.AudioPlayerService.ProgressCallback
    public void onBufferProgressChanged(int oid, int aid, final int buffered) {
        post(new Runnable() { // from class: com.vkontakte.android.AudioAttachView.5
            @Override // java.lang.Runnable
            public void run() {
                AudioAttachView.this.seekbar.setSecondaryProgress(buffered);
            }
        });
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onLayout(boolean changed, int l, int t, int r, int b) {
        int pad = Global.scale(5.0f);
        this.playButton.layout(pad, 0, Global.scale(42.0f) + pad, Global.scale(42.0f));
        this.text1.layout(Global.scale(54.0f) + pad, 0, r - l, Global.scale(23.0f));
        this.text2.layout(Global.scale(54.0f) + pad, Global.scale(20.0f), ((r - l) - Global.scale(50.0f)) - pad, Global.scale(42.0f));
        this.timeText.measure(View.MeasureSpec.makeMeasureSpec(Global.scale(50.0f), APIRequest.ERROR_FLAG_LOCALIZED), View.MeasureSpec.makeMeasureSpec(Global.scale(22.0f), APIRequest.ERROR_FLAG_LOCALIZED));
        this.timeText.layout((r - l) - Global.scale(50.0f), Global.scale(20.0f), (r - l) - pad, Global.scale(42.0f));
        this.seekbar.layout(Global.scale(43.0f) + pad, (b - t) - Global.scale(22.0f), ((r - l) + Global.scale(11.0f)) - pad, b - t);
    }

    @Override // android.view.View.OnLongClickListener
    public boolean onLongClick(View v) {
        if (AudioPlayerService.sharedInstance == null) {
            return false;
        }
        AudioFile af = new AudioFile(this.id, this.oid, this.artist, this.title, this.duration, null);
        boolean res = AudioPlayerService.sharedInstance.enqueue(af);
        if (!res) {
            return false;
        }
        Toast.makeText(getContext(), R.string.audio_added_to_queue, 0).show();
        return true;
    }
}

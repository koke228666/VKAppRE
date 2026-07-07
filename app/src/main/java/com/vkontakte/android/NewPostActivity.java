package com.vkontakte.android;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DialogFragment;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcelable;
import android.provider.Settings;
import android.support.v4.view.MotionEventCompat;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.ImageSpan;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.AlphaAnimation;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import com.facebook.AppEventsConstants;
import com.facebook.internal.ServerProtocol;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.api.APIController;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.Group;
import com.vkontakte.android.api.VideoFile;
import com.vkontakte.android.cache.NewsfeedCache;
import com.vkontakte.android.cache.UserWallCache;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.data.Groups;
import com.vkontakte.android.data.Posts;
import com.vkontakte.android.fragments.DateTimePickerDialogFragment;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import com.vkontakte.android.ui.AttachmentsEditorView;
import com.vkontakte.android.ui.PendingPhotoAttachment;
import com.vkontakte.android.upload.Upload;
import com.vkontakte.android.upload.UploadUtils;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Iterator;
import java.util.regex.Matcher;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class NewPostActivity extends Activity {
    private static final int AUDIO_RESULT = 4;
    private static final int DOCUMENT_RESULT = 6;
    private static final int LOCATION_RESULT = 3;
    private static final int MENTION_RESULT = 7;
    private static final int PHOTO_RESULT = 1;
    public static final int POLL_EDIT_RESULT = 9;
    private static final int POLL_RESULT = 8;
    public static final int VIDEO_EXISTING_RESULT = 11;
    public static final int VIDEO_NEW_RESULT = 10;
    private static final int VIDEO_RESULT = 5;
    private AttachmentsEditorView attachView;
    private ClipboardManager clipboardManager;
    private GeoAttachment geoAttach;
    private boolean isSuggest;
    private ListView optionsAlertView;
    private Calendar postponeTo;
    private View sendBtn;
    private Attachment sigAttach;
    int uid = 0;
    boolean publishing = false;
    boolean fromGroup = false;
    boolean signedFromGroup = false;
    private boolean isComment = false;
    private boolean changed = false;
    boolean friendsOnly = false;
    boolean exportToTwitter = false;
    boolean exportToFacebook = false;

    @Override // android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.clipboardManager = (ClipboardManager) getSystemService("clipboard");
        if (getIntent().hasExtra("edit")) {
            setTitle(R.string.post_edit_title);
        }
        if (getIntent().hasExtra("suggest")) {
            setTitle(R.string.profile_suggest_post);
        }
        if (Global.isTablet) {
            requestWindowFeature(8);
            getWindow().setFlags(2, 2);
            WindowManager.LayoutParams params = getWindow().getAttributes();
            params.width = Global.scale(500.0f);
            params.height = Global.scale(325.0f);
            params.alpha = 1.0f;
            params.dimAmount = 0.5f;
            params.softInputMode = 32;
            params.gravity = 49;
            params.y = Global.scale(40.0f);
            getWindow().setAttributes(params);
            getWindow().setSoftInputMode(32);
        } else {
            getWindow().setBackgroundDrawableResource(R.drawable.transparent);
        }
        this.sendBtn = View.inflate(this, R.layout.ab_done_right, null);
        this.uid = getIntent().getIntExtra(GiftCategoryFragment.Extra.User, Global.uid);
        setContentView(R.layout.update_status);
        if (Build.VERSION.SDK_INT >= 14) {
            ViewUtils.setNoClipRecursive(findViewById(R.id.newpost_scroll));
        }
        TextView tv = (TextView) findViewById(R.id.status_text_edit);
        tv.addTextChangedListener(new TextWatcher() { // from class: com.vkontakte.android.NewPostActivity.1
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                ClipData data;
                ClipData.Item item;
                String link;
                if (count > 1 && NewPostActivity.this.clipboardManager.hasPrimaryClip()) {
                    boolean hasLinkAttachment = false;
                    for (Attachment attachment : NewPostActivity.this.attachView.getAll()) {
                        if (attachment instanceof LinkAttachment) {
                            hasLinkAttachment = true;
                        }
                    }
                    if (!hasLinkAttachment && (data = NewPostActivity.this.clipboardManager.getPrimaryClip()) != null && data.getItemCount() > 0 && (item = data.getItemAt(data.getItemCount() - 1)) != null && item.getText() != null) {
                        String clipLink = item.getText().toString();
                        if (!TextUtils.isEmpty(clipLink) && (link = LinkParser.tryExtractLink(s.toString())) != null && link.equals(clipLink)) {
                            Log.d("vk", "LINK " + link);
                            NewPostActivity.this.attachView.add(new LinkAttachment(link, "", ""));
                            NewPostActivity.this.showAttachView(true);
                        }
                    }
                }
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
            }
        });
        tv.postDelayed(new Runnable() { // from class: com.vkontakte.android.NewPostActivity.2
            @Override // java.lang.Runnable
            public void run() {
                InputMethodManager imm = (InputMethodManager) NewPostActivity.this.getSystemService("input_method");
                imm.showSoftInput(NewPostActivity.this.findViewById(R.id.status_text_edit), 0);
            }
        }, 100L);
        this.sendBtn.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.NewPostActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View arg0) {
                NewPostActivity.this.publishing = true;
                NewPostActivity.this.post();
            }
        });
        findViewById(R.id.newpost_btn_photo).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.NewPostActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View arg0) {
                if (NewPostActivity.this.checkAttachLimit()) {
                    Intent intent = new Intent(NewPostActivity.this, (Class<?>) ImagePickerActivity.class);
                    intent.putExtra("limit", (NewPostActivity.this.isComment ? 2 : 10) - NewPostActivity.this.attachView.getCount());
                    NewPostActivity.this.startActivityForResult(intent, 1);
                }
            }
        });
        findViewById(R.id.newpost_btn_location).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.NewPostActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (NewPostActivity.this.geoAttach == null) {
                    NewPostActivity.this.startLocationChooser();
                } else {
                    new VKAlertDialog.Builder(NewPostActivity.this).setTitle(R.string.place).setItems(new String[]{NewPostActivity.this.getString(R.string.edit), NewPostActivity.this.getString(R.string.delete)}, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.NewPostActivity.5.1
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog, int which) {
                            if (which == 0) {
                                NewPostActivity.this.startLocationChooser();
                            }
                            if (which == 1) {
                                NewPostActivity.this.removeLocation();
                            }
                        }
                    }).show();
                }
            }
        });
        findViewById(R.id.newpost_btn_settings).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.NewPostActivity.6
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                NewPostActivity.this.showOptions();
            }
        });
        findViewById(R.id.newpost_btn_mention).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.NewPostActivity.7
            @Override // android.view.View.OnClickListener
            public void onClick(View arg0) {
                NewPostActivity.this.startMentionChooser();
            }
        });
        findViewById(R.id.newpost_btn_attach).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.NewPostActivity.8
            @Override // android.view.View.OnClickListener
            public void onClick(View arg0) {
                NewPostActivity.this.showExtendedAttachMenu();
            }
        });
        findViewById(R.id.newpost_location_address).setVisibility(8);
        ((EditText) findViewById(R.id.status_text_edit)).addTextChangedListener(new TextWatcher() { // from class: com.vkontakte.android.NewPostActivity.9
            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
                ImageSpan[] spans = (ImageSpan[]) s.getSpans(0, s.length(), ImageSpan.class);
                for (ImageSpan sp : spans) {
                    s.removeSpan(sp);
                }
                Global.replaceEmoji(s);
            }

            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence arg0, int arg1, int arg2, int arg3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence str, int arg1, int arg2, int len) {
                NewPostActivity.this.updateSendButton();
                NewPostActivity.this.showAttachView(NewPostActivity.this.attachView.getVisibility() == 0);
                NewPostActivity.this.changed = true;
            }
        });
        this.attachView = (AttachmentsEditorView) findViewById(R.id.newpost_attachments);
        this.attachView.isWallPhoto = true;
        this.attachView.uploadOwnerId = this.uid;
        this.attachView.setCallback(new AttachmentsEditorView.Callback() { // from class: com.vkontakte.android.NewPostActivity.10
            @Override // com.vkontakte.android.ui.AttachmentsEditorView.Callback
            public void onUploadFailed() {
                NewPostActivity.this.updateSendButton();
            }

            @Override // com.vkontakte.android.ui.AttachmentsEditorView.Callback
            public void onAttachmentRemoved(Attachment att) {
                NewPostActivity.this.updateSendButton();
                if (NewPostActivity.this.attachView.getCount() == 0) {
                    NewPostActivity.this.showAttachView(false);
                }
                NewPostActivity.this.changed = true;
            }

            @Override // com.vkontakte.android.ui.AttachmentsEditorView.Callback
            public void onAllUploadsDone() {
                NewPostActivity.this.updateSendButton();
            }
        });
        if ("android.intent.action.SEND".equals(getIntent().getAction())) {
            try {
                String txt = getIntent().getStringExtra("text");
                String link = null;
                if (txt != null) {
                    Matcher m = LinkParser.URL_PATTERN.matcher(txt);
                    if (m.find()) {
                        link = m.group();
                        txt = m.replaceFirst("").trim();
                    }
                } else {
                    txt = "";
                }
                Log.d("vk", "LINK " + link);
                if (getIntent().hasExtra("attachments")) {
                    Parcelable[] atts = getIntent().getParcelableArrayExtra("attachments");
                    for (Parcelable parcelable : atts) {
                        this.attachView.add((Attachment) parcelable);
                    }
                    if (atts.length > 0) {
                        showAttachView(true);
                    }
                }
                boolean hasLinkAttachment = false;
                for (Attachment attachment : this.attachView.getAll()) {
                    if (attachment instanceof LinkAttachment) {
                        hasLinkAttachment = true;
                    }
                }
                if (!hasLinkAttachment && link != null) {
                    this.attachView.add(new LinkAttachment(link, "", ""));
                    showAttachView(true);
                }
                ((EditText) findViewById(R.id.status_text_edit)).setText(txt);
                ((EditText) findViewById(R.id.status_text_edit)).setSelection(txt.length());
                this.sendBtn.setEnabled(true);
            } catch (Exception e) {
                Log.w("vk", "WTF you just did?!");
            }
        }
        if (getIntent().hasExtra("photoURI")) {
            this.attachView.add(new PendingPhotoAttachment(getIntent().getParcelableExtra("photoURI").toString()));
            this.sendBtn.setEnabled(true);
            showAttachView(true);
        }
        if (getIntent().hasExtra("photos")) {
            ArrayList<String> photos = getIntent().getStringArrayListExtra("photos");
            for (String photo : photos) {
                this.attachView.add(new PendingPhotoAttachment(photo));
            }
            this.sendBtn.setEnabled(true);
            showAttachView(true);
        }
        if (this.uid == Global.uid && !getIntent().hasExtra("edit")) {
            if (getSharedPreferences(null, 0).getBoolean("export_twitter_avail", false)) {
                this.exportToTwitter = true;
            }
            if (getSharedPreferences(null, 0).getBoolean("export_facebook_avail", false)) {
                this.exportToFacebook = true;
            }
            updateExportIcons();
        } else {
            findViewById(R.id.newpost_fb_icon).setVisibility(8);
            findViewById(R.id.newpost_twitter_icon).setVisibility(8);
            findViewById(R.id.newpost_friends_only).setVisibility(8);
        }
        if (getIntent().hasExtra("public")) {
            this.fromGroup = true;
        }
        if (getIntent().hasExtra("edit")) {
            NewsEntry edit = (NewsEntry) getIntent().getParcelableExtra("edit");
            String text = edit.text.replaceAll("<a href='vkontakte://profile/([0-9]+)'>([^<]+)</a>", "*id$1 ($2)").replaceAll("<a href='vkontakte://profile/-([0-9]+)'>([^<]+)</a>", "*club$1 ($2)").replaceAll("<a href='vklink://view/[^']+'>([^<]+)</a>", "$1").replaceAll("<a href='vkontakte://search/[^']+'>([^<]+)</a>", "$1");
            ((EditText) findViewById(R.id.status_text_edit)).setText(text);
            ((EditText) findViewById(R.id.status_text_edit)).setSelection(text.length());
            this.uid = edit.ownerID;
            boolean showAttachView = false;
            Iterator<Attachment> it2 = edit.attachments.iterator();
            while (true) {
                if (!it2.hasNext()) {
                    break;
                }
                Attachment att = it2.next();
                if (att instanceof SignatureLinkAttachment) {
                    this.signedFromGroup = true;
                    this.sigAttach = att;
                    edit.attachments.remove(att);
                    ((TextView) findViewById(R.id.newpost_signature).findViewById(R.id.attach_title)).setText(((LinkAttachment) this.sigAttach).title);
                    findViewById(R.id.newpost_signature).setVisibility(0);
                    break;
                }
            }
            for (Attachment att2 : edit.attachments) {
                if (!(att2 instanceof GeoAttachment)) {
                    this.attachView.add(att2);
                    showAttachView = true;
                } else {
                    attachLocation((GeoAttachment) att2);
                }
            }
            showAttachView(showAttachView);
            if (edit.ownerID < 0 && edit.userID != Global.uid) {
                this.fromGroup = true;
            }
            if (edit.type == 5) {
                findViewById(R.id.newpost_btn_settings).setVisibility(4);
                findViewById(R.id.newpost_btn_location).setVisibility(4);
                setTitle(R.string.edit);
                this.isComment = true;
            }
            this.isSuggest = edit.flag(4096) && Groups.getAdminLevel(-edit.ownerID) >= 2;
            if (edit.flag(2048)) {
                this.postponeTo = Calendar.getInstance();
                this.postponeTo.setTimeInMillis(((long) edit.time) * 1000);
                updateTimer();
                ((TextView) this.sendBtn.findViewById(R.id.ab_done_text)).setText(R.string.timer_post_btn);
                this.friendsOnly = edit.flag(512);
                this.exportToTwitter = edit.flag(8192);
                this.exportToFacebook = edit.flag(16384);
                updateExportIcons();
            }
            if (this.isSuggest) {
                ((TextView) findViewById(R.id.newpost_signature).findViewById(R.id.attach_title)).setText(edit.userName);
                this.signedFromGroup = true;
                findViewById(R.id.newpost_signature).setVisibility(0);
                updateFieldSize();
            }
            if (edit.createdBy > 0 && this.sigAttach == null) {
                ((TextView) findViewById(R.id.newpost_signature).findViewById(R.id.attach_title)).setText("...");
                ArrayList<Integer> uids = new ArrayList<>();
                uids.add(Integer.valueOf(edit.createdBy));
                Friends.getUsers(uids, new Friends.GetUsersCallback() { // from class: com.vkontakte.android.NewPostActivity.11
                    @Override // com.vkontakte.android.data.Friends.GetUsersCallback
                    public void onUsersLoaded(ArrayList<UserProfile> users) {
                        if (users.size() > 0) {
                            final UserProfile signer = users.get(0);
                            NewPostActivity.this.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.NewPostActivity.11.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    ((TextView) NewPostActivity.this.findViewById(R.id.newpost_signature).findViewById(R.id.attach_title)).setText(signer.fullName);
                                    NewPostActivity.this.sigAttach = new SignatureLinkAttachment("http://vkontakte.ru/id" + signer.uid, signer.fullName);
                                }
                            });
                        }
                    }
                });
            }
        }
        getActionBar().setDisplayHomeAsUpEnabled(true);
        if (((this.uid < 0 && Groups.getAdminLevel(-this.uid) < 2) || ((getIntent().hasExtra("edit") && !this.isSuggest && !((NewsEntry) getIntent().getParcelableExtra("edit")).flag(2048)) || (this.uid > 0 && this.uid != Global.uid))) && findViewById(R.id.newpost_btn_settings).getVisibility() == 0) {
            findViewById(R.id.newpost_btn_settings).setEnabled(false);
            AlphaAnimation aa = new AlphaAnimation(0.4f, 0.4f);
            aa.setFillAfter(true);
            findViewById(R.id.newpost_btn_settings).startAnimation(aa);
        }
        updateSendButton();
        if (this.attachView.getCount() == 0) {
            showAttachView(false);
        }
        this.attachView.postDelayed(new Runnable() { // from class: com.vkontakte.android.NewPostActivity.12
            @Override // java.lang.Runnable
            public void run() {
                NewPostActivity.this.changed = false;
            }
        }, 100L);
        if (!this.isSuggest && this.sigAttach == null) {
            ((TextView) findViewById(R.id.newpost_signature).findViewById(R.id.attach_title)).setText(getSharedPreferences(null, 0).getString("username", "DELETED"));
        }
    }

    @Override // android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration cfg) {
        super.onConfigurationChanged(cfg);
        if (Build.VERSION.SDK_INT >= 14) {
            DialogFragment f = (DialogFragment) getFragmentManager().findFragmentByTag("datepicker");
            if (f != null) {
                f.dismiss();
                getFragmentManager().executePendingTransactions();
                f.show(getFragmentManager(), "datepicker");
            }
            DialogFragment f2 = (DialogFragment) getFragmentManager().findFragmentByTag("timepicker");
            if (f2 != null) {
                f2.dismiss();
                getFragmentManager().executePendingTransactions();
                f2.show(getFragmentManager(), "timepicker");
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showAttachView(boolean show) {
        this.attachView.setVisibility(show ? 0 : 8);
        updateFieldSize();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateFieldSize() {
        findViewById(R.id.status_text_edit).setLayoutParams(new LinearLayout.LayoutParams(-1, (this.attachView.getVisibility() == 0 || this.signedFromGroup) ? -2 : -1));
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuItem item = menu.add(R.string.send);
        item.setActionView(this.sendBtn);
        item.setShowAsAction(2);
        return true;
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 16908332) {
            onBackPressed();
            return true;
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean checkAttachLimit() {
        if (this.attachView.getCount() < (this.isComment ? 2 : 10)) {
            return true;
        }
        Resources resources = getResources();
        Object[] objArr = new Object[1];
        objArr[0] = Integer.valueOf(this.isComment ? 2 : 10);
        Toast.makeText(this, resources.getString(R.string.attachments_limit, objArr), 0).show();
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateExportIcons() {
        findViewById(R.id.newpost_fb_icon).setVisibility(this.exportToFacebook ? 0 : 8);
        findViewById(R.id.newpost_twitter_icon).setVisibility(this.exportToTwitter ? 0 : 8);
        findViewById(R.id.newpost_friends_only).setVisibility(this.friendsOnly ? 0 : 8);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showExtendedAttachMenu() {
        ArrayList<String> opts = new ArrayList<>();
        opts.add(getString(R.string.audio));
        opts.add(getString(R.string.video));
        opts.add(getString(R.string.doc));
        if (this.uid == Global.uid || this.uid < 0) {
            boolean hasPoll = false;
            ArrayList<Attachment> atts = this.attachView.getAll();
            Iterator<Attachment> it2 = atts.iterator();
            while (true) {
                if (!it2.hasNext()) {
                    break;
                }
                Attachment att = it2.next();
                if (att instanceof PollAttachment) {
                    hasPoll = true;
                    break;
                }
            }
            if (!hasPoll) {
                opts.add(getString(R.string.attach_poll));
            }
        }
        AlertDialog dlg = new VKAlertDialog.Builder(this).setItems((CharSequence[]) opts.toArray(new String[0]), new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.NewPostActivity.13
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                switch (which) {
                    case 0:
                        if (NewPostActivity.this.checkAttachLimit()) {
                            NewPostActivity.this.startAudioSelector();
                        }
                        break;
                    case 1:
                        if (NewPostActivity.this.checkAttachLimit()) {
                            NewPostActivity.this.startVideoSelector();
                        }
                        break;
                    case 2:
                        if (NewPostActivity.this.checkAttachLimit()) {
                            NewPostActivity.this.startDocumentSelector();
                        }
                        break;
                    case 3:
                        if (NewPostActivity.this.checkAttachLimit()) {
                            NewPostActivity.this.startPollSelector();
                        }
                        break;
                }
            }
        }).setTitle(R.string.attach).show();
        dlg.setCanceledOnTouchOutside(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showTimerDlg() {
        DateTimePickerDialogFragment p = new DateTimePickerDialogFragment();
        if (this.postponeTo != null) {
            Bundle args = new Bundle();
            args.putLong("date", this.postponeTo.getTimeInMillis());
            p.setArguments(args);
        }
        p.setOnSelectedListener(new DateTimePickerDialogFragment.OnSelectedListener() { // from class: com.vkontakte.android.NewPostActivity.14
            @Override // com.vkontakte.android.fragments.DateTimePickerDialogFragment.OnSelectedListener
            public void onDateSelected(Calendar date) {
                NewPostActivity.this.postponeTo = date;
                NewPostActivity.this.updateTimer();
            }
        });
        p.show(getFragmentManager(), "picker");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateTimer() {
        if (this.optionsAlertView != null) {
            this.optionsAlertView.setItemChecked(this.optionsAlertView.getCount() - 1, this.postponeTo != null);
            boolean[] opts = (boolean[]) this.optionsAlertView.getTag();
            opts[this.optionsAlertView.getCount() - 1] = this.postponeTo != null;
        }
        ((TextView) this.sendBtn.findViewById(R.id.ab_done_text)).setText(this.postponeTo == null ? R.string.send : R.string.timer_post_btn);
        updateBottomLine();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startAudioSelector() {
        Bundle args = new Bundle();
        args.putBoolean("select", true);
        Intent intent = new Intent(this, (Class<?>) FragmentWrapperActivity.class);
        intent.putExtra("class", "AudioListFragment");
        intent.putExtra("args", args);
        startActivityForResult(intent, 4);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startVideoSelector() {
        new VKAlertDialog.Builder(this).setItems(new String[]{getResources().getString(R.string.add_video_new), getResources().getString(R.string.add_video_existing), getResources().getString(R.string.my_videos)}, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.NewPostActivity.15
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                switch (which) {
                    case 0:
                        Intent intent = new Intent("android.media.action.VIDEO_CAPTURE");
                        intent.putExtra("android.intent.extra.sizeLimit", 2147483648L);
                        NewPostActivity.this.startActivityForResult(intent, 10);
                        break;
                    case 1:
                        Intent intent2 = new Intent("android.intent.action.PICK");
                        intent2.setType("video/*");
                        NewPostActivity.this.startActivityForResult(intent2, 11);
                        break;
                    case 2:
                        NewPostActivity.this.chooseVideo();
                        break;
                }
            }
        }).setTitle(R.string.video).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void chooseVideo() {
        Bundle args = new Bundle();
        args.putBoolean("select", true);
        Intent intent = new Intent(this, (Class<?>) FragmentWrapperActivity.class);
        intent.putExtra("class", "TabbedVideoListFragment");
        intent.putExtra("args", args);
        startActivityForResult(intent, 5);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startDocumentSelector() {
        Intent intent = new Intent(this, (Class<?>) DocumentChooserActivity.class);
        intent.putExtra("limit", (this.isComment ? 2 : 10) - this.attachView.getCount());
        startActivityForResult(intent, 6);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startPollSelector() {
        Intent intent = new Intent(this, (Class<?>) PollEditorActivity.class);
        intent.putExtra("oid", this.uid);
        startActivityForResult(intent, 8);
    }

    public void startLocationChooser() {
        String locationProviders = Settings.Secure.getString(getContentResolver(), "location_providers_allowed");
        if (locationProviders == null || locationProviders.length() == 0) {
            new VKAlertDialog.Builder(this).setTitle(R.string.location_disabled_title).setMessage(R.string.location_disabled).setPositiveButton(R.string.open_settings, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.NewPostActivity.16
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    NewPostActivity.this.startActivity(new Intent("android.settings.LOCATION_SOURCE_SETTINGS"));
                }
            }).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).show();
        } else {
            Intent intent = new Intent(this, (Class<?>) (this.uid == Global.uid ? CheckInActivity.class : SelectGeoPointActivity.class));
            startActivityForResult(intent, 3);
        }
    }

    public void startMentionChooser() {
        Bundle args = new Bundle();
        args.putBoolean("select", true);
        Intent intent = new Intent(this, (Class<?>) FragmentWrapperActivity.class);
        intent.putExtra("class", "FriendsFragment");
        intent.putExtra("args", args);
        startActivityForResult(intent, 7);
    }

    public void showOptions() {
        final boolean[] opts;
        final boolean[] enabled;
        final AlertDialog dlg;
        if (this.uid > 0) {
            ArrayList<String> items = new ArrayList<>();
            final ArrayList<String> acts = new ArrayList<>();
            opts = new boolean[4];
            opts[0] = this.friendsOnly;
            opts[1] = false;
            opts[2] = false;
            opts[3] = false;
            enabled = new boolean[]{true, true, true, true};
            int o = 1;
            items.add(getResources().getString(R.string.newpost_friends_only));
            acts.add("friendsonly");
            if (getSharedPreferences(null, 0).getBoolean("export_twitter_avail", false)) {
                items.add(getResources().getString(R.string.newpost_export_twitter));
                acts.add("twitter");
                opts[1] = this.exportToTwitter;
                if (this.friendsOnly) {
                    enabled[1] = false;
                }
                o = 1 + 1;
            }
            if (getSharedPreferences(null, 0).getBoolean("export_facebook_avail", false)) {
                items.add(getResources().getString(R.string.newpost_export_fb));
                acts.add("fb");
                opts[o] = this.exportToFacebook;
                if (this.friendsOnly) {
                    enabled[o] = false;
                }
                o++;
            }
            if ((!getIntent().hasExtra("edit") || ((NewsEntry) getIntent().getParcelableExtra("edit")).flag(2048)) && (this.uid == Global.uid || this.uid == 0 || (this.uid < 0 && this.fromGroup))) {
                items.add(getString(R.string.timer));
                acts.add("timer");
                opts[o] = this.postponeTo != null;
                int i = o + 1;
            }
            dlg = new VKAlertDialog.Builder(this).setMultiChoiceItems((CharSequence[]) items.toArray(new String[0]), opts, new DialogInterface.OnMultiChoiceClickListener() { // from class: com.vkontakte.android.NewPostActivity.18
                @Override // android.content.DialogInterface.OnMultiChoiceClickListener
                public void onClick(DialogInterface dialog, int which, boolean isChecked) {
                    int w = -1;
                    String s = (String) acts.get(which);
                    if ("friendsonly".equals(s)) {
                        w = 0;
                        if (acts.contains("twitter")) {
                            enabled[acts.indexOf("twitter")] = !isChecked;
                            opts[acts.indexOf("twitter")] = !isChecked;
                            ((AlertDialog) dialog).getListView().setItemChecked(acts.indexOf("twitter"), !isChecked);
                        }
                        if (acts.contains("fb")) {
                            enabled[acts.indexOf("fb")] = !isChecked;
                            opts[acts.indexOf("fb")] = !isChecked;
                            ((AlertDialog) dialog).getListView().setItemChecked(acts.indexOf("fb"), isChecked ? false : true);
                        }
                        ((BaseAdapter) ((AlertDialog) dialog).getListView().getAdapter()).notifyDataSetChanged();
                    } else if ("twitter".equals(s)) {
                        w = 1;
                    } else if ("fb".equals(s)) {
                        w = 2;
                    } else if ("timer".equals(s)) {
                        NewPostActivity.this.showTimerDlg();
                        NewPostActivity.this.optionsAlertView.setItemChecked(which, NewPostActivity.this.postponeTo != null);
                        opts[which] = NewPostActivity.this.postponeTo != null;
                    }
                    if (w != -1) {
                        opts[w] = isChecked;
                    }
                }
            }).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.NewPostActivity.17
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    NewPostActivity.this.friendsOnly = opts[0];
                    NewPostActivity.this.exportToTwitter = opts[1];
                    NewPostActivity.this.exportToFacebook = opts[2];
                    NewPostActivity.this.getSharedPreferences(null, 0).edit().putBoolean("export_twitter", opts[1]).putBoolean("export_facebook", opts[2]).commit();
                    NewPostActivity.this.updateExportIcons();
                }
            }).setTitle(R.string.post_options).show();
            this.optionsAlertView = dlg.getListView();
            this.optionsAlertView.setTag(opts);
            dlg.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.vkontakte.android.NewPostActivity.19
                @Override // android.content.DialogInterface.OnDismissListener
                public void onDismiss(DialogInterface dialog) {
                    NewPostActivity.this.optionsAlertView = null;
                }
            });
        } else if (Groups.isGroupAdmin(-this.uid)) {
            opts = new boolean[3];
            opts[0] = this.fromGroup;
            opts[1] = this.signedFromGroup;
            opts[2] = this.postponeTo != null;
            enabled = new boolean[3];
            enabled[0] = !getIntent().hasExtra("public");
            enabled[1] = getIntent().hasExtra("public") || this.fromGroup;
            enabled[2] = getIntent().hasExtra("public") || this.fromGroup;
            ArrayList<String> items2 = new ArrayList<>();
            ArrayList<String> acts2 = new ArrayList<>();
            items2.add(getString(R.string.post_from_group));
            items2.add(getString(R.string.post_from_group_signed));
            acts2.add("from_group");
            acts2.add("signed");
            if ((!getIntent().hasExtra("edit") || ((NewsEntry) getIntent().getParcelableExtra("edit")).flag(2048) || this.isSuggest) && (this.uid == Global.uid || this.uid <= 0)) {
                items2.add(getString(R.string.timer));
                acts2.add("timer");
                opts[2] = this.postponeTo != null;
            }
            dlg = new VKAlertDialog.Builder(this).setMultiChoiceItems((CharSequence[]) items2.toArray(new String[0]), opts, new DialogInterface.OnMultiChoiceClickListener() { // from class: com.vkontakte.android.NewPostActivity.21
                @Override // android.content.DialogInterface.OnMultiChoiceClickListener
                public void onClick(DialogInterface dialog, int which, boolean isChecked) {
                    if (which == 0) {
                        boolean[] zArr = enabled;
                        enabled[2] = isChecked;
                        zArr[1] = isChecked;
                        ((BaseAdapter) ((AlertDialog) dialog).getListView().getAdapter()).notifyDataSetChanged();
                        if (!isChecked) {
                            opts[1] = false;
                            ((AlertDialog) dialog).getListView().setItemChecked(1, false);
                            ((AlertDialog) dialog).getListView().setItemChecked(2, false);
                            NewPostActivity.this.postponeTo = null;
                            NewPostActivity.this.updateTimer();
                        }
                    }
                    if (which == 2) {
                        NewPostActivity.this.showTimerDlg();
                        NewPostActivity.this.optionsAlertView.setItemChecked(which, NewPostActivity.this.postponeTo != null);
                        opts[which] = NewPostActivity.this.postponeTo != null;
                        return;
                    }
                    opts[which] = isChecked;
                }
            }).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.NewPostActivity.20
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    NewPostActivity.this.fromGroup = opts[0];
                    NewPostActivity.this.signedFromGroup = opts[1];
                    NewPostActivity.this.updateExportIcons();
                    NewPostActivity.this.findViewById(R.id.newpost_signature).setVisibility(NewPostActivity.this.signedFromGroup ? 0 : 8);
                    NewPostActivity.this.updateFieldSize();
                }
            }).setTitle(R.string.post_options).show();
        } else {
            return;
        }
        dlg.getListView().setOnTouchListener(new View.OnTouchListener() { // from class: com.vkontakte.android.NewPostActivity.22
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View v, MotionEvent event) {
                int idx = dlg.getListView().pointToPosition((int) event.getX(), (int) event.getY());
                return idx >= 0 && idx < enabled.length && !enabled[idx];
            }
        });
        this.optionsAlertView = dlg.getListView();
        this.optionsAlertView.setTag(opts);
        dlg.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.vkontakte.android.NewPostActivity.23
            @Override // android.content.DialogInterface.OnDismissListener
            public void onDismiss(DialogInterface dialog) {
                NewPostActivity.this.optionsAlertView = null;
            }
        });
        final ArrayAdapter<String> wrapped = (ArrayAdapter) dlg.getListView().getAdapter();
        BaseAdapter a = new BaseAdapter() { // from class: com.vkontakte.android.NewPostActivity.24
            @Override // android.widget.Adapter
            public int getCount() {
                return wrapped.getCount();
            }

            @Override // android.widget.Adapter
            public Object getItem(int position) {
                return wrapped.getItem(position);
            }

            @Override // android.widget.Adapter
            public long getItemId(int position) {
                return wrapped.getItemId(position);
            }

            @Override // android.widget.Adapter
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = wrapped.getView(position, convertView, parent);
                if (!enabled[position]) {
                    if (Build.VERSION.SDK_INT >= 14) {
                        view.setAlpha(0.3f);
                    } else {
                        AlphaAnimation aa = new AlphaAnimation(0.3f, 0.3f);
                        aa.setFillAfter(true);
                        view.startAnimation(aa);
                    }
                } else if (Build.VERSION.SDK_INT >= 14) {
                    view.setAlpha(1.0f);
                } else {
                    view.clearAnimation();
                }
                return view;
            }
        };
        dlg.getListView().setAdapter((ListAdapter) a);
    }

    @Override // android.app.Activity
    protected void onActivityResult(final int requestCode, int resultCode, final Intent intent) {
        if (resultCode == -1) {
            this.changed = true;
            if (requestCode == 3) {
                attachLocation((GeoAttachment) intent.getParcelableExtra("point"));
            } else {
                this.attachView.postDelayed(new Runnable() { // from class: com.vkontakte.android.NewPostActivity.25
                    @Override // java.lang.Runnable
                    public void run() {
                        if (requestCode == 10 || requestCode == 11) {
                            int duration = 0;
                            boolean vertical = false;
                            try {
                                MediaMetadataRetriever mdr = new MediaMetadataRetriever();
                                mdr.setDataSource(NewPostActivity.this, intent.getData());
                                duration = Integer.parseInt(mdr.extractMetadata(9)) / 1000;
                                String sWidth = mdr.extractMetadata(18);
                                String sHeight = mdr.extractMetadata(19);
                                String sOrient = mdr.extractMetadata(24);
                                mdr.release();
                                int width = Integer.parseInt(sWidth);
                                int height = Integer.parseInt(sHeight);
                                int orient = Integer.parseInt(sOrient);
                                vertical = width < height;
                                if (orient % 180 == 90) {
                                    vertical = !vertical;
                                }
                            } catch (Exception x) {
                                android.util.Log.w("vk", "Error getting video duration!", x);
                            }
                            VideoFile vf = new VideoFile();
                            vf.urlExternal = intent.getData().toString();
                            vf.duration = duration;
                            vf.title = "file".equals(intent.getData().getScheme()) ? intent.getData().getLastPathSegment() : Uri.parse("file://" + UploadUtils.getRealPathFromURI(intent.getData())).getLastPathSegment();
                            final PendingVideoAttachment pva = new PendingVideoAttachment(vf);
                            pva.vid = Upload.getNewID();
                            if (!vertical) {
                                NewPostActivity.this.attachView.add(pva);
                            } else {
                                NewPostActivity.this.showAttachView(false);
                                new VKAlertDialog.Builder(NewPostActivity.this).setTitle(R.string.confirm).setMessage(R.string.vertical_videos_are_bad).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.NewPostActivity.25.1
                                    @Override // android.content.DialogInterface.OnClickListener
                                    public void onClick(DialogInterface dialog, int which) {
                                        NewPostActivity.this.showAttachView(true);
                                        NewPostActivity.this.attachView.add(pva);
                                    }
                                }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
                            }
                        }
                        if (requestCode == 1) {
                            if (intent.hasExtra("attachment")) {
                                NewPostActivity.this.attachView.add((PhotoAttachment) intent.getParcelableExtra("attachment"));
                            } else if (!intent.hasExtra("files")) {
                                NewPostActivity.this.attachView.add(new PendingPhotoAttachment(intent.getStringExtra("file")));
                            } else {
                                ArrayList<String> files = intent.getStringArrayListExtra("files");
                                for (String file : files) {
                                    NewPostActivity.this.attachView.add(new PendingPhotoAttachment(file));
                                }
                            }
                            NewPostActivity.this.showAttachView(true);
                        }
                        if (requestCode == 4) {
                            AudioFile af = (AudioFile) intent.getParcelableExtra("audio");
                            NewPostActivity.this.attachView.add(new AudioAttachment(af));
                            NewPostActivity.this.showAttachView(true);
                        }
                        if (requestCode == 5) {
                            NewPostActivity.this.attachView.add(new VideoAttachment((VideoFile) intent.getParcelableExtra("video")));
                            NewPostActivity.this.showAttachView(true);
                        }
                        if (requestCode == 6) {
                            ArrayList<Parcelable> docs = intent.getParcelableArrayListExtra("documents");
                            Iterator<Parcelable> it2 = docs.iterator();
                            while (it2.hasNext()) {
                                NewPostActivity.this.attachView.add((Attachment) it2.next());
                            }
                            NewPostActivity.this.showAttachView(true);
                        }
                        if (requestCode == 7) {
                            UserProfile p = (UserProfile) intent.getParcelableExtra("user");
                            EditText txt = (EditText) NewPostActivity.this.findViewById(R.id.status_text_edit);
                            if (txt.getSelectionEnd() != txt.getSelectionStart()) {
                                txt.getText().subSequence(txt.getSelectionStart(), txt.getSelectionEnd()).toString();
                                txt.getText().replace(txt.getSelectionStart(), txt.getSelectionEnd(), "*id" + p.uid + " (" + txt + ")");
                            } else {
                                txt.getText().insert(txt.getSelectionEnd(), (txt.getSelectionStart() == 0 ? "" : " ") + "*id" + p.uid + " (" + p.fullName + ") ");
                            }
                        }
                        if (requestCode == 8) {
                            NewPostActivity.this.attachView.add((PollAttachment) intent.getParcelableExtra("poll"));
                            NewPostActivity.this.showAttachView(true);
                        }
                        if (requestCode == 9) {
                            PollAttachment poll = (PollAttachment) intent.getParcelableExtra("poll");
                            NewPostActivity.this.attachView.add(poll);
                            ArrayList<Attachment> atts = NewPostActivity.this.attachView.getAll();
                            Iterator<Attachment> it3 = atts.iterator();
                            while (true) {
                                if (!it3.hasNext()) {
                                    break;
                                }
                                Attachment att = it3.next();
                                if ((att instanceof PollAttachment) && att != poll) {
                                    NewPostActivity.this.attachView.remove(att);
                                    break;
                                }
                            }
                        }
                        NewPostActivity.this.updateSendButton();
                    }
                }, 300L);
            }
        }
    }

    private void attachLocation(GeoAttachment att) {
        this.geoAttach = att;
        ((ImageView) findViewById(R.id.newpost_btn_location)).setImageResource(R.drawable.ic_newpost_location_active);
        updateBottomLine();
        updateSendButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeLocation() {
        this.geoAttach = null;
        ((ImageView) findViewById(R.id.newpost_btn_location)).setImageResource(R.drawable.ic_newpost_location);
        updateBottomLine();
        updateSendButton();
        this.changed = true;
    }

    private void updateBottomLine() {
        ArrayList<String> lines = new ArrayList<>();
        if (this.postponeTo != null) {
            int date = (int) (this.postponeTo.getTimeInMillis() / 1000);
            lines.add(getString(R.string.timer_attach_text) + " " + TimeUtils.langDate(date));
        }
        if (this.geoAttach != null) {
            lines.add(this.geoAttach.title != null ? this.geoAttach.title : this.geoAttach.address);
        }
        if (lines.size() > 0) {
            findViewById(R.id.newpost_location_address).setVisibility(0);
            ((TextView) findViewById(R.id.newpost_location_address)).setText(TextUtils.join("\n", lines));
        } else {
            findViewById(R.id.newpost_location_address).setVisibility(8);
        }
    }

    @Override // android.app.Activity
    public void onDestroy() {
        super.onDestroy();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSendButton() {
        boolean enable = (((TextView) findViewById(R.id.status_text_edit)).getText().toString().trim().length() > 0 || this.attachView.getCount() > 0 || this.geoAttach != null) && !this.attachView.isUploading();
        this.sendBtn.setEnabled(enable);
        if (Build.VERSION.SDK_INT >= 11) {
            this.sendBtn.findViewById(R.id.ab_done_text).setAlpha(enable ? 1.0f : 0.5f);
        } else {
            ((TextView) this.sendBtn.findViewById(R.id.ab_done_text)).getCompoundDrawables()[0].setAlpha(enable ? MotionEventCompat.ACTION_MASK : 128);
            ((TextView) this.sendBtn.findViewById(R.id.ab_done_text)).setTextColor(enable ? -1 : -2130706433);
        }
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        if ((getIntent().hasExtra("edit") && this.changed) || (!getIntent().hasExtra("edit") && (((TextView) findViewById(R.id.status_text_edit)).length() > 0 || this.attachView.getCount() > 0 || this.geoAttach != null))) {
            new VKAlertDialog.Builder(this).setTitle(R.string.confirm).setMessage(getIntent().hasExtra("edit") ? R.string.confirm_close_post_edit : R.string.confirm_close_post).setPositiveButton(getIntent().hasExtra("edit") ? R.string.reg_continue : R.string.delete, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.NewPostActivity.26
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    NewPostActivity.super.onBackPressed();
                }
            }).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).show();
        } else {
            super.onBackPressed();
        }
    }

    @Override // android.app.Activity
    public void onResume() {
        super.onResume();
        this.sendBtn.postDelayed(new Runnable() { // from class: com.vkontakte.android.NewPostActivity.27
            @Override // java.lang.Runnable
            public void run() {
                InputMethodManager imm = (InputMethodManager) NewPostActivity.this.getSystemService("input_method");
                imm.showSoftInput(NewPostActivity.this.findViewById(R.id.status_text_edit), 1);
            }
        }, 200L);
    }

    public void post() {
        String str;
        final NewsEntry edit;
        if (!this.attachView.isUploading()) {
            final ArrayList<Attachment> atts = this.attachView.getAll();
            for (Attachment a : atts) {
                if (a instanceof PendingPhotoAttachment) {
                    return;
                }
            }
            String exportParam = null;
            if (this.exportToFacebook && this.exportToTwitter) {
                exportParam = "twitter,facebook";
            } else if (this.exportToTwitter) {
                exportParam = "twitter";
            } else if (this.exportToFacebook) {
                exportParam = "facebook";
            }
            final String ptext = ((EditText) findViewById(R.id.status_text_edit)).getText().toString().replaceAll("\\*((?:id|club)[0-9-]+) \\(([^\\)]+)\\)", "[$1|$2]");
            if (!getIntent().hasExtra("edit") || this.isSuggest) {
                str = "wall.post";
            } else {
                str = this.isComment ? "" : "wall.edit";
            }
            APIRequest<JSONObject> req = new APIRequest<>(str);
            req.param("device", Build.BRAND + ":" + Build.MANUFACTURER + ":" + Build.MODEL + ":" + Build.PRODUCT);
            req.param("owner_id", this.uid);
            if (this.postponeTo != null) {
                req.param("publish_date", (int) (this.postponeTo.getTimeInMillis() / 1000));
            }
            if (getIntent().hasExtra("edit")) {
                NewsEntry e = (NewsEntry) getIntent().getParcelableExtra("edit");
                req.param(this.isComment ? "comment_id" : "post_id", e.postID);
                if (this.isComment) {
                    req.param(APIRequest.REST_METHOD_BASE, e.retweetText + ".editComment");
                }
                edit = e;
            } else {
                edit = null;
            }
            if (this.fromGroup) {
                req.param("from_group", 1);
            }
            if (this.signedFromGroup) {
                req.param("signed", 1);
            } else if (this.fromGroup) {
                req.param("signed", AppEventsConstants.EVENT_PARAM_VALUE_NO);
            }
            if (this.geoAttach != null) {
                if (this.geoAttach.id <= 0) {
                    req.param("lat", this.geoAttach.lat + "").param("long", this.geoAttach.lon + "");
                } else {
                    req.param("place_id", this.geoAttach.id);
                }
            }
            Attachment.sort(atts);
            if (atts.size() > 0) {
                req.param("attachments", TextUtils.join(",", atts));
            } else {
                req.param("attachments", " ");
            }
            req.param(LongPollService.EXTRA_MESSAGE, ptext);
            req.param("friends_only", this.friendsOnly ? AppEventsConstants.EVENT_PARAM_VALUE_YES : null);
            req.param("services", exportParam).setCallback(new Callback<JSONObject>() { // from class: com.vkontakte.android.NewPostActivity.28
                @Override // com.vkontakte.android.api.Callback
                public void success(JSONObject r) {
                    Group g;
                    SharedPreferences prefs = NewPostActivity.this.getSharedPreferences(null, 0);
                    if (!NewPostActivity.this.getIntent().hasExtra("edit") || NewPostActivity.this.isSuggest) {
                        if (NewPostActivity.this.postponeTo != null) {
                            Toast.makeText(NewPostActivity.this.getApplicationContext(), NewPostActivity.this.getResources().getString(R.string.wall_postponed, TimeUtils.langDate((int) (NewPostActivity.this.postponeTo.getTimeInMillis() / 1000))), 0).show();
                        } else {
                            Toast.makeText(NewPostActivity.this.getApplicationContext(), NewPostActivity.this.getResources().getString(NewPostActivity.this.getIntent().getBooleanExtra("suggest", false) ? R.string.post_edit_saved : R.string.wall_ok), 0).show();
                        }
                        NewsEntry e2 = new NewsEntry();
                        e2.postID = r.optJSONObject("response").optInt("post_id");
                        e2.text = ptext;
                        e2.time = TimeUtils.getCurrentTime();
                        e2.userID = NewPostActivity.this.fromGroup ? NewPostActivity.this.uid : Global.uid;
                        e2.ownerID = NewPostActivity.this.uid;
                        e2.userName = NewPostActivity.this.fromGroup ? NewPostActivity.this.getIntent().getStringExtra("group_title") : prefs.getString("username", "DELETED");
                        e2.userPhotoURL = NewPostActivity.this.fromGroup ? NewPostActivity.this.getIntent().getStringExtra("group_photo") : prefs.getString("userphoto", "http://vkontakte.ru/images/question_b.gif");
                        e2.flags = 194;
                        if (NewPostActivity.this.uid < 0 && NewPostActivity.this.fromGroup && ((g = Groups.getById(-NewPostActivity.this.uid)) == null || g.isClosed == 0)) {
                            e2.flags |= 1;
                        }
                        if (NewPostActivity.this.friendsOnly) {
                            e2.flags |= 512;
                        }
                        if (NewPostActivity.this.postponeTo != null) {
                            e2.flags |= 2048;
                        }
                        if (NewPostActivity.this.getIntent().getBooleanExtra("suggest", false)) {
                            e2.flags |= 4096;
                        }
                        e2.attachments.addAll(atts);
                        NewPostActivity.this.attachView.clear();
                        e2.platform = 2;
                        if (NewPostActivity.this.geoAttach != null) {
                            e2.attachments.add(NewPostActivity.this.geoAttach);
                        }
                        if (NewPostActivity.this.signedFromGroup) {
                            if (NewPostActivity.this.sigAttach == null) {
                                if (edit == null || edit.userID <= 0) {
                                    NewPostActivity.this.sigAttach = new SignatureLinkAttachment("http://vkontakte.ru/id" + Global.uid, prefs.getString("username", "DELETED"));
                                } else {
                                    NewPostActivity.this.sigAttach = new SignatureLinkAttachment("http://vkontakte.ru/id" + edit.userID, edit.userName);
                                }
                            }
                            e2.attachments.add(NewPostActivity.this.sigAttach);
                        }
                        Intent intent = new Intent(Posts.ACTION_NEW_POST_BROADCAST);
                        intent.putExtra("entry", e2);
                        NewPostActivity.this.sendBroadcast(intent);
                        if (NewPostActivity.this.isSuggest || (edit != null && edit.flag(2048) && NewPostActivity.this.postponeTo == null)) {
                            Intent intent2 = new Intent(Posts.ACTION_POST_DELETED_BROADCAST);
                            intent2.putExtra("owner_id", edit.ownerID);
                            intent2.putExtra("post_id", edit.postID);
                            intent2.putExtra("post", edit);
                            NewPostActivity.this.sendBroadcast(intent2);
                        }
                        if (NewPostActivity.this.uid == Global.uid && UserWallCache.hasEntries(VKApplication.context) && NewPostActivity.this.postponeTo == null) {
                            UserWallCache.add(e2, NewPostActivity.this);
                        }
                        if ((NewPostActivity.this.uid == Global.uid || (NewPostActivity.this.uid < 0 && NewPostActivity.this.fromGroup)) && NewPostActivity.this.postponeTo == null && !NewPostActivity.this.getIntent().hasExtra("suggest") && NewsfeedCache.hasEntries(VKApplication.context)) {
                            NewsfeedCache.add(e2, NewPostActivity.this);
                        }
                        NewPostActivity.this.setResult(-1);
                        NewPostActivity.this.finish();
                        return;
                    }
                    Toast.makeText(NewPostActivity.this.getApplicationContext(), R.string.post_edit_saved, 0).show();
                    NewsEntry e3 = (NewsEntry) NewPostActivity.this.getIntent().getParcelableExtra("edit");
                    if (NewPostActivity.this.postponeTo != null) {
                        e3.time = (int) (NewPostActivity.this.postponeTo.getTimeInMillis() / 1000);
                    }
                    if (e3.flag(2048) && NewPostActivity.this.postponeTo == null) {
                        Intent intent3 = new Intent(Posts.ACTION_POST_DELETED_BROADCAST);
                        intent3.putExtra("owner_id", e3.ownerID);
                        intent3.putExtra("post_id", e3.postID);
                        intent3.putExtra("post", e3);
                        NewPostActivity.this.sendBroadcast(intent3);
                        e3.time = TimeUtils.getCurrentTime();
                        e3.flag(2048, false);
                    }
                    e3.text = ptext;
                    e3.attachments.clear();
                    e3.attachments.addAll(NewPostActivity.this.attachView.getAll());
                    NewPostActivity.this.attachView.clear();
                    if (!NewPostActivity.this.isComment) {
                        if (NewPostActivity.this.geoAttach != null) {
                            e3.attachments.add(NewPostActivity.this.geoAttach);
                        }
                        if (NewPostActivity.this.signedFromGroup) {
                            if (NewPostActivity.this.sigAttach == null) {
                                if (edit.userID > 0) {
                                    NewPostActivity.this.sigAttach = new SignatureLinkAttachment("http://vkontakte.ru/id" + edit.userID, edit.userName);
                                } else {
                                    NewPostActivity.this.sigAttach = new SignatureLinkAttachment("http://vkontakte.ru/id" + Global.uid, prefs.getString("username", "DELETED"));
                                }
                            }
                            e3.attachments.add(NewPostActivity.this.sigAttach);
                        }
                        e3.flag(16384, NewPostActivity.this.exportToFacebook);
                        e3.flag(8192, NewPostActivity.this.exportToTwitter);
                        e3.flag(512, NewPostActivity.this.friendsOnly);
                        Intent intent4 = new Intent(Posts.ACTION_POST_REPLACED_BROADCAST);
                        intent4.putExtra("entry", e3);
                        NewPostActivity.this.sendBroadcast(intent4);
                        NewPostActivity.this.setResult(-1);
                        NewPostActivity.this.finish();
                        if (e3.ownerID == Global.uid && UserWallCache.hasEntries(VKApplication.context) && NewPostActivity.this.postponeTo == null && !e3.flag(4096)) {
                            UserWallCache.remove(e3.postID, NewPostActivity.this);
                            UserWallCache.add(e3, NewPostActivity.this);
                        }
                        if (e3.ownerID == e3.userID && NewPostActivity.this.postponeTo == null) {
                            NewsfeedCache.remove(e3.ownerID, e3.postID, NewPostActivity.this);
                            NewsfeedCache.add(e3, NewPostActivity.this);
                            return;
                        }
                        return;
                    }
                    Intent intent5 = new Intent();
                    intent5.putExtra("comment", e3);
                    NewPostActivity.this.setResult(-1, intent5);
                    NewPostActivity.this.finish();
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse error) {
                    if (NewPostActivity.this.postponeTo == null || error.code != 214) {
                        if (NewPostActivity.this.postponeTo != null && error.code == 100 && error.message.contains("publish_date")) {
                            Toast.makeText(NewPostActivity.this.getApplicationContext(), NewPostActivity.this.getResources().getString(R.string.invalid_date), 0).show();
                            return;
                        } else {
                            Toast.makeText(NewPostActivity.this.getApplicationContext(), NewPostActivity.this.getResources().getString(R.string.error), 0).show();
                            return;
                        }
                    }
                    String err = null;
                    if (error.message.contains("already scheduled for this time")) {
                        err = NewPostActivity.this.getString(R.string.postpone_error_already_exists);
                    }
                    if (error.message.contains("posts on a day")) {
                        err = NewPostActivity.this.getString(R.string.postpone_error_per_day);
                    }
                    if (error.message.contains("schedule more than")) {
                        err = NewPostActivity.this.getString(R.string.postpone_error_too_many);
                    }
                    if (err != null) {
                        Toast.makeText(NewPostActivity.this.getApplicationContext(), err, 0).show();
                    }
                }
            }).wrapProgress(this).exec(this);
        }
    }
}

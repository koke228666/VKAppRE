package com.vkontakte.android.ui;

import android.app.Dialog;
import android.app.Fragment;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcelable;
import android.provider.Settings;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import com.vkontakte.android.Attachment;
import com.vkontakte.android.AudioAttachment;
import com.vkontakte.android.AudioFile;
import com.vkontakte.android.DocumentChooserActivity;
import com.vkontakte.android.FragmentWrapperActivity;
import com.vkontakte.android.FwdMessagesAttachment;
import com.vkontakte.android.GeoAttachment;
import com.vkontakte.android.Global;
import com.vkontakte.android.ImagePickerActivity;
import com.vkontakte.android.Message;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.PendingVideoAttachment;
import com.vkontakte.android.PhotoAttachment;
import com.vkontakte.android.R;
import com.vkontakte.android.SelectGeoPointActivity;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.VideoAttachment;
import com.vkontakte.android.ViewUtils;
import com.vkontakte.android.api.VideoFile;
import com.vkontakte.android.ui.AttachmentsEditorView;
import com.vkontakte.android.upload.Upload;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class WriteBar extends LinearLayout {
    private static final int AUDIO_RESULT = 10003;
    private static final int DOC_RESULT = 10004;
    private static final int LOCATION_RESULT = 10005;
    private static final int PHOTO_RESULT = 10001;
    private static final int VIDEO_EXISTING_RESULT = 10006;
    private static final int VIDEO_NEW_RESULT = 10007;
    private static final int VIDEO_RESULT = 10002;
    private AttachmentsEditorView attEditor;
    private View attachDivider;
    private Fragment fragment;
    public boolean giftAllowed;
    public UserProfile giftUser;
    public boolean isChat;
    private boolean mapAllowed;
    private int maxAtts;
    private Runnable onUplDone;
    private Runnable onUplFail;

    public WriteBar(Context context) {
        super(context);
        this.maxAtts = 10;
        this.mapAllowed = true;
        this.isChat = false;
        this.giftAllowed = false;
        init();
    }

    public WriteBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.maxAtts = 10;
        this.mapAllowed = true;
        this.isChat = false;
        this.giftAllowed = false;
        init();
    }

    public WriteBar(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.maxAtts = 10;
        this.mapAllowed = true;
        this.isChat = false;
        this.giftAllowed = false;
        init();
    }

    private void init() {
        setBackgroundColor(-1);
        setOrientation(1);
        addView(inflate(getContext(), R.layout.write_bar, null));
        findViewById(R.id.writebar_attach).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.ui.WriteBar.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                int[] l = {0, 0};
                v.getLocationInWindow(l);
                WriteBar.this.openAttachMenu(83, l[0], Global.scale(32.5f), R.drawable.attach_menu_border);
            }
        });
        this.attachDivider = new View(getContext());
        this.attachDivider.setBackgroundColor(-2171170);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, Global.scale(1.0f));
        int iScale = Global.scale(12.0f);
        lp.rightMargin = iScale;
        lp.leftMargin = iScale;
        addView(this.attachDivider, 0, lp);
        this.attEditor = new AttachmentsEditorView(getContext());
        addView(this.attEditor, 0, new LinearLayout.LayoutParams(-1, Global.scale(91.0f)));
        setAttEditorVisible(false);
        this.attEditor.setCallback(new AttachmentsEditorView.Callback() { // from class: com.vkontakte.android.ui.WriteBar.2
            @Override // com.vkontakte.android.ui.AttachmentsEditorView.Callback
            public void onAttachmentRemoved(Attachment att) {
                if (WriteBar.this.attEditor.getRealCount() == 0) {
                    if (Build.VERSION.SDK_INT < 14) {
                        WriteBar.this.setAttEditorVisible(false);
                    } else {
                        WriteBar.this.postDelayed(new Runnable() { // from class: com.vkontakte.android.ui.WriteBar.2.1
                            @Override // java.lang.Runnable
                            public void run() {
                                WriteBar.this.setAttEditorVisible(false);
                            }
                        }, 300L);
                    }
                }
            }

            @Override // com.vkontakte.android.ui.AttachmentsEditorView.Callback
            public void onAllUploadsDone() {
                if (WriteBar.this.onUplDone != null) {
                    WriteBar.this.onUplDone.run();
                    WriteBar.this.onUplDone = WriteBar.this.onUplFail = null;
                }
            }

            @Override // com.vkontakte.android.ui.AttachmentsEditorView.Callback
            public void onUploadFailed() {
                if (WriteBar.this.onUplFail != null) {
                    WriteBar.this.onUplFail.run();
                    WriteBar.this.onUplDone = WriteBar.this.onUplFail = null;
                }
            }
        });
        if (Build.VERSION.SDK_INT >= 14) {
            getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() { // from class: com.vkontakte.android.ui.WriteBar.3
                @Override // android.view.ViewTreeObserver.OnPreDrawListener
                public boolean onPreDraw() {
                    WriteBar.this.getViewTreeObserver().removeOnPreDrawListener(this);
                    ((ViewGroup) WriteBar.this.getParent()).setClipChildren(false);
                    ((ViewGroup) WriteBar.this.getParent()).setClipToPadding(false);
                    return true;
                }
            });
            ViewUtils.setNoClipRecursive(this);
        }
    }

    public void setFragment(Fragment f) {
        this.fragment = f;
    }

    public void setUploadType(boolean isWall, int oid) {
        this.attEditor.isWallPhoto = isWall;
        this.attEditor.uploadOwnerId = oid;
    }

    public String getText() {
        return ((EditText) findViewById(R.id.writebar_edit)).getText().toString();
    }

    public boolean isTextEmpty() {
        return getText().length() == 0;
    }

    public boolean isUploading() {
        return this.attEditor.isUploading();
    }

    public void setText(CharSequence text) {
        ((EditText) findViewById(R.id.writebar_edit)).setText(text);
    }

    public void openAttachMenu(int gravity, int x, int y) {
        openAttachMenu(gravity, x, y, R.drawable.attach_menu_border);
    }

    public void openAttachMenu(int gravity, int x, int y, int bg) {
        if (this.attEditor.getCount() < this.maxAtts || this.mapAllowed) {
            String[] opts = getResources().getStringArray(R.array.message_attach_options);
            final List<MenuItem> items = new ArrayList<>();
            items.add(new MenuItem(0, R.drawable.ic_attach_menu_photo, opts[0]));
            items.add(new MenuItem(1, R.drawable.ic_attach_menu_audio, opts[1]));
            items.add(new MenuItem(2, R.drawable.ic_attach_menu_video, opts[2]));
            items.add(new MenuItem(3, R.drawable.ic_attach_menu_document, opts[3]));
            if (this.mapAllowed && !this.attEditor.containsGeoAttachment()) {
                items.add(new MenuItem(4, R.drawable.ic_attach_menu_location, opts[4]));
            }
            if (this.isChat && this.giftAllowed) {
                items.add(new MenuItem(5, R.drawable.ic_attach_menu_gift, opts[5]));
            }
            ListAdapter attachAdapter = new BaseAdapter() { // from class: com.vkontakte.android.ui.WriteBar.4
                @Override // android.widget.Adapter
                public int getCount() {
                    return items.size();
                }

                @Override // android.widget.Adapter
                public MenuItem getItem(int position) {
                    return (MenuItem) items.get(position);
                }

                @Override // android.widget.Adapter
                public long getItemId(int position) {
                    return ((MenuItem) items.get(position)).id;
                }

                @Override // android.widget.Adapter
                public View getView(int position, View view, ViewGroup parent) {
                    if (view == null) {
                        view = View.inflate(WriteBar.this.getContext(), R.layout.listitem_attach, null);
                    }
                    MenuItem item = getItem(position);
                    ((ImageView) view.findViewById(R.id.attahclist_icon)).setImageResource(item.icon);
                    ((TextView) view.findViewById(R.id.attachlist_title)).setText(item.title);
                    return view;
                }
            };
            final Dialog dlg = new Dialog(getContext());
            dlg.getWindow().requestFeature(1);
            WindowManager.LayoutParams wlp = dlg.getWindow().getAttributes();
            wlp.gravity = gravity;
            wlp.x = x;
            wlp.y = y;
            wlp.width = Global.scale(195.0f);
            wlp.verticalMargin = 0.0f;
            wlp.horizontalMargin = 0.0f;
            dlg.getWindow().setAttributes(wlp);
            dlg.getWindow().getDecorView().setBackgroundResource(bg);
            dlg.getWindow().setSoftInputMode(0);
            dlg.getWindow().getDecorView().setOnTouchListener(new View.OnTouchListener() { // from class: com.vkontakte.android.ui.WriteBar.5
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View v, MotionEvent event) {
                    dlg.dismiss();
                    return false;
                }
            });
            dlg.getWindow().setFlags(0, 2);
            dlg.setCanceledOnTouchOutside(true);
            ListView lv = new ListView(getContext());
            lv.setSelector(R.drawable.highlight);
            lv.setAdapter(attachAdapter);
            lv.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.vkontakte.android.ui.WriteBar.6
                @Override // android.widget.AdapterView.OnItemClickListener
                public void onItemClick(AdapterView<?> arg0, View arg1, int pos, long id) {
                    if (WriteBar.this.attEditor.getCount() < WriteBar.this.maxAtts || id >= 4) {
                        switch ((int) id) {
                            case 0:
                                Intent intent = new Intent(WriteBar.this.getContext(), (Class<?>) ImagePickerActivity.class);
                                intent.putExtra("limit", WriteBar.this.maxAtts - WriteBar.this.attEditor.getCount());
                                WriteBar.this.fragment.startActivityForResult(intent, 10001);
                                break;
                            case 1:
                                Bundle args = new Bundle();
                                args.putBoolean("select", true);
                                Intent intent2 = new Intent(WriteBar.this.getContext(), (Class<?>) FragmentWrapperActivity.class);
                                intent2.putExtra("class", "AudioListFragment");
                                intent2.putExtra("args", args);
                                WriteBar.this.fragment.startActivityForResult(intent2, 10003);
                                break;
                            case 2:
                                new VKAlertDialog.Builder(WriteBar.this.getContext()).setItems(new String[]{WriteBar.this.getResources().getString(R.string.add_video_new), WriteBar.this.getResources().getString(R.string.add_video_existing), WriteBar.this.getResources().getString(R.string.my_videos)}, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.ui.WriteBar.6.1
                                    @Override // android.content.DialogInterface.OnClickListener
                                    public void onClick(DialogInterface dialog, int which) {
                                        switch (which) {
                                            case 0:
                                                Intent intent3 = new Intent("android.media.action.VIDEO_CAPTURE");
                                                intent3.putExtra("android.intent.extra.sizeLimit", 2147483648L);
                                                WriteBar.this.fragment.startActivityForResult(intent3, 10007);
                                                break;
                                            case 1:
                                                Intent intent4 = new Intent("android.intent.action.PICK");
                                                intent4.setType("video/*");
                                                WriteBar.this.fragment.startActivityForResult(intent4, 10006);
                                                break;
                                            case 2:
                                                WriteBar.this.chooseVideo();
                                                break;
                                        }
                                    }
                                }).setTitle(R.string.video).show();
                                break;
                            case 3:
                                Intent intent3 = new Intent(WriteBar.this.getContext(), (Class<?>) DocumentChooserActivity.class);
                                intent3.putExtra("limit", WriteBar.this.maxAtts - WriteBar.this.attEditor.getCount());
                                WriteBar.this.fragment.startActivityForResult(intent3, 10004);
                                break;
                            case 4:
                                try {
                                    String locationProviders = Settings.Secure.getString(WriteBar.this.getContext().getContentResolver(), "location_providers_allowed");
                                    if (locationProviders != null && locationProviders.length() != 0) {
                                        WriteBar.this.fragment.startActivityForResult(new Intent(WriteBar.this.getContext(), (Class<?>) SelectGeoPointActivity.class), 10005);
                                    } else {
                                        new VKAlertDialog.Builder(WriteBar.this.getContext()).setTitle(R.string.location_disabled_title).setMessage(R.string.location_disabled).setPositiveButton(R.string.open_settings, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.ui.WriteBar.6.2
                                            @Override // android.content.DialogInterface.OnClickListener
                                            public void onClick(DialogInterface dialog, int which) {
                                                WriteBar.this.getContext().startActivity(new Intent("android.settings.LOCATION_SOURCE_SETTINGS"));
                                            }
                                        }).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).show();
                                        return;
                                    }
                                } catch (Exception e) {
                                    Toast.makeText(WriteBar.this.getContext(), R.string.error, 0).show();
                                }
                                break;
                            case 5:
                                WriteBar.this.showGiftsCatalog();
                                break;
                        }
                        dlg.dismiss();
                        return;
                    }
                    Toast.makeText(WriteBar.this.getContext(), WriteBar.this.getResources().getString(R.string.attachments_limit, Integer.valueOf(WriteBar.this.maxAtts)), 0).show();
                }
            });
            dlg.setContentView(lv, new ViewGroup.LayoutParams(Global.scale(195.0f), -2));
            dlg.show();
            return;
        }
        Toast.makeText(getContext(), getResources().getString(R.string.attachments_limit, Integer.valueOf(this.maxAtts)), 0).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void chooseVideo() {
        Bundle args = new Bundle();
        args.putBoolean("select", true);
        Intent intent = new Intent(getContext(), (Class<?>) FragmentWrapperActivity.class);
        intent.putExtra("class", "TabbedVideoListFragment");
        intent.putExtra("args", args);
        this.fragment.startActivityForResult(intent, 10002);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showGiftsCatalog() {
        Bundle args = new Bundle();
        args.putParcelable("user", this.giftUser);
        Navigate.to("GiftsCatalogFragment", args, this.fragment.getActivity());
    }

    public ArrayList<Attachment> getAttachments() {
        return this.attEditor.getAll();
    }

    public void clearAttachments() {
        this.attEditor.clear();
        setAttEditorVisible(false);
    }

    public void addAttachment(Attachment att) {
        this.attEditor.add(att);
        setAttEditorVisible(true);
    }

    public void setAttachLimits(int max, boolean allowMap) {
        this.mapAllowed = allowMap;
        this.maxAtts = max;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setAttEditorVisible(boolean visible) {
        this.attEditor.setVisibility(visible ? 0 : 8);
        this.attachDivider.setVisibility(visible ? 0 : 8);
    }

    public void focus() {
        findViewById(R.id.writebar_edit).requestFocus();
        ((EditText) findViewById(R.id.writebar_edit)).setSelection(getText().length());
        InputMethodManager imm = (InputMethodManager) getContext().getSystemService("input_method");
        imm.showSoftInput(findViewById(R.id.writebar_edit), 1);
    }

    public void onActivityResult(int reqCode, int resCode, Intent data) {
        if (resCode == -1 && data != null) {
            setAttEditorVisible(true);
            if (reqCode == 10003) {
                AudioFile file = (AudioFile) data.getParcelableExtra("audio");
                this.attEditor.add(new AudioAttachment(file));
            }
            if (reqCode == 10004) {
                ArrayList<Parcelable> docs = data.getParcelableArrayListExtra("documents");
                for (Parcelable p : docs) {
                    this.attEditor.add((Attachment) p);
                }
            }
            if (reqCode == 10002) {
                VideoFile video = (VideoFile) data.getParcelableExtra("video");
                this.attEditor.add(new VideoAttachment(video));
            }
            if (reqCode == 10001) {
                if (data.hasExtra("attachment")) {
                    PhotoAttachment att = (PhotoAttachment) data.getParcelableExtra("attachment");
                    this.attEditor.add(att);
                } else if (data.hasExtra("files")) {
                    ArrayList<String> files = data.getStringArrayListExtra("files");
                    for (String file2 : files) {
                        this.attEditor.add(new PendingPhotoAttachment(file2));
                    }
                } else {
                    this.attEditor.add(new PendingPhotoAttachment(data.getStringExtra("file")));
                }
            }
            if (reqCode == 10005) {
                this.attEditor.add((GeoAttachment) data.getParcelableExtra("point"));
            }
            if (reqCode == 10007 || reqCode == 10006) {
                int duration = 0;
                boolean vertical = false;
                try {
                    MediaMetadataRetriever mdr = new MediaMetadataRetriever();
                    mdr.setDataSource(getContext(), data.getData());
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
                    Log.w("vk", "Error getting video duration!", x);
                }
                VideoFile vf = new VideoFile();
                vf.urlExternal = data.getData().toString();
                vf.duration = duration;
                vf.title = "file".equals(data.getData().getScheme()) ? data.getData().getLastPathSegment() : Uri.parse("file://" + getRealPathFromURI(data.getData())).getLastPathSegment();
                final PendingVideoAttachment pva = new PendingVideoAttachment(vf);
                pva.vid = Upload.getNewID();
                if (!vertical) {
                    this.attEditor.add(pva);
                } else {
                    setAttEditorVisible(false);
                    new VKAlertDialog.Builder(getContext()).setTitle(R.string.confirm).setMessage(R.string.vertical_videos_are_bad).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.ui.WriteBar.7
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog, int which) {
                            WriteBar.this.setAttEditorVisible(true);
                            WriteBar.this.attEditor.add(pva);
                        }
                    }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
                }
            }
        }
    }

    private static String getRealPathFromURI(Uri contentUri) {
        if ("file".equals(contentUri.getScheme())) {
            return contentUri.getPath();
        }
        String[] proj = {"_data"};
        Cursor cursor = VKApplication.context.getContentResolver().query(contentUri, proj, null, null, null);
        int column_index = cursor.getColumnIndexOrThrow("_data");
        cursor.moveToFirst();
        String string = cursor.getString(column_index);
        cursor.close();
        return string;
    }

    public void addFwdMessages(List<Message> msgs) {
        ArrayList<Attachment> atts = this.attEditor.getAll();
        int i = 0;
        boolean found = false;
        Iterator<Attachment> it2 = atts.iterator();
        while (true) {
            if (!it2.hasNext()) {
                break;
            }
            Attachment a = it2.next();
            if (a instanceof FwdMessagesAttachment) {
                found = true;
                break;
            }
            i++;
        }
        setAttEditorVisible(true);
        this.attEditor.add(new FwdMessagesAttachment(msgs));
        if (found) {
            this.attEditor.removeWithoutCallback(i);
        }
    }

    public void waitForUploads(Runnable onDone, Runnable onFailed) {
        if (this.attEditor.isUploading()) {
            this.onUplDone = onDone;
            this.onUplFail = onFailed;
        } else {
            onDone.run();
        }
    }

    private static final class MenuItem {
        public final int icon;
        public final int id;
        public final String title;

        private MenuItem(int id, int icon, String title) {
            this.id = id;
            this.icon = icon;
            this.title = title;
        }
    }
}

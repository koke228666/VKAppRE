package com.vkontakte.android;

import android.app.Activity;
import android.app.PendingIntent;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Bundle;
import android.os.Parcelable;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import com.google.android.gms.common.Scopes;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.api.PhotoAlbum;
import com.vkontakte.android.api.VideoFile;
import com.vkontakte.android.ui.PendingPhotoAttachment;
import com.vkontakte.android.upload.AlbumPhotoUploadTask;
import com.vkontakte.android.upload.AudioUploadTask;
import com.vkontakte.android.upload.BatchUploadTask;
import com.vkontakte.android.upload.DocumentUploadTask;
import com.vkontakte.android.upload.Upload;
import com.vkontakte.android.upload.UploadTask;
import com.vkontakte.android.upload.UploadUtils;
import com.vkontakte.android.upload.VideoUploadTask;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class SendActivity extends Activity {
    private static final int FILTER_RESULT = 101;
    private static final int MESSAGE_RESULT = 102;
    private static final int PHOTO_ALBUM_RESULT = 103;
    private static final int TYPE_AUDIO = 3;
    private static final int TYPE_FILE = 4;
    private static final int TYPE_IMAGE = 1;
    private static final int TYPE_TEXT = 0;
    private static final int TYPE_VIDEO = 2;
    private List<Attachment> messageAttachments;
    private String messageText;
    boolean needFinish = true;
    private UserProfile recipient;
    private static final String[] imageExtensions = {"jpg", "jpeg", "png", "gif"};
    private static final String[] audioExtensions = {"mp3"};
    private static final String[] videoExtensions = {"avi", "mp4", "3gp", "mpeg", "mov", "flv", "wmv"};
    private static final String[] docExtensions = {"doc", "docx", "xls", "xlsx", "ppt", "pptx", "rtf", "pdf", "png", "jpg", "gif", "psd", "mp3", "djvu", "fb2", "ps"};

    @Override // android.app.Activity
    public void onCreate(Bundle b) {
        overridePendingTransition(0, 0);
        super.onCreate(b);
        if (Global.uid == 0) {
            startActivityForResult(new Intent(this, (Class<?>) AuthActivity.class), 100);
        } else {
            processIntent();
        }
    }

    private void processIntent() {
        Intent intent = getIntent();
        if (intent.hasExtra("android.intent.extra.STREAM")) {
            Uri stream = null;
            if ("android.intent.action.SEND".equals(intent.getAction()) && (stream = (Uri) intent.getParcelableExtra("android.intent.extra.STREAM")) == null) {
                Log.e("vk", "Stream URI is null, nothing to share, closing.");
                finish();
                return;
            }
            if (intent.getType() != null) {
                String ctype = intent.getType();
                Log.i("vk", "Send Type=" + ctype);
                if (ctype != null) {
                    if (ctype.startsWith("image/")) {
                        sendPhoto();
                        this.needFinish = false;
                    } else if (ctype.equals("audio/mpeg")) {
                        Log.i("vk", "Sending as an audio file");
                        sendAudio();
                    } else if (ctype.startsWith("video/")) {
                        Log.i("vk", "Sending as a video");
                        this.needFinish = false;
                        sendVideo();
                    } else {
                        this.needFinish = false;
                        sendDocsDialog();
                    }
                }
            } else if (stream != null && "content".equals(stream.getScheme())) {
                String ctype2 = getContentResolver().getType(stream);
                Log.i("vk", "Send Type=" + ctype2);
                if (ctype2 != null) {
                    if (ctype2.startsWith("image/")) {
                        sendPhoto();
                        this.needFinish = false;
                    } else if (ctype2.equals("audio/mpeg")) {
                        Log.i("vk", "Sending as an audio file");
                        sendAudio();
                    } else if (ctype2.startsWith("video/")) {
                        Log.i("vk", "Sending as a video");
                        this.needFinish = false;
                        sendVideo();
                    } else {
                        this.needFinish = false;
                        sendDocsDialog();
                    }
                }
            } else if (stream != null && ("file".equals(stream.getScheme()) || stream.getScheme() == null)) {
                String filename = stream.getLastPathSegment();
                if (filename != null) {
                    String[] fparts = filename.split("\\.");
                    String ext = fparts[fparts.length - 1].toLowerCase();
                    if (isInArray(ext, imageExtensions)) {
                        sendPhoto();
                        this.needFinish = false;
                    } else if (isInArray(ext, audioExtensions)) {
                        sendAudio();
                    } else if (isInArray(ext, videoExtensions)) {
                        this.needFinish = false;
                        sendVideo();
                    } else {
                        sendDocsDialog();
                    }
                } else {
                    return;
                }
            } else {
                Log.e("vk", "URI " + stream + " has an unsupported scheme");
                notSupported();
            }
        } else if (intent.hasExtra("android.intent.extra.TEXT")) {
            final String text = intent.getStringExtra("android.intent.extra.TEXT");
            final String subject = intent.getStringExtra("android.intent.extra.SUBJECT");
            this.needFinish = false;
            final boolean isLink = LinkParser.isLink(text);
            new VKAlertDialog.Builder(this).setTitle(isLink ? R.string.sys_share_link : R.string.sys_share_text).setItems(new String[]{getString(R.string.share_to_wall), getString(R.string.share_to_message)}, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.SendActivity.2
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    switch (which) {
                        case 0:
                            SendActivity.this.openNewPost(isLink ? subject != null ? subject : "" : text, isLink ? Arrays.asList(new LinkAttachment(text, "", "")) : null);
                            break;
                        case 1:
                            SendActivity.this.openNewMessage(text, null);
                            break;
                    }
                }
            }).setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vkontakte.android.SendActivity.1
                @Override // android.content.DialogInterface.OnCancelListener
                public void onCancel(DialogInterface dialog) {
                    SendActivity.this.finish();
                }
            }).show();
        } else {
            notSupported();
        }
        if (this.needFinish) {
            finish();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openNewPost(String text, List<? extends Attachment> attachments) {
        Intent nIntent = new Intent(this, (Class<?>) NewPostActivity.class);
        nIntent.setAction("android.intent.action.SEND");
        nIntent.putExtra("text", text);
        if (attachments != null) {
            nIntent.putExtra("attachments", (Parcelable[]) attachments.toArray(new Attachment[0]));
        }
        startActivity(nIntent);
        finish();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openNewMessage(String text, List<Attachment> attachments) {
        if (this.recipient == null) {
            this.messageText = text;
            this.messageAttachments = attachments;
            Intent intent = new Intent(this, (Class<?>) ForwardMessageActivity.class);
            intent.putExtra("title", getString(R.string.select_recipient));
            startActivityForResult(intent, 102);
            return;
        }
        Bundle args = new Bundle();
        args.putString("text", text);
        if (attachments != null) {
            args.putParcelableArray("attachments", (Parcelable[]) attachments.toArray(new Attachment[0]));
        }
        args.putInt("id", this.recipient.uid);
        args.putString("title", this.recipient.fullName);
        args.putString("photo", this.recipient.photo);
        Navigate.to("ChatFragment", args, this);
    }

    private void sendPhoto() {
        ArrayList<String> options = new ArrayList<>();
        options.add(getString(R.string.share_to_album));
        options.add(getString(R.string.share_to_docs));
        if ("android.intent.action.SEND".equals(getIntent().getAction()) || ("android.intent.action.SEND_MULTIPLE".equals(getIntent().getAction()) && getIntent().getStringArrayListExtra("android.intent.extra.STREAM").size() <= 10)) {
            options.add(getString(R.string.share_to_wall));
            options.add(getString(R.string.share_to_message));
        }
        final ArrayList<Uri> uris = new ArrayList<>();
        if ("android.intent.action.SEND".equals(getIntent().getAction())) {
            uris.add((Uri) getIntent().getParcelableExtra("android.intent.extra.STREAM"));
        }
        if ("android.intent.action.SEND_MULTIPLE".equals(getIntent().getAction())) {
            ArrayList<Parcelable> list = getIntent().getParcelableArrayListExtra("android.intent.extra.STREAM");
            for (Parcelable u : list) {
                uris.add((Uri) u);
            }
        }
        final String text = getIntent().getStringExtra("android.intent.extra.TEXT");
        new VKAlertDialog.Builder(this).setTitle(uris.size() > 1 ? R.string.sys_share_image_multiple : R.string.sys_share_image).setItems((CharSequence[]) options.toArray(new String[0]), new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.SendActivity.4
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                switch (which) {
                    case 0:
                        Bundle args = new Bundle();
                        args.putBoolean("select", true);
                        args.putBoolean("select_album", true);
                        Intent intent = new Intent(SendActivity.this, (Class<?>) FragmentWrapperActivity.class);
                        intent.putExtra("class", "PhotoAlbumsFragment");
                        intent.putExtra("args", args);
                        SendActivity.this.startActivityForResult(intent, 103);
                        break;
                    case 1:
                        SendActivity.this.sendDocs();
                        break;
                    case 2:
                        ArrayList<Attachment> atts = new ArrayList<>();
                        for (Uri uri : uris) {
                            atts.add(new PendingPhotoAttachment(uri.toString()));
                        }
                        SendActivity.this.openNewPost(text, atts);
                        break;
                    case 3:
                        ArrayList<Attachment> atts2 = new ArrayList<>();
                        for (Uri uri2 : uris) {
                            atts2.add(new PendingPhotoAttachment(uri2.toString()));
                        }
                        SendActivity.this.openNewMessage(text, atts2);
                        break;
                }
            }
        }).setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vkontakte.android.SendActivity.3
            @Override // android.content.DialogInterface.OnCancelListener
            public void onCancel(DialogInterface dialog) {
                SendActivity.this.finish();
            }
        }).show();
    }

    private void sendAudio() {
        AudioUploadTask task = new AudioUploadTask(this, getIntent().getParcelableExtra("android.intent.extra.STREAM").toString());
        task.setDoneNotification(getString(R.string.audio_upload_ok), getString(R.string.audio_upload_ok_long), PendingIntent.getActivity(this, 0, new Intent("android.intent.action.VIEW", Uri.parse("vkontakte://openvk.xyz/audio")), 0));
        Upload.start(this, task);
    }

    private void sendVideo() {
        boolean vertical = false;
        int _duration = 0;
        try {
            MediaMetadataRetriever mdr = new MediaMetadataRetriever();
            mdr.setDataSource(this, (Uri) getIntent().getParcelableExtra("android.intent.extra.STREAM"));
            String sWidth = mdr.extractMetadata(18);
            String sHeight = mdr.extractMetadata(19);
            String sOrient = mdr.extractMetadata(24);
            _duration = Integer.parseInt(mdr.extractMetadata(9)) / 1000;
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
        final int duration = _duration;
        if (!vertical) {
            showVideoOptions(duration);
        } else {
            new VKAlertDialog.Builder(this).setTitle(R.string.confirm).setMessage(R.string.vertical_videos_are_bad).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.SendActivity.7
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    SendActivity.this.showVideoOptions(duration);
                }
            }).setNegativeButton(R.string.no, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.SendActivity.6
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    SendActivity.this.finish();
                }
            }).setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vkontakte.android.SendActivity.5
                @Override // android.content.DialogInterface.OnCancelListener
                public void onCancel(DialogInterface dialog) {
                    SendActivity.this.finish();
                }
            }).show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendDocs() {
        ArrayList<Uri> uris = new ArrayList<>();
        if ("android.intent.action.SEND".equals(getIntent().getAction())) {
            uris.add((Uri) getIntent().getParcelableExtra("android.intent.extra.STREAM"));
        }
        if ("android.intent.action.SEND_MULTIPLE".equals(getIntent().getAction())) {
            ArrayList<Parcelable> list = getIntent().getParcelableArrayListExtra("android.intent.extra.STREAM");
            for (Parcelable u : list) {
                uris.add((Uri) u);
            }
        }
        ArrayList<UploadTask> tasks = new ArrayList<>();
        for (Uri uri : uris) {
            DocumentUploadTask task = new DocumentUploadTask(this, uri.toString(), Global.uid, false);
            tasks.add(task);
        }
        BatchUploadTask batch = new BatchUploadTask(this, tasks, getString(tasks.size() > 1 ? R.string.uploading_document_multiple : R.string.uploading_document), getString(tasks.size() > 1 ? R.string.doc_upload_ok_multiple : R.string.doc_upload_ok), getString(tasks.size() > 1 ? R.string.doc_upload_ok_multiple_long : R.string.doc_upload_ok_long), PendingIntent.getActivity(this, 0, new Intent("android.intent.action.VIEW", Uri.parse("vkontakte://openvk.xyz/docs" + Global.uid)), 0));
        Upload.start(this, batch);
        finish();
    }

    private void sendDocsDialog() {
        new VKAlertDialog.Builder(this).setTitle(R.string.sys_share_file).setItems(new String[]{getString(R.string.share_to_docs), getString(R.string.share_to_message)}, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.SendActivity.9
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                switch (which) {
                    case 0:
                        SendActivity.this.sendDocs();
                        break;
                    case 1:
                        Uri uri = (Uri) SendActivity.this.getIntent().getParcelableExtra("android.intent.extra.STREAM");
                        String realPath = UploadUtils.getRealPathFromURI(uri);
                        SendActivity.this.openNewMessage(SendActivity.this.getIntent().getStringExtra("android.intent.extra.TEXT"), Arrays.asList(new PendingDocumentAttachment(uri.getLastPathSegment(), uri.toString(), (int) new File(realPath).length(), realPath, 0, Upload.getNewID())));
                        break;
                }
            }
        }).setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vkontakte.android.SendActivity.8
            @Override // android.content.DialogInterface.OnCancelListener
            public void onCancel(DialogInterface dialog) {
                SendActivity.this.finish();
            }
        }).show();
    }

    @Override // android.app.Activity
    public void onActivityResult(int reqCode, int resCode, Intent data) {
        if (reqCode == 101 && resCode == -1) {
            Intent nIntent = new Intent(this, (Class<?>) NewPostActivity.class);
            nIntent.setAction("android.intent.action.SEND");
            nIntent.putExtra("photoURI", Uri.parse(data.getStringArrayListExtra("images").get(0)));
            if (getIntent().hasExtra("android.intent.extra.TEXT")) {
                nIntent.putExtra("text", getIntent().getStringExtra("android.intent.extra.TEXT"));
            }
            startActivity(nIntent);
        }
        if (reqCode == 100 && resCode == -1) {
            processIntent();
            return;
        }
        if (reqCode == 102 && resCode == -1) {
            this.recipient = (UserProfile) data.getParcelableExtra(Scopes.PROFILE);
            openNewMessage(this.messageText, this.messageAttachments);
        }
        if (reqCode == 103 && resCode == -1) {
            ArrayList<Uri> uris = new ArrayList<>();
            if ("android.intent.action.SEND".equals(getIntent().getAction())) {
                uris.add((Uri) getIntent().getParcelableExtra("android.intent.extra.STREAM"));
            }
            if ("android.intent.action.SEND_MULTIPLE".equals(getIntent().getAction())) {
                ArrayList<Parcelable> list = getIntent().getParcelableArrayListExtra("android.intent.extra.STREAM");
                for (Parcelable u : list) {
                    uris.add((Uri) u);
                }
            }
            PhotoAlbum album = (PhotoAlbum) data.getParcelableExtra("album");
            ArrayList<UploadTask> tasks = new ArrayList<>();
            for (Uri file : uris) {
                tasks.add(new AlbumPhotoUploadTask(this, file.toString(), album.id, album.oid, "", false));
            }
            PendingIntent pIntent = PendingIntent.getActivity(this, 0, new Intent("android.intent.action.VIEW", Uri.parse("vkontakte://openvk.xyz/album" + album.oid + "_" + album.id)), 0);
            Upload.start(this, new BatchUploadTask(this, tasks, getString(R.string.uploading_photo), getString(R.string.photos_upload_ok), getString(R.string.photos_upload_ok_long), pIntent));
            finish();
        }
        finish();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showVideoOptions(final int duration) {
        if (getIntent().hasExtra("owner_id")) {
            showVideoDialog();
        } else {
            new VKAlertDialog.Builder(this).setTitle(R.string.sys_share_video).setItems(new String[]{getString(R.string.share_to_videos), getString(R.string.share_to_message)}, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.SendActivity.11
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    switch (which) {
                        case 0:
                            SendActivity.this.showVideoDialog();
                            break;
                        case 1:
                            Uri uri = (Uri) SendActivity.this.getIntent().getParcelableExtra("android.intent.extra.STREAM");
                            VideoFile vf = new VideoFile();
                            vf.urlExternal = uri.toString();
                            vf.duration = duration;
                            vf.title = UploadUtils.getRealFileName(uri);
                            PendingVideoAttachment pva = new PendingVideoAttachment(vf);
                            pva.vid = Upload.getNewID();
                            SendActivity.this.openNewMessage(SendActivity.this.getIntent().getStringExtra("android.intent.extra.TEXT"), Arrays.asList(pva));
                            break;
                    }
                }
            }).setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vkontakte.android.SendActivity.10
                @Override // android.content.DialogInterface.OnCancelListener
                public void onCancel(DialogInterface dialog) {
                    SendActivity.this.finish();
                }
            }).show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showVideoDialog() {
        LinearLayout ll = new LinearLayout(this);
        int padding = (int) (7.0f * Global.displayDensity);
        ll.setPadding(padding, padding, padding, padding);
        ll.setOrientation(1);
        final EditText titleEdit = new EditText(this);
        titleEdit.setHint(R.string.share_video_name);
        ll.addView(titleEdit);
        try {
            titleEdit.setText(getTitleFromURI((Uri) getIntent().getParcelableExtra("android.intent.extra.STREAM")));
        } catch (Exception e) {
        }
        final EditText descrEdit = new EditText(this);
        descrEdit.setHint(R.string.share_video_description);
        ll.addView(descrEdit);
        new VKAlertDialog.Builder(this).setTitle(R.string.share_video_title).setView(ll).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.SendActivity.14
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                int ownerID = SendActivity.this.getIntent().getIntExtra("owner_id", Global.uid);
                PendingIntent intent = PendingIntent.getActivity(SendActivity.this, 0, new Intent("android.intent.action.VIEW", Uri.parse("vkontakte://openvk.xyz/videos" + ownerID)), 0);
                VideoUploadTask task = new VideoUploadTask(SendActivity.this, SendActivity.this.getIntent().getParcelableExtra("android.intent.extra.STREAM").toString(), titleEdit.getText().toString(), descrEdit.getText().toString(), false, ownerID, true);
                task.setDoneNotification(SendActivity.this.getString(R.string.video_upload_ok), SendActivity.this.getString(R.string.video_upload_ok_long), intent);
                Upload.start(SendActivity.this, task);
                SendActivity.this.finish();
            }
        }).setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.SendActivity.13
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                SendActivity.this.finish();
            }
        }).setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vkontakte.android.SendActivity.12
            @Override // android.content.DialogInterface.OnCancelListener
            public void onCancel(DialogInterface dialog) {
                SendActivity.this.finish();
            }
        }).show();
    }

    private void showOptionsList(int contentType) {
    }

    private String getTitleFromURI(Uri contentUri) {
        String[] proj = {"title"};
        Cursor cursor = managedQuery(contentUri, proj, null, null, null);
        int column_index = cursor.getColumnIndexOrThrow("title");
        cursor.moveToFirst();
        return cursor.getString(column_index);
    }

    private boolean isInArray(String what, String[] array) {
        for (String s : array) {
            if (s.equals(what)) {
                return true;
            }
        }
        return false;
    }

    private void notSupported() {
        Toast.makeText(this, R.string.share_unsupported, 0).show();
    }
}

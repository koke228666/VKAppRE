package com.vkontakte.android.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.LayoutTransition;
import android.animation.ObjectAnimator;
import android.animation.TimeInterpolator;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.media.ExifInterface;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Build;
import android.os.ParcelFileDescriptor;
import android.os.Parcelable;
import android.provider.MediaStore;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.animation.OvershootInterpolator;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.vkontakte.android.AlbumAttachment;
import com.vkontakte.android.Attachment;
import com.vkontakte.android.AudioAttachment;
import com.vkontakte.android.DocumentAttachment;
import com.vkontakte.android.FwdMessagesAttachment;
import com.vkontakte.android.GeoAttachment;
import com.vkontakte.android.Global;
import com.vkontakte.android.ImageCache;
import com.vkontakte.android.LinkAttachment;
import com.vkontakte.android.Log;
import com.vkontakte.android.NewsEntry;
import com.vkontakte.android.PendingDocumentAttachment;
import com.vkontakte.android.PendingVideoAttachment;
import com.vkontakte.android.PhotoAttachment;
import com.vkontakte.android.PollAttachment;
import com.vkontakte.android.PollEditorActivity;
import com.vkontakte.android.PostAttachment;
import com.vkontakte.android.R;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.VideoAttachment;
import com.vkontakte.android.ViewUtils;
import com.vkontakte.android.api.APIController;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.VideoFile;
import com.vkontakte.android.photopicker.model.ImageEntry;
import com.vkontakte.android.upload.DocumentUploadTask;
import com.vkontakte.android.upload.MessagesPhotoUploadTask;
import com.vkontakte.android.upload.Upload;
import com.vkontakte.android.upload.UploadTask;
import com.vkontakte.android.upload.VideoUploadTask;
import com.vkontakte.android.upload.WallPhotoUploadTask;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: loaded from: classes.dex */
public class AttachmentsEditorView extends HorizontalScrollView {
    private ArrayList<Attachment> attachments;
    private Callback callback;
    private LinearLayout content;
    private int dragPos;
    private float dragStartX;
    private float dragStartY;
    private View dragView;
    private long initTime;
    public boolean isWallPhoto;
    private float lastTouchX;
    private float lastTouchY;
    private BroadcastReceiver receiver;
    private View.OnClickListener removeClickListener;
    private View.OnClickListener retryClickListener;
    private Runnable scrollRunner;
    public int uploadOwnerId;

    public interface Callback {
        void onAllUploadsDone();

        void onAttachmentRemoved(Attachment attachment);

        void onUploadFailed();
    }

    public AttachmentsEditorView(Context context) {
        super(context);
        this.attachments = new ArrayList<>();
        this.removeClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Attachment a = (Attachment) ((View) v.getParent()).getTag();
                AttachmentsEditorView.this.remove(a);
            }
        };
        this.retryClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                View aview = (View) v.getParent();
                Object t = aview.getTag();
                if (t instanceof PendingPhotoAttachment) {
                    PendingPhotoAttachment a = (PendingPhotoAttachment) aview.getTag();
                    Log.i("vk", "RETRY CLICK " + a);
                    ViewUtils.setVisibilityAnimated(aview.findViewById(R.id.attach_progress), 0);
                    ViewUtils.setVisibilityAnimated(aview.findViewById(R.id.attach_error), 8);
                    ((ProgressBar) aview.findViewById(R.id.attach_progress)).setProgress(0);
                    a.id = Upload.getNewID();
                    AttachmentsEditorView.this.uploadPhoto(a);
                }
                if (t instanceof PendingDocumentAttachment) {
                    PendingDocumentAttachment a2 = (PendingDocumentAttachment) aview.getTag();
                    Log.i("vk", "RETRY CLICK " + a2);
                    ViewUtils.setVisibilityAnimated(aview.findViewById(R.id.attach_progress), 0);
                    ViewUtils.setVisibilityAnimated(aview.findViewById(R.id.attach_error), 8);
                    ((ProgressBar) aview.findViewById(R.id.attach_progress)).setProgress(0);
                    a2.did = Upload.getNewID();
                    AttachmentsEditorView.this.uploadDocument(a2);
                }
                if (t instanceof PendingVideoAttachment) {
                    PendingVideoAttachment a3 = (PendingVideoAttachment) aview.getTag();
                    Log.i("vk", "RETRY CLICK " + a3);
                    ViewUtils.setVisibilityAnimated(aview.findViewById(R.id.attach_progress), 0);
                    ViewUtils.setVisibilityAnimated(aview.findViewById(R.id.attach_error), 8);
                    ((ProgressBar) aview.findViewById(R.id.attach_progress)).setProgress(0);
                    a3.vid = Upload.getNewID();
                    AttachmentsEditorView.this.uploadVideo(a3);
                }
            }
        };
        this.receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.3
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                if (APIController.API_DEBUG) {
                    Log.i("vk", "upload state " + intent.getAction() + ", id=" + intent.getIntExtra("id", -1));
                }
                if (Upload.ACTION_UPLOAD_PROGRESS.equals(intent.getAction())) {
                    int id = intent.getIntExtra("id", 0);
                    int i = 0;
                    Iterator it2 = AttachmentsEditorView.this.attachments.iterator();
                    while (true) {
                        if (!it2.hasNext()) {
                            break;
                        }
                        Attachment att = (Attachment) it2.next();
                        if (((att instanceof PendingPhotoAttachment) && ((PendingPhotoAttachment) att).id == id) || (((att instanceof PendingDocumentAttachment) && ((PendingDocumentAttachment) att).did == id) || ((att instanceof PendingVideoAttachment) && ((PendingVideoAttachment) att).vid == id))) {
                            View v = AttachmentsEditorView.this.findViewWithTag(att);
                            if (v == null) {
                                v = AttachmentsEditorView.this.content.getChildAt(i);
                            }
                            if (v == null) {
                                i++;
                            } else if (v.findViewById(R.id.attach_progress) != null) {
                                ((ProgressBar) v.findViewById(R.id.attach_progress)).setProgress(intent.getIntExtra("done", 0));
                                ((ProgressBar) v.findViewById(R.id.attach_progress)).setMax(intent.getIntExtra("total", 0));
                                if (APIController.API_DEBUG) {
                                    Log.i("vk", "Upload " + id + " progress: " + intent.getIntExtra("done", 0) + "/" + intent.getIntExtra("total", 0));
                                }
                            }
                        } else {
                            i++;
                        }
                    }
                }
                if (Upload.ACTION_UPLOAD_DONE.equals(intent.getAction())) {
                    int id2 = intent.getIntExtra("id", 0);
                    int i2 = 0;
                    Iterator it3 = AttachmentsEditorView.this.attachments.iterator();
                    while (true) {
                        if (!it3.hasNext()) {
                            break;
                        }
                        Attachment att2 = (Attachment) it3.next();
                        if (((att2 instanceof PendingPhotoAttachment) && ((PendingPhotoAttachment) att2).id == id2) || (((att2 instanceof PendingDocumentAttachment) && ((PendingDocumentAttachment) att2).did == id2) || ((att2 instanceof PendingVideoAttachment) && ((PendingVideoAttachment) att2).vid == id2))) {
                            View v2 = AttachmentsEditorView.this.findViewWithTag(att2);
                            if (v2 == null) {
                                v2 = AttachmentsEditorView.this.content.getChildAt(i2);
                            }
                            if (v2 == null) {
                                i2++;
                            } else if (v2.findViewById(R.id.attach_progress) != null) {
                                Drawable pd = ((ProgressBar) v2.findViewById(R.id.attach_progress)).getProgressDrawable();
                                if (pd instanceof CircularProgressDrawable) {
                                    ((CircularProgressDrawable) pd).playDoneAnimation();
                                    final View vv = v2;
                                    AttachmentsEditorView.this.postDelayed(new Runnable() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.3.1
                                        @Override // java.lang.Runnable
                                        public void run() {
                                            ViewUtils.setVisibilityAnimated(vv.findViewById(R.id.attach_progress), 8);
                                        }
                                    }, 650L);
                                } else {
                                    ViewUtils.setVisibilityAnimated(v2.findViewById(R.id.attach_progress), 8);
                                }
                                Parcelable o = intent.getParcelableExtra("result");
                                Attachment na = null;
                                if (o instanceof Attachment) {
                                    na = (Attachment) o;
                                } else if (o instanceof VideoFile) {
                                    na = new VideoAttachment((VideoFile) o);
                                }
                                v2.setTag(na);
                                AttachmentsEditorView.this.attachments.set(i2, na);
                                if (APIController.API_DEBUG) {
                                    Log.i("vk", "Upload " + id2 + " done: " + intent.getParcelableExtra("result"));
                                }
                            }
                        } else {
                            i2++;
                        }
                    }
                    if (!AttachmentsEditorView.this.isUploading() && AttachmentsEditorView.this.callback != null) {
                        AttachmentsEditorView.this.callback.onAllUploadsDone();
                    }
                }
                if (Upload.ACTION_UPLOAD_FAILED.equals(intent.getAction())) {
                    int id3 = intent.getIntExtra("id", 0);
                    int i3 = 0;
                    for (Attachment att3 : AttachmentsEditorView.this.attachments) {
                        if (((att3 instanceof PendingPhotoAttachment) && ((PendingPhotoAttachment) att3).id == id3) || (((att3 instanceof PendingDocumentAttachment) && ((PendingDocumentAttachment) att3).did == id3) || ((att3 instanceof PendingVideoAttachment) && ((PendingVideoAttachment) att3).vid == id3))) {
                            if (AttachmentsEditorView.this.callback != null) {
                                AttachmentsEditorView.this.callback.onUploadFailed();
                            }
                            View v3 = AttachmentsEditorView.this.findViewWithTag(att3);
                            if (v3 == null) {
                                v3 = AttachmentsEditorView.this.content.getChildAt(i3);
                            }
                            if (v3 != null && v3.findViewById(R.id.attach_progress) != null) {
                                ViewUtils.setVisibilityAnimated(v3.findViewById(R.id.attach_progress), 8);
                                ViewUtils.setVisibilityAnimated(v3.findViewById(R.id.attach_error), 0);
                                return;
                            }
                        } else {
                            i3++;
                        }
                    }
                }
            }
        };
        this.uploadOwnerId = 0;
        this.isWallPhoto = false;
        this.initTime = System.currentTimeMillis();
        init();
    }

    public AttachmentsEditorView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.attachments = new ArrayList<>();
        this.removeClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Attachment a = (Attachment) ((View) v.getParent()).getTag();
                AttachmentsEditorView.this.remove(a);
            }
        };
        this.retryClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                View aview = (View) v.getParent();
                Object t = aview.getTag();
                if (t instanceof PendingPhotoAttachment) {
                    PendingPhotoAttachment a = (PendingPhotoAttachment) aview.getTag();
                    Log.i("vk", "RETRY CLICK " + a);
                    ViewUtils.setVisibilityAnimated(aview.findViewById(R.id.attach_progress), 0);
                    ViewUtils.setVisibilityAnimated(aview.findViewById(R.id.attach_error), 8);
                    ((ProgressBar) aview.findViewById(R.id.attach_progress)).setProgress(0);
                    a.id = Upload.getNewID();
                    AttachmentsEditorView.this.uploadPhoto(a);
                }
                if (t instanceof PendingDocumentAttachment) {
                    PendingDocumentAttachment a2 = (PendingDocumentAttachment) aview.getTag();
                    Log.i("vk", "RETRY CLICK " + a2);
                    ViewUtils.setVisibilityAnimated(aview.findViewById(R.id.attach_progress), 0);
                    ViewUtils.setVisibilityAnimated(aview.findViewById(R.id.attach_error), 8);
                    ((ProgressBar) aview.findViewById(R.id.attach_progress)).setProgress(0);
                    a2.did = Upload.getNewID();
                    AttachmentsEditorView.this.uploadDocument(a2);
                }
                if (t instanceof PendingVideoAttachment) {
                    PendingVideoAttachment a3 = (PendingVideoAttachment) aview.getTag();
                    Log.i("vk", "RETRY CLICK " + a3);
                    ViewUtils.setVisibilityAnimated(aview.findViewById(R.id.attach_progress), 0);
                    ViewUtils.setVisibilityAnimated(aview.findViewById(R.id.attach_error), 8);
                    ((ProgressBar) aview.findViewById(R.id.attach_progress)).setProgress(0);
                    a3.vid = Upload.getNewID();
                    AttachmentsEditorView.this.uploadVideo(a3);
                }
            }
        };
        this.receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.3
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                if (APIController.API_DEBUG) {
                    Log.i("vk", "upload state " + intent.getAction() + ", id=" + intent.getIntExtra("id", -1));
                }
                if (Upload.ACTION_UPLOAD_PROGRESS.equals(intent.getAction())) {
                    int id = intent.getIntExtra("id", 0);
                    int i = 0;
                    Iterator it2 = AttachmentsEditorView.this.attachments.iterator();
                    while (true) {
                        if (!it2.hasNext()) {
                            break;
                        }
                        Attachment att = (Attachment) it2.next();
                        if (((att instanceof PendingPhotoAttachment) && ((PendingPhotoAttachment) att).id == id) || (((att instanceof PendingDocumentAttachment) && ((PendingDocumentAttachment) att).did == id) || ((att instanceof PendingVideoAttachment) && ((PendingVideoAttachment) att).vid == id))) {
                            View v = AttachmentsEditorView.this.findViewWithTag(att);
                            if (v == null) {
                                v = AttachmentsEditorView.this.content.getChildAt(i);
                            }
                            if (v == null) {
                                i++;
                            } else if (v.findViewById(R.id.attach_progress) != null) {
                                ((ProgressBar) v.findViewById(R.id.attach_progress)).setProgress(intent.getIntExtra("done", 0));
                                ((ProgressBar) v.findViewById(R.id.attach_progress)).setMax(intent.getIntExtra("total", 0));
                                if (APIController.API_DEBUG) {
                                    Log.i("vk", "Upload " + id + " progress: " + intent.getIntExtra("done", 0) + "/" + intent.getIntExtra("total", 0));
                                }
                            }
                        } else {
                            i++;
                        }
                    }
                }
                if (Upload.ACTION_UPLOAD_DONE.equals(intent.getAction())) {
                    int id2 = intent.getIntExtra("id", 0);
                    int i2 = 0;
                    Iterator it3 = AttachmentsEditorView.this.attachments.iterator();
                    while (true) {
                        if (!it3.hasNext()) {
                            break;
                        }
                        Attachment att2 = (Attachment) it3.next();
                        if (((att2 instanceof PendingPhotoAttachment) && ((PendingPhotoAttachment) att2).id == id2) || (((att2 instanceof PendingDocumentAttachment) && ((PendingDocumentAttachment) att2).did == id2) || ((att2 instanceof PendingVideoAttachment) && ((PendingVideoAttachment) att2).vid == id2))) {
                            View v2 = AttachmentsEditorView.this.findViewWithTag(att2);
                            if (v2 == null) {
                                v2 = AttachmentsEditorView.this.content.getChildAt(i2);
                            }
                            if (v2 == null) {
                                i2++;
                            } else if (v2.findViewById(R.id.attach_progress) != null) {
                                Drawable pd = ((ProgressBar) v2.findViewById(R.id.attach_progress)).getProgressDrawable();
                                if (pd instanceof CircularProgressDrawable) {
                                    ((CircularProgressDrawable) pd).playDoneAnimation();
                                    final View vv = v2;
                                    AttachmentsEditorView.this.postDelayed(new Runnable() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.3.1
                                        @Override // java.lang.Runnable
                                        public void run() {
                                            ViewUtils.setVisibilityAnimated(vv.findViewById(R.id.attach_progress), 8);
                                        }
                                    }, 650L);
                                } else {
                                    ViewUtils.setVisibilityAnimated(v2.findViewById(R.id.attach_progress), 8);
                                }
                                Parcelable o = intent.getParcelableExtra("result");
                                Attachment na = null;
                                if (o instanceof Attachment) {
                                    na = (Attachment) o;
                                } else if (o instanceof VideoFile) {
                                    na = new VideoAttachment((VideoFile) o);
                                }
                                v2.setTag(na);
                                AttachmentsEditorView.this.attachments.set(i2, na);
                                if (APIController.API_DEBUG) {
                                    Log.i("vk", "Upload " + id2 + " done: " + intent.getParcelableExtra("result"));
                                }
                            }
                        } else {
                            i2++;
                        }
                    }
                    if (!AttachmentsEditorView.this.isUploading() && AttachmentsEditorView.this.callback != null) {
                        AttachmentsEditorView.this.callback.onAllUploadsDone();
                    }
                }
                if (Upload.ACTION_UPLOAD_FAILED.equals(intent.getAction())) {
                    int id3 = intent.getIntExtra("id", 0);
                    int i3 = 0;
                    for (Attachment att3 : AttachmentsEditorView.this.attachments) {
                        if (((att3 instanceof PendingPhotoAttachment) && ((PendingPhotoAttachment) att3).id == id3) || (((att3 instanceof PendingDocumentAttachment) && ((PendingDocumentAttachment) att3).did == id3) || ((att3 instanceof PendingVideoAttachment) && ((PendingVideoAttachment) att3).vid == id3))) {
                            if (AttachmentsEditorView.this.callback != null) {
                                AttachmentsEditorView.this.callback.onUploadFailed();
                            }
                            View v3 = AttachmentsEditorView.this.findViewWithTag(att3);
                            if (v3 == null) {
                                v3 = AttachmentsEditorView.this.content.getChildAt(i3);
                            }
                            if (v3 != null && v3.findViewById(R.id.attach_progress) != null) {
                                ViewUtils.setVisibilityAnimated(v3.findViewById(R.id.attach_progress), 8);
                                ViewUtils.setVisibilityAnimated(v3.findViewById(R.id.attach_error), 0);
                                return;
                            }
                        } else {
                            i3++;
                        }
                    }
                }
            }
        };
        this.uploadOwnerId = 0;
        this.isWallPhoto = false;
        this.initTime = System.currentTimeMillis();
        init();
    }

    public AttachmentsEditorView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.attachments = new ArrayList<>();
        this.removeClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Attachment a = (Attachment) ((View) v.getParent()).getTag();
                AttachmentsEditorView.this.remove(a);
            }
        };
        this.retryClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                View aview = (View) v.getParent();
                Object t = aview.getTag();
                if (t instanceof PendingPhotoAttachment) {
                    PendingPhotoAttachment a = (PendingPhotoAttachment) aview.getTag();
                    Log.i("vk", "RETRY CLICK " + a);
                    ViewUtils.setVisibilityAnimated(aview.findViewById(R.id.attach_progress), 0);
                    ViewUtils.setVisibilityAnimated(aview.findViewById(R.id.attach_error), 8);
                    ((ProgressBar) aview.findViewById(R.id.attach_progress)).setProgress(0);
                    a.id = Upload.getNewID();
                    AttachmentsEditorView.this.uploadPhoto(a);
                }
                if (t instanceof PendingDocumentAttachment) {
                    PendingDocumentAttachment a2 = (PendingDocumentAttachment) aview.getTag();
                    Log.i("vk", "RETRY CLICK " + a2);
                    ViewUtils.setVisibilityAnimated(aview.findViewById(R.id.attach_progress), 0);
                    ViewUtils.setVisibilityAnimated(aview.findViewById(R.id.attach_error), 8);
                    ((ProgressBar) aview.findViewById(R.id.attach_progress)).setProgress(0);
                    a2.did = Upload.getNewID();
                    AttachmentsEditorView.this.uploadDocument(a2);
                }
                if (t instanceof PendingVideoAttachment) {
                    PendingVideoAttachment a3 = (PendingVideoAttachment) aview.getTag();
                    Log.i("vk", "RETRY CLICK " + a3);
                    ViewUtils.setVisibilityAnimated(aview.findViewById(R.id.attach_progress), 0);
                    ViewUtils.setVisibilityAnimated(aview.findViewById(R.id.attach_error), 8);
                    ((ProgressBar) aview.findViewById(R.id.attach_progress)).setProgress(0);
                    a3.vid = Upload.getNewID();
                    AttachmentsEditorView.this.uploadVideo(a3);
                }
            }
        };
        this.receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.3
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                if (APIController.API_DEBUG) {
                    Log.i("vk", "upload state " + intent.getAction() + ", id=" + intent.getIntExtra("id", -1));
                }
                if (Upload.ACTION_UPLOAD_PROGRESS.equals(intent.getAction())) {
                    int id = intent.getIntExtra("id", 0);
                    int i = 0;
                    Iterator it2 = AttachmentsEditorView.this.attachments.iterator();
                    while (true) {
                        if (!it2.hasNext()) {
                            break;
                        }
                        Attachment att = (Attachment) it2.next();
                        if (((att instanceof PendingPhotoAttachment) && ((PendingPhotoAttachment) att).id == id) || (((att instanceof PendingDocumentAttachment) && ((PendingDocumentAttachment) att).did == id) || ((att instanceof PendingVideoAttachment) && ((PendingVideoAttachment) att).vid == id))) {
                            View v = AttachmentsEditorView.this.findViewWithTag(att);
                            if (v == null) {
                                v = AttachmentsEditorView.this.content.getChildAt(i);
                            }
                            if (v == null) {
                                i++;
                            } else if (v.findViewById(R.id.attach_progress) != null) {
                                ((ProgressBar) v.findViewById(R.id.attach_progress)).setProgress(intent.getIntExtra("done", 0));
                                ((ProgressBar) v.findViewById(R.id.attach_progress)).setMax(intent.getIntExtra("total", 0));
                                if (APIController.API_DEBUG) {
                                    Log.i("vk", "Upload " + id + " progress: " + intent.getIntExtra("done", 0) + "/" + intent.getIntExtra("total", 0));
                                }
                            }
                        } else {
                            i++;
                        }
                    }
                }
                if (Upload.ACTION_UPLOAD_DONE.equals(intent.getAction())) {
                    int id2 = intent.getIntExtra("id", 0);
                    int i2 = 0;
                    Iterator it3 = AttachmentsEditorView.this.attachments.iterator();
                    while (true) {
                        if (!it3.hasNext()) {
                            break;
                        }
                        Attachment att2 = (Attachment) it3.next();
                        if (((att2 instanceof PendingPhotoAttachment) && ((PendingPhotoAttachment) att2).id == id2) || (((att2 instanceof PendingDocumentAttachment) && ((PendingDocumentAttachment) att2).did == id2) || ((att2 instanceof PendingVideoAttachment) && ((PendingVideoAttachment) att2).vid == id2))) {
                            View v2 = AttachmentsEditorView.this.findViewWithTag(att2);
                            if (v2 == null) {
                                v2 = AttachmentsEditorView.this.content.getChildAt(i2);
                            }
                            if (v2 == null) {
                                i2++;
                            } else if (v2.findViewById(R.id.attach_progress) != null) {
                                Drawable pd = ((ProgressBar) v2.findViewById(R.id.attach_progress)).getProgressDrawable();
                                if (pd instanceof CircularProgressDrawable) {
                                    ((CircularProgressDrawable) pd).playDoneAnimation();
                                    final View vv = v2;
                                    AttachmentsEditorView.this.postDelayed(new Runnable() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.3.1
                                        @Override // java.lang.Runnable
                                        public void run() {
                                            ViewUtils.setVisibilityAnimated(vv.findViewById(R.id.attach_progress), 8);
                                        }
                                    }, 650L);
                                } else {
                                    ViewUtils.setVisibilityAnimated(v2.findViewById(R.id.attach_progress), 8);
                                }
                                Parcelable o = intent.getParcelableExtra("result");
                                Attachment na = null;
                                if (o instanceof Attachment) {
                                    na = (Attachment) o;
                                } else if (o instanceof VideoFile) {
                                    na = new VideoAttachment((VideoFile) o);
                                }
                                v2.setTag(na);
                                AttachmentsEditorView.this.attachments.set(i2, na);
                                if (APIController.API_DEBUG) {
                                    Log.i("vk", "Upload " + id2 + " done: " + intent.getParcelableExtra("result"));
                                }
                            }
                        } else {
                            i2++;
                        }
                    }
                    if (!AttachmentsEditorView.this.isUploading() && AttachmentsEditorView.this.callback != null) {
                        AttachmentsEditorView.this.callback.onAllUploadsDone();
                    }
                }
                if (Upload.ACTION_UPLOAD_FAILED.equals(intent.getAction())) {
                    int id3 = intent.getIntExtra("id", 0);
                    int i3 = 0;
                    for (Attachment att3 : AttachmentsEditorView.this.attachments) {
                        if (((att3 instanceof PendingPhotoAttachment) && ((PendingPhotoAttachment) att3).id == id3) || (((att3 instanceof PendingDocumentAttachment) && ((PendingDocumentAttachment) att3).did == id3) || ((att3 instanceof PendingVideoAttachment) && ((PendingVideoAttachment) att3).vid == id3))) {
                            if (AttachmentsEditorView.this.callback != null) {
                                AttachmentsEditorView.this.callback.onUploadFailed();
                            }
                            View v3 = AttachmentsEditorView.this.findViewWithTag(att3);
                            if (v3 == null) {
                                v3 = AttachmentsEditorView.this.content.getChildAt(i3);
                            }
                            if (v3 != null && v3.findViewById(R.id.attach_progress) != null) {
                                ViewUtils.setVisibilityAnimated(v3.findViewById(R.id.attach_progress), 8);
                                ViewUtils.setVisibilityAnimated(v3.findViewById(R.id.attach_error), 0);
                                return;
                            }
                        } else {
                            i3++;
                        }
                    }
                }
            }
        };
        this.uploadOwnerId = 0;
        this.isWallPhoto = false;
        this.initTime = System.currentTimeMillis();
        init();
    }

    private void init() {
        this.content = new LinearLayout(getContext()) { // from class: com.vkontakte.android.ui.AttachmentsEditorView.4
            @Override // android.view.ViewGroup, android.view.View
            public void onAttachedToWindow() {
                setChildrenDrawingOrderEnabled(true);
            }

            @Override // android.view.ViewGroup
            protected int getChildDrawingOrder(int count, int i) {
                if (AttachmentsEditorView.this.dragView != null && i >= AttachmentsEditorView.this.dragPos) {
                    if (i == count - 1) {
                        return AttachmentsEditorView.this.dragPos;
                    }
                    return i + 1;
                }
                return i;
            }
        };
        this.content.setOrientation(0);
        this.content.setGravity(16);
        if (Build.VERSION.SDK_INT >= 14) {
            LayoutTransition trans = new LayoutTransition();
            this.content.setLayoutTransition(trans);
            resetTransitionAnims();
        }
        addView(this.content);
        setFillViewport(true);
        setHorizontalScrollBarEnabled(false);
    }

    private void resetTransitionAnims() {
        LayoutTransition trans = this.content.getLayoutTransition();
        trans.setAnimateParentHierarchy(false);
        AnimatorSet animAdding = new AnimatorSet();
        animAdding.playTogether(ObjectAnimator.ofFloat((Object) null, "scaleX", 0.1f, 1.0f), ObjectAnimator.ofFloat((Object) null, "scaleY", 0.1f, 1.0f), ObjectAnimator.ofFloat((Object) null, "alpha", 0.0f, 1.0f));
        animAdding.getChildAnimations().get(0).setInterpolator(new OvershootInterpolator());
        animAdding.getChildAnimations().get(1).setInterpolator(new OvershootInterpolator());
        animAdding.getChildAnimations().get(2).setInterpolator(new TimeInterpolator() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.5
            @Override // android.animation.TimeInterpolator
            public float getInterpolation(float input) {
                return Math.min(1.0f, 6.0f * input);
            }
        });
        animAdding.addListener(new AnimatorListenerAdapter() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.6
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator anim) {
                View view = (View) ((ObjectAnimator) ((AnimatorSet) anim).getChildAnimations().get(0)).getTarget();
                view.setAlpha(0.0f);
            }
        });
        trans.setAnimator(2, animAdding);
        AnimatorSet animRemoving = new AnimatorSet();
        animRemoving.playTogether(ObjectAnimator.ofFloat((Object) null, "scaleX", 1.0f, 0.1f).setDuration(300L), ObjectAnimator.ofFloat((Object) null, "scaleY", 1.0f, 0.1f).setDuration(300L), ObjectAnimator.ofFloat((Object) null, "rotation", 90.0f).setDuration(300L), ObjectAnimator.ofFloat((Object) null, "alpha", 0.0f).setDuration(300L));
        animRemoving.addListener(new AnimatorListenerAdapter() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.7
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator anim) {
                View view = (View) ((ObjectAnimator) ((AnimatorSet) anim).getChildAnimations().get(0)).getTarget();
                view.setScaleX(1.0f);
                view.setScaleY(1.0f);
            }
        });
        trans.setAnimator(3, animRemoving);
        trans.setStartDelay(1, 150L);
        trans.setStartDelay(0, 0L);
        trans.setStartDelay(2, 500L);
        trans.setStartDelay(3, 0L);
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        IntentFilter filter = new IntentFilter();
        filter.addAction(Upload.ACTION_UPLOAD_PROGRESS);
        filter.addAction(Upload.ACTION_UPLOAD_STARTED);
        filter.addAction(Upload.ACTION_UPLOAD_DONE);
        filter.addAction(Upload.ACTION_UPLOAD_FAILED);
        getContext().registerReceiver(this.receiver, filter, "com.vkontakte.android.permission.ACCESS_DATA", null);
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        try {
            getContext().unregisterReceiver(this.receiver);
        } catch (Exception e) {
        }
    }

    public void setCallback(Callback c) {
        this.callback = c;
    }

    public void add(Attachment att) {
        Log.i("vk", "Attach editor add");
        int idx = this.attachments.size();
        if (this.attachments.size() > 0) {
            int photos = 0;
            int albums = 0;
            int videos = 0;
            int audios = 0;
            int polls = 0;
            int docs = 0;
            int others = 0;
            int fwds = 0;
            for (Attachment a : this.attachments) {
                if (a instanceof AlbumAttachment) {
                    albums++;
                } else if ((a instanceof PhotoAttachment) || (a instanceof PendingPhotoAttachment)) {
                    photos++;
                } else if (a instanceof VideoAttachment) {
                    videos++;
                } else if (a instanceof AudioAttachment) {
                    audios++;
                } else if (a instanceof PollAttachment) {
                    polls++;
                } else if (a instanceof DocumentAttachment) {
                    docs++;
                } else if (a instanceof FwdMessagesAttachment) {
                    fwds++;
                } else {
                    others++;
                }
            }
            if (att instanceof AlbumAttachment) {
                idx = photos + albums;
            } else if ((att instanceof PhotoAttachment) || (att instanceof PendingPhotoAttachment)) {
                idx = photos;
            } else if (att instanceof VideoAttachment) {
                idx = photos + albums + videos;
            } else if (att instanceof AudioAttachment) {
                idx = photos + albums + videos + audios;
            } else if (att instanceof PollAttachment) {
                idx = photos + albums + videos + audios + polls;
            } else if (att instanceof DocumentAttachment) {
                idx = photos + albums + videos + audios + polls + docs;
            } else {
                idx = photos + albums + videos + audios + polls + docs + others;
            }
            if (att instanceof GeoAttachment) {
                idx = this.attachments.size() - fwds;
            }
        }
        this.attachments.add(idx, att);
        if (att instanceof PhotoAttachment) {
            addAttachView(createPhotoView((PhotoAttachment) att), att, idx);
            return;
        }
        if (att instanceof PendingPhotoAttachment) {
            addAttachView(createPhotoView((PendingPhotoAttachment) att), att, idx);
            uploadPhoto((PendingPhotoAttachment) att);
            return;
        }
        if (att instanceof AudioAttachment) {
            AudioAttachment a2 = (AudioAttachment) att;
            addAttachView(createImagelessView(getResources().getString(R.string.audio), a2.artist, a2.title, false), att, idx);
            return;
        }
        if (att instanceof VideoAttachment) {
            addAttachView(createVideoView((VideoAttachment) att), att, idx);
            if (att instanceof PendingVideoAttachment) {
                uploadVideo((PendingVideoAttachment) att);
                return;
            }
            return;
        }
        if (att instanceof DocumentAttachment) {
            DocumentAttachment a3 = (DocumentAttachment) att;
            String[] sp = a3.title.split("\\.");
            if (att instanceof PendingDocumentAttachment) {
                uploadDocument((PendingDocumentAttachment) att);
            }
            if (a3.thumb != null && a3.thumb.length() > 0) {
                if (a3 instanceof PendingDocumentAttachment) {
                    addAttachView(createPendingDocumentView(a3, sp[sp.length - 1].toUpperCase() + ", " + Global.langFileSize(a3.size, getResources())), att, idx);
                    return;
                } else {
                    addAttachView(createDocumentView(a3, sp[sp.length - 1].toUpperCase() + ", " + Global.langFileSize(a3.size, getResources())), att, idx);
                    return;
                }
            }
            addAttachView(createImagelessView(getResources().getString(R.string.doc), a3.title, sp[sp.length - 1].toUpperCase() + ", " + Global.langFileSize(a3.size, getResources()), att instanceof PendingDocumentAttachment), att, idx);
            return;
        }
        if (att instanceof GeoAttachment) {
            addAttachView(createLocationView((GeoAttachment) att), att, idx);
            return;
        }
        if (att instanceof FwdMessagesAttachment) {
            addAttachView(createFwdView(((FwdMessagesAttachment) att).msgs.size()), att, idx);
            return;
        }
        if (att instanceof PostAttachment) {
            NewsEntry post = ((PostAttachment) att).post;
            addAttachView(createImagelessView(getResources().getString(R.string.attach_wall_post), post.displayablePreviewText.toString(), "", false), att, idx);
            return;
        }
        if (att instanceof LinkAttachment) {
            LinkAttachment la = (LinkAttachment) att;
            addAttachView(createImagelessView(getResources().getString(R.string.attach_link), la.url.replace("http://", "").replace("https://", ""), la.title, false), att, idx);
        } else {
            if (att instanceof PollAttachment) {
                final PollAttachment la2 = (PollAttachment) att;
                View av = createImagelessView(getResources().getString(R.string.attach_poll), la2.question, "", false);
                av.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.8
                    @Override // android.view.View.OnClickListener
                    public void onClick(View v) {
                        Intent intent = new Intent(AttachmentsEditorView.this.getContext(), (Class<?>) PollEditorActivity.class);
                        intent.putExtra("poll", la2);
                        ((Activity) AttachmentsEditorView.this.getContext()).startActivityForResult(intent, 9);
                    }
                });
                addAttachView(av, att, idx);
                return;
            }
            Log.e("vk", "Unknown attachment: " + att);
        }
    }

    public void remove(Attachment a) {
        int index = -1;
        int i = 0;
        while (true) {
            if (i >= this.attachments.size()) {
                break;
            }
            if (this.attachments.get(i) != a) {
                i++;
            } else {
                index = i;
                break;
            }
        }
        if (index != -1) {
            remove(index);
        }
    }

    public int getCount() {
        int size = 0;
        for (Attachment att : this.attachments) {
            if (!(att instanceof GeoAttachment) && !(att instanceof FwdMessagesAttachment)) {
                size++;
            }
        }
        return size;
    }

    public int getRealCount() {
        return this.attachments.size();
    }

    public void clear() {
        this.content.removeAllViews();
        this.attachments.clear();
        if (this.callback != null) {
            this.callback.onAttachmentRemoved(null);
        }
    }

    public boolean isUploading() {
        for (Attachment att : this.attachments) {
            if ((att instanceof PendingPhotoAttachment) || (att instanceof PendingDocumentAttachment) || (att instanceof PendingVideoAttachment)) {
                return true;
            }
        }
        return false;
    }

    public ArrayList<Attachment> getAll() {
        ArrayList<Attachment> att = new ArrayList<>();
        att.addAll(this.attachments);
        return att;
    }

    public void remove(int index) {
        Attachment att = this.attachments.remove(index);
        this.content.removeViewAt(index);
        if (this.callback != null) {
            this.callback.onAttachmentRemoved(att);
        }
        if (att instanceof PendingPhotoAttachment) {
            Upload.cancel(((PendingPhotoAttachment) att).id);
        }
        if (att instanceof PendingDocumentAttachment) {
            Upload.cancel(((PendingDocumentAttachment) att).did);
        }
        if (att instanceof PendingVideoAttachment) {
            Upload.cancel(((PendingVideoAttachment) att).vid);
        }
    }

    public void removeWithoutCallback(int index) {
        this.content.removeViewAt(index);
        this.attachments.remove(index);
    }

    public boolean containsGeoAttachment() {
        for (Attachment att : this.attachments) {
            if (att instanceof GeoAttachment) {
                return true;
            }
        }
        return false;
    }

    private void addAttachView(final View view, Attachment att, final int index) {
        view.setTag(att);
        getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.9
            @Override // android.view.ViewTreeObserver.OnPreDrawListener
            public boolean onPreDraw() {
                AttachmentsEditorView.this.getViewTreeObserver().removeOnPreDrawListener(this);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Global.scale(80.0f), Global.scale(80.0f));
                lp.leftMargin = Global.scale(4.0f);
                AttachmentsEditorView.this.content.addView(view, Math.min(index, AttachmentsEditorView.this.content.getChildCount()), lp);
                return true;
            }
        });
        if (System.currentTimeMillis() - this.initTime > 500 && (Math.floor(getScrollX() / 80.0f) > index || Math.ceil((getScrollX() + getWidth()) / 80.0f) < index)) {
            postDelayed(new Runnable() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.10
                @Override // java.lang.Runnable
                public void run() {
                    AttachmentsEditorView.this.smoothScrollTo((index + 1) * Global.scale(80.0f), 0);
                }
            }, 150L);
        }
        if (Build.VERSION.SDK_INT >= 14) {
            view.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.11
                @Override // android.view.View.OnLongClickListener
                public boolean onLongClick(View v) {
                    AttachmentsEditorView.this.dragStartX = AttachmentsEditorView.this.lastTouchX;
                    AttachmentsEditorView.this.dragStartY = AttachmentsEditorView.this.lastTouchY;
                    AttachmentsEditorView.this.dragPos = 0;
                    int i = 0;
                    while (true) {
                        if (i >= AttachmentsEditorView.this.content.getChildCount()) {
                            break;
                        }
                        if (AttachmentsEditorView.this.content.getChildAt(i) == v) {
                            AttachmentsEditorView.this.dragPos = i;
                            break;
                        }
                        i++;
                    }
                    AttachmentsEditorView.this.dragView = v;
                    AttachmentsEditorView.this.content.getLayoutTransition().setAnimator(2, null);
                    AttachmentsEditorView.this.content.getLayoutTransition().setAnimator(3, null);
                    AttachmentsEditorView.this.content.getLayoutTransition().setStartDelay(1, 0L);
                    AttachmentsEditorView.this.content.getLayoutTransition().setStartDelay(0, 0L);
                    AttachmentsEditorView.this.content.getLayoutTransition().setStartDelay(2, 0L);
                    AttachmentsEditorView.this.content.getLayoutTransition().setStartDelay(3, 0L);
                    AttachmentsEditorView.this.content.invalidate();
                    v.animate().scaleX(1.1f).scaleY(1.1f).setDuration(200L).start();
                    return true;
                }
            });
        }
    }

    private View createImagelessView(String type, String title, String subtitle, boolean progress) {
        View v = inflate(getContext(), progress ? R.layout.attach_edit_imageless_progress : R.layout.attach_edit_imageless, null);
        ((TextView) v.findViewById(R.id.attach_title)).setText(title);
        ((TextView) v.findViewById(R.id.attach_subtitle)).setText(subtitle);
        ((TextView) v.findViewById(R.id.attach_type)).setText(type);
        if (progress) {
            ((ProgressBar) v.findViewById(R.id.attach_progress)).setProgressDrawable(new CircularProgressDrawable(true));
            ((ProgressBar) v.findViewById(R.id.attach_progress)).setIndeterminateDrawable(new CircularProgressDrawable(true));
            ((ProgressBar) v.findViewById(R.id.attach_progress)).setIndeterminate(false);
            v.findViewById(R.id.attach_error).setOnClickListener(this.retryClickListener);
        }
        v.findViewById(R.id.attach_remove).setOnClickListener(this.removeClickListener);
        return v;
    }

    private View createFwdView(int count) {
        View v = inflate(getContext(), R.layout.attach_edit_fwd_message, null);
        ((TextView) v.findViewById(R.id.attach_title)).setText(getResources().getQuantityString(R.plurals.messages, count, Integer.valueOf(count)));
        ((TextView) v.findViewById(R.id.attach_type)).setText(count + "");
        v.findViewById(R.id.attach_remove).setOnClickListener(this.removeClickListener);
        return v;
    }

    private View createVideoView(final VideoAttachment att) {
        final View v = inflate(getContext(), R.layout.attach_edit_video, null);
        ((TextView) v.findViewById(R.id.attach_video_duration)).setText(String.format("%d:%02d", Integer.valueOf(att.duration / 60), Integer.valueOf(att.duration % 60)));
        ((TextView) v.findViewById(R.id.attach_video_duration)).setTypeface(Fonts.getRobotoLight());
        new Thread(new Runnable() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.12
            @Override // java.lang.Runnable
            public void run() {
                final Bitmap bmp;
                if (att instanceof PendingVideoAttachment) {
                    Bitmap _b = null;
                    try {
                        MediaMetadataRetriever mdr = new MediaMetadataRetriever();
                        mdr.setDataSource(VKApplication.context, Uri.parse(att.vfile.urlExternal));
                        _b = mdr.getFrameAtTime(Long.parseLong(mdr.extractMetadata(9)) / 2);
                        mdr.release();
                    } catch (Exception x) {
                        Log.w("vk", "Error getting video thumbnail", x);
                    }
                    bmp = _b;
                } else {
                    bmp = ImageCache.get(att.image);
                }
                ((Activity) AttachmentsEditorView.this.getContext()).runOnUiThread(new Runnable() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.12.1
                    @Override // java.lang.Runnable
                    public void run() {
                        ((ImageView) v.findViewById(R.id.attach_thumb)).setImageBitmap(bmp);
                    }
                });
            }
        }).start();
        v.findViewById(R.id.attach_remove).setOnClickListener(this.removeClickListener);
        if (att instanceof PendingVideoAttachment) {
            ((ProgressBar) v.findViewById(R.id.attach_progress)).setProgressDrawable(new CircularProgressDrawable(true));
            ((ProgressBar) v.findViewById(R.id.attach_progress)).setIndeterminateDrawable(new CircularProgressDrawable(true));
            ((ProgressBar) v.findViewById(R.id.attach_progress)).setIndeterminate(false);
            v.findViewById(R.id.attach_progress).setVisibility(0);
        }
        return v;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String getRealPathFromURI(Uri contentUri) {
        if (contentUri.getScheme().equals("file")) {
            return contentUri.getPath();
        }
        String[] proj = {"_data"};
        Cursor cursor = getContext().getContentResolver().query(contentUri, proj, null, null, null);
        int column_index = cursor.getColumnIndexOrThrow("_data");
        cursor.moveToFirst();
        return cursor.getString(column_index);
    }

    private View createPhotoView(PendingPhotoAttachment att) {
        return createLocalImageView(att.fileUri, R.layout.attach_edit_photo);
    }

    private View createPendingDocumentView(DocumentAttachment att, String title) {
        View v = createLocalImageView(att.thumb, R.layout.attach_edit_doc_thumb);
        ((TextView) v.findViewById(R.id.attach_title)).setText(title);
        return v;
    }

    private View createLocalImageView(final String fileUri, int layout) {
        final View v = inflate(getContext(), layout, null);
        ((ProgressBar) v.findViewById(R.id.attach_progress)).setProgressDrawable(new CircularProgressDrawable(true));
        ((ProgressBar) v.findViewById(R.id.attach_progress)).setIndeterminateDrawable(new CircularProgressDrawable(true));
        ((ProgressBar) v.findViewById(R.id.attach_progress)).setIndeterminate(false);
        new Thread(new Runnable() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.13
            @Override // java.lang.Runnable
            public void run() {
                String realPath;
                final Bitmap bmp;
                try {
                    Uri uri = Uri.parse(fileUri);
                    Log.i("vk", "Add attachment: " + uri);
                    try {
                        Cursor cursor = MediaStore.Images.Thumbnails.queryMiniThumbnails(AttachmentsEditorView.this.getContext().getContentResolver(), uri, 1, null);
                        if (cursor != null && cursor.getCount() > 0) {
                            cursor.moveToFirst();
                            String thumb = cursor.getString(cursor.getColumnIndex("_data"));
                            Log.d("vk", "Image thumb " + thumb);
                            uri = Uri.parse(thumb);
                        }
                        if (cursor != null) {
                            cursor.close();
                        }
                    } catch (Exception e) {
                    }
                    if (uri.getScheme().equals("file") || uri.getScheme().equals("content")) {
                        if (uri.getScheme().equals("impick")) {
                            ImageEntry imageEntry = new ImageEntry(fileUri);
                            uri = imageEntry.getPath();
                        }
                        ParcelFileDescriptor fd = AttachmentsEditorView.this.getContext().getContentResolver().openFileDescriptor(uri, "r");
                        int rotation = 0;
                        if (uri.getScheme().equals("content")) {
                            try {
                                String[] projection = {"orientation"};
                                Cursor c = AttachmentsEditorView.this.getContext().getContentResolver().query(uri, projection, null, null, null);
                                if (c.moveToFirst()) {
                                    rotation = c.getInt(0);
                                }
                                Log.i("vk", "img rotation is " + rotation);
                            } catch (Exception e2) {
                            }
                        }
                        if ((uri.getScheme().equals("file") || rotation == 0) && (realPath = AttachmentsEditorView.this.getRealPathFromURI(uri)) != null) {
                            try {
                                ExifInterface exif = new ExifInterface(realPath);
                                int o = exif.getAttributeInt("Orientation", 0);
                                Log.i("vk", "Exif orientation " + o);
                                switch (o) {
                                    case 1:
                                        rotation = 0;
                                        break;
                                    case 3:
                                        rotation = 180;
                                        break;
                                    case 6:
                                        rotation = 90;
                                        break;
                                    case 8:
                                        rotation = 270;
                                        break;
                                }
                            } catch (Exception e3) {
                            }
                        }
                        BitmapFactory.Options opts = new BitmapFactory.Options();
                        opts.inJustDecodeBounds = true;
                        BitmapFactory.decodeFileDescriptor(fd.getFileDescriptor(), null, opts);
                        int ts = Global.scale(90.0f);
                        int bs = Math.min(opts.outWidth, opts.outHeight);
                        opts.inJustDecodeBounds = false;
                        if (bs > ts) {
                            opts.inSampleSize = (int) Math.floor(bs / ts);
                        }
                        Bitmap _bmp = BitmapFactory.decodeFileDescriptor(fd.getFileDescriptor(), null, opts);
                        if (rotation != 0) {
                            Matrix matrix = new Matrix();
                            matrix.preRotate(rotation);
                            _bmp = Bitmap.createBitmap(_bmp, 0, 0, _bmp.getWidth(), _bmp.getHeight(), matrix, false);
                        }
                        bmp = _bmp;
                        fd.close();
                    } else {
                        String fname = "thumbs/t" + APIRequest.md5(fileUri) + ".jpg";
                        Log.i("vk", "Before get styled " + fileUri + ", fname=" + fname);
                        ImageEntry imageEntry2 = new ImageEntry(fileUri);
                        bmp = imageEntry2.getThumbnail();
                        Log.i("vk", "After get, result = " + bmp);
                    }
                    ((Activity) AttachmentsEditorView.this.getContext()).runOnUiThread(new Runnable() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.13.1
                        @Override // java.lang.Runnable
                        public void run() {
                            Log.i("vk", "Set thumb " + bmp);
                            ((ImageView) v.findViewById(R.id.attach_thumb)).setImageBitmap(bmp);
                        }
                    });
                } catch (Exception x) {
                    Log.w("vk", x);
                }
            }
        }).start();
        v.findViewById(R.id.attach_remove).setOnClickListener(this.removeClickListener);
        v.findViewById(R.id.attach_error).setOnClickListener(this.retryClickListener);
        return v;
    }

    private View createPhotoView(final PhotoAttachment att) {
        final View v = inflate(getContext(), R.layout.attach_edit_photo, null);
        v.findViewById(R.id.attach_progress).setVisibility(8);
        new Thread(new Runnable() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.14
            @Override // java.lang.Runnable
            public void run() {
                try {
                    String url = att.getThumbURL();
                    Log.d("vk", "Loading: " + url);
                    final Bitmap bmp = ImageCache.get(url);
                    Log.d("vk", "Loaded: " + bmp);
                    while (v.getWidth() == 0) {
                        Thread.sleep(100L);
                    }
                    AttachmentsEditorView.this.post(new Runnable() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.14.1
                        @Override // java.lang.Runnable
                        public void run() {
                            ((ImageView) v.findViewById(R.id.attach_thumb)).setImageBitmap(bmp);
                        }
                    });
                } catch (Exception x) {
                    Log.w("vk", x);
                }
            }
        }).start();
        v.findViewById(R.id.attach_remove).setOnClickListener(this.removeClickListener);
        return v;
    }

    private View createDocumentView(final DocumentAttachment att, String title) {
        final View v = inflate(getContext(), R.layout.attach_edit_doc_thumb, null);
        v.findViewById(R.id.attach_progress).setVisibility(8);
        ((TextView) v.findViewById(R.id.attach_title)).setText(title);
        new Thread(new Runnable() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.15
            @Override // java.lang.Runnable
            public void run() {
                try {
                    String url = att.thumb;
                    final Bitmap bmp = ImageCache.get(url);
                    while (v.getWidth() == 0) {
                        Thread.sleep(100L);
                    }
                    AttachmentsEditorView.this.post(new Runnable() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.15.1
                        @Override // java.lang.Runnable
                        public void run() {
                            ((ImageView) v.findViewById(R.id.attach_thumb)).setImageBitmap(bmp);
                        }
                    });
                } catch (Exception x) {
                    Log.w("vk", x);
                }
            }
        }).start();
        v.findViewById(R.id.attach_remove).setOnClickListener(this.removeClickListener);
        return v;
    }

    private View createLocationView(final GeoAttachment att) {
        final View v = inflate(getContext(), R.layout.attach_edit_photo, null);
        v.findViewById(R.id.attach_progress).setVisibility(8);
        new Thread(new Runnable() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.16
            @Override // java.lang.Runnable
            public void run() {
                try {
                    Bitmap map = ImageCache.get(Global.getStaticMapURL(att.lat, att.lon, 85, 85, 14));
                    final Bitmap bmp = Bitmap.createBitmap(Global.scale(85.0f), Global.scale(85.0f), Bitmap.Config.ARGB_8888);
                    Canvas c = new Canvas(bmp);
                    Paint paint = new Paint();
                    paint.setFilterBitmap(true);
                    c.drawBitmap(map, (Rect) null, new Rect(0, 0, Global.scale(85.0f), Global.scale(85.0f)), paint);
                    Drawable marker = AttachmentsEditorView.this.getResources().getDrawable(R.drawable.map_marker);
                    marker.setBounds((Global.scale(85.0f) / 2) - (marker.getIntrinsicWidth() / 2), (Global.scale(85.0f) / 2) - marker.getIntrinsicHeight(), (Global.scale(85.0f) / 2) + (marker.getIntrinsicWidth() / 2), Global.scale(85.0f) / 2);
                    marker.draw(c);
                    AttachmentsEditorView.this.post(new Runnable() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.16.1
                        @Override // java.lang.Runnable
                        public void run() {
                            ((ImageView) v.findViewById(R.id.attach_thumb)).setImageBitmap(bmp);
                        }
                    });
                } catch (Exception x) {
                    Log.w("vk", x);
                }
            }
        }).start();
        v.findViewById(R.id.attach_remove).setOnClickListener(this.removeClickListener);
        return v;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void uploadPhoto(final PendingPhotoAttachment att) {
        postDelayed(new Runnable() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.17
            @Override // java.lang.Runnable
            public void run() {
                UploadTask<?> task;
                if (AttachmentsEditorView.this.isWallPhoto) {
                    task = new WallPhotoUploadTask(AttachmentsEditorView.this.getContext(), att.fileUri, AttachmentsEditorView.this.uploadOwnerId);
                } else {
                    task = new MessagesPhotoUploadTask(AttachmentsEditorView.this.getContext(), att.fileUri);
                }
                att.id = task.getID();
                Upload.start(AttachmentsEditorView.this.getContext(), task);
            }
        }, 300L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void uploadDocument(final PendingDocumentAttachment att) {
        postDelayed(new Runnable() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.18
            @Override // java.lang.Runnable
            public void run() {
                DocumentUploadTask task = new DocumentUploadTask(VKApplication.context, att.url, Global.uid, true);
                task.setID(att.did);
                Upload.start(VKApplication.context, task);
            }
        }, 300L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void uploadVideo(final PendingVideoAttachment att) {
        postDelayed(new Runnable() { // from class: com.vkontakte.android.ui.AttachmentsEditorView.19
            @Override // java.lang.Runnable
            public void run() {
                VideoUploadTask task = new VideoUploadTask(VKApplication.context, att.vfile.urlExternal, att.vfile.title, "", true, Global.uid, false);
                task.setID(att.vid);
                Upload.start(AttachmentsEditorView.this.getContext(), task);
            }
        }, 300L);
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchTouchEvent(MotionEvent ev) {
        this.lastTouchX = ev.getX();
        this.lastTouchY = ev.getY();
        if (this.dragView != null) {
            if (ev.getAction() == 2) {
                updateDragPosition();
                return true;
            }
            if (ev.getAction() != 1 && ev.getAction() != 3) {
                return true;
            }
            resetTransitionAnims();
            this.dragView.animate().scaleX(1.0f).scaleY(1.0f).translationX(0.0f).translationY(0.0f).setDuration(200L).start();
            this.dragView = null;
            return true;
        }
        return super.dispatchTouchEvent(ev);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateDragPosition() {
        this.dragView.setTranslationX(this.lastTouchX - this.dragStartX);
        this.dragView.setTranslationY(this.lastTouchY - this.dragStartY);
        float dpos = (this.dragView.getLeft() + this.dragView.getTranslationX()) / this.dragView.getWidth();
        int rdpos = Math.round(dpos);
        if (rdpos != this.dragPos && rdpos >= 0 && rdpos < this.content.getChildCount() && canReorder(this.attachments.get(this.dragPos), this.attachments.get(rdpos))) {
            this.content.removeView(this.dragView);
            this.content.addView(this.dragView, rdpos);
            Attachment a = this.attachments.get(this.dragPos);
            Attachment b = this.attachments.get(rdpos);
            this.attachments.set(rdpos, a);
            this.attachments.set(this.dragPos, b);
            this.dragView.setTranslationX(this.dragView.getTranslationX() - ((rdpos - this.dragPos) * this.dragView.getWidth()));
            this.dragStartX += (rdpos - this.dragPos) * this.dragView.getWidth();
            this.dragPos = rdpos;
        }
        if (((this.dragView.getLeft() + this.dragView.getTranslationX()) + ((this.dragView.getWidth() / 3) * 2)) - getScrollX() > getWidth()) {
            if (this.scrollRunner == null) {
                this.scrollRunner = new ScrollRunner(1);
                post(this.scrollRunner);
                return;
            }
            return;
        }
        if (((this.dragView.getLeft() + this.dragView.getTranslationX()) + (this.dragView.getWidth() / 3)) - getScrollX() < 0.0f) {
            if (this.scrollRunner == null) {
                this.scrollRunner = new ScrollRunner(-1);
                post(this.scrollRunner);
                return;
            }
            return;
        }
        if (this.scrollRunner != null) {
            removeCallbacks(this.scrollRunner);
            this.scrollRunner = null;
        }
    }

    private boolean canReorder(Attachment a, Attachment b) {
        if ((a instanceof FwdMessagesAttachment) || (a instanceof GeoAttachment)) {
            return false;
        }
        if (a instanceof AlbumAttachment) {
            return b instanceof AlbumAttachment;
        }
        if ((a instanceof PhotoAttachment) || (a instanceof PendingPhotoAttachment)) {
            return (b instanceof PhotoAttachment) || (b instanceof PendingPhotoAttachment);
        }
        if (a instanceof VideoAttachment) {
            return b instanceof VideoAttachment;
        }
        if (a instanceof AudioAttachment) {
            return b instanceof AudioAttachment;
        }
        if (a instanceof PollAttachment) {
            return b instanceof PollAttachment;
        }
        if (a instanceof DocumentAttachment) {
            return b instanceof DocumentAttachment;
        }
        return ((b instanceof PhotoAttachment) || (b instanceof VideoAttachment) || (b instanceof AudioAttachment) || (b instanceof PollAttachment) || (b instanceof DocumentAttachment)) ? false : true;
    }

    private class ScrollRunner implements Runnable {
        int k;

        public ScrollRunner(int _k) {
            this.k = 1;
            this.k = _k;
        }

        @Override // java.lang.Runnable
        public void run() {
            if (AttachmentsEditorView.this.dragView != null) {
                if (AttachmentsEditorView.this.getScrollX() != AttachmentsEditorView.this.content.getWidth() - AttachmentsEditorView.this.getWidth() || this.k <= 0) {
                    if (AttachmentsEditorView.this.getScrollX() != 0 || this.k >= 0) {
                        AttachmentsEditorView.this.scrollBy(Global.scale(this.k * 2), 0);
                        AttachmentsEditorView.this.dragStartX -= Global.scale(this.k * 2);
                        AttachmentsEditorView.this.updateDragPosition();
                        AttachmentsEditorView.this.postDelayed(this, 10L);
                    }
                }
            }
        }
    }
}

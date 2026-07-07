package com.vkontakte.android;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.photopicker.activity.InternalImagePickerActivity;
import com.vkontakte.android.photopicker.controller.MainController;
import com.vkontakte.android.photopicker.controller.SelectionContext;
import com.vkontakte.android.photopicker.model.ImageEntry;
import com.vkontakte.android.photopicker.utils.CameraUtils;
import com.vkontakte.android.photopicker.view.ImageViewer;
import java.io.File;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class ImagePickerActivity extends Activity {
    private static final int ALBUM_RESULT = 103;
    private static final int CAMERA_RESULT = 101;
    private static final int CROP_RESULT = 102;
    private static final int FILTER_RESULT = 104;
    private static final int GALLERY_RESULT = 100;
    private static final Handler handler = new Handler(Looper.getMainLooper());
    private boolean crop = false;

    @Override // android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        overridePendingTransition(0, 0);
        this.crop = getIntent().getBooleanExtra("crop", false);
        ArrayList<String> items = new ArrayList<>();
        final ArrayList<String> acts = new ArrayList<>();
        items.add(getResources().getString(R.string.add_photo_gallery));
        acts.add("g");
        items.add(getResources().getString(R.string.add_photo_camera));
        acts.add("c");
        if (getIntent().getBooleanExtra("allow_album", true)) {
            items.add(getResources().getString(R.string.add_photo_from_album));
            acts.add("a");
        }
        if (getIntent().hasExtra("custom")) {
            items.addAll(getIntent().getStringArrayListExtra("custom"));
        }
        if (getIntent().getIntExtra("type", -1) == 0) {
            startCamera();
        } else if (getIntent().getIntExtra("type", -1) == 1) {
            startGallery();
        } else {
            new VKAlertDialog.Builder(this).setTitle(R.string.attach_photo).setItems((CharSequence[]) items.toArray(new String[0]), new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.ImagePickerActivity.2
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    if (which >= acts.size()) {
                        ImagePickerActivity.this.customSelected(which - 2);
                        return;
                    }
                    String a = (String) acts.get(which);
                    if ("g".equals(a)) {
                        ImagePickerActivity.this.startGallery();
                    } else if ("c".equals(a)) {
                        ImagePickerActivity.this.startCamera();
                    } else if ("a".equals(a)) {
                        ImagePickerActivity.this.startAlbum();
                    }
                }
            }).setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vkontakte.android.ImagePickerActivity.1
                @Override // android.content.DialogInterface.OnCancelListener
                public void onCancel(DialogInterface dialog) {
                    ImagePickerActivity.this.finish();
                }
            }).show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startCamera() {
        MainController.getInstance().init(this);
        CameraUtils.launchCamera(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startGallery() {
        Intent intent = new Intent(this, (Class<?>) InternalImagePickerActivity.class);
        intent.putExtra("selection_limit", getIntent().getIntExtra("limit", 100));
        if (getIntent().getIntExtra("limit", 0) == 1) {
            intent.putExtra("single_mode", true);
        }
        if (intent.getBooleanExtra("no_thumbs", false)) {
            intent.putExtra("no_thumbs", true);
        }
        startActivityForResult(intent, 100);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startAlbum() {
        Bundle args = new Bundle();
        args.putBoolean("select", true);
        args.putBoolean("need_system", true);
        Intent intent = new Intent(this, (Class<?>) FragmentWrapperActivity.class);
        intent.putExtra("class", "PhotoAlbumsFragment");
        intent.putExtra("args", args);
        startActivityForResult(intent, 103);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void customSelected(int idx) {
        Intent intent = new Intent();
        intent.putExtra("option", idx);
        setResult(1, intent);
        finish();
    }

    @Override // android.app.Activity
    public void onActivityResult(int reqCode, int result, Intent data) {
        if (result == -1) {
            if (reqCode == 100 && data != null && data.hasExtra("images")) {
                ArrayList<String> files = data.getStringArrayListExtra("images");
                Intent res = new Intent();
                if (files.size() == 1) {
                    res.putExtra("file", files.get(0));
                } else {
                    res.putExtra("files", files);
                }
                setResult(-1, res);
                finish();
            }
            if (reqCode == 100) {
                MainController.getInstance().getDiskExecutorService().submit(new AnonymousClass3());
            }
            if (reqCode == 103) {
                Photo photo = (Photo) data.getParcelableExtra("photo");
                Intent intent = new Intent();
                intent.putExtra("attachment", new PhotoAttachment(photo));
                setResult(-1, intent);
                finish();
                return;
            }
            return;
        }
        setResult(0);
        finish();
    }

    /* JADX INFO: renamed from: com.vkontakte.android.ImagePickerActivity$3, reason: invalid class name */
    class AnonymousClass3 implements Runnable {
        AnonymousClass3() {
        }

        @Override // java.lang.Runnable
        public void run() {
            File file = CameraUtils.getCurrentPhotoFile();
            if (file != null) {
                CameraUtils.addImageToGallery();
                final ImageEntry imageEntry = new ImageEntry(ImageEntry.getTempId(), Uri.fromFile(file), 0, System.currentTimeMillis());
                com.vkontakte.android.photopicker.utils.ImageLoader.setOrientationByPath(imageEntry, file);
                final ArrayList<ImageEntry> listToEdit = new ArrayList<>();
                listToEdit.add(imageEntry);
                ImagePickerActivity.handler.post(new Runnable() { // from class: com.vkontakte.android.ImagePickerActivity.3.1
                    @Override // java.lang.Runnable
                    public void run() {
                        MainController.getInstance().init(ImagePickerActivity.this);
                        SelectionContext.getInstance().init(1, true, false, null, null);
                        try {
                            ImageViewer.getInstance().openPhoto(ImagePickerActivity.this, listToEdit, 0, null, false);
                            ImageViewer.getInstance().setOnDismissCallback(new Runnable() { // from class: com.vkontakte.android.ImagePickerActivity.3.1.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    if (SelectionContext.getInstance().getSelection().size() > 0) {
                                        Intent intent = new Intent();
                                        intent.putExtra("file", imageEntry.serializeToString());
                                        ImagePickerActivity.this.setResult(-1, intent);
                                    }
                                    ImagePickerActivity.this.finish();
                                }
                            });
                        } catch (Throwable ex) {

                        }
                    }
                });
            }
        }
    }
}

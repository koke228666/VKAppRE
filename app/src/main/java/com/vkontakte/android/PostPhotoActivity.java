package com.vkontakte.android;

import android.app.Activity;
import android.app.PendingIntent;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import com.google.android.gms.common.Scopes;
import com.vkontakte.android.api.PhotoAlbum;
import com.vkontakte.android.photopicker.activity.InternalImagePickerActivity;
import com.vkontakte.android.upload.AlbumPhotoUploadTask;
import com.vkontakte.android.upload.BatchUploadTask;
import com.vkontakte.android.upload.ProfilePhotoUploadTask;
import com.vkontakte.android.upload.Upload;
import com.vkontakte.android.upload.UploadTask;
import java.util.ArrayList;
import java.util.Arrays;

/* JADX INFO: loaded from: classes.dex */
public class PostPhotoActivity extends Activity {
    private static final int ALBUM_RESULT = 103;
    private static final int MESSAGE_RESULT = 102;
    private static final int PICKER_RESULT = 101;
    private int aid;
    private ArrayList<String> files;
    private UserProfile msgReceiver;
    private int option;

    @Override // android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        if (getIntent().hasExtra("option")) {
            this.option = getIntent().getIntExtra("option", 0);
            processOption();
        } else {
            startPicker();
        }
    }

    private void processOption() {
        if (this.option == 0 || this.option == 3) {
            startPicker();
            return;
        }
        if (this.option != 1 && this.option == 2) {
            Bundle args = new Bundle();
            args.putBoolean("select", true);
            args.putBoolean("select_album", true);
            Intent intent = new Intent(this, (Class<?>) FragmentWrapperActivity.class);
            intent.putExtra("class", "PhotoAlbumsFragment");
            intent.putExtra("args", args);
            startActivityForResult(intent, 103);
        }
    }

    private void startPicker() {
        Intent intent = new Intent(this, (Class<?>) InternalImagePickerActivity.class);
        ArrayList<String> al = new ArrayList<>();
        al.addAll(Arrays.asList(getString(R.string.share_photo_wall), getString(R.string.share_photo_msg), getString(R.string.share_photo_album)));
        intent.putExtra("complete_options", al);
        ArrayList<String> al2 = new ArrayList<>();
        al2.add(getString(R.string.share_photo_profile));
        intent.putExtra("complete_single_options", al2);
        intent.putExtra("selection_limit", 10);
        startActivityForResult(intent, 101);
    }

    @Override // android.app.Activity
    public void onActivityResult(int reqCode, int resCode, Intent data) {
        if (reqCode == 101 && resCode == -1) {
            this.files = data.getStringArrayListExtra("images");
            this.option = data.getIntExtra("chosen_option", 0);
            if (this.option == 0) {
                Intent intent = new Intent(this, (Class<?>) NewPostActivity.class);
                intent.putExtra("photos", this.files);
                startActivity(intent);
                finish();
            }
            if (this.option == 1) {
                startActivityForResult(new Intent(this, (Class<?>) ForwardMessageActivity.class), 102);
            }
            if (this.option == 2) {
                Bundle args = new Bundle();
                args.putBoolean("select", true);
                args.putBoolean("select_album", true);
                Intent intent2 = new Intent(this, (Class<?>) FragmentWrapperActivity.class);
                intent2.putExtra("class", "PhotoAlbumsFragment");
                intent2.putExtra("args", args);
                startActivityForResult(intent2, 103);
            }
            if (this.option == 3) {
                Upload.start(this, new ProfilePhotoUploadTask(this, this.files.get(0), Global.uid, true));
                finish();
                return;
            }
            return;
        }
        if (reqCode == 102 && resCode == -1) {
            this.msgReceiver = (UserProfile) data.getParcelableExtra(Scopes.PROFILE);
            Bundle args2 = new Bundle();
            args2.putInt("id", this.msgReceiver.uid);
            args2.putCharSequence("title", this.msgReceiver.fullName);
            if (this.msgReceiver.uid < 2000000000) {
                args2.putCharSequence("photo", this.msgReceiver.photo);
            }
            args2.putStringArrayList("photos", this.files);
            Navigate.to("ChatFragment", args2, this);
            finish();
            return;
        }
        if (reqCode == 103 && resCode == -1) {
            PhotoAlbum album = (PhotoAlbum) data.getParcelableExtra("album");
            ArrayList<UploadTask> tasks = new ArrayList<>();
            for (String file : this.files) {
                tasks.add(new AlbumPhotoUploadTask(this, file, album.id, album.oid, "", false));
            }
            PendingIntent pIntent = PendingIntent.getActivity(this, 0, new Intent("android.intent.action.VIEW", Uri.parse("vkontakte://openvk.xyz/album" + album.oid + "_" + album.id)), 0);
            Upload.start(this, new BatchUploadTask(this, tasks, getString(R.string.uploading_photo), getString(R.string.photos_upload_ok), getString(R.string.photos_upload_ok_long), pIntent));
            this.aid = album.id;
            finish();
            return;
        }
        finish();
    }

    @Override // android.app.Activity
    public void onPause() {
        super.onPause();
        AppStateTracker.onActivityPaused();
    }

    @Override // android.app.Activity
    public void onResume() {
        super.onResume();
        AppStateTracker.onActivityResumed(this);
    }
}

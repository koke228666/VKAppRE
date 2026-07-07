package com.vkontakte.android;

import android.app.Activity;
import android.app.PendingIntent;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import com.facebook.android.Facebook;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.photopicker.model.ImageEntry;
import com.vkontakte.android.upload.AlbumPhotoUploadTask;
import com.vkontakte.android.upload.Upload;
import java.io.FileInputStream;
import java.io.InputStream;

/* JADX INFO: loaded from: classes.dex */
public class SendSinglePhotoActivity extends Activity {
    private Bitmap bmp;
    private EditText edit;
    private ImageView image;
    private View sendBtn;

    @Override // android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.send_photo);
        getActionBar().setBackgroundDrawable(getResources().getDrawable(R.drawable.bg_actionbar_black));
        this.edit = (EditText) findViewById(R.id.photo_descr);
        this.image = (ImageView) findViewById(R.id.photo_image);
        this.sendBtn = View.inflate(this, R.layout.ab_done_right, null);
        this.sendBtn.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.SendSinglePhotoActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SendSinglePhotoActivity.this.send();
            }
        });
        getActionBar().setDisplayHomeAsUpEnabled(true);
        if (!getIntent().hasExtra("show_hint")) {
            findViewById(R.id.photo_hint).setVisibility(8);
        }
        loadPhoto(getIntent().getStringExtra("file"));
        this.edit.requestFocus();
        this.edit.post(new Runnable() { // from class: com.vkontakte.android.SendSinglePhotoActivity.2
            @Override // java.lang.Runnable
            public void run() {
                InputMethodManager imm = (InputMethodManager) SendSinglePhotoActivity.this.getSystemService("input_method");
                imm.showSoftInput(SendSinglePhotoActivity.this.edit, 1);
            }
        });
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
    public void send() {
        finish();
        int albumID = getIntent().getIntExtra(Facebook.ATTRIBUTION_ID_COLUMN_NAME, 0);
        int ownerID = getIntent().getIntExtra("oid", 0);
        AlbumPhotoUploadTask task = new AlbumPhotoUploadTask(this, getIntent().getStringExtra("file"), albumID, ownerID, this.edit.getText().toString());
        task.setDoneNotification(getString(R.string.photo_upload_ok), getString(R.string.photo_upload_ok_long), PendingIntent.getActivity(this, 0, new Intent("android.intent.action.VIEW", Uri.parse("vkontekte://openvk.xyz/album" + ownerID + "_" + albumID)), 0));
        Upload.start(this, task);
    }

    private void loadPhoto(final String uri) {
        new Thread(new Runnable() { // from class: com.vkontakte.android.SendSinglePhotoActivity.3
            @Override // java.lang.Runnable
            public void run() {
                try {
                    Uri url = Uri.parse(uri);
                    if ("impick".equals(url.getScheme())) {
                        String str = "thumbs/t" + APIRequest.md5(uri) + ".jpg";
                        ImageEntry imageEntry = new ImageEntry(uri);
                        SendSinglePhotoActivity.this.bmp = imageEntry.getThumbnail();
                    } else {
                        if ("impick".equals(url.getScheme())) {
                            ImageEntry imageEntry2 = new ImageEntry(uri);
                            url = imageEntry2.getPath();
                        }
                        InputStream stream = SendSinglePhotoActivity.this.getContentResolver().openInputStream(url);
                        BitmapFactory.Options opts = new BitmapFactory.Options();
                        opts.inJustDecodeBounds = true;
                        BitmapFactory.decodeStream(stream, null, opts);
                        DisplayMetrics metrics = new DisplayMetrics();
                        SendSinglePhotoActivity.this.getWindowManager().getDefaultDisplay().getMetrics(metrics);
                        int sample = Math.max(opts.outWidth, opts.outHeight) / Math.min(metrics.widthPixels, metrics.heightPixels);
                        ((FileInputStream) stream).getChannel().position(0L);
                        BitmapFactory.Options opts2 = new BitmapFactory.Options();
                        opts2.inSampleSize = sample;
                        SendSinglePhotoActivity.this.bmp = BitmapFactory.decodeStream(stream, null, opts2);
                    }
                    SendSinglePhotoActivity.this.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.SendSinglePhotoActivity.3.1
                        @Override // java.lang.Runnable
                        public void run() {
                            SendSinglePhotoActivity.this.image.setImageBitmap(SendSinglePhotoActivity.this.bmp);
                            int ih = (int) ((SendSinglePhotoActivity.this.image.getWidth() / SendSinglePhotoActivity.this.bmp.getWidth()) * SendSinglePhotoActivity.this.bmp.getHeight());
                            SendSinglePhotoActivity.this.image.setLayoutParams(new LinearLayout.LayoutParams(-1, ih));
                        }
                    });
                } catch (Exception x) {
                    Log.w("vk", x);
                }
            }
        }).start();
    }
}

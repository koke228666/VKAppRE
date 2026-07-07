package com.vkontakte.android;

import android.app.Activity;
import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import com.vkontakte.android.VKAlertDialog;

/* JADX INFO: loaded from: classes.dex */
public class CaptchaActivity extends Activity {
    public static boolean isReady;
    public static String lastKey;
    private ImageView image;
    private EditText input;
    private ProgressBar progress;
    private String url;

    @Override // android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        overridePendingTransition(0, 0);
        setContentView(new View(this));
        LinearLayout linearLayout = new LinearLayout(this);
        int padding = Global.scale(12.0f);
        int imageWidth = (int) (130.0f * Math.max(1.0f, Global.displayDensity));
        int imageHeight = (int) (50.0f * Math.max(1.0f, Global.displayDensity));
        linearLayout.setPadding(padding, padding, padding, padding);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(1);
        FrameLayout imgFrame = new FrameLayout(this);
        LinearLayout.LayoutParams flParams = new LinearLayout.LayoutParams(imageWidth, imageHeight);
        flParams.bottomMargin = padding;
        imgFrame.setLayoutParams(flParams);
        this.progress = new ProgressBar(this);
        FrameLayout.LayoutParams pbParams = new FrameLayout.LayoutParams(-2, -2);
        pbParams.gravity = 17;
        this.progress.setLayoutParams(pbParams);
        imgFrame.addView(this.progress);
        this.image = new ImageView(this);
        FrameLayout.LayoutParams ivParams = new FrameLayout.LayoutParams(-1, -1);
        ivParams.gravity = 17;
        this.image.setLayoutParams(ivParams);
        imgFrame.addView(this.image);
        linearLayout.addView(imgFrame);
        this.input = new EditText(this);
        this.input.setInputType(176);
        this.input.setSingleLine(true);
        LinearLayout.LayoutParams inParams = new LinearLayout.LayoutParams(imageWidth, -2);
        this.input.setLayoutParams(inParams);
        linearLayout.addView(this.input);
        this.url = getIntent().getStringExtra("url");
        isReady = false;
        new VKAlertDialog.Builder(this).setView(linearLayout).setTitle(R.string.captcha_hint).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.CaptchaActivity.3
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                CaptchaActivity.this.captchaDone();
            }
        }).setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.CaptchaActivity.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                CaptchaActivity.this.captchaCanceled();
            }
        }).setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vkontakte.android.CaptchaActivity.1
            @Override // android.content.DialogInterface.OnCancelListener
            public void onCancel(DialogInterface dialog) {
                CaptchaActivity.this.captchaCanceled();
            }
        }).show();
        loadImage();
        this.input.requestFocus();
        this.input.postDelayed(new Runnable() { // from class: com.vkontakte.android.CaptchaActivity.4
            @Override // java.lang.Runnable
            public void run() {
                InputMethodManager imm = (InputMethodManager) CaptchaActivity.this.getSystemService("input_method");
                imm.showSoftInput(CaptchaActivity.this.input, 0);
            }
        }, 500L);
    }

    private void loadImage() {
        new Thread(new Runnable() { // from class: com.vkontakte.android.CaptchaActivity.5
            @Override // java.lang.Runnable
            public void run() {
                try {
                    byte[] imdata = Global.getURL(CaptchaActivity.this.url);
                    if (imdata != null) {
                        Bitmap bitmap = BitmapFactory.decodeByteArray(imdata, 0, imdata.length);
                        CaptchaActivity.this.displayImage(bitmap);
                    }
                } catch (Exception e) {
                }
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void displayImage(final Bitmap bitmap) {
        runOnUiThread(new Runnable() { // from class: com.vkontakte.android.CaptchaActivity.6
            @Override // java.lang.Runnable
            public void run() {
                CaptchaActivity.this.image.setImageBitmap(bitmap);
                CaptchaActivity.this.progress.setVisibility(8);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void captchaDone() {
        lastKey = this.input.getText().toString();
        isReady = true;
        finish();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void captchaCanceled() {
        lastKey = null;
        isReady = true;
        finish();
    }
}

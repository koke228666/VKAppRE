package com.vkontakte.android;

import android.app.FragmentTransaction;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.auth.AuthValidatePhone;
import com.vkontakte.android.fragments.SignupCodeFragment;
import com.vkontakte.android.fragments.SignupPhoneFragment;
import com.vkontakte.android.ui.ActionBarHacks;
import com.vkontakte.android.ui.ActionBarProgressDrawable;

/* JADX INFO: loaded from: classes.dex */
public class PhoneVerificationActivity extends VKActivity {
    private static final int VERIFY_RESULT = 3792;
    private static final int[] titles = {R.string.signup_phone_title, R.string.signup_code_title, R.string.signup_pass_title};
    private String code;
    private SignupCodeFragment codeFragment;
    private int curStep = 0;
    private String email;
    private int gender;
    private View header;
    private String name;
    private String number;
    private String password;
    private SignupPhoneFragment phoneFragment;
    private String photo;
    private ActionBarProgressDrawable progress;
    private ProgressDialog progressDialog;
    private String sid;
    private FrameLayout wrap;

    @Override // com.vkontakte.android.VKActivity, android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        this.progressDialog = new ProgressDialog(this);
        this.progressDialog.setMessage(getString(R.string.loading));
        this.progress = new ActionBarProgressDrawable() { // from class: com.vkontakte.android.PhoneVerificationActivity.1
            @Override // android.graphics.drawable.Drawable
            public void invalidateSelf() {
                super.invalidateSelf();
                View abv = ActionBarHacks.getActionBar(PhoneVerificationActivity.this);
                if (abv != null) {
                    abv.postInvalidate();
                }
            }
        };
        getActionBar().setBackgroundDrawable(this.progress);
        this.progress.setStepCount(2);
        LinearLayout contentView = new LinearLayout(this);
        contentView.setOrientation(1);
        contentView.setGravity(1);
        contentView.setBackgroundColor(getResources().getColor(R.color.cards_bg));
        this.header = View.inflate(this, R.layout.external_signup_header, null);
        contentView.addView(this.header, new LinearLayout.LayoutParams(-2, -2));
        this.wrap = new FrameLayout(this);
        this.wrap.setId(R.id.fragment_wrapper);
        contentView.addView(this.wrap, new LinearLayout.LayoutParams(-1, -1));
        setContentView(contentView);
        this.phoneFragment = new SignupPhoneFragment();
        this.phoneFragment.setOnNextClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.PhoneVerificationActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (PhoneVerificationActivity.this.phoneFragment.isFilled()) {
                    PhoneVerificationActivity.this.number = PhoneVerificationActivity.this.phoneFragment.getNumber();
                    PhoneVerificationActivity.this.requestCode(false, new Runnable() { // from class: com.vkontakte.android.PhoneVerificationActivity.2.1
                        @Override // java.lang.Runnable
                        public void run() {
                            PhoneVerificationActivity.this.setStep(1);
                        }
                    });
                }
            }
        });
        FragmentTransaction ft = getFragmentManager().beginTransaction();
        ft.add(R.id.fragment_wrapper, this.phoneFragment).commit();
        this.sid = getIntent().getStringExtra("sid");
        if (getIntent().hasExtra("name")) {
            this.name = getIntent().getStringExtra("name");
            this.photo = getIntent().getStringExtra("photo");
            this.email = getIntent().getStringExtra("email");
            ((TextView) this.header.findViewById(R.id.external_name)).setText(this.name);
            new Thread(new Runnable() { // from class: com.vkontakte.android.PhoneVerificationActivity.3
                @Override // java.lang.Runnable
                public void run() {
                    final Bitmap img = ImageCache.get(PhoneVerificationActivity.this.photo);
                    PhoneVerificationActivity.this.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.PhoneVerificationActivity.3.1
                        @Override // java.lang.Runnable
                        public void run() {
                            ((ImageView) PhoneVerificationActivity.this.header.findViewById(R.id.external_photo)).setImageBitmap(img);
                        }
                    });
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setStep(int step) {
        if (step > this.curStep) {
        }
        this.curStep = step;
        this.wrap.postDelayed(new Runnable() { // from class: com.vkontakte.android.PhoneVerificationActivity.4
            @Override // java.lang.Runnable
            public void run() {
                PhoneVerificationActivity.this.progress.setStepAnimated(PhoneVerificationActivity.this.curStep);
            }
        }, 100L);
        setTitle(titles[step]);
        this.header.setVisibility(step != 0 ? 8 : 0);
        if (step == 0) {
            FragmentTransaction ft = getFragmentManager().beginTransaction();
            ft.replace(R.id.fragment_wrapper, this.phoneFragment).commit();
        }
        if (step == 1) {
            if (this.codeFragment == null) {
                this.codeFragment = new SignupCodeFragment();
                this.codeFragment.setOnResendListener(new SignupCodeFragment.OnResendListener() { // from class: com.vkontakte.android.PhoneVerificationActivity.5
                    @Override // com.vkontakte.android.fragments.SignupCodeFragment.OnResendListener
                    public void resendCode(boolean voice, Runnable action) {
                        PhoneVerificationActivity.this.requestCode(voice, action);
                    }
                });
                this.codeFragment.setOnNextClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.PhoneVerificationActivity.6
                    @Override // android.view.View.OnClickListener
                    public void onClick(View v) {
                        PhoneVerificationActivity.this.verifyCode(PhoneVerificationActivity.this.codeFragment.getCode());
                    }
                });
            }
            this.codeFragment.setNumber(this.phoneFragment.getNumber());
            FragmentTransaction ft2 = getFragmentManager().beginTransaction();
            ft2.replace(R.id.fragment_wrapper, this.codeFragment).commit();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void requestCode(boolean voice, final Runnable runAfter) {
        new AuthValidatePhone(this.sid, this.number, voice).setCallback(new ResultlessCallback((Context) null) { // from class: com.vkontakte.android.PhoneVerificationActivity.7
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                if (runAfter != null) {
                    runAfter.run();
                }
            }

            @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                if (error.code != 14) {
                    if (error.code == -1) {
                        PhoneVerificationActivity.this.showError(PhoneVerificationActivity.this.getString(R.string.err_text));
                        return;
                    }
                    if (error.code != 1004) {
                        if (error.code == 9 || error.code == 1112) {
                            PhoneVerificationActivity.this.showError(PhoneVerificationActivity.this.getString(R.string.signup_flood));
                            return;
                        }
                        if (error.code == 1000) {
                            PhoneVerificationActivity.this.showError(PhoneVerificationActivity.this.getString(R.string.signup_invalid_phone));
                            return;
                        }
                        if (error.code != 100) {
                            PhoneVerificationActivity.this.showError(PhoneVerificationActivity.this.getString(R.string.unknown_error, new Object[]{error.message, Integer.valueOf(error.code)}));
                            return;
                        }
                        if (error.message.contains("first_name") || error.message.contains("last_name")) {
                            PhoneVerificationActivity.this.showError(PhoneVerificationActivity.this.getString(R.string.signup_invalid_name));
                            PhoneVerificationActivity.this.setStep(0);
                        } else if (error.message.contains("phone")) {
                            PhoneVerificationActivity.this.showError(PhoneVerificationActivity.this.getString(R.string.signup_invalid_phone_format));
                        } else {
                            PhoneVerificationActivity.this.showError(PhoneVerificationActivity.this.getString(R.string.unknown_error, new Object[]{error.message, Integer.valueOf(error.code)}));
                        }
                    }
                }
            }
        }).wrapProgress(this).exec(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void verifyCode(String code) {
        if (code.length() != 0) {
            Intent resultIntent = (Intent) getIntent().getParcelableExtra("result_intent");
            resultIntent.putExtra("code", code);
            startActivityForResult(resultIntent, VERIFY_RESULT);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showError(String err) {
        new VKAlertDialog.Builder(this).setTitle(R.string.error).setMessage(err).setPositiveButton(R.string.ok, (DialogInterface.OnClickListener) null).show();
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        if (this.curStep == 0) {
            super.onBackPressed();
        } else {
            setStep(this.curStep - 1);
        }
    }

    @Override // android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == VERIFY_RESULT && resultCode == -1) {
            setResult(-1);
            finish();
        }
    }
}

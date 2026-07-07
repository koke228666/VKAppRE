package com.vkontakte.android;

import android.app.FragmentTransaction;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import com.vkontakte.android.Auth;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.account.AccountChangePassword;
import com.vkontakte.android.api.auth.AuthRestore;
import com.vkontakte.android.fragments.SignupCodeFragment;
import com.vkontakte.android.fragments.SignupPasswordFragment;
import com.vkontakte.android.fragments.SignupPhoneFragment;
import com.vkontakte.android.ui.ActionBarHacks;
import com.vkontakte.android.ui.ActionBarProgressDrawable;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
public class RestoreActivity extends VKFragmentActivity {
    private static final int[] titles = {R.string.forgot_pass, R.string.signup_code_title, R.string.restore_password_title};
    private String code;
    private SignupCodeFragment codeFragment;
    private String number;
    private String passHash;
    private String password;
    private SignupPasswordFragment passwordFragment;
    private SignupPhoneFragment phoneFragment;
    private ActionBarProgressDrawable progress;
    private ProgressDialog progressDialog;
    private String sid;
    private FrameLayout wrap;
    private int curStep = 0;
    private boolean restoreDone = false;

    @Override // com.vkontakte.android.VKFragmentActivity, android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        this.progressDialog = new ProgressDialog(this);
        this.progressDialog.setMessage(getString(R.string.loading));
        this.progress = new ActionBarProgressDrawable() { // from class: com.vkontakte.android.RestoreActivity.1
            @Override // android.graphics.drawable.Drawable
            public void invalidateSelf() {
                super.invalidateSelf();
                View abv = ActionBarHacks.getActionBar(RestoreActivity.this);
                if (abv != null) {
                    abv.postInvalidate();
                }
            }
        };
        getActionBar().setBackgroundDrawable(this.progress);
        this.progress.setStepCount(3);
        this.wrap = new FrameLayout(this);
        this.wrap.setBackgroundColor(getResources().getColor(R.color.cards_bg));
        this.wrap.setId(R.id.fragment_wrapper);
        this.phoneFragment = new SignupPhoneFragment();
        this.phoneFragment.setOnNextClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.RestoreActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (RestoreActivity.this.phoneFragment.isFilled()) {
                    RestoreActivity.this.number = RestoreActivity.this.phoneFragment.getNumber();
                    RestoreActivity.this.requestCode(RestoreActivity.this.sid, false, new Runnable() { // from class: com.vkontakte.android.RestoreActivity.2.1
                        @Override // java.lang.Runnable
                        public void run() {
                            RestoreActivity.this.setStep(1);
                        }
                    });
                }
            }
        });
        if (getIntent().hasExtra("phone")) {
            this.wrap.postDelayed(new Runnable() { // from class: com.vkontakte.android.RestoreActivity.3
                @Override // java.lang.Runnable
                public void run() {
                    RestoreActivity.this.phoneFragment.setNumber(RestoreActivity.this.getIntent().getStringExtra("phone"));
                }
            }, 200L);
        }
        setContentView(this.wrap);
        FragmentTransaction ft = getFragmentManager().beginTransaction();
        ft.add(R.id.fragment_wrapper, this.phoneFragment).commit();
        this.phoneFragment.setButtonText(getString(R.string.welcome_next));
        this.phoneFragment.setExplainText(getString(R.string.restore_phone_explain));
        this.phoneFragment.setShowForgitButton(true);
    }

    @Override // android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        if (!this.restoreDone) {
            Global.uid = 0;
            Global.accessToken = null;
            Global.secret = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setStep(int step) {
        if (step > this.curStep) {
        }
        this.curStep = step;
        this.wrap.postDelayed(new Runnable() { // from class: com.vkontakte.android.RestoreActivity.4
            @Override // java.lang.Runnable
            public void run() {
                RestoreActivity.this.progress.setStepAnimated(RestoreActivity.this.curStep);
            }
        }, 100L);
        setTitle(titles[step]);
        if (step == 0) {
            FragmentTransaction ft = getFragmentManager().beginTransaction();
            ft.replace(R.id.fragment_wrapper, this.phoneFragment).commit();
        }
        if (step == 1) {
            if (this.codeFragment == null) {
                this.codeFragment = new SignupCodeFragment();
                this.codeFragment.setOnResendListener(new SignupCodeFragment.OnResendListener() { // from class: com.vkontakte.android.RestoreActivity.5
                    @Override // com.vkontakte.android.fragments.SignupCodeFragment.OnResendListener
                    public void resendCode(boolean voice, Runnable action) {
                        RestoreActivity.this.requestCode(RestoreActivity.this.sid, voice, action);
                    }
                });
                this.codeFragment.setOnNextClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.RestoreActivity.6
                    @Override // android.view.View.OnClickListener
                    public void onClick(View v) {
                        RestoreActivity.this.verifyCode(RestoreActivity.this.codeFragment.getCode());
                    }
                });
            }
            this.codeFragment.setNumber(this.phoneFragment.getNumber());
            FragmentTransaction ft2 = getFragmentManager().beginTransaction();
            ft2.replace(R.id.fragment_wrapper, this.codeFragment).commit();
        }
        if (step == 2) {
            if (this.passwordFragment == null) {
                this.passwordFragment = new SignupPasswordFragment();
                this.passwordFragment.setOnNextClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.RestoreActivity.7
                    @Override // android.view.View.OnClickListener
                    public void onClick(View v) {
                        RestoreActivity.this.password = RestoreActivity.this.passwordFragment.getPassword();
                        if (RestoreActivity.this.password.length() < 6) {
                            RestoreActivity.this.showError(RestoreActivity.this.getString(R.string.signup_pass_too_short));
                        } else {
                            RestoreActivity.this.completeRestore();
                        }
                    }
                });
                this.passwordFragment.setExplainText(getString(R.string.restore_password_explain));
            }
            FragmentTransaction ft3 = getFragmentManager().beginTransaction();
            ft3.replace(R.id.fragment_wrapper, this.passwordFragment).commitAllowingStateLoss();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void requestCode(String sid, boolean voice, final Runnable runAfter) {
        new AuthRestore(this.number, sid, voice).setCallback(new Callback<String>() { // from class: com.vkontakte.android.RestoreActivity.8
            @Override // com.vkontakte.android.api.Callback
            public void success(String sid2) {
                RestoreActivity.this.sid = sid2;
                if (runAfter != null) {
                    runAfter.run();
                }
            }

            @Override // com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                if (error.code != 14) {
                    if (error.code == -1) {
                        RestoreActivity.this.showError(RestoreActivity.this.getString(R.string.err_text));
                        return;
                    }
                    if (error.code == 9 || error.code == 1112) {
                        RestoreActivity.this.showError(RestoreActivity.this.getString(R.string.signup_flood));
                        return;
                    }
                    if (error.code == 1000) {
                        RestoreActivity.this.showError(RestoreActivity.this.getString(R.string.signup_invalid_phone));
                        return;
                    }
                    if (error.code == 100) {
                        if (error.message.contains("first_name") || error.message.contains("last_name")) {
                            RestoreActivity.this.showError(RestoreActivity.this.getString(R.string.signup_invalid_name));
                            RestoreActivity.this.setStep(0);
                            return;
                        } else if (error.message.contains("phone")) {
                            RestoreActivity.this.showError(RestoreActivity.this.getString(R.string.signup_invalid_phone_format));
                            return;
                        } else {
                            RestoreActivity.this.showError(RestoreActivity.this.getString(R.string.unknown_error, new Object[]{error.message, Integer.valueOf(error.code)}));
                            return;
                        }
                    }
                    if (error.code != 15) {
                        RestoreActivity.this.showError(RestoreActivity.this.getString(R.string.unknown_error, new Object[]{error.message, Integer.valueOf(error.code)}));
                        return;
                    }
                    if (error.message.contains("user not found")) {
                        RestoreActivity.this.showError(RestoreActivity.this.getString(R.string.error_user_not_found));
                    } else if (error.message.contains("not available")) {
                        RestoreActivity.this.showError(RestoreActivity.this.getString(R.string.error_not_avail_for_user));
                    } else {
                        RestoreActivity.this.showError(RestoreActivity.this.getString(R.string.unknown_error, new Object[]{error.message, Integer.valueOf(error.code)}));
                    }
                }
            }
        }).wrapProgress(this).exec(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void verifyCode(String code) {
        if (code.length() != 0) {
            this.progressDialog.show();
            Auth.authorizeRestoreAsync(this.sid, code, new Auth.AuthResultReceiver() { // from class: com.vkontakte.android.RestoreActivity.9
                @Override // com.vkontakte.android.Auth.AuthResultReceiver
                public void authDone(final int result, final HashMap<String, String> extras) {
                    RestoreActivity.this.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.RestoreActivity.9.1
                        @Override // java.lang.Runnable
                        public void run() {
                            RestoreActivity.this.progressDialog.dismiss();
                            RestoreActivity.this.passHash = (String) extras.get("change_password_hash");
                            if (result == Auth.REAUTH_SUCCESS) {
                                RestoreActivity.this.setStep(2);
                            } else if (Auth.lastError.contains("code")) {
                                RestoreActivity.this.showError(RestoreActivity.this.getString(R.string.signup_code_incorrect));
                            } else {
                                RestoreActivity.this.showError(RestoreActivity.this.getString(R.string.unknown_error, new Object[]{Auth.lastError, 0}));
                            }
                        }
                    });
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void completeRestore() {
        new AccountChangePassword(this.sid, this.passHash, this.password).setCallback(new Callback<AccountChangePassword.Result>() { // from class: com.vkontakte.android.RestoreActivity.10
            @Override // com.vkontakte.android.api.Callback
            public void success(AccountChangePassword.Result result) {
                Auth.setData(result.token, result.secret, Global.uid, true);
                RestoreActivity.this.restoreDone = true;
                RestoreActivity.this.setResult(-1);
                RestoreActivity.this.finish();
            }

            @Override // com.vkontakte.android.api.Callback
            public void fail(final APIRequest.ErrorResponse error) {
                if (error.code != 14) {
                    RestoreActivity.this.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.RestoreActivity.10.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (error.code == 1110) {
                                RestoreActivity.this.showError(RestoreActivity.this.getString(R.string.signup_code_incorrect));
                                return;
                            }
                            if (error.code != 1111) {
                                if (error.code == -1) {
                                    RestoreActivity.this.showError(RestoreActivity.this.getString(R.string.err_text));
                                    return;
                                }
                                if (error.code == 15) {
                                    if (error.message.contains("change_password_hash")) {
                                        RestoreActivity.this.showError(RestoreActivity.this.getString(R.string.error_cphash_obsolete));
                                        return;
                                    } else {
                                        RestoreActivity.this.showError(RestoreActivity.this.getString(R.string.unknown_error, new Object[]{error.message, Integer.valueOf(error.code)}));
                                        return;
                                    }
                                }
                                if (error.code != 100) {
                                    RestoreActivity.this.showError(RestoreActivity.this.getString(R.string.unknown_error, new Object[]{error.message, Integer.valueOf(error.code)}));
                                } else if (error.message.contains("compromised")) {
                                    RestoreActivity.this.showError(RestoreActivity.this.getString(R.string.error_pass_compromised));
                                } else {
                                    RestoreActivity.this.showError(RestoreActivity.this.getString(R.string.unknown_error, new Object[]{error.message, Integer.valueOf(error.code)}));
                                }
                            }
                        }
                    });
                }
            }
        }).wrapProgress(this).exec();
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
}

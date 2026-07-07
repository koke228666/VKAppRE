package com.vkontakte.android;

import android.app.FragmentTransaction;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.auth.AuthConfirm;
import com.vkontakte.android.api.auth.AuthSignup;
import com.vkontakte.android.fragments.SignupCodeFragment;
import com.vkontakte.android.fragments.SignupPasswordFragment;
import com.vkontakte.android.fragments.SignupPhoneFragment;
import com.vkontakte.android.fragments.SignupProfileFragment;
import com.vkontakte.android.ui.ActionBarHacks;
import com.vkontakte.android.ui.ActionBarProgressDrawable;
import com.vkontakte.android.upload.ProfilePhotoUploadTask;
import com.vkontakte.android.upload.Upload;

/* JADX INFO: loaded from: classes.dex */
public class SignupActivity extends VKFragmentActivity {
    private static final int AUTH_RESULT = 204;
    private static final int RESTORE_RESULT = 203;
    private static final int VALIDATION_RESULT = 202;
    private static final int[] titles = {R.string.registration, R.string.signup_phone_title, R.string.signup_code_title, R.string.signup_pass_title};
    private String code;
    private SignupCodeFragment codeFragment;
    private int curStep = 0;
    private String firstName;
    private int gender;
    private String lastName;
    private String number;
    private String password;
    private SignupPasswordFragment passwordFragment;
    private SignupPhoneFragment phoneFragment;
    private String photo;
    private SignupProfileFragment profileFragment;
    private ActionBarProgressDrawable progress;
    private ProgressDialog progressDialog;
    private String sid;
    private FrameLayout wrap;

    @Override // com.vkontakte.android.VKFragmentActivity, android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        this.progressDialog = new ProgressDialog(this);
        this.progressDialog.setMessage(getString(R.string.loading));
        this.progress = new ActionBarProgressDrawable() { // from class: com.vkontakte.android.SignupActivity.1
            @Override // android.graphics.drawable.Drawable
            public void invalidateSelf() {
                super.invalidateSelf();
                View abv = ActionBarHacks.getActionBar(SignupActivity.this);
                if (abv != null) {
                    abv.postInvalidate();
                }
            }
        };
        getActionBar().setBackgroundDrawable(this.progress);
        this.progress.setStepCount(4);
        this.wrap = new FrameLayout(this);
        this.wrap.setBackgroundColor(getResources().getColor(R.color.cards_bg));
        this.wrap.setId(R.id.fragment_wrapper);
        this.profileFragment = new SignupProfileFragment();
        this.profileFragment.setOnNextClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.SignupActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                int f = SignupActivity.this.profileFragment.isFilled();
                if (f == 1) {
                    SignupActivity.this.firstName = SignupActivity.this.profileFragment.getFirstName();
                    SignupActivity.this.lastName = SignupActivity.this.profileFragment.getLastName();
                    SignupActivity.this.gender = SignupActivity.this.profileFragment.getGender();
                    SignupActivity.this.photo = SignupActivity.this.profileFragment.getPhoto();
                    SignupActivity.this.setStep(1);
                    return;
                }
                if (f == 0) {
                    SignupActivity.this.showError(SignupActivity.this.getString(R.string.signup_invalid_name));
                }
            }
        });
        setContentView(this.wrap);
        FragmentTransaction ft = getFragmentManager().beginTransaction();
        ft.add(R.id.fragment_wrapper, this.profileFragment).commit();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setStep(int step) {
        if (step > this.curStep) {
        }
        this.curStep = step;
        this.wrap.postDelayed(new Runnable() { // from class: com.vkontakte.android.SignupActivity.3
            @Override // java.lang.Runnable
            public void run() {
                SignupActivity.this.progress.setStepAnimated(SignupActivity.this.curStep);
            }
        }, 100L);
        setTitle(titles[step]);
        if (step == 0) {
            FragmentTransaction ft = getFragmentManager().beginTransaction();
            ft.replace(R.id.fragment_wrapper, this.profileFragment).commit();
        }
        if (step == 1) {
            if (this.phoneFragment == null) {
                this.phoneFragment = new SignupPhoneFragment();
                this.phoneFragment.setOnNextClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.SignupActivity.4
                    @Override // android.view.View.OnClickListener
                    public void onClick(View v) {
                        if (SignupActivity.this.phoneFragment.isFilled()) {
                            SignupActivity.this.number = SignupActivity.this.phoneFragment.getNumber();
                            SignupActivity.this.requestCode(SignupActivity.this.sid, false, new Runnable() { // from class: com.vkontakte.android.SignupActivity.4.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    SignupActivity.this.setStep(2);
                                }
                            });
                        }
                    }
                });
            }
            FragmentTransaction ft2 = getFragmentManager().beginTransaction();
            ft2.replace(R.id.fragment_wrapper, this.phoneFragment).commit();
        }
        if (step == 2) {
            if (this.codeFragment == null) {
                this.codeFragment = new SignupCodeFragment();
                this.codeFragment.setOnResendListener(new SignupCodeFragment.OnResendListener() { // from class: com.vkontakte.android.SignupActivity.5
                    @Override // com.vkontakte.android.fragments.SignupCodeFragment.OnResendListener
                    public void resendCode(boolean voice, Runnable action) {
                        SignupActivity.this.requestCode(SignupActivity.this.sid, voice, action);
                    }
                });
                this.codeFragment.setOnNextClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.SignupActivity.6
                    @Override // android.view.View.OnClickListener
                    public void onClick(View v) {
                        SignupActivity.this.verifyCode(SignupActivity.this.codeFragment.getCode());
                    }
                });
            }
            this.codeFragment.setNumber(this.phoneFragment.getNumber());
            FragmentTransaction ft3 = getFragmentManager().beginTransaction();
            ft3.replace(R.id.fragment_wrapper, this.codeFragment).commit();
        }
        if (step == 3) {
            if (this.passwordFragment == null) {
                this.passwordFragment = new SignupPasswordFragment();
                this.passwordFragment.setOnNextClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.SignupActivity.7
                    @Override // android.view.View.OnClickListener
                    public void onClick(View v) {
                        SignupActivity.this.password = SignupActivity.this.passwordFragment.getPassword();
                        if (SignupActivity.this.password.length() < 6) {
                            SignupActivity.this.showError(SignupActivity.this.getString(R.string.signup_pass_too_short));
                        } else {
                            SignupActivity.this.completeSignup();
                        }
                    }
                });
            }
            FragmentTransaction ft4 = getFragmentManager().beginTransaction();
            ft4.replace(R.id.fragment_wrapper, this.passwordFragment).commitAllowingStateLoss();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void requestCode(String sid, boolean voice, final Runnable runAfter) {
        new AuthSignup(this.firstName, this.lastName, this.gender, this.number, sid, voice).setCallback(new Callback<String>() { // from class: com.vkontakte.android.SignupActivity.8
            @Override // com.vkontakte.android.api.Callback
            public void success(String sid2) {
                SignupActivity.this.sid = sid2;
                if (runAfter != null) {
                    runAfter.run();
                }
            }

            @Override // com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                if (error.code != 14) {
                    if (error.code == -1) {
                        SignupActivity.this.showError(SignupActivity.this.getString(R.string.err_text));
                        return;
                    }
                    if (error.code == 1004) {
                        new VKAlertDialog.Builder(SignupActivity.this).setTitle(R.string.error).setMessage(R.string.signup_phone_already_used).setPositiveButton(R.string.signup_btn_restore, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.SignupActivity.8.1
                            @Override // android.content.DialogInterface.OnClickListener
                            public void onClick(DialogInterface dialog, int which) {
                                Intent intent = new Intent(SignupActivity.this, (Class<?>) RestoreActivity.class);
                                intent.putExtra("phone", SignupActivity.this.number);
                                SignupActivity.this.startActivityForResult(intent, 203);
                            }
                        }).setNegativeButton(R.string.ok, (DialogInterface.OnClickListener) null).show();
                        return;
                    }
                    if (error.code == 9 || error.code == 1112) {
                        SignupActivity.this.showError(SignupActivity.this.getString(R.string.signup_flood));
                        return;
                    }
                    if (error.code == 1000) {
                        SignupActivity.this.showError(SignupActivity.this.getString(R.string.signup_invalid_phone));
                        return;
                    }
                    if (error.code != 100) {
                        SignupActivity.this.showError(SignupActivity.this.getString(R.string.unknown_error, new Object[]{error.message, Integer.valueOf(error.code)}));
                        return;
                    }
                    if (error.message.contains("first_name") || error.message.contains("last_name")) {
                        SignupActivity.this.showError(SignupActivity.this.getString(R.string.signup_invalid_name));
                        SignupActivity.this.setStep(0);
                    } else if (error.message.contains("phone")) {
                        SignupActivity.this.showError(SignupActivity.this.getString(R.string.signup_invalid_phone_format));
                    } else {
                        SignupActivity.this.showError(SignupActivity.this.getString(R.string.unknown_error, new Object[]{error.message, Integer.valueOf(error.code)}));
                    }
                }
            }
        }).wrapProgress(this).exec(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void verifyCode(final String code) {
        if (code.length() != 0) {
            new AuthConfirm(this.number, code, null).setCallback(new Callback<Integer>() { // from class: com.vkontakte.android.SignupActivity.9
                @Override // com.vkontakte.android.api.Callback
                public void success(Integer uid) {
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse error) {
                    if (error.code != 14) {
                        if (error.code == 1110) {
                            SignupActivity.this.showError(SignupActivity.this.getString(R.string.signup_code_incorrect));
                            return;
                        }
                        if (error.code == 1111) {
                            SignupActivity.this.setStep(3);
                            SignupActivity.this.code = code;
                        } else if (error.code == -1) {
                            SignupActivity.this.showError(SignupActivity.this.getString(R.string.err_text));
                        } else {
                            SignupActivity.this.showError(SignupActivity.this.getString(R.string.unknown_error, new Object[]{error.message, Integer.valueOf(error.code)}));
                        }
                    }
                }
            }).wrapProgress(this).exec(this);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void completeSignup() {
        new AuthConfirm(this.number, this.code, this.password).setCallback(new Callback<Integer>() { // from class: com.vkontakte.android.SignupActivity.10
            @Override // com.vkontakte.android.api.Callback
            public void success(Integer uid) {
                Intent intent = new Intent(SignupActivity.this, (Class<?>) TransientAuthActivity.class);
                intent.putExtra("login", SignupActivity.this.number);
                intent.putExtra("password", SignupActivity.this.password);
                SignupActivity.this.startActivityForResult(intent, SignupActivity.AUTH_RESULT);
            }

            @Override // com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                if (error.code != 14) {
                    if (error.code == 1110) {
                        SignupActivity.this.showError(SignupActivity.this.getString(R.string.signup_code_incorrect));
                    } else if (error.code != 1111) {
                        if (error.code == -1) {
                            SignupActivity.this.showError(SignupActivity.this.getString(R.string.err_text));
                        } else {
                            SignupActivity.this.showError(SignupActivity.this.getString(R.string.unknown_error, new Object[]{error.message, Integer.valueOf(error.code)}));
                        }
                    }
                }
            }
        }).wrapProgress(this).exec(this);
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
    protected void onActivityResult(int requestCode, int resultCode, final Intent intent) {
        super.onActivityResult(requestCode, resultCode, intent);
        if (requestCode == VALIDATION_RESULT && resultCode == -1) {
            this.progressDialog.show();
            new Thread(new Runnable() { // from class: com.vkontakte.android.SignupActivity.11
                @Override // java.lang.Runnable
                public void run() {
                    Auth.setData(intent.getStringExtra("access_token"), intent.getStringExtra("secret"), intent.getIntExtra("user_id", 0), true);
                    SignupActivity.this.setResult(-1);
                    SignupActivity.this.finish();
                }
            }).start();
        }
        if (requestCode == 203 && resultCode == -1) {
            setResult(-1);
            finish();
        }
        if (requestCode == AUTH_RESULT) {
            setResult(-1);
            finish();
            if (this.photo != null) {
                Upload.start(this, new ProfilePhotoUploadTask(this, this.photo, Global.uid, true));
            }
        }
    }
}

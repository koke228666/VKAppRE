package com.vkontakte.android;

import android.accounts.AccountAuthenticatorActivity;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.webkit.WebView;
import com.facebook.Session;
import com.facebook.SessionState;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.api.auth.AuthExternalCheckAuth;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import com.vkontakte.android.upload.ProfilePhotoUploadTask;
import com.vkontakte.android.upload.Upload;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class AuthActivity extends AccountAuthenticatorActivity {
    private static final int AUTH_RESULT = 502;
    private static final int EXTERNAL_AUTH_RESULT = 504;
    private static final int EXTERNAL_REGISTER_RESULT = 503;
    private static final int REGISTER_RESULT = 500;
    private static final int VALIDATION_RESULT = 501;
    public static boolean active = false;
    boolean authDone = false;
    private String photo;
    ProgressDialog progress;
    WebView webview;

    @Override // android.accounts.AccountAuthenticatorActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.progress = new ProgressDialog(this);
        this.progress.setMessage(getString(R.string.loading));
        getWindow().setBackgroundDrawable(new ColorDrawable(0));
        SharedPreferences prefs = getSharedPreferences(null, 0);
        if (prefs.contains(GiftCategoryFragment.Extra.User) && prefs.getInt(GiftCategoryFragment.Extra.User, 0) > 0) {
            if (Build.VERSION.SDK_INT >= 11) {
                setTheme(android.R.style.Theme_Holo);
            }
            new VKAlertDialog.Builder(this).setTitle(R.string.error).setMessage(R.string.already_logged_in).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.AuthActivity.2
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    AuthActivity.this.finish();
                }
            }).setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vkontakte.android.AuthActivity.1
                @Override // android.content.DialogInterface.OnCancelListener
                public void onCancel(DialogInterface dialog) {
                    AuthActivity.this.finish();
                }
            }).show();
            return;
        }
        requestWindowFeature(1);
        setContentView(R.layout.auth);
        findViewById(R.id.auth_login_btn).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.AuthActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Intent intent = new Intent(AuthActivity.this, (Class<?>) LoginActivity.class);
                AuthActivity.this.startActivityForResult(intent, 502);
            }
        });
        findViewById(R.id.auth_signup_btn).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.AuthActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Intent intent = new Intent(AuthActivity.this, (Class<?>) SignupActivity.class);
                AuthActivity.this.startActivityForResult(intent, AuthActivity.REGISTER_RESULT);
            }
        });
        findViewById(R.id.auth_fb_btn).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.AuthActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                AuthActivity.this.doFacebookAuth();
            }
        });
        if (Arrays.asList("ru", "ua").contains(Global.getDeviceLang())) {
            findViewById(R.id.auth_fb_btn).setVisibility(8);
            findViewById(R.id.auth_or_wrap).setVisibility(8);
        }
        active = true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doFacebookAuth() {
        Session session = Session.openActiveSession((Activity) this, false, (List<String>) Arrays.asList("email", "user_birthday"), (Session.StatusCallback) null);
        if (session != null) {
            session.closeAndClearTokenInformation();
        }
        Session.StatusCallback statusCallback = new Session.StatusCallback() { // from class: com.vkontakte.android.AuthActivity.6
            @Override // com.facebook.Session.StatusCallback
            public void call(Session session2, SessionState state, Exception exception) {
                if (session2.isOpened()) {
                    String token = session2.getAccessToken();
                    AuthActivity.this.doExternalSignup("facebook", token);
                    session2.removeCallback(this);
                    session2.close();
                }
            }
        };
        Session.openActiveSession((Activity) this, true, (List<String>) Arrays.asList("email", "user_birthday"), statusCallback);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doExternalSignup(String service, String token) {
        HashMap<String, String> xargs = new HashMap<>();
        xargs.put("vk_external_token", token);
        xargs.put("vk_service", service);
        Intent intent = new Intent(this, (Class<?>) TransientAuthActivity.class);
        intent.putExtra("grant_type", "vk_external_auth");
        intent.putExtra("xargs", xargs);
        startActivityForResult(intent, 504);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void pollExternalSignup(final String sid) {
        new AuthExternalCheckAuth(sid).setCallback(new AuthExternalCheckAuth.Callback() { // from class: com.vkontakte.android.AuthActivity.7
            @Override // com.vkontakte.android.api.auth.AuthExternalCheckAuth.Callback
            public void success(String firstName, String lastName, String email, String extID, String photo, boolean needVerify) {
                AuthActivity.this.progress.dismiss();
                AuthActivity.this.progress.setMessage(AuthActivity.this.getString(R.string.loading));
                Intent intent = new Intent(AuthActivity.this, (Class<?>) PhoneVerificationActivity.class);
                intent.putExtra("first_name", firstName);
                intent.putExtra("last_name", lastName);
                intent.putExtra("email", email);
                intent.putExtra("external_id", extID);
                intent.putExtra("photo", photo);
                intent.putExtra("need_verify", needVerify);
                intent.putExtra("sid", sid);
                AuthActivity.this.startActivityForResult(intent, 503);
            }

            @Override // com.vkontakte.android.api.auth.AuthExternalCheckAuth.Callback
            public void tryLater() {
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.vkontakte.android.AuthActivity.7.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (AuthActivity.this.progress.isShowing()) {
                            AuthActivity.this.pollExternalSignup(sid);
                        }
                    }
                }, 1000L);
            }

            @Override // com.vkontakte.android.api.auth.AuthExternalCheckAuth.Callback
            public void fail(int ecode, String emsg) {
                AuthActivity.this.progress.dismiss();
                AuthActivity.this.progress.setMessage(AuthActivity.this.getString(R.string.loading));
                AlertDialog.Builder title = new VKAlertDialog.Builder(AuthActivity.this).setTitle(R.string.error);
                if (ecode < 0) {
                    emsg = AuthActivity.this.getString(R.string.err_text);
                }
                title.setMessage(emsg).setPositiveButton(R.string.ok, (DialogInterface.OnClickListener) null).show();
            }
        }).exec(this);
    }

    @Override // android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        active = false;
    }

    @Override // android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int code, KeyEvent evt) {
        if (code != 4) {
            return super.onKeyDown(code, evt);
        }
        setResult(0);
        finish();
        return true;
    }

    public void authDone(int result, HashMap<String, String> extras) {
        if (result == Auth.REAUTH_SUCCESS) {
            runOnUiThread(new Runnable() { // from class: com.vkontakte.android.AuthActivity.8
                @Override // java.lang.Runnable
                public void run() {
                    Log.i("vk", "Will upload photo " + AuthActivity.this.photo);
                    try {
                        InputMethodManager imm = (InputMethodManager) AuthActivity.this.getSystemService("input_method");
                        imm.hideSoftInputFromWindow(AuthActivity.this.getCurrentFocus().getWindowToken(), 0);
                    } catch (Exception e) {
                    }
                    AuthActivity.this.setResult(-1);
                    if (AuthActivity.this.getIntent().hasExtra("accountAuthenticatorResponse")) {
                        try {
                            AuthActivity.this.getIntent().getParcelableExtra("accountAuthenticatorResponse");
                            Bundle res = new Bundle();
                            res.putString("authAccount", VKApplication.context.getSharedPreferences(null, 0).getString("username", ""));
                            res.putString("accountType", Auth.ACCOUNT_TYPE);
                            AuthActivity.this.setAccountAuthenticatorResult(res);
                        } catch (Exception e2) {
                        }
                    }
                    if (AuthActivity.this.photo != null) {
                        Upload.start(AuthActivity.this, new ProfilePhotoUploadTask(AuthActivity.this, AuthActivity.this.photo, Global.uid, false));
                    }
                    AuthActivity.this.photo = null;
                    AuthActivity.this.finish();
                }
            });
        }
    }

    private void openBrowser(String url) {
        Intent intent = new Intent(this, (Class<?>) ValidationActivity.class);
        intent.putExtra("url", url);
        intent.putExtra("return_result", true);
        startActivityForResult(intent, 501);
    }

    @Override // android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, final Intent intent) {
        if (requestCode == REGISTER_RESULT) {
            if (resultCode == -1) {
                authDone(Auth.REAUTH_SUCCESS, null);
                return;
            }
            return;
        }
        if (requestCode == 502) {
            if (resultCode == -1) {
                authDone(Auth.REAUTH_SUCCESS, null);
                return;
            }
            return;
        }
        if (requestCode == 501) {
            if (resultCode == -1) {
                this.progress.show();
                new Thread(new Runnable() { // from class: com.vkontakte.android.AuthActivity.9
                    @Override // java.lang.Runnable
                    public void run() {
                        Auth.setData(intent.getStringExtra("access_token"), intent.getStringExtra("secret"), intent.getIntExtra("user_id", 0), true);
                        AuthActivity.this.authDone(Auth.REAUTH_SUCCESS, null);
                    }
                }).start();
                return;
            }
            return;
        }
        if (requestCode == 503) {
            if (resultCode == -1) {
                Intent intent1 = new Intent(this, (Class<?>) LoginActivity.class);
                intent1.putExtra("login", intent.getStringExtra("login"));
                intent1.putExtra("password", intent.getStringExtra("password"));
                intent1.putExtra("autologin", true);
                startActivityForResult(intent1, 502);
                return;
            }
            return;
        }
        if (requestCode == 504) {
            if (resultCode == -1) {
                setResult(-1);
                finish();
                return;
            }
            return;
        }
        if (Session.getActiveSession() != null) {
            Session.getActiveSession().onActivityResult(this, requestCode, resultCode, intent);
        }
    }
}

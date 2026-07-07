package com.vkontakte.android;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import com.facebook.AppEventsConstants;
import com.vkontakte.android.Auth;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.fragments.AuthCheckFragment;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
public class TransientAuthActivity extends VKActivity implements Auth.AuthResultReceiver, AuthCheckFragment.OnCodeSubmitListener {
    private static final int PHONE_VALIDATION_RESULT = 203;
    private static final int VALIDATION_RESULT = 202;
    private HashMap<String, String> authcheckExtra;
    private boolean destroyed = false;
    private boolean dismissed = false;
    private String lastCode;
    private ProgressDialog progress;

    @Override // com.vkontakte.android.VKActivity, android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        this.progress = new ProgressDialog(this) { // from class: com.vkontakte.android.TransientAuthActivity.1
            @Override // android.app.Dialog, android.content.DialogInterface
            public void dismiss() {
                TransientAuthActivity.this.dismissed = true;
                super.dismiss();
            }
        };
        this.progress.setMessage(getIntent().hasExtra("progress_message") ? getIntent().getStringExtra("progress_message") : getResources().getString(R.string.loading));
        this.progress.setCancelable(getIntent().getBooleanExtra("cancelable", false));
        this.progress.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.vkontakte.android.TransientAuthActivity.2
            @Override // android.content.DialogInterface.OnDismissListener
            public void onDismiss(DialogInterface dialog) {
                if (TransientAuthActivity.this.dismissed) {
                    TransientAuthActivity.this.dismissed = false;
                } else {
                    TransientAuthActivity.this.setResult(0);
                    TransientAuthActivity.this.finish();
                }
            }
        });
        doAuth();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doAuth() {
        doAuth((HashMap) getIntent().getSerializableExtra("xargs"));
    }

    private void doAuth(HashMap<String, String> xargs) {
        this.progress.show();
        if (Build.VERSION.SDK_INT < 21) {
            this.progress.getWindow().setBackgroundDrawableResource(R.drawable.transparent);
        }
        HashMap<String, String> args = new HashMap<>();
        String hash = getSharedPreferences("2fa", 0).getString("trusted_hash", null);
        if (hash != null) {
            args.put("trusted_hash", hash);
        }
        if (getIntent().hasExtra("code")) {
            args.put("vk_code", getIntent().getStringExtra("code"));
        }
        if (xargs != null) {
            args.putAll(xargs);
        }
        Auth.authorizeAsync(getIntent().getStringExtra("login"), getIntent().getStringExtra("password"), this, args, getIntent().hasExtra("grant_type") ? getIntent().getStringExtra("grant_type") : "password", getIntent().getBooleanExtra("persist", true));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void open2FA(HashMap<String, String> params) {
        AuthCheckFragment acf = new AuthCheckFragment();
        Bundle args = new Bundle();
        args.putString("phone", params.get("phone"));
        args.putBoolean("sms", params.get("type").equals("2fa_sms"));
        args.putString("sid", params.get("sid"));
        if (params.containsKey("code")) {
            args.putString("code", params.get("code"));
        }
        acf.setArguments(args);
        acf.show(getFragmentManager(), "2fa");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openBrowser(String url) {
        Intent intent = new Intent(this, (Class<?>) ValidationActivity.class);
        intent.putExtra("url", url);
        intent.putExtra("return_result", true);
        startActivityForResult(intent, VALIDATION_RESULT);
    }

    @Override // com.vkontakte.android.Auth.AuthResultReceiver
    public void authDone(final int result, final HashMap<String, String> extra) {
        if (result == Auth.REAUTH_SUCCESS) {
            setResult(-1);
            finish();
        } else {
            runOnUiThread(new Runnable() { // from class: com.vkontakte.android.TransientAuthActivity.3
                @Override // java.lang.Runnable
                public void run() {
                    if (result == Auth.REAUTH_PROCESSING) {
                        TransientAuthActivity.this.pollNext();
                        return;
                    }
                    TransientAuthActivity.this.progress.dismiss();
                    if (result != Auth.REAUTH_CANCELED) {
                        if (result == Auth.REAUTH_OPEN_BROWSER) {
                            String type = (String) extra.get("type");
                            if ("phone".equals(type)) {
                                Intent intent = new Intent(TransientAuthActivity.this, (Class<?>) PhoneVerificationActivity.class);
                                intent.putExtra("sid", (String) extra.get("sid"));
                                intent.putExtra("name", (String) extra.get("ext_user_name"));
                                intent.putExtra("photo", (String) extra.get("ext_user_photo"));
                                intent.putExtra("result_intent", TransientAuthActivity.this.getIntent());
                                TransientAuthActivity.this.startActivityForResult(intent, 203);
                                return;
                            }
                            if ("2fa_app".equals(type) || "2fa_sms".equals(type)) {
                                TransientAuthActivity.this.open2FA(TransientAuthActivity.this.authcheckExtra = extra);
                                return;
                            } else if (extra.containsKey("url")) {
                                TransientAuthActivity.this.openBrowser((String) extra.get("url"));
                                return;
                            }
                        }
                        String msg = TransientAuthActivity.this.getResources().getString(result == Auth.REAUTH_ERROR_INCORRECT_PASSWORD ? R.string.auth_error : R.string.auth_error_network);
                        Runnable _onDismiss = null;
                        if (result == Auth.REAUTH_ERROR_INCORRECT_PASSWORD) {
                            msg = msg + " (" + TransientAuthActivity.this.getResources().getString(R.string.error) + ": " + Auth.lastError + ")";
                            if (Auth.lastError.contains("code is invalid") || Auth.lastError.contains("wrong code")) {
                                msg = TransientAuthActivity.this.getString(R.string.auth_wrong_code);
                                _onDismiss = new Runnable() { // from class: com.vkontakte.android.TransientAuthActivity.3.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        TransientAuthActivity.this.authcheckExtra.put("code", TransientAuthActivity.this.lastCode);
                                        TransientAuthActivity.this.open2FA(TransientAuthActivity.this.authcheckExtra);
                                    }
                                };
                            } else if (Auth.lastError.contains("too") && Auth.lastError.contains("tries")) {
                                msg = TransientAuthActivity.this.getString(R.string.auth_out_of_tries);
                            } else if (Auth.lastError.contains("email") && Auth.lastError.contains("registered")) {
                                msg = TransientAuthActivity.this.getString(R.string.external_auth_email_taken);
                            }
                        }
                        final Runnable onDismiss = _onDismiss;
                        AlertDialog dlg = new VKAlertDialog.Builder(TransientAuthActivity.this).setMessage(msg).setTitle(R.string.auth_error_title).setPositiveButton(R.string.ok, (DialogInterface.OnClickListener) null).show();
                        dlg.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.vkontakte.android.TransientAuthActivity.3.2
                            @Override // android.content.DialogInterface.OnDismissListener
                            public void onDismiss(DialogInterface dialog) {
                                if (onDismiss != null) {
                                    onDismiss.run();
                                } else {
                                    TransientAuthActivity.this.setResult(0);
                                    TransientAuthActivity.this.finish();
                                }
                            }
                        });
                    }
                }
            });
        }
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        this.destroyed = true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void pollNext() {
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.vkontakte.android.TransientAuthActivity.4
            @Override // java.lang.Runnable
            public void run() {
                if (!TransientAuthActivity.this.destroyed) {
                    TransientAuthActivity.this.doAuth();
                }
            }
        }, 1000L);
    }

    @Override // com.vkontakte.android.fragments.AuthCheckFragment.OnCodeSubmitListener
    public void onCodeSubmit(String code) {
        HashMap<String, String> args = new HashMap<>();
        args.put("code", code);
        this.lastCode = code;
        doAuth(args);
    }

    @Override // com.vkontakte.android.fragments.AuthCheckFragment.OnCodeSubmitListener
    public void onRetry(boolean forceSMS) {
        HashMap<String, String> xtras = new HashMap<>();
        if (forceSMS) {
            xtras.put("force_sms", AppEventsConstants.EVENT_PARAM_VALUE_YES);
        }
        doAuth(xtras);
    }

    @Override // com.vkontakte.android.fragments.AuthCheckFragment.OnCodeSubmitListener
    public void onCancel() {
        setResult(0);
        finish();
    }

    @Override // android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, final Intent intent) {
        if (requestCode == VALIDATION_RESULT) {
            if (resultCode == -1) {
                this.progress.show();
                new Thread(new Runnable() { // from class: com.vkontakte.android.TransientAuthActivity.5
                    @Override // java.lang.Runnable
                    public void run() {
                        Auth.setData(intent.getStringExtra("access_token"), intent.getStringExtra("secret"), intent.getIntExtra("user_id", 0), true);
                        TransientAuthActivity.this.authDone(Auth.REAUTH_SUCCESS, null);
                    }
                }).start();
            } else {
                setResult(0);
                finish();
            }
        }
        if (requestCode == 203) {
            setResult(resultCode);
            finish();
        }
    }
}

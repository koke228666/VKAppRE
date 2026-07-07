package com.vkontakte.android;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.account.AccountChangePassword;

/* JADX INFO: loaded from: classes.dex */
public class ChangePasswordActivity extends Activity {
    private AlertDialog dlg;
    private TextWatcher textListener = new TextWatcher() { // from class: com.vkontakte.android.ChangePasswordActivity.1
        @Override // android.text.TextWatcher
        public void afterTextChanged(Editable arg0) {
            String old = ((TextView) ChangePasswordActivity.this.view.findViewById(R.id.old_password)).getText().toString();
            String new1 = ((TextView) ChangePasswordActivity.this.view.findViewById(R.id.new_password)).getText().toString();
            String new2 = ((TextView) ChangePasswordActivity.this.view.findViewById(R.id.new_password2)).getText().toString();
            ChangePasswordActivity.this.dlg.getButton(-1).setEnabled(old.length() > 0 && new1.length() > 0 && new2.length() > 0);
        }

        @Override // android.text.TextWatcher
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override // android.text.TextWatcher
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }
    };
    private View view;

    @Override // android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        this.view = View.inflate(this, R.layout.change_password, null);
        ((TextView) this.view.findViewById(R.id.old_password)).setTypeface(Typeface.DEFAULT);
        ((TextView) this.view.findViewById(R.id.new_password)).setTypeface(Typeface.DEFAULT);
        ((TextView) this.view.findViewById(R.id.new_password2)).setTypeface(Typeface.DEFAULT);
        ((TextView) this.view.findViewById(R.id.old_password)).addTextChangedListener(this.textListener);
        ((TextView) this.view.findViewById(R.id.new_password)).addTextChangedListener(this.textListener);
        ((TextView) this.view.findViewById(R.id.new_password2)).addTextChangedListener(this.textListener);
        this.dlg = new VKAlertDialog.Builder(this).setTitle(R.string.change_password).setView(this.view).setPositiveButton(R.string.ok, (DialogInterface.OnClickListener) null).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).show();
        this.dlg.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.vkontakte.android.ChangePasswordActivity.2
            @Override // android.content.DialogInterface.OnDismissListener
            public void onDismiss(DialogInterface dialog) {
                ChangePasswordActivity.this.finish();
            }
        });
        this.dlg.getButton(-1).setEnabled(false);
        this.dlg.getButton(-1).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.ChangePasswordActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                String old = ((TextView) ChangePasswordActivity.this.view.findViewById(R.id.old_password)).getText().toString();
                String new1 = ((TextView) ChangePasswordActivity.this.view.findViewById(R.id.new_password)).getText().toString();
                String new2 = ((TextView) ChangePasswordActivity.this.view.findViewById(R.id.new_password2)).getText().toString();
                if (old.length() >= 4) {
                    if (!new1.equals(new2)) {
                        Toast.makeText(ChangePasswordActivity.this, R.string.passwords_not_match, 0).show();
                    } else if (new1.length() >= 6) {
                        ChangePasswordActivity.this.changePassword(old, new1);
                    } else {
                        Toast.makeText(ChangePasswordActivity.this, R.string.signup_pass_too_short, 0).show();
                    }
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void changePassword(String old, String nw) {
        new AccountChangePassword(old, nw).setCallback(new SimpleCallback<AccountChangePassword.Result>(this) { // from class: com.vkontakte.android.ChangePasswordActivity.4
            @Override // com.vkontakte.android.api.Callback
            public void success(AccountChangePassword.Result result) {
                Auth.setData(result.token, result.secret, Global.uid, true);
                ChangePasswordActivity.this.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.ChangePasswordActivity.4.1
                    @Override // java.lang.Runnable
                    public void run() {
                        Toast.makeText(ChangePasswordActivity.this, R.string.password_changed, 0).show();
                        ChangePasswordActivity.this.finish();
                    }
                });
            }

            @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                if (error.code == 15) {
                    ChangePasswordActivity.this.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.ChangePasswordActivity.4.2
                        @Override // java.lang.Runnable
                        public void run() {
                            Toast.makeText(ChangePasswordActivity.this, R.string.old_password_incorrect, 0).show();
                        }
                    });
                } else {
                    super.fail(error);
                }
            }
        }).wrapProgress(this).exec();
    }
}

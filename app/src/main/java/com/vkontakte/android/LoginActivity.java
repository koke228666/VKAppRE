package com.vkontakte.android;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import com.vkontakte.android.ui.Fonts;

/* JADX INFO: loaded from: classes.dex */
public class LoginActivity extends VKActivity {
    private static final int AUTH_RESULT = 204;
    private static final int RESTORE_RESULT = 203;

    @Override // com.vkontakte.android.VKActivity, android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.login);
        ((EditText) findViewById(R.id.auth_pass)).setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: com.vkontakte.android.LoginActivity.1
            @Override // android.widget.TextView.OnEditorActionListener
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                LoginActivity.this.doAuth();
                return true;
            }
        });
        findViewById(R.id.auth_btn).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.LoginActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                LoginActivity.this.doAuth();
            }
        });
        findViewById(R.id.auth_forgot).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.LoginActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, (Class<?>) RestoreActivity.class);
                LoginActivity.this.startActivityForResult(intent, 203);
            }
        });
        ((EditText) findViewById(R.id.auth_pass)).setTypeface(Typeface.SANS_SERIF);
        ((TextView) findViewById(R.id.auth_forgot)).setTypeface(Fonts.getRobotoLight());
        if (getIntent().hasExtra("login")) {
            ((TextView) findViewById(R.id.auth_login)).setText(getIntent().getStringExtra("login"));
        }
        if (getIntent().hasExtra("password")) {
            ((TextView) findViewById(R.id.auth_pass)).setText(getIntent().getStringExtra("password"));
        }
        if (getIntent().getBooleanExtra("autologin", false)) {
            doAuth();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doAuth() {
        String login = ((EditText) findViewById(R.id.auth_login)).getText().toString();
        String pass = ((EditText) findViewById(R.id.auth_pass)).getText().toString();
        if (login.length() != 0 && pass.length() != 0) {
            findViewById(R.id.auth_btn).setEnabled(false);
            Intent intent = new Intent(this, (Class<?>) TransientAuthActivity.class);
            intent.putExtra("login", login);
            intent.putExtra("password", pass);
            startActivityForResult(intent, AUTH_RESULT);
        }
    }

    @Override // android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == 203 && resultCode == -1) {
            setResult(-1);
            finish();
        }
        if (requestCode == 203 && resultCode == 1) {
            openBrowser("https://oauth.vk.com/restore?scope=nohttps,all&client_id=2274003&client_secret=hHbZxrka2uZ6jB1inYsH");
        }
        if (requestCode == AUTH_RESULT) {
            if (resultCode == -1) {
                setResult(-1);
                finish();
            }
            findViewById(R.id.auth_btn).setEnabled(true);
        }
    }

    private void openBrowser(String url) {
        Intent intent = new Intent(this, (Class<?>) ValidationActivity.class);
        intent.putExtra("url", url);
        intent.putExtra("return_result", true);
        startActivityForResult(intent, AUTH_RESULT);
    }
}

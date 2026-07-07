package com.vkontakte.android.fragments;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import com.vkontakte.android.R;
import com.vkontakte.android.ui.Fonts;

/* JADX INFO: loaded from: classes.dex */
public class SignupPasswordFragment extends VKFragment {
    private View.OnClickListener btnClickListener;
    private String explainText;
    private long initTime;
    private View view;

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle b) {
        super.onCreate(b);
        if (b != null) {
            this.initTime = b.getLong("init_time");
        } else {
            this.initTime = System.currentTimeMillis();
        }
    }

    public void setOnNextClickListener(View.OnClickListener l) {
        this.btnClickListener = l;
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        this.view = inflater.inflate(R.layout.signup_password, (ViewGroup) null);
        ((TextView) this.view.findViewById(R.id.signup_pass_text)).setTypeface(Fonts.getRobotoLight());
        if (this.explainText != null) {
            ((TextView) this.view.findViewById(R.id.signup_pass_text)).setText(this.explainText);
        }
        this.view.findViewById(R.id.signup_btn_next).setOnClickListener(this.btnClickListener);
        this.view.findViewById(R.id.signup_pass_edit).requestFocus();
        ((EditText) this.view.findViewById(R.id.signup_pass_edit)).setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: com.vkontakte.android.fragments.SignupPasswordFragment.1
            @Override // android.widget.TextView.OnEditorActionListener
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (SignupPasswordFragment.this.btnClickListener != null) {
                    SignupPasswordFragment.this.btnClickListener.onClick(v);
                    return false;
                }
                return false;
            }
        });
        return this.view;
    }

    public void setExplainText(String txt) {
        this.explainText = txt;
        if (this.view != null) {
            ((TextView) this.view.findViewById(R.id.signup_pass_text)).setText(txt);
        }
    }

    public String getPassword() {
        return ((TextView) this.view.findViewById(R.id.signup_pass_edit)).getText().toString();
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onDestroyView() {
        super.onDestroyView();
        this.view = null;
    }
}

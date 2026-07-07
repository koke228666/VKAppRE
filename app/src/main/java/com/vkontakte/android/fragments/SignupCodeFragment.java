package com.vkontakte.android.fragments;

import android.animation.LayoutTransition;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.telephony.SmsMessage;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.TypefaceSpan;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import com.vkontakte.android.R;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.ui.Fonts;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public class SignupCodeFragment extends VKFragment {
    private View.OnClickListener btnClickListener;
    private long initTime;
    private OnResendListener listener;
    private String phoneNumber;
    private BroadcastReceiver receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.fragments.SignupCodeFragment.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if ("android.provider.Telephony.SMS_RECEIVED".equals(intent.getAction())) {
                Object[] pdus = (Object[]) intent.getExtras().get("pdus");
                SmsMessage sms = SmsMessage.createFromPdu((byte[]) pdus[0]);
                if (sms.getTimestampMillis() > SignupCodeFragment.this.initTime) {
                    String msg = sms.getMessageBody();
                    Pattern ptn = Pattern.compile(": ([0-9a-z]+).+(?:VK|ВКонтакте)", 40);
                    Matcher m = ptn.matcher(msg);
                    if (m.find()) {
                        String code = m.group(1);
                        ((TextView) SignupCodeFragment.this.view.findViewById(R.id.signup_code_edit)).setText(code);
                        SignupCodeFragment.this.view.findViewById(R.id.signup_btn_next).performClick();
                    }
                }
            }
        }
    };
    private View view;

    public interface OnResendListener {
        void resendCode(boolean z, Runnable runnable);
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle b) {
        super.onCreate(b);
        if (b != null) {
            this.initTime = b.getLong("init_time");
        } else {
            this.initTime = System.currentTimeMillis();
        }
        IntentFilter filter = new IntentFilter();
        filter.addAction("android.provider.Telephony.SMS_RECEIVED");
        VKApplication.context.registerReceiver(this.receiver, filter);
    }

    @Override // android.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        try {
            VKApplication.context.unregisterReceiver(this.receiver);
        } catch (Exception e) {
        }
    }

    public void setNumber(String n) {
        this.phoneNumber = n;
    }

    public void setOnNextClickListener(View.OnClickListener l) {
        this.btnClickListener = l;
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        this.view = inflater.inflate(R.layout.signup_code, (ViewGroup) null);
        ((TextView) this.view.findViewById(R.id.signup_code_text1)).setTypeface(Fonts.getRobotoLight());
        ((TextView) this.view.findViewById(R.id.signup_code_text2)).setTypeface(Fonts.getRobotoLight());
        ((TextView) this.view.findViewById(R.id.signup_code_call_sent)).setTypeface(Fonts.getRobotoLight());
        if (Build.VERSION.SDK_INT >= 16) {
            LayoutTransition trans = new LayoutTransition();
            trans.enableTransitionType(4);
            ((ViewGroup) ((ViewGroup) this.view).getChildAt(0)).setLayoutTransition(trans);
        }
        this.view.findViewById(R.id.signup_btn_next).setOnClickListener(this.btnClickListener);
        this.view.postDelayed(new TimeUpdater(), 500L);
        this.view.findViewById(R.id.signup_code_edit_btn).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.SignupCodeFragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SignupCodeFragment.this.getActivity().onBackPressed();
            }
        });
        ((TextView) this.view.findViewById(R.id.signup_code_number)).setText(this.phoneNumber);
        this.view.findViewById(R.id.signup_code_call_btn).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.SignupCodeFragment.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (SignupCodeFragment.this.listener != null) {
                    SignupCodeFragment.this.listener.resendCode(true, new Runnable() { // from class: com.vkontakte.android.fragments.SignupCodeFragment.3.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (SignupCodeFragment.this.view != null) {
                                SignupCodeFragment.this.view.findViewById(R.id.signup_code_call_btn).setVisibility(8);
                                SignupCodeFragment.this.view.findViewById(R.id.signup_code_call_sent).setVisibility(0);
                            }
                        }
                    });
                }
            }
        });
        this.view.findViewById(R.id.signup_code_edit).requestFocus();
        ((EditText) this.view.findViewById(R.id.signup_code_edit)).setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: com.vkontakte.android.fragments.SignupCodeFragment.4
            @Override // android.widget.TextView.OnEditorActionListener
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (SignupCodeFragment.this.btnClickListener != null) {
                    SignupCodeFragment.this.btnClickListener.onClick(v);
                    return false;
                }
                return false;
            }
        });
        return this.view;
    }

    public String getCode() {
        return ((TextView) this.view.findViewById(R.id.signup_code_edit)).getText().toString();
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onDestroyView() {
        super.onDestroyView();
        this.view = null;
    }

    public void setOnResendListener(OnResendListener l) {
        this.listener = l;
    }

    private class TimeUpdater implements Runnable {
        private TimeUpdater() {
        }

        @Override // java.lang.Runnable
        public void run() {
            if (SignupCodeFragment.this.view != null) {
                long time = 60 - ((System.currentTimeMillis() - SignupCodeFragment.this.initTime) / 1000);
                if (time < 0) {
                    SignupCodeFragment.this.listener.resendCode(false, new Runnable() { // from class: com.vkontakte.android.fragments.SignupCodeFragment.TimeUpdater.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (SignupCodeFragment.this.view != null) {
                                ((TextView) SignupCodeFragment.this.view.findViewById(R.id.signup_code_text1)).setText(R.string.signup_code_explain_resent);
                                ((TextView) SignupCodeFragment.this.view.findViewById(R.id.signup_code_text2)).setText(R.string.signup_code_call_explain);
                                SignupCodeFragment.this.view.findViewById(R.id.signup_code_call_btn).setVisibility(0);
                            }
                        }
                    });
                    return;
                }
                SpannableStringBuilder ssb = new SpannableStringBuilder();
                ssb.append(SignupCodeFragment.this.getString(R.string.signup_code_waiting));
                ssb.append(" ");
                Spannable sp = Spannable.Factory.getInstance().newSpannable(String.format("%d:%02d", Long.valueOf(time / 60), Long.valueOf(time % 60)));
                sp.setSpan(new TypefaceSpan("sans-serif"), 0, sp.length(), 0);
                ssb.append((CharSequence) sp);
                ((TextView) SignupCodeFragment.this.view.findViewById(R.id.signup_code_text2)).setText(ssb);
                SignupCodeFragment.this.view.postDelayed(this, 500L);
            }
        }
    }
}

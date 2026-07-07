package com.vkontakte.android.fragments;

import android.app.Activity;
import android.app.Dialog;
import android.app.DialogFragment;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.telephony.SmsMessage;
import android.text.Html;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;
import com.vkontakte.android.R;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.ViewUtils;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.auth.AuthValidatePhone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public class AuthCheckFragment extends DialogFragment {
    private long initTime;
    private OnCodeSubmitListener listener;
    private BroadcastReceiver receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.fragments.AuthCheckFragment.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if ("android.provider.Telephony.SMS_RECEIVED".equals(intent.getAction())) {
                Object[] pdus = (Object[]) intent.getExtras().get("pdus");
                SmsMessage sms = SmsMessage.createFromPdu((byte[]) pdus[0]);
                if (sms.getTimestampMillis() > AuthCheckFragment.this.initTime && AuthCheckFragment.this.view != null) {
                    String msg = sms.getMessageBody();
                    Pattern ptn = Pattern.compile("(?:VK|ВКонтакте).*?([0-9]+).*", 40);
                    Matcher m = ptn.matcher(msg);
                    if (m.find()) {
                        final String code = m.group(1);
                        ((TextView) AuthCheckFragment.this.view.findViewById(R.id.code_edit)).setText(code);
                        AuthCheckFragment.this.view.postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.AuthCheckFragment.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (AuthCheckFragment.this.listener != null && AuthCheckFragment.this.getDialog() != null) {
                                    AuthCheckFragment.this.dismiss();
                                    AuthCheckFragment.this.listener.onCodeSubmit(code);
                                }
                            }
                        }, 500L);
                    }
                }
            }
        }
    };
    private View view;

    public interface OnCodeSubmitListener {
        void onCancel();

        void onCodeSubmit(String str);

        void onRetry(boolean z);
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.initTime = System.currentTimeMillis();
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

    /* JADX WARN: Multi-variable type inference failed */
    @Override // android.app.Fragment
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        try {
            this.listener = (OnCodeSubmitListener) activity;
        } catch (ClassCastException e) {
            throw new ClassCastException(activity.toString() + " must implement OnFragmentInteractionListener");
        }
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onDetach() {
        super.onDetach();
        this.listener = null;
    }

    private void updateText(boolean sms) {
        String phone = getArguments().getString("phone");
        if (sms) {
            ((TextView) this.view.findViewById(R.id.text)).setText(Html.fromHtml(getString(R.string.auth_2fa_sms, new Object[]{phone})));
        } else {
            ((TextView) this.view.findViewById(R.id.text)).setText(Html.fromHtml(getString(R.string.auth_2fa_app)));
        }
    }

    @Override // android.app.DialogFragment
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        this.view = View.inflate(getActivity(), R.layout.auth_2fa, null);
        boolean sms = getArguments().getBoolean("sms");
        this.view.findViewById(R.id.auth_2fa_retry).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.AuthCheckFragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                AuthCheckFragment.this.resendCode();
            }
        });
        if (getArguments().containsKey("code")) {
            ((TextView) this.view.findViewById(R.id.code_edit)).setText(getArguments().getString("code"));
            ((EditText) this.view.findViewById(R.id.code_edit)).setSelection(getArguments().getString("code").length());
        }
        updateText(sms);
        Dialog dlg = new VKAlertDialog.Builder(getActivity()).setTitle(R.string.security_check_title).setView(this.view).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.AuthCheckFragment.4
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int whichButton) {
                if (AuthCheckFragment.this.listener != null) {
                    EditText ed = (EditText) AuthCheckFragment.this.view.findViewById(R.id.code_edit);
                    if (ed.length() > 0) {
                        AuthCheckFragment.this.listener.onCodeSubmit(ed.getText().toString());
                    }
                }
            }
        }).setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.AuthCheckFragment.3
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                if (AuthCheckFragment.this.listener != null) {
                    AuthCheckFragment.this.listener.onCancel();
                }
            }
        }).create();
        dlg.setOnShowListener(new DialogInterface.OnShowListener() { // from class: com.vkontakte.android.fragments.AuthCheckFragment.5
            @Override // android.content.DialogInterface.OnShowListener
            public void onShow(DialogInterface dialog) {
                InputMethodManager imm = (InputMethodManager) AuthCheckFragment.this.getActivity().getSystemService("input_method");
                imm.showSoftInput(AuthCheckFragment.this.view.findViewById(R.id.code_edit), 0);
            }
        });
        return dlg;
    }

    @Override // android.app.DialogFragment, android.content.DialogInterface.OnCancelListener
    public void onCancel(DialogInterface dialog) {
        super.onCancel(dialog);
        if (this.listener != null) {
            this.listener.onCancel();
        }
    }

    @Override // android.app.DialogFragment, android.content.DialogInterface.OnDismissListener
    public void onDismiss(DialogInterface dialog) {
        super.onDismiss(dialog);
        this.view = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resendCode() {
        updateText(true);
        final View btn = this.view.findViewById(R.id.auth_2fa_retry);
        final View progress = this.view.findViewById(R.id.auth_2fa_progress);
        ViewUtils.setVisibilityAnimated(btn, 4);
        ViewUtils.setVisibilityAnimated(progress, 0);
        new AuthValidatePhone(getArguments().getString("sid"), null, false).setCallback(new ResultlessCallback(this) { // from class: com.vkontakte.android.fragments.AuthCheckFragment.6
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                if (AuthCheckFragment.this.getActivity() != null) {
                    btn.setEnabled(false);
                    ((TextView) btn).setText(R.string.auth_sms_resent);
                    ViewUtils.setVisibilityAnimated(btn, 0);
                    ViewUtils.setVisibilityAnimated(progress, 8);
                }
            }

            @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                if (AuthCheckFragment.this.getActivity() != null) {
                    super.fail(error);
                    ViewUtils.setVisibilityAnimated(btn, 0);
                    ViewUtils.setVisibilityAnimated(progress, 8);
                }
            }
        }).exec(getActivity());
    }
}

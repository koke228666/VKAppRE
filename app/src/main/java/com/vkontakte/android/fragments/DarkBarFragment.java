package com.vkontakte.android.fragments;

import android.app.Activity;
import android.support.v4.view.ViewCompat;
import android.widget.TextView;
import com.vkontakte.android.Global;
import com.vkontakte.android.R;

/* JADX INFO: loaded from: classes.dex */
public class DarkBarFragment extends VKFragment {
    @Override // android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        Activity sa = getActivity();
        sa.getActionBar().setBackgroundDrawable(getResources().getDrawable(R.drawable.bg_actionbar_black));
        if (getActivity().findViewById(R.id.badge) != null) {
            getActivity().findViewById(R.id.badge).setBackgroundResource(R.drawable.badge_head_black);
            ((TextView) getActivity().findViewById(R.id.badge)).setTextColor(ViewCompat.MEASURED_STATE_MASK);
            getActivity().findViewById(R.id.badge).setPadding(getActivity().findViewById(R.id.badge).getPaddingLeft(), Global.scale(-1.0f), getActivity().findViewById(R.id.badge).getPaddingRight(), getActivity().findViewById(R.id.badge).getPaddingBottom());
        }
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onDetach() {
        getActivity().getActionBar().removeAllTabs();
        getActivity().getActionBar().setBackgroundDrawable(getResources().getDrawable(R.drawable.bg_actionbar));
        if (getActivity().findViewById(R.id.badge) != null) {
            getActivity().findViewById(R.id.badge).setBackgroundResource(R.drawable.badge_head);
            ((TextView) getActivity().findViewById(R.id.badge)).setTextColor(-12621929);
            getActivity().findViewById(R.id.badge).setPadding(getActivity().findViewById(R.id.badge).getPaddingLeft(), Global.scale(-1.0f), getActivity().findViewById(R.id.badge).getPaddingRight(), getActivity().findViewById(R.id.badge).getPaddingBottom());
        }
        super.onDetach();
    }
}

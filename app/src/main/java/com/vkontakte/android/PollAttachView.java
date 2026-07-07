package com.vkontakte.android;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.support.v4.view.ViewCompat;
import android.util.AttributeSet;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.vkontakte.android.api.PollOption;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.polls.PollsAddVote;
import com.vkontakte.android.api.polls.PollsDeleteVote;
import com.vkontakte.android.api.polls.PollsGetById;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class PollAttachView extends LinearLayout {
    private TextView infoView;
    public boolean isBoard;
    public boolean isPublic;
    private OnDataLoadedListener listener;
    private int oid;
    private ArrayList<View> optionViews;
    private PollOption[] options;
    private int pid;
    private String question;
    private int userOption;

    public interface OnDataLoadedListener {
        void onDataLoaded(String str, int i, PollOption[] pollOptionArr, boolean z);
    }

    public PollAttachView(Context context, int _oid, int _pid) {
        super(context);
        this.optionViews = new ArrayList<>();
        this.oid = _oid;
        this.pid = _pid;
        setOrientation(1);
        ProgressBar pb = new ProgressBar(getContext());
        LinearLayout.LayoutParams pl = new LinearLayout.LayoutParams(Global.scale(30.0f), Global.scale(30.0f));
        pl.gravity = 17;
        pb.setLayoutParams(pl);
        addView(pb);
        setPadding(Global.scale(5.0f), 0, Global.scale(10.0f), Global.scale(10.0f));
    }

    public PollAttachView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.optionViews = new ArrayList<>();
    }

    public void loadData() {
        new PollsGetById(this.oid, this.pid).setCallback(new PollsGetById.Callback() { // from class: com.vkontakte.android.PollAttachView.1
            @Override // com.vkontakte.android.api.polls.PollsGetById.Callback
            public void success(String question, int userAnswer, PollOption[] options, boolean pub) {
                PollAttachView.this.isPublic = pub;
                PollAttachView.this.onLoaded(question, userAnswer, options, pub);
            }

            @Override // com.vkontakte.android.api.polls.PollsGetById.Callback
            public void fail(int ecode, String emsg) {
                PollAttachView.this.onFailed(emsg);
            }
        }).exec((Activity) getContext());
    }

    @Override // android.widget.LinearLayout, android.view.View
    public void onMeasure(int wms, int hms) {
        super.onMeasure(wms, hms);
        setMeasuredDimension(View.MeasureSpec.getSize(wms), getMeasuredHeight());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onFailed(String emsg) {
        removeAllViews();
        TextView tv = new TextView(getContext());
        tv.setTextColor(ViewCompat.MEASURED_STATE_MASK);
        tv.setPadding(Global.scale(5.0f), Global.scale(5.0f), Global.scale(5.0f), Global.scale(5.0f));
        tv.setGravity(17);
        tv.setText(getResources().getString(R.string.error_loading_poll, emsg));
        setBackgroundColor(-8739);
        addView(tv);
    }

    public void onLoaded(String str, int i, PollOption[] pollOptionArr, boolean z) {
        if (this.listener != null) {
            this.listener.onDataLoaded(str, i, pollOptionArr, z);
        }
        this.options = pollOptionArr;
        this.question = str;
        this.userOption = i;
        removeAllViews();
        TextView textView = new TextView(getContext());
        textView.setTextColor(ViewCompat.MEASURED_STATE_MASK);
        textView.setText(str);
        textView.setTextSize(17.0f);
        addView(textView);
        int i2 = 0;
        for (PollOption pollOption : pollOptionArr) {
            i2 += pollOption.numVotes;
        }
        this.infoView = new TextView(getContext());
        this.infoView.setTextColor(getResources().getColorStateList(R.color.hint));
        this.infoView.setText(getResources().getString(z ? R.string.poll_open : R.string.poll_anonym) + ", " + getResources().getQuantityString(R.plurals.num_poll_votes, i2, Integer.valueOf(i2)));
        this.infoView.setTextSize(15.0f);
        addView(this.infoView);
        int i3 = 0;
        int iMax = 0;
        for (PollOption pollOption2 : pollOptionArr) {
            iMax = Math.max(iMax, (int) (pollOption2.percent * 10.0f));
            i3 = iMax;
        }
        (i3 + "").length();
        int length = pollOptionArr.length;
        int i4 = 0;
        while (true) {
            int i5 = i4;
            if (i5 < length) {
                PollOption pollOption3 = pollOptionArr[i5];
                RelativeLayout relativeLayout = new RelativeLayout(getContext());
                relativeLayout.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
                TextView textView2 = new TextView(getContext());
                textView2.setTextColor(ViewCompat.MEASURED_STATE_MASK);
                textView2.setText(pollOption3.title);
                textView2.setId(R.id.poll_opt_title);
                textView2.setPadding(0, Global.scale(5.0f), 0, 0);
                textView2.setTypeface(i == pollOption3.id ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                relativeLayout.addView(textView2);
                ProgressBar progressBar = new ProgressBar(getContext(), null, android.R.attr.progressBarStyleHorizontal);
                progressBar.setProgressDrawable(getResources().getDrawable(R.drawable.poll_progress));
                progressBar.setMax(iMax);
                progressBar.setProgress(i != 0 ? (int) (pollOption3.percent * 10.0f) : 0);
                progressBar.setId(R.id.poll_opt_progress);
                RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, Global.scale(20.0f));
                layoutParams.addRule(3, R.id.poll_opt_title);
                layoutParams.rightMargin = Global.scale(50.0f);
                layoutParams.topMargin = Global.scale(5.0f);
                progressBar.setLayoutParams(layoutParams);
                relativeLayout.addView(progressBar);
                TextView textView3 = new TextView(getContext());
                textView3.setTextColor(ViewCompat.MEASURED_STATE_MASK);
                textView3.setTextSize(15.0f);
                textView3.setId(R.id.poll_opt_percent);
                textView3.setText(String.format("%.1f%%", Float.valueOf(pollOption3.percent)));
                textView3.setVisibility(i != 0 ? 0 : 4);
                RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-2, -2);
                layoutParams2.addRule(6, R.id.poll_opt_progress);
                layoutParams2.addRule(8, R.id.poll_opt_progress);
                layoutParams2.addRule(11);
                textView3.setLayoutParams(layoutParams2);
                relativeLayout.addView(textView3);
                TextView textView4 = new TextView(getContext());
                textView4.setTextColor(getResources().getColorStateList(R.color.hint));
                textView4.setTextSize(15.0f);
                textView4.setId(R.id.poll_opt_overlay);
                textView4.setGravity(17);
                if (i == 0) {
                    textView4.setText(R.string.poll_btn_vote);
                } else {
                    textView4.setText(pollOption3.numVotes + "");
                }
                RelativeLayout.LayoutParams layoutParams3 = new RelativeLayout.LayoutParams(-2, -2);
                layoutParams3.addRule(6, R.id.poll_opt_progress);
                layoutParams3.addRule(8, R.id.poll_opt_progress);
                layoutParams3.addRule(5, R.id.poll_opt_progress);
                layoutParams3.addRule(7, R.id.poll_opt_progress);
                textView4.setLayoutParams(layoutParams3);
                relativeLayout.addView(textView4);
                relativeLayout.setTag(pollOption3);
                relativeLayout.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.PollAttachView.2
                    @Override // android.view.View.OnClickListener
                    public void onClick(View v) {
                        PollOption o = (PollOption) v.getTag();
                        if (PollAttachView.this.userOption == 0) {
                            PollAttachView.this.vote(o);
                            return;
                        }
                        if (PollAttachView.this.isPublic) {
                            Bundle args = new Bundle();
                            args.putString("title", o.title);
                            args.putInt("oid", PollAttachView.this.oid);
                            args.putInt("poll_id", PollAttachView.this.pid);
                            args.putInt("answer_id", o.id);
                            Navigate.to("userlist.PollVotersListFragment", args, (Activity) PollAttachView.this.getContext());
                        }
                    }
                });
                relativeLayout.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.vkontakte.android.PollAttachView.3
                    @Override // android.view.View.OnLongClickListener
                    public boolean onLongClick(View v) {
                        if (PollAttachView.this.userOption == 0) {
                            return false;
                        }
                        PollAttachView.this.unvote();
                        return true;
                    }
                });
                this.optionViews.add(relativeLayout);
                addView(relativeLayout);
                i4 = i5 + 1;
            } else {
                return;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateText() {
        int total = 0;
        for (int i = 0; i < this.options.length; i++) {
            PollOption opt = this.options[i];
            total += opt.numVotes;
            View ov = this.optionViews.get(i);
            if (this.userOption != 0) {
                ov.findViewById(R.id.poll_opt_percent).setVisibility(0);
                ((TextView) ov.findViewById(R.id.poll_opt_percent)).setText(String.format("%.1f%%", Float.valueOf(opt.percent)));
                ((TextView) ov.findViewById(R.id.poll_opt_overlay)).setText(opt.numVotes + "");
            } else {
                ov.findViewById(R.id.poll_opt_percent).setVisibility(4);
                ((TextView) ov.findViewById(R.id.poll_opt_percent)).setText(String.format("%.1f%%", Float.valueOf(opt.percent)));
                ((TextView) ov.findViewById(R.id.poll_opt_overlay)).setText(R.string.poll_btn_vote);
            }
            ((TextView) ov.findViewById(R.id.poll_opt_title)).setTypeface(this.userOption == opt.id ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        }
        this.infoView.setText(getResources().getString(this.isPublic ? R.string.poll_open : R.string.poll_anonym) + ", " + getResources().getQuantityString(R.plurals.num_poll_votes, total, Integer.valueOf(total)));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void animateProgress() {
        float maxp = 0.0f;
        for (PollOption opt : this.options) {
            maxp = Math.max(maxp, opt.percent);
        }
        if (Build.VERSION.SDK_INT >= 11) {
            ArrayList<Animator> anims = new ArrayList<>();
            for (int i = 0; i < this.options.length; i++) {
                PollOption opt2 = this.options[i];
                View ov = this.optionViews.get(i);
                ((ProgressBar) ov.findViewById(R.id.poll_opt_progress)).setMax((int) (maxp * 10.0f));
                if (this.userOption != 0) {
                    anims.add(ObjectAnimator.ofInt(ov.findViewById(R.id.poll_opt_progress), "progress", (int) (opt2.percent * 10.0f)));
                } else {
                    anims.add(ObjectAnimator.ofInt(ov.findViewById(R.id.poll_opt_progress), "progress", 0));
                }
            }
            AnimatorSet set = new AnimatorSet();
            set.playTogether(anims);
            set.setDuration(400L);
            set.start();
            return;
        }
        for (int i2 = 0; i2 < this.options.length; i2++) {
            PollOption opt3 = this.options[i2];
            View ov2 = this.optionViews.get(i2);
            ((ProgressBar) ov2.findViewById(R.id.poll_opt_progress)).setMax((int) (maxp * 10.0f));
            if (this.userOption != 0) {
                ((ProgressBar) ov2.findViewById(R.id.poll_opt_progress)).setProgress((int) (opt3.percent * 10.0f));
            } else {
                ((ProgressBar) ov2.findViewById(R.id.poll_opt_progress)).setProgress(0);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void vote(final PollOption opt) {
        new PollsAddVote(this.oid, this.pid, opt.id, this.isBoard).setCallback(new ResultlessCallback(getContext()) { // from class: com.vkontakte.android.PollAttachView.4
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                int totalVotes = 1;
                PollAttachView.this.userOption = opt.id;
                for (PollOption opt2 : PollAttachView.this.options) {
                    totalVotes += opt2.numVotes;
                }
                for (int i = 0; i < PollAttachView.this.options.length; i++) {
                    if (PollAttachView.this.options[i].id == opt.id) {
                        PollAttachView.this.options[i].numVotes++;
                    }
                    PollAttachView.this.options[i].percent = (PollAttachView.this.options[i].numVotes / totalVotes) * 100.0f;
                }
                PollAttachView.this.updateText();
                PollAttachView.this.animateProgress();
            }
        }).wrapProgress(getContext()).exec(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unvote() {
        new PollsDeleteVote(this.oid, this.pid, this.userOption, this.isBoard).setCallback(new ResultlessCallback(getContext()) { // from class: com.vkontakte.android.PollAttachView.5
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                int totalVotes = 0;
                for (PollOption opt : PollAttachView.this.options) {
                    totalVotes += opt.numVotes;
                }
                for (int i = 0; i < PollAttachView.this.options.length; i++) {
                    if (PollAttachView.this.options[i].id == PollAttachView.this.userOption) {
                        PollOption pollOption = PollAttachView.this.options[i];
                        pollOption.numVotes--;
                    }
                    PollAttachView.this.options[i].percent = (PollAttachView.this.options[i].numVotes / totalVotes) * 100.0f;
                }
                PollAttachView.this.userOption = 0;
                PollAttachView.this.updateText();
                PollAttachView.this.animateProgress();
            }
        }).wrapProgress(getContext()).exec(this);
    }

    public void setOnDataLoadedListener(OnDataLoadedListener l) {
        this.listener = l;
    }
}

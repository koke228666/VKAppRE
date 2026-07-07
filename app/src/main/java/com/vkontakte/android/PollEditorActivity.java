package com.vkontakte.android;

import android.animation.LayoutTransition;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.support.v4.view.MotionEventCompat;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.Switch;
import android.widget.TextView;
import com.vkontakte.android.api.APIUtils;
import com.vkontakte.android.api.PollOption;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.polls.PollsCreate;
import com.vkontakte.android.api.polls.PollsEdit;
import com.vkontakte.android.api.polls.PollsGetById;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
public class PollEditorActivity extends VKActivity {
    private ArrayList<PollOption> editOptions;
    private View okBtn;
    private ViewGroup options;
    private ArrayList<PollOption> origEditOptions;
    private PollAttachment poll;
    private View.OnClickListener removeClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.PollEditorActivity.1
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            if (PollEditorActivity.this.options.getChildCount() > 3) {
                PollEditorActivity.this.options.removeView((View) v.getParent());
                PollEditorActivity.this.findViewById(R.id.poll_option_add).setVisibility(PollEditorActivity.this.options.getChildCount() < 11 ? 0 : 8);
                int index = ((Integer) v.getTag()).intValue();
                if (PollEditorActivity.this.editOptions != null && index < PollEditorActivity.this.editOptions.size()) {
                    PollEditorActivity.this.editOptions.remove(index);
                }
                PollEditorActivity.this.updateButton();
                PollEditorActivity.this.updateRemoveButtons();
            }
        }
    };
    private TextWatcher changeListener = new TextWatcher() { // from class: com.vkontakte.android.PollEditorActivity.2
        @Override // android.text.TextWatcher
        public void afterTextChanged(Editable s) {
            PollEditorActivity.this.updateButton();
        }

        @Override // android.text.TextWatcher
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override // android.text.TextWatcher
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }
    };
    private boolean skipFrame = false;
    private int prevHeight = -1;

    @Override // com.vkontakte.android.VKActivity, android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.poll_edit);
        this.options = (ViewGroup) findViewById(R.id.poll_options_container);
        this.okBtn = View.inflate(this, R.layout.ab_done_right, null);
        ((TextView) this.okBtn.findViewById(R.id.ab_done_text)).setText(this.poll == null ? R.string.done : R.string.save);
        this.okBtn.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.PollEditorActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                PollEditorActivity.this.done();
            }
        });
        if (getIntent().hasExtra("poll")) {
            setTitle(R.string.poll_edit);
            this.poll = (PollAttachment) getIntent().getParcelableExtra("poll");
            findViewById(R.id.poll_anonym_header).setVisibility(8);
            findViewById(R.id.poll_anonym_wrap).setVisibility(8);
            loadPoll();
        } else {
            setTitle(R.string.poll_create);
            addOptionRow("");
            addOptionRow("");
            initAnimation();
        }
        findViewById(R.id.poll_option_add).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.PollEditorActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                PollEditorActivity.this.addOptionRow("");
            }
        });
        Switch sw = (Switch) findViewById(R.id.poll_anonym_switch);
        sw.setTextOn(getString(R.string.on).toUpperCase());
        sw.setTextOff(getString(R.string.off).toUpperCase());
        ((TextView) findViewById(R.id.poll_question)).addTextChangedListener(this.changeListener);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initAnimation() {
        if (Build.VERSION.SDK_INT >= 14) {
            LayoutTransition lt = new LayoutTransition();
            lt.setStartDelay(1, lt.getDuration(3) / 3);
            lt.setStartDelay(2, lt.getDuration(0) / 2);
            this.options.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() { // from class: com.vkontakte.android.PollEditorActivity.5
                @Override // android.view.ViewTreeObserver.OnPreDrawListener
                public boolean onPreDraw() {
                    int h = PollEditorActivity.this.options.getHeight();
                    boolean unused = PollEditorActivity.this.skipFrame;
                    if (PollEditorActivity.this.skipFrame) {
                        PollEditorActivity.this.skipFrame = false;
                        h = PollEditorActivity.this.prevHeight;
                    } else {
                        PollEditorActivity.this.prevHeight = h;
                    }
                    PollEditorActivity.this.findViewById(R.id.poll_anonym_header).setTranslationY(h - PollEditorActivity.this.options.getMeasuredHeight());
                    PollEditorActivity.this.findViewById(R.id.poll_anonym_wrap).setTranslationY(h - PollEditorActivity.this.options.getMeasuredHeight());
                    return true;
                }
            });
            lt.addTransitionListener(new LayoutTransition.TransitionListener() { // from class: com.vkontakte.android.PollEditorActivity.6
                @Override // android.animation.LayoutTransition.TransitionListener
                public void startTransition(LayoutTransition transition, ViewGroup container, View view, int transitionType) {
                    if (container != PollEditorActivity.this.options || transitionType != 3) {
                        PollEditorActivity.this.findViewById(R.id.poll_anonym_header).setTranslationY(PollEditorActivity.this.options.getHeight() - PollEditorActivity.this.options.getMeasuredHeight());
                        PollEditorActivity.this.findViewById(R.id.poll_anonym_wrap).setTranslationY(PollEditorActivity.this.options.getHeight() - PollEditorActivity.this.options.getMeasuredHeight());
                    } else {
                        PollEditorActivity.this.skipFrame = true;
                    }
                }

                @Override // android.animation.LayoutTransition.TransitionListener
                public void endTransition(LayoutTransition transition, ViewGroup container, View view, int transitionType) {
                }
            });
            this.options.setLayoutTransition(lt);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addOptionRow(String text) {
        View opt = View.inflate(this, R.layout.poll_edit_option, null);
        opt.findViewById(R.id.poll_option_remove).setTag(Integer.valueOf(this.options.getChildCount() - 1));
        opt.findViewById(R.id.poll_option_remove).setOnClickListener(this.removeClickListener);
        ((TextView) opt.findViewById(R.id.poll_option_text)).setText(text);
        ((TextView) opt.findViewById(R.id.poll_option_text)).addTextChangedListener(this.changeListener);
        this.options.addView(opt, this.options.getChildCount() - 1);
        findViewById(R.id.poll_option_add).setVisibility(this.options.getChildCount() < 11 ? 0 : 8);
        if (Build.VERSION.SDK_INT >= 14) {
            ((ViewGroup) opt).getLayoutTransition().setAnimateParentHierarchy(false);
        }
        updateButton();
        updateRemoveButtons();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateRemoveButtons() {
        for (int i = 0; i < this.options.getChildCount() - 1; i++) {
            this.options.getChildAt(i).findViewById(R.id.poll_option_remove).setVisibility(this.options.getChildCount() > 3 ? 0 : 8);
        }
    }

    private void loadPoll() {
        new PollsGetById(this.poll.oid, this.poll.pid).setCallback(new PollsGetById.ExCallback() { // from class: com.vkontakte.android.PollEditorActivity.7
            @Override // com.vkontakte.android.api.polls.PollsGetById.Callback
            public void success(String question, int userAnswer, PollOption[] options, boolean pub) {
                PollEditorActivity.this.editOptions = new ArrayList();
                PollEditorActivity.this.editOptions.addAll(Arrays.asList(options));
                PollEditorActivity.this.origEditOptions = new ArrayList();
                PollEditorActivity.this.origEditOptions.addAll(Arrays.asList(options));
                for (PollOption opt : options) {
                    PollEditorActivity.this.addOptionRow(opt.title);
                }
                ((TextView) PollEditorActivity.this.findViewById(R.id.poll_question)).setText(question);
                PollEditorActivity.this.initAnimation();
            }

            @Override // com.vkontakte.android.api.polls.PollsGetById.Callback
            public void fail(int ecode, String emsg) {
                APIUtils.showErrorToast(PollEditorActivity.this, ecode, emsg);
                PollEditorActivity.this.finish();
            }

            @Override // com.vkontakte.android.api.polls.PollsGetById.ExCallback
            public void canceled() {
                PollEditorActivity.this.finish();
            }
        }).wrapProgress(this).exec(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void done() {
        if (this.poll == null) {
            ArrayList<String> options = new ArrayList<>();
            for (int i = 0; i < this.options.getChildCount(); i++) {
                View v = this.options.getChildAt(i);
                if (v.findViewById(R.id.poll_option_text) == null) {
                    break;
                }
                options.add(((TextView) v.findViewById(R.id.poll_option_text)).getText().toString());
            }
            new PollsCreate(((TextView) findViewById(R.id.poll_question)).getText().toString(), options, getIntent().getIntExtra("oid", 0), ((Switch) findViewById(R.id.poll_anonym_switch)).isChecked()).setCallback(new SimpleCallback<PollAttachment>(this) { // from class: com.vkontakte.android.PollEditorActivity.8
                @Override // com.vkontakte.android.api.Callback
                public void success(PollAttachment poll) {
                    Intent result = new Intent();
                    result.putExtra("poll", poll);
                    PollEditorActivity.this.setResult(-1, result);
                    PollEditorActivity.this.finish();
                }
            }).wrapProgress(this).exec(this);
            return;
        }
        ArrayList<Integer> remove = new ArrayList<>();
        ArrayList<String> add = new ArrayList<>();
        HashMap<String, String> edit = new HashMap<>();
        for (int i2 = 0; i2 < this.options.getChildCount(); i2++) {
            View v2 = this.options.getChildAt(i2);
            if (v2.findViewById(R.id.poll_option_text) == null) {
                break;
            }
            String txt = ((TextView) v2.findViewById(R.id.poll_option_text)).getText().toString();
            if (i2 < this.editOptions.size()) {
                if (!this.editOptions.get(i2).title.equals(txt)) {
                    edit.put(this.editOptions.get(i2).id + "", txt);
                }
            } else {
                add.add(txt);
            }
        }
        for (PollOption o : this.origEditOptions) {
            if (!this.editOptions.contains(o)) {
                remove.add(Integer.valueOf(o.id));
            }
        }
        final String question = ((TextView) findViewById(R.id.poll_question)).getText().toString();
        new PollsEdit(this.poll.oid, this.poll.pid, question.equals(this.poll.question) ? null : question, add, remove, edit).setCallback(new ResultlessCallback(this) { // from class: com.vkontakte.android.PollEditorActivity.9
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                PollEditorActivity.this.poll.question = question;
                Intent result = new Intent();
                result.putExtra("poll", PollEditorActivity.this.poll);
                PollEditorActivity.this.setResult(-1, result);
                PollEditorActivity.this.finish();
            }
        }).wrapProgress(this).exec(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateButton() {
        boolean disable = ((TextView) findViewById(R.id.poll_question)).getText().toString().trim().length() == 0;
        for (int i = 0; i < this.options.getChildCount(); i++) {
            View v = this.options.getChildAt(i);
            if (v.findViewById(R.id.poll_option_text) == null) {
                break;
            }
            disable |= ((TextView) v.findViewById(R.id.poll_option_text)).getText().toString().trim().length() == 0;
        }
        this.okBtn.setEnabled(disable ? false : true);
        if (Build.VERSION.SDK_INT >= 11) {
            this.okBtn.findViewById(R.id.ab_done_text).setAlpha(!disable ? 1.0f : 0.5f);
        } else {
            ((TextView) this.okBtn.findViewById(R.id.ab_done_text)).getCompoundDrawables()[0].setAlpha(!disable ? MotionEventCompat.ACTION_MASK : 128);
            ((TextView) this.okBtn.findViewById(R.id.ab_done_text)).setTextColor(!disable ? -1 : -2130706433);
        }
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuItem item = menu.add(R.string.send);
        item.setActionView(this.okBtn);
        item.setShowAsAction(2);
        return true;
    }
}

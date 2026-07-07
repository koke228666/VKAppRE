package com.vkontakte.android.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Checkable;
import android.widget.LinearLayout;
import com.vkontakte.android.ui.CheckableRelativeLayout;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class CompoundRadioGroup extends LinearLayout {
    private List<View> mCheckables;
    private int mCheckedId;
    private CheckableRelativeLayout.OnCheckedChangeListener mChildOnCheckedChangeListener;
    private CheckableRelativeLayout.OnCheckedChangeListener mListenerDelegate;

    public CompoundRadioGroup(Context context) {
        super(context);
        this.mCheckables = new ArrayList();
        this.mCheckedId = -1;
        this.mListenerDelegate = new CheckableRelativeLayout.OnCheckedChangeListener() { // from class: com.vkontakte.android.ui.CompoundRadioGroup.1
            /* JADX WARN: Multi-variable type inference failed */
            @Override // com.vkontakte.android.ui.CheckableRelativeLayout.OnCheckedChangeListener
            public void onCheckedChanged(View view, boolean isChecked) {
                if (isChecked) {
                    CompoundRadioGroup.this.mCheckedId = view.getId();
                    for (KeyEvent.Callback callback : CompoundRadioGroup.this.mCheckables) {
                        if (view != callback) {
                            ((Checkable) callback).setChecked(false);
                        }
                    }
                }
                if (CompoundRadioGroup.this.mChildOnCheckedChangeListener != null) {
                    CompoundRadioGroup.this.mChildOnCheckedChangeListener.onCheckedChanged(view, ((Checkable) view).isChecked());
                }
            }
        };
    }

    public CompoundRadioGroup(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.mCheckables = new ArrayList();
        this.mCheckedId = -1;
        this.mListenerDelegate = new CheckableRelativeLayout.OnCheckedChangeListener() { // from class: com.vkontakte.android.ui.CompoundRadioGroup.1
            /* JADX WARN: Multi-variable type inference failed */
            @Override // com.vkontakte.android.ui.CheckableRelativeLayout.OnCheckedChangeListener
            public void onCheckedChanged(View view, boolean isChecked) {
                if (isChecked) {
                    CompoundRadioGroup.this.mCheckedId = view.getId();
                    for (KeyEvent.Callback callback : CompoundRadioGroup.this.mCheckables) {
                        if (view != callback) {
                            ((Checkable) callback).setChecked(false);
                        }
                    }
                }
                if (CompoundRadioGroup.this.mChildOnCheckedChangeListener != null) {
                    CompoundRadioGroup.this.mChildOnCheckedChangeListener.onCheckedChanged(view, ((Checkable) view).isChecked());
                }
            }
        };
    }

    public CompoundRadioGroup(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.mCheckables = new ArrayList();
        this.mCheckedId = -1;
        this.mListenerDelegate = new CheckableRelativeLayout.OnCheckedChangeListener() { // from class: com.vkontakte.android.ui.CompoundRadioGroup.1
            /* JADX WARN: Multi-variable type inference failed */
            @Override // com.vkontakte.android.ui.CheckableRelativeLayout.OnCheckedChangeListener
            public void onCheckedChanged(View view, boolean isChecked) {
                if (isChecked) {
                    CompoundRadioGroup.this.mCheckedId = view.getId();
                    for (KeyEvent.Callback callback : CompoundRadioGroup.this.mCheckables) {
                        if (view != callback) {
                            ((Checkable) callback).setChecked(false);
                        }
                    }
                }
                if (CompoundRadioGroup.this.mChildOnCheckedChangeListener != null) {
                    CompoundRadioGroup.this.mChildOnCheckedChangeListener.onCheckedChanged(view, ((Checkable) view).isChecked());
                }
            }
        };
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // android.view.ViewGroup
    public void addView(View view, int index, ViewGroup.LayoutParams params) {
        super.addView(view, index, params);
        if (view instanceof CheckableRelativeLayout) {
            this.mCheckables.add(view);
            ((CheckableRelativeLayout) view).setOnCheckedChangedListener(this.mListenerDelegate);
            if (((Checkable) view).isChecked()) {
                check(view);
            }
        }
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
    }

    public void setOnCheckedChangeListener(CheckableRelativeLayout.OnCheckedChangeListener mChildOnCheckedChangeListener) {
        this.mChildOnCheckedChangeListener = mChildOnCheckedChangeListener;
    }

    public int getCheckedId() {
        return this.mCheckedId;
    }

    /* JADX WARN: Multi-variable type inference failed */
    private void check(View view) {
        this.mCheckedId = view.getId();
        if (this.mChildOnCheckedChangeListener != null) {
            this.mChildOnCheckedChangeListener.onCheckedChanged(view, ((Checkable) view).isChecked());
        }
        Iterator<View> it2 = this.mCheckables.iterator();
        while (it2.hasNext()) {
            View view2 = it2.next();
            ((Checkable) view).setChecked(view == view2);
        }
    }

    public void setCheckedId(int id) {
        ((Checkable) findViewById(id)).setChecked(true);
    }
}

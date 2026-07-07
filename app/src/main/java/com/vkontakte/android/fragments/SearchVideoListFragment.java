package com.vkontakte.android.fragments;

import android.app.Activity;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcelable;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewPropertyAnimator;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import com.vkontakte.android.Global;
import com.vkontakte.android.R;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.VideoFile;
import com.vkontakte.android.api.video.VideoSearch;
import com.vkontakte.android.data.VKList;
import com.vkontakte.android.ui.OverlayTextView;
import com.vkontakte.android.ui.SearchViewWrapper;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class SearchVideoListFragment extends AbsVideoListFragment implements BackListener {
    private View extParamsView;
    private boolean hd;
    private int length;
    private OverlayTextView paramsBtn;
    private String query;
    public SearchViewWrapper searchView;
    private boolean safe = true;
    private int sort = 2;
    private int offset = 0;

    @Override // com.vkontakte.android.fragments.AbsVideoListFragment, com.vkontakte.android.fragments.BaseListFragment, android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        this.selectMode = getArguments() != null && getArguments().getBoolean("select");
        onDataLoaded(new ArrayList(), false);
    }

    @Override // com.vkontakte.android.fragments.AbsVideoListFragment
    protected String getReferer() {
        return "search";
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int _offset, final int count) {
        if (_offset == 0) {
            this.offset = 0;
        }
        this.currentRequest = new VideoSearch(this.query, this.offset, count, this.hd, this.length, this.safe, this.sort).setCallback(new SimpleCallback<VKList<VideoFile>>(this) { // from class: com.vkontakte.android.fragments.SearchVideoListFragment.1
            @Override // com.vkontakte.android.api.Callback
            public void success(VKList<VideoFile> result) {
                if (SearchVideoListFragment.this.offset == 0 && SearchVideoListFragment.this.list != null) {
                    SearchVideoListFragment.this.list.post(new Runnable() { // from class: com.vkontakte.android.fragments.SearchVideoListFragment.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            SearchVideoListFragment.this.list.setSelectionFromTop(0, 0);
                        }
                    });
                }
                SearchVideoListFragment.this.offset += count;
                SearchVideoListFragment.this.onDataLoaded(result, result.size() > 0);
            }
        }).exec(getActivity());
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> aview, View view, int pos, long id) {
        if (this.selectMode) {
            Intent intent = new Intent();
            intent.putExtra("video", (Parcelable) this.data.get(pos));
            getActivity().setResult(-1, intent);
            getActivity().finish();
            return;
        }
        openVideoComments((VideoFile) this.data.get(pos));
    }

    @Override // com.vkontakte.android.fragments.AbsVideoListFragment, com.vkontakte.android.fragments.LoaderFragment, android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup parent, Bundle state) {
        View v = super.onCreateView(inflater, parent, state);
        this.extParamsView = inflater.inflate(R.layout.video_search_params, (ViewGroup) null);
        this.extParamsView.setBackgroundColor(-1);
        LinearLayout ll = new LinearLayout(getActivity()) { // from class: com.vkontakte.android.fragments.SearchVideoListFragment.2
            @Override // android.view.View
            public boolean onTouchEvent(MotionEvent ev) {
                if (ev.getAction() == 0) {
                    SearchVideoListFragment.this.toggleExtParams();
                    requestDisallowInterceptTouchEvent(true);
                }
                return true;
            }
        };
        ll.setOrientation(1);
        ll.addView(this.extParamsView, -1, -2);
        ImageView shadow = new ImageView(getActivity());
        shadow.setImageResource(R.drawable.full_width_shadow);
        shadow.setScaleType(ImageView.ScaleType.FIT_XY);
        ll.addView(shadow, -1, -2);
        ll.setPadding(0, Global.scale(48.0f), 0, 0);
        this.extParamsView = ll;
        this.extParamsView.setVisibility(8);
        ImageView btnShadow = new ImageView(getActivity());
        btnShadow.setImageResource(R.drawable.full_width_shadow);
        btnShadow.setScaleType(ImageView.ScaleType.FIT_XY);
        FrameLayout.LayoutParams bslp = new FrameLayout.LayoutParams(-1, -2, 48);
        bslp.topMargin = Global.scale(48.0f);
        btnShadow.setLayoutParams(bslp);
        this.paramsBtn = new OverlayTextView(getActivity());
        this.paramsBtn.setText(R.string.search_params);
        this.paramsBtn.setTextColor(-7960438);
        this.paramsBtn.setBackgroundColor(-986638);
        this.paramsBtn.setTextSize(1, 16.0f);
        this.paramsBtn.setGravity(19);
        this.paramsBtn.setPadding(Global.scale(12.0f), 0, Global.scale(12.0f), 0);
        this.paramsBtn.setOverlay(R.drawable.highlight);
        Drawable arrow = getResources().getDrawable(R.drawable.ic_search_arrow_down);
        arrow.setBounds(0, 0, arrow.getIntrinsicWidth(), arrow.getIntrinsicHeight());
        this.paramsBtn.setCompoundDrawables(null, null, arrow, null);
        FrameLayout.LayoutParams wlp = new FrameLayout.LayoutParams(-1, -1, 3);
        wlp.topMargin = Global.scale(48.0f);
        this.list.setLayoutParams(wlp);
        this.paramsBtn.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.SearchVideoListFragment.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v2) {
                SearchVideoListFragment.this.toggleExtParams();
            }
        });
        this.contentView.addView(btnShadow);
        this.contentView.addView(this.extParamsView, new FrameLayout.LayoutParams(-1, -1));
        this.contentView.addView(this.paramsBtn, new FrameLayout.LayoutParams(-1, Global.scale(48.0f), 48));
        ArrayAdapter<CharSequence> durationAdapter = ArrayAdapter.createFromResource(getActivity(), R.array.video_search_length, android.R.layout.simple_spinner_item);
        durationAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        Spinner durationSpinner = (Spinner) this.extParamsView.findViewById(R.id.duration_spinner);
        durationSpinner.setAdapter((SpinnerAdapter) durationAdapter);
        ArrayAdapter<CharSequence> dateAdapter = ArrayAdapter.createFromResource(getActivity(), R.array.video_search_date_options, android.R.layout.simple_spinner_item);
        dateAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        Spinner dateSpinner = (Spinner) this.extParamsView.findViewById(R.id.date_spinner);
        dateSpinner.setAdapter((SpinnerAdapter) dateAdapter);
        ArrayAdapter<CharSequence> sortAdapter = ArrayAdapter.createFromResource(getActivity(), R.array.video_search_sort_options, android.R.layout.simple_spinner_item);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        Spinner sortSpinner = (Spinner) this.extParamsView.findViewById(R.id.sort_spinner);
        sortSpinner.setAdapter((SpinnerAdapter) sortAdapter);
        CheckBox hdCheckBox = (CheckBox) this.extParamsView.findViewById(R.id.hd_only);
        hdCheckBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.vkontakte.android.fragments.SearchVideoListFragment.4
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (SearchVideoListFragment.this.hd != isChecked) {
                    SearchVideoListFragment.this.hd = isChecked;
                    SearchVideoListFragment.this.reload();
                }
            }
        });
        durationSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: com.vkontakte.android.fragments.SearchVideoListFragment.5
            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(AdapterView<?> parent2, View view, int position, long id) {
                if (SearchVideoListFragment.this.length != position) {
                    SearchVideoListFragment.this.length = position;
                    SearchVideoListFragment.this.reload();
                }
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(AdapterView<?> parent2) {
            }
        });
        CheckBox safeCheckBox = (CheckBox) this.extParamsView.findViewById(R.id.safe_search);
        safeCheckBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.vkontakte.android.fragments.SearchVideoListFragment.6
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (SearchVideoListFragment.this.safe != isChecked) {
                    SearchVideoListFragment.this.safe = isChecked;
                    SearchVideoListFragment.this.reload();
                }
            }
        });
        sortSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: com.vkontakte.android.fragments.SearchVideoListFragment.7
            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(AdapterView<?> parent2, View view, int position, long id) {
                int[] map = {2, 0, 1};
                int position2 = map[position];
                if (SearchVideoListFragment.this.sort != position2) {
                    SearchVideoListFragment.this.sort = position2;
                    SearchVideoListFragment.this.reload();
                }
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(AdapterView<?> parent2) {
            }
        });
        return v;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    public void reload() {
        if (this.query != null && this.query.length() != 0) {
            super.reload();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toggleExtParams() {
        if (this.extParamsView != null) {
            if (this.extParamsView.getVisibility() == 8) {
                this.extParamsView.setVisibility(0);
                if (Build.VERSION.SDK_INT >= 14) {
                    this.extParamsView.setAlpha(0.0f);
                    this.extParamsView.setTranslationY(Global.scale(-100.0f));
                    ViewPropertyAnimator a = this.extParamsView.animate().alpha(1.0f).translationY(0.0f).setDuration(250L);
                    if (Build.VERSION.SDK_INT >= 16) {
                        a.withLayer();
                    }
                    a.start();
                    ViewPropertyAnimator a2 = this.list.animate().alpha(0.15f).setDuration(250L);
                    if (Build.VERSION.SDK_INT >= 16) {
                        a2.withLayer();
                    }
                    a2.start();
                }
                Drawable arrow = getResources().getDrawable(R.drawable.ic_search_arrow_up);
                arrow.setBounds(0, 0, arrow.getIntrinsicWidth(), arrow.getIntrinsicHeight());
                this.paramsBtn.setCompoundDrawables(null, null, arrow, null);
                this.searchView.clearFocus();
                return;
            }
            if (Build.VERSION.SDK_INT >= 14) {
                ViewPropertyAnimator a3 = this.extParamsView.animate().alpha(0.0f).translationY(Global.scale(-100.0f)).setDuration(200L);
                if (Build.VERSION.SDK_INT >= 16) {
                    a3.withLayer();
                }
                a3.start();
                ViewPropertyAnimator a4 = this.list.animate().alpha(1.0f).setDuration(200L);
                if (Build.VERSION.SDK_INT >= 16) {
                    a4.withEndAction(new Runnable() { // from class: com.vkontakte.android.fragments.SearchVideoListFragment.8
                        @Override // java.lang.Runnable
                        public void run() {
                            SearchVideoListFragment.this.extParamsView.setVisibility(8);
                        }
                    }).withLayer();
                } else {
                    this.extParamsView.postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.SearchVideoListFragment.9
                        @Override // java.lang.Runnable
                        public void run() {
                            SearchVideoListFragment.this.extParamsView.setVisibility(8);
                        }
                    }, 200L);
                }
                a4.start();
            } else {
                this.extParamsView.setVisibility(8);
            }
            Drawable arrow2 = getResources().getDrawable(R.drawable.ic_search_arrow_down);
            arrow2.setBounds(0, 0, arrow2.getIntrinsicWidth(), arrow2.getIntrinsicHeight());
            this.paramsBtn.setCompoundDrawables(null, null, arrow2, null);
        }
    }

    public void setQuery(String q) {
        if (this.currentRequest != null) {
            this.currentRequest.cancel();
            this.currentRequest = null;
        }
        if (this.emptyView != null) {
            this.emptyView.setText(R.string.nothing_found);
        }
        this.query = q;
        reload();
    }

    @Override // com.vkontakte.android.fragments.BackListener
    public boolean onBackPressed() {
        if (this.extParamsView.getVisibility() != 0) {
            return false;
        }
        toggleExtParams();
        return true;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected String getEmptyText() {
        return getString((this.query == null || this.query.length() <= 0) ? R.string.news_search_explain : R.string.nothing_found);
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
    public void onScrollStarted() {
        super.onScrollStarted();
        this.searchView.clearFocus();
    }

    public void reset() {
        this.data.clear();
        this.preloadedData.clear();
        this.query = null;
        updateList();
        this.loaded = false;
        if (this.emptyView != null) {
            this.emptyView.setText(R.string.news_search_explain);
        }
    }
}

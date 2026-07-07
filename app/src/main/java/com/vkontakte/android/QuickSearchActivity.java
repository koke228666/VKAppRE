package com.vkontakte.android;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.TextWatcher;
import android.text.style.ImageSpan;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Group;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.execute.SearchGetHints;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.data.Groups;
import com.vkontakte.android.ui.LoadMoreFooterView;
import com.vkontakte.android.ui.MultiSectionAdapter;
import com.vkontakte.android.ui.PaddingColorDrawable;
import com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public class QuickSearchActivity extends Activity {
    private static final int MAX_WIDTH = Global.scale(400.0f);
    private static final int SPEECH_RESULT = 101;
    private ResultsAdapter adapter;
    private View box;
    private LinearLayout contentView;
    private TextView emptyView;
    private EditText field;
    private LoadMoreFooterView footerProgress;
    private ListImageLoaderWrapper imgLoader;
    private ListView list;
    private Runnable localSearchRunnable;
    private APIRequest searchReq;
    private Runnable searchRunnable;
    private FrameLayout wrap;
    private ArrayList<UserProfile> localResults = new ArrayList<>();
    private ArrayList<UserProfile> globalResults = new ArrayList<>();
    private boolean dataLoading = false;
    private String link = "";

    @Override // android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        getActionBar().hide();
        this.contentView = new LinearLayout(this);
        this.contentView.setOrientation(1);
        this.contentView.setBackgroundColor(-13551807);
        this.box = View.inflate(this, R.layout.quick_search_box, null);
        this.contentView.addView(this.box);
        this.list = new ListView(this) { // from class: com.vkontakte.android.QuickSearchActivity.1
            @Override // android.widget.AbsListView, android.view.View
            protected float getBottomFadingEdgeStrength() {
                return 0.0f;
            }
        };
        this.footerProgress = new LoadMoreFooterView(this);
        this.footerProgress.getProgressBar().setIndeterminateDrawable(getResources().getDrawable(R.drawable.progress_light));
        this.list.addFooterView(this.footerProgress, null, false);
        this.footerProgress.setVisible(false);
        ListView listView = this.list;
        ResultsAdapter resultsAdapter = new ResultsAdapter();
        this.adapter = resultsAdapter;
        listView.setAdapter((ListAdapter) resultsAdapter);
        this.list.setSelector(R.drawable.highlight_left_menu_first);
        this.list.setDivider(new PaddingColorDrawable(-12564398, Global.scale(15.0f)));
        this.list.setDividerHeight(Global.scale(1.0f));
        this.list.setVerticalFadingEdgeEnabled(true);
        this.list.setFadingEdgeLength(Global.scale(15.0f));
        this.emptyView = new TextView(this);
        this.emptyView.setText(R.string.nothing_found);
        this.emptyView.setGravity(49);
        this.emptyView.setPadding(0, Global.scale(30.0f), 0, 0);
        this.emptyView.setTextSize(17.0f);
        this.emptyView.setTextColor(-1426063361);
        this.wrap = new FrameLayout(this);
        this.wrap.addView(this.list);
        this.wrap.addView(this.emptyView, new FrameLayout.LayoutParams(-1, -1));
        this.contentView.addView(this.wrap, new LinearLayout.LayoutParams(-1, -1));
        setContentView(this.contentView);
        this.imgLoader = new ListImageLoaderWrapper(new ResultsImagesAdapter(), this.list, new ListImageLoaderWrapper.Listener() { // from class: com.vkontakte.android.QuickSearchActivity.2
            @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
            public void onScrolledToLastItem() {
            }

            @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
            public void onScrollStopped() {
            }

            @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
            public void onScrollStarted() {
                if (QuickSearchActivity.this.getCurrentFocus() != null) {
                    View f = QuickSearchActivity.this.getCurrentFocus();
                    f.clearFocus();
                    InputMethodManager imm = (InputMethodManager) QuickSearchActivity.this.getSystemService("input_method");
                    imm.hideSoftInputFromWindow(f.getWindowToken(), 0);
                }
            }
        });
        this.imgLoader.updateImages();
        this.list.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.vkontakte.android.QuickSearchActivity.3
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> arg0, View vv, int pos, long id) {
                if (id == 0) {
                    Intent intent = new Intent("android.intent.action.VIEW", Uri.parse("vkontakte://openvk.xyz/" + QuickSearchActivity.this.link));
                    QuickSearchActivity.this.startActivity(intent);
                } else if (id == 2147483647L) {
                    Bundle args = new Bundle();
                    args.putString("q", ((TextView) QuickSearchActivity.this.findViewById(R.id.quick_search_box)).getText().toString());
                    Navigate.to("BrowseUsersFragment", args, QuickSearchActivity.this);
                } else {
                    Bundle args2 = new Bundle();
                    args2.putInt("id", (int) id);
                    Navigate.to("ProfileFragment", args2, QuickSearchActivity.this);
                }
            }
        });
        this.field = (EditText) findViewById(R.id.quick_search_box);
        this.field.addTextChangedListener(new TextWatcher() { // from class: com.vkontakte.android.QuickSearchActivity.4
            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable arg0) {
            }

            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                QuickSearchActivity.this.findViewById(R.id.quick_search_clear).setVisibility(s.length() > 0 ? 0 : 8);
                QuickSearchActivity.this.searchLocal(s.toString());
                if (s.length() > 0) {
                    QuickSearchActivity.this.footerProgress.setVisible(true);
                }
                if (QuickSearchActivity.this.searchReq != null) {
                    QuickSearchActivity.this.searchReq.cancel();
                    QuickSearchActivity.this.searchReq = null;
                }
                QuickSearchActivity.this.globalResults.clear();
                QuickSearchActivity.this.updateList();
                if (QuickSearchActivity.this.searchRunnable != null) {
                    QuickSearchActivity.this.contentView.removeCallbacks(QuickSearchActivity.this.searchRunnable);
                } else {
                    QuickSearchActivity.this.searchRunnable = new SearchRunnable();
                }
                QuickSearchActivity.this.contentView.postDelayed(QuickSearchActivity.this.searchRunnable, 300L);
                if (QuickSearchActivity.this.localSearchRunnable != null) {
                    QuickSearchActivity.this.contentView.removeCallbacks(QuickSearchActivity.this.localSearchRunnable);
                } else {
                    QuickSearchActivity.this.localSearchRunnable = new LocalSearchRunnable();
                }
                QuickSearchActivity.this.contentView.postDelayed(QuickSearchActivity.this.localSearchRunnable, 200L);
            }
        });
        findViewById(R.id.quick_search_voice).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.QuickSearchActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                QuickSearchActivity.this.startVoiceRecognizer();
            }
        });
        if (!voiceSearchAvailable()) {
            findViewById(R.id.quick_search_voice).setVisibility(8);
        }
        findViewById(R.id.quick_search_clear).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.QuickSearchActivity.6
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                QuickSearchActivity.this.field.setText("");
            }
        });
        this.field.setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: com.vkontakte.android.QuickSearchActivity.7
            @Override // android.widget.TextView.OnEditorActionListener
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                InputMethodManager imm = (InputMethodManager) QuickSearchActivity.this.getSystemService("input_method");
                imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                if (QuickSearchActivity.this.searchRunnable != null) {
                    QuickSearchActivity.this.contentView.removeCallbacks(QuickSearchActivity.this.searchRunnable);
                    QuickSearchActivity.this.searchRunnable.run();
                    QuickSearchActivity.this.searchRunnable = null;
                    return true;
                }
                return true;
            }
        });
        findViewById(R.id.quick_search_clear).setVisibility(8);
        searchLocal("");
        updateWidth();
        if ("android.intent.action.SEARCH".equals(getIntent().getAction())) {
            this.field.setText(getIntent().getStringExtra("query"));
        }
    }

    @Override // android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration cfg) {
        super.onConfigurationChanged(cfg);
        updateWidth();
    }

    private void updateWidth() {
        int sw = getResources().getDisplayMetrics().widthPixels;
        if (sw > MAX_WIDTH) {
            int pad = sw - MAX_WIDTH;
            this.contentView.setPadding(pad / 2, 0, pad / 2, 0);
        } else {
            this.contentView.setPadding(0, 0, 0, 0);
        }
    }

    private boolean voiceSearchAvailable() {
        Intent intent = new Intent("android.speech.action.RECOGNIZE_SPEECH");
        return getPackageManager().queryIntentActivities(intent, 0).size() > 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void searchFromNetwork(final String q) {
        if (q.length() == 0) {
            this.globalResults.clear();
            updateList();
            this.footerProgress.setVisible(false);
        } else {
            this.dataLoading = true;
            updateList();
            this.searchReq = new SearchGetHints(q).setCallback(new SimpleCallback<List<UserProfile>>(this) { // from class: com.vkontakte.android.QuickSearchActivity.8
                @Override // com.vkontakte.android.api.Callback
                public void success(List<UserProfile> result) {
                    QuickSearchActivity.this.searchReq = null;
                    QuickSearchActivity.this.globalResults.clear();
                    try {
                        Pattern ptn = Pattern.compile("^(?:(?:http|https)://)?(?:vk\\.com|vkontakte\\.ru)?/?([a-zA-Z0-9_\\.\\?=&%-]+)$");
                        Matcher matcher = ptn.matcher(q);
                        if (matcher.matches()) {
                            QuickSearchActivity.this.link = matcher.group(1);
                            if (!QuickSearchActivity.this.link.matches("id[0-9]+") && !QuickSearchActivity.this.link.matches("club[0-9]+")) {
                                UserProfile p = new UserProfile();
                                p.fullName = QuickSearchActivity.this.getString(R.string.attach_link);
                                p.university = "openvk.xyz/" + QuickSearchActivity.this.link;
                                QuickSearchActivity.this.globalResults.add(p);
                            }
                        } else {
                            Pattern ptn2 = Pattern.compile("^@([a-zA-Z0-9_\\.-]+)$");
                            Matcher matcher2 = ptn2.matcher(q);
                            if (matcher2.matches()) {
                                QuickSearchActivity.this.link = matcher2.group(1);
                                UserProfile p2 = new UserProfile();
                                p2.fullName = QuickSearchActivity.this.getString(R.string.attach_link);
                                p2.university = "openvk.xyz/" + QuickSearchActivity.this.link;
                                QuickSearchActivity.this.globalResults.add(p2);
                            }
                        }
                    } catch (Exception x) {
                        Log.w("vk", x);
                    }
                    UserProfile extSearchProfile = new UserProfile();
                    extSearchProfile.fullName = QuickSearchActivity.this.getString(R.string.suggest_type_ext_search);
                    extSearchProfile.uid = Integer.MAX_VALUE;
                    extSearchProfile.university = null;
                    QuickSearchActivity.this.globalResults.add(extSearchProfile);
                    for (UserProfile pG : result) {
                        boolean found = false;
                        Iterator it2 = QuickSearchActivity.this.localResults.iterator();
                        while (true) {
                            if (!it2.hasNext()) {
                                break;
                            }
                            UserProfile pL = (UserProfile) it2.next();
                            if (pG.uid == pL.uid) {
                                found = true;
                                break;
                            }
                        }
                        if (!found) {
                            QuickSearchActivity.this.globalResults.add(pG);
                        }
                    }
                    QuickSearchActivity.this.footerProgress.setVisible(false);
                    QuickSearchActivity.this.dataLoading = false;
                    QuickSearchActivity.this.updateList();
                }

                @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse err) {
                    QuickSearchActivity.this.searchReq = null;
                    super.fail(err);
                    QuickSearchActivity.this.footerProgress.setVisible(false);
                    QuickSearchActivity.this.dataLoading = false;
                    QuickSearchActivity.this.updateList();
                }
            }).exec(this);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void searchLocal(String q) {
        int i;
        if (q == null || q.length() == 0) {
            this.localResults.clear();
            Friends.getFriends(this.localResults);
            if (this.localResults.size() > 30) {
                this.localResults.subList(30, this.localResults.size()).clear();
            }
        } else {
            this.localResults.clear();
            this.localResults.addAll(Friends.search(q));
            List<Group> gres = Groups.search(q);
            ArrayList<Integer> ids = new ArrayList<>();
            for (Group g : gres) {
                if (!ids.contains(Integer.valueOf(g.id))) {
                    ids.add(Integer.valueOf(g.id));
                    UserProfile p = new UserProfile();
                    p.uid = -g.id;
                    p.fullName = g.name;
                    p.photo = g.photo;
                    switch (g.type) {
                        case 1:
                            p.university = getString(g.isClosed > 0 ? R.string.closed_event : R.string.open_event);
                            break;
                        case 2:
                            p.university = getString(R.string.public_page);
                            break;
                        default:
                            if (g.isClosed == 0) {
                                i = R.string.open_group;
                            } else {
                                i = g.isClosed == 1 ? R.string.closed_group : R.string.private_group;
                            }
                            p.university = getString(i);
                            break;
                    }
                    this.localResults.add(p);
                }
            }
        }
        for (int i2 = 0; i2 < this.localResults.size(); i2++) {
            UserProfile pp = this.localResults.get(i2);
            if (pp.uid >= 0) {
                UserProfile p2 = new UserProfile();
                p2.uid = pp.uid;
                p2.photo = pp.photo;
                p2.firstName = pp.firstName;
                p2.lastName = pp.lastName;
                p2.fullName = p2.firstName + " " + p2.lastName;
                if (pp.uid > 0) {
                    p2.online = pp.online;
                    p2.university = null;
                }
                this.localResults.set(i2, p2);
            }
        }
        updateList();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateList() {
        this.adapter.notifyDataSetChanged();
        this.emptyView.setVisibility((this.adapter.getCount() != 0 || this.footerProgress.isVisible()) ? 8 : 0);
        this.list.post(new Runnable() { // from class: com.vkontakte.android.QuickSearchActivity.9
            @Override // java.lang.Runnable
            public void run() {
                QuickSearchActivity.this.imgLoader.updateImages();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startVoiceRecognizer() {
        Intent intent = new Intent("android.speech.action.RECOGNIZE_SPEECH");
        intent.putExtra("android.speech.extra.LANGUAGE_MODEL", "free_form");
        intent.putExtra("android.speech.extra.MAX_RESULTS", 10);
        startActivityForResult(intent, 101);
    }

    @Override // android.app.Activity
    public void onActivityResult(int reqCode, int resCode, Intent data) {
        if (reqCode == 101 && resCode == -1) {
            ArrayList<String> results = data.getStringArrayListExtra("android.speech.extra.RESULTS");
            if (results.size() > 0) {
                this.field.setText(results.get(0));
            }
        }
    }

    @Override // android.app.Activity
    public void onPause() {
        super.onPause();
        this.imgLoader.deactivate();
    }

    @Override // android.app.Activity
    public void onResume() {
        super.onResume();
        this.imgLoader.activate();
    }

    private class ResultsAdapter extends MultiSectionAdapter {
        private ResultsAdapter() {
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public View getView(int section, int item, View convertView) {
            UserProfile profile = (UserProfile) (section == 0 ? QuickSearchActivity.this.localResults : QuickSearchActivity.this.globalResults).get(item);
            View view = convertView;
            if (view == null) {
                view = View.inflate(QuickSearchActivity.this, profile.university != null ? R.layout.quick_search_item_subtitle : R.layout.quick_search_item, null);
            }
            view.setPadding(Global.scale(13.0f), 0, Global.scale(13.0f), 0);
            if (profile.f) {
                SpannableStringBuilder sb = new SpannableStringBuilder();
                sb.append(profile.fullName);
                Spannable sp = Spannable.Factory.getInstance().newSpannable("F");
                Drawable d = QuickSearchActivity.this.getResources().getDrawable(R.drawable.ic_verified);
                d.setBounds(0, 0, d.getIntrinsicWidth(), d.getIntrinsicHeight());
                sp.setSpan(new ImageSpan(d, 1), 0, 1, 0);
                sb.append(" ");
                sb.append((CharSequence) sp);
                ((TextView) view.findViewById(R.id.flist_item_text)).setText(sb);
            } else {
                ((TextView) view.findViewById(R.id.flist_item_text)).setText(profile.fullName);
            }
            if (profile.university != null) {
                ((TextView) view.findViewById(R.id.flist_item_subtext)).setText(profile.university);
            }
            if (profile.uid == 0) {
                ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageResource(R.drawable.ic_left_link);
            } else if (profile.uid != Integer.MAX_VALUE) {
                if (QuickSearchActivity.this.imgLoader.isAlreadyLoaded(profile.photo)) {
                    ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageBitmap(QuickSearchActivity.this.imgLoader.get(profile.photo));
                } else {
                    ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageResource(profile.uid > 0 ? R.drawable.user_placeholder_dark : R.drawable.group_placeholder_dark);
                }
            } else {
                ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageResource(R.drawable.ic_left_open_search);
            }
            view.findViewById(R.id.flist_item_online).setVisibility((profile.uid <= 0 || profile.online <= 0) ? 8 : 0);
            ((ImageView) view.findViewById(R.id.flist_item_online)).setImageResource(profile.online == 1 ? R.drawable.ic_left_online : R.drawable.ic_left_online_mobile);
            return view;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public String getSectionTitle(int section) {
            return section == 1 ? QuickSearchActivity.this.getString(R.string.search_global) : "";
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getSectionCount() {
            return 2;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getItemCount(int section) {
            switch (section) {
                case 0:
                    return QuickSearchActivity.this.localResults.size();
                case 1:
                    return QuickSearchActivity.this.globalResults.size();
                default:
                    return 0;
            }
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public long getItemId(int section, int item) {
            try {
                return ((UserProfile) (section == 0 ? QuickSearchActivity.this.localResults : QuickSearchActivity.this.globalResults).get(item)).uid;
            } catch (Exception e) {
                return -1L;
            }
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public boolean isSectionHeaderVisible(int section) {
            return section == 1 && QuickSearchActivity.this.globalResults.size() > 0;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getExtraViewTypeCount() {
            return 2;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getItemViewType(int section, int item) {
            return ((UserProfile) (section == 0 ? QuickSearchActivity.this.localResults : QuickSearchActivity.this.globalResults).get(item)).university != null ? 2 : 0;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getHeaderLayoutResource() {
            return R.layout.list_menu_section_header;
        }
    }

    private class ResultsImagesAdapter extends MultiSectionImageLoaderAdapter {
        private ResultsImagesAdapter() {
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getSectionCount() {
            return QuickSearchActivity.this.adapter.getSectionCount();
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getItemCount(int section) {
            return QuickSearchActivity.this.adapter.getItemCount(section);
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public boolean isSectionHeaderVisible(int section) {
            return QuickSearchActivity.this.adapter.isSectionHeaderVisible(section);
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getImageCountForItem(int section, int item) {
            long id = QuickSearchActivity.this.adapter.getItemId(section, item);
            return (id == 0 || id == 2147483647L) ? 0 : 1;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public String getImageURL(int section, int item, int image) {
            return ((UserProfile) (section == 0 ? QuickSearchActivity.this.localResults : QuickSearchActivity.this.globalResults).get(item)).photo;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter, com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            View v;
            View vv;
            int item2 = item + QuickSearchActivity.this.list.getHeaderViewsCount();
            if (item2 >= QuickSearchActivity.this.list.getFirstVisiblePosition() && item2 <= QuickSearchActivity.this.list.getLastVisiblePosition() && (v = QuickSearchActivity.this.list.getChildAt(item2 - QuickSearchActivity.this.list.getFirstVisiblePosition())) != null && (vv = v.findViewById(R.id.flist_item_photo)) != null) {
                ((ImageView) vv).setImageBitmap(bitmap);
            }
        }
    }

    private class SearchRunnable implements Runnable {
        private SearchRunnable() {
        }

        @Override // java.lang.Runnable
        public void run() {
            QuickSearchActivity.this.searchRunnable = null;
            QuickSearchActivity.this.searchFromNetwork(QuickSearchActivity.this.field.getText().toString());
        }
    }

    private class LocalSearchRunnable implements Runnable {
        private LocalSearchRunnable() {
        }

        @Override // java.lang.Runnable
        public void run() {
            QuickSearchActivity.this.localSearchRunnable = null;
            QuickSearchActivity.this.searchLocal(QuickSearchActivity.this.field.getText().toString());
        }
    }
}

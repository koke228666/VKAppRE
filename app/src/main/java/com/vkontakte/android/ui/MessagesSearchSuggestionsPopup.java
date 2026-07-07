package com.vkontakte.android.ui;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.support.v4.widget.ExploreByTouchHelper;
import android.text.Html;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.vkontakte.android.DialogEntry;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.messages.MessagesSearchDialogs;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.fragments.DialogsFragment;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;
import com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: loaded from: classes.dex */
public class MessagesSearchSuggestionsPopup {
    private SuggestionsAdapter adapter;
    private Context c;
    private TextView emptyView;
    private TextView footerView;
    private ListImageLoaderWrapper imgLoader;
    private ListView list;
    private Runnable pendingSearch;
    private ProgressBar progress;
    private APIRequest req;
    private SearchViewWrapper searchView;
    private DialogsFragment.SelectionListener selListener;
    private ArrayList<UserProfile> users = new ArrayList<>();
    private FrameLayout wrap;

    public MessagesSearchSuggestionsPopup(SearchViewWrapper s, Context context, boolean allowMsgs) {
        this.searchView = s;
        this.c = context;
        this.list = new DropDownListView(context);
        this.footerView = new TextView(context) { // from class: com.vkontakte.android.ui.MessagesSearchSuggestionsPopup.1
            @Override // android.widget.TextView, android.view.View
            public void onMeasure(int wms, int hms) {
                super.onMeasure(View.MeasureSpec.makeMeasureSpec(View.MeasureSpec.getSize(wms), APIRequest.ERROR_FLAG_LOCALIZED), hms);
            }
        };
        this.footerView.setLayoutParams(new AbsListView.LayoutParams(-1, Global.scale(42.0f)));
        this.footerView.setGravity(17);
        this.footerView.setTextSize(18.0f);
        this.footerView.setSingleLine();
        this.footerView.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        this.footerView.setPadding(Global.scale(12.0f), 0, Global.scale(12.0f), 0);
        this.footerView.setTextColor(ExploreByTouchHelper.INVALID_ID);
        if (allowMsgs) {
            this.list.addFooterView(this.footerView);
        }
        ListView listView = this.list;
        SuggestionsAdapter suggestionsAdapter = new SuggestionsAdapter();
        this.adapter = suggestionsAdapter;
        listView.setAdapter((ListAdapter) suggestionsAdapter);
        this.list.setSelector(R.drawable.highlight);
        this.list.setDivider(new ColorDrawable(-1710619));
        this.list.setDividerHeight(Global.scale(1.0f));
        this.list.setBackgroundColor(-1);
        int pad = this.list.getResources().getDimensionPixelOffset(R.dimen.list_side_padding);
        this.list.setPadding(pad, 0, pad, 0);
        this.list.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.vkontakte.android.ui.MessagesSearchSuggestionsPopup.2
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> arg0, View arg1, int pos, long arg3) {
                MessagesSearchSuggestionsPopup.this.wrap.setVisibility(8);
                if (pos < MessagesSearchSuggestionsPopup.this.users.size()) {
                    UserProfile p = (UserProfile) MessagesSearchSuggestionsPopup.this.users.get(pos);
                    if (MessagesSearchSuggestionsPopup.this.selListener != null) {
                        DialogEntry e = new DialogEntry();
                        e.profile = p;
                        MessagesSearchSuggestionsPopup.this.selListener.onItemSelected(e);
                        return;
                    } else {
                        Bundle args = new Bundle();
                        args.putInt("id", p.uid);
                        args.putCharSequence("title", p.fullName);
                        args.putCharSequence("photo", p.photo);
                        Navigate.to("ChatFragment", args, (Activity) MessagesSearchSuggestionsPopup.this.c);
                        MessagesSearchSuggestionsPopup.this.searchView.setExpanded(false);
                        return;
                    }
                }
                MessagesSearchSuggestionsPopup.this.searchView.submitQuery();
            }
        });
        this.list.onWindowFocusChanged(true);
        this.imgLoader = new ListImageLoaderWrapper(new SearchPhotosAdapter(), this.list, (ListImageLoaderWrapper.Listener) null);
        this.emptyView = new TextView(this.c);
        this.emptyView.setTextAppearance(this.c, R.style.EmptyTextView);
        this.emptyView.setGravity(17);
        this.emptyView.setText(R.string.nothing_found);
        this.progress = new ProgressBar(this.c);
        this.progress.setVisibility(8);
        this.wrap = new FrameLayout(this.c);
        this.wrap.addView(this.list);
        this.wrap.addView(this.emptyView, new FrameLayout.LayoutParams(-2, -2, 17));
        this.wrap.addView(this.progress, new FrameLayout.LayoutParams(Global.scale(40.0f), Global.scale(40.0f), 17));
        this.wrap.setVisibility(8);
        this.emptyView.setVisibility(8);
    }

    public void setSelectionListener(DialogsFragment.SelectionListener sl) {
        this.selListener = sl;
    }

    public View getView() {
        return this.wrap;
    }

    public void updateQuery(final String q) {
        Log.i("vk", "update query " + q);
        this.emptyView.setVisibility(8);
        this.progress.setVisibility(8);
        if (q.length() > 0) {
            this.footerView.setText(Html.fromHtml(this.c.getResources().getString(R.string.search_in_msgs1) + " <b>" + q.replace("<", "&lt;") + "</b> " + this.c.getResources().getString(R.string.search_in_msgs2)));
            this.users.clear();
            this.users.addAll(Friends.search(q));
            updateList();
            if (this.req != null) {
                this.req.cancel();
                this.req = null;
            }
            if (this.pendingSearch != null) {
                this.list.removeCallbacks(this.pendingSearch);
            }
            this.pendingSearch = new Runnable() { // from class: com.vkontakte.android.ui.MessagesSearchSuggestionsPopup.3
                @Override // java.lang.Runnable
                public void run() {
                    MessagesSearchSuggestionsPopup.this.searchOnServer(q);
                }
            };
            this.progress.setVisibility(this.list.getCount() <= this.list.getFooterViewsCount() ? 0 : 8);
            this.list.postDelayed(this.pendingSearch, 1000L);
            if (this.wrap.getVisibility() != 0) {
                this.wrap.setVisibility(0);
                return;
            }
            return;
        }
        this.wrap.setVisibility(8);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void searchOnServer(String q) {
        this.req = new MessagesSearchDialogs(q).setCallback(new Callback<ArrayList<UserProfile>>() { // from class: com.vkontakte.android.ui.MessagesSearchSuggestionsPopup.4
            @Override // com.vkontakte.android.api.Callback
            public void success(ArrayList<UserProfile> res) {
                MessagesSearchSuggestionsPopup.this.req = null;
                for (UserProfile u : MessagesSearchSuggestionsPopup.this.users) {
                    Iterator<UserProfile> it2 = res.iterator();
                    while (true) {
                        if (it2.hasNext()) {
                            UserProfile u2 = it2.next();
                            if (u2.uid == u.uid) {
                                res.remove(u2);
                                break;
                            }
                        }
                    }
                }
                MessagesSearchSuggestionsPopup.this.users.addAll(res);
                MessagesSearchSuggestionsPopup.this.updateList();
                MessagesSearchSuggestionsPopup.this.progress.setVisibility(8);
                MessagesSearchSuggestionsPopup.this.emptyView.setVisibility(MessagesSearchSuggestionsPopup.this.list.getCount() <= 0 ? 0 : 8);
            }

            @Override // com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                MessagesSearchSuggestionsPopup.this.req = null;
                MessagesSearchSuggestionsPopup.this.progress.setVisibility(8);
                MessagesSearchSuggestionsPopup.this.emptyView.setVisibility(MessagesSearchSuggestionsPopup.this.list.getCount() <= 0 ? 0 : 8);
            }
        });
        this.req.exec(this.list);
        this.pendingSearch = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateList() {
        this.adapter.notifyDataSetChanged();
        this.imgLoader.updateImages();
    }

    public boolean onKeyPreIme(int code, KeyEvent event) {
        if (this.wrap.getVisibility() != 0 || code != 4) {
            return false;
        }
        if (event.getAction() != 1) {
            return true;
        }
        this.wrap.setVisibility(8);
        return true;
    }

    private class SuggestionsAdapter extends BaseAdapter {
        private SuggestionsAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return MessagesSearchSuggestionsPopup.this.users.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int position) {
            return null;
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return 0L;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            View v;
            if (convertView == null) {
                v = View.inflate(MessagesSearchSuggestionsPopup.this.c, R.layout.messages_search_suggestion, null);
                v.setLayoutParams(new AbsListView.LayoutParams(-1, -2));
            } else {
                v = convertView;
            }
            UserProfile p = (UserProfile) MessagesSearchSuggestionsPopup.this.users.get(position);
            ((TextView) v.findViewById(R.id.msg_suggestion_text)).setText(p.fullName);
            if (p.uid <= 2000000000) {
                if (MessagesSearchSuggestionsPopup.this.imgLoader.isAlreadyLoaded(p.photo)) {
                    ((ImageView) v.findViewById(R.id.msg_suggestion_photo)).setImageBitmap(MessagesSearchSuggestionsPopup.this.imgLoader.get(p.photo));
                } else {
                    ((ImageView) v.findViewById(R.id.msg_suggestion_photo)).setImageResource(R.drawable.user_placeholder);
                }
            } else {
                ((ImageView) v.findViewById(R.id.msg_suggestion_photo)).setImageResource(R.drawable.ic_chat_multi);
            }
            return v;
        }
    }

    public void onPause() {
        this.imgLoader.deactivate();
    }

    public void onResume() {
        this.imgLoader.activate();
    }

    private class SearchPhotosAdapter implements ListImageLoaderAdapter {
        private SearchPhotosAdapter() {
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return MessagesSearchSuggestionsPopup.this.users.size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            return ((UserProfile) MessagesSearchSuggestionsPopup.this.users.get(item)).uid < 2000000000 ? 1 : 0;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            return ((UserProfile) MessagesSearchSuggestionsPopup.this.users.get(item)).photo;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            View v;
            View vv;
            int item2 = item + MessagesSearchSuggestionsPopup.this.list.getHeaderViewsCount();
            if (item2 >= MessagesSearchSuggestionsPopup.this.list.getFirstVisiblePosition() && item2 <= MessagesSearchSuggestionsPopup.this.list.getLastVisiblePosition() && (v = MessagesSearchSuggestionsPopup.this.list.getChildAt(item2 - MessagesSearchSuggestionsPopup.this.list.getFirstVisiblePosition())) != null && (vv = v.findViewById(R.id.msg_suggestion_photo)) != null) {
                ((ImageView) vv).setImageBitmap(bitmap);
            }
        }
    }

    private class DropDownListView extends ListView {
        private boolean mListSelectionHidden;

        public DropDownListView(Context context) {
            super(context);
        }

        @Override // android.view.View
        public boolean isInTouchMode() {
            return this.mListSelectionHidden || super.isInTouchMode();
        }

        @Override // android.view.View
        public boolean hasWindowFocus() {
            return true;
        }

        @Override // android.view.View
        public boolean isFocused() {
            return true;
        }

        @Override // android.view.ViewGroup, android.view.View
        public boolean hasFocus() {
            return true;
        }
    }
}

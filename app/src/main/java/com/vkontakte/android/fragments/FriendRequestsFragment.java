package com.vkontakte.android.fragments;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.ViewFlipper;
import com.google.android.gms.analytics.ecommerce.ProductAction;
import com.vkontakte.android.Global;
import com.vkontakte.android.MultiSectionImageLoaderAdapter;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.FriendRequest;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.execute.SetSubscriptionStatus;
import com.vkontakte.android.api.friends.FriendsGetRequestsPage;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.ui.MultiSectionAdapter;
import com.vkontakte.android.ui.PhotoStripView;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: loaded from: classes.dex */
public class FriendRequestsFragment extends BaseListFragment<Object> implements View.OnClickListener {
    private FriendRequestsAdapter adapter;
    private FriendReqPhotosAdapter imageAdapter;
    private ArrayList<FriendRequest> reqs = new ArrayList<>();
    ArrayList<FriendRequest> recommends = new ArrayList<>();
    ArrayList<UserProfile> suggestions = new ArrayList<>();
    private boolean showMoreRecommends = false;
    private boolean showMoreRequests = false;
    private boolean onlyRecommends = false;
    private boolean refreshAfterResume = false;
    private BroadcastReceiver receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.fragments.FriendRequestsFragment.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (Friends.ACTION_FRIEND_REQUESTS_CHANGED.equals(intent.getAction())) {
                FriendRequestsFragment.this.refreshAfterResume = true;
            }
        }
    };

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        if (!getArguments().containsKey("tab")) {
            if (getArguments().getBoolean("recommends")) {
                this.onlyRecommends = true;
                setTitle(R.string.friends_recommend);
                loadData();
            } else {
                setTitle(R.string.sett_friend_requests);
            }
        }
        IntentFilter filter = new IntentFilter();
        filter.addAction(Friends.ACTION_FRIEND_REQUESTS_CHANGED);
        VKApplication.context.registerReceiver(this.receiver, filter, "com.vkontakte.android.permission.ACCESS_DATA", null);
    }

    @Override // com.vkontakte.android.fragments.ContainerFragment, android.app.DialogFragment, android.app.Fragment
    public void onDetach() {
        try {
            VKApplication.context.unregisterReceiver(this.receiver);
        } catch (Exception e) {
        }
        super.onDetach();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.vkontakte.android.fragments.BaseListFragment
    public BaseAdapter getAdapter() {
        if (this.adapter == null) {
            this.adapter = new FriendRequestsAdapter();
        }
        return this.adapter;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListImageLoaderAdapter getImageLoaderAdapter() {
        if (this.imageAdapter == null) {
            this.imageAdapter = new FriendReqPhotosAdapter();
        }
        return this.imageAdapter;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected void setListViewAppearance(ListView l) {
        this.contentView.setBackgroundColor(getResources().getColor(R.color.cards_bg));
        l.setDivider(null);
        l.setDividerHeight(0);
        l.setHeaderDividersEnabled(false);
        l.setSelector(R.drawable.highlight_post);
        l.setDrawSelectorOnTop(true);
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment
    public void doLoadData() {
        this.currentRequest = new FriendsGetRequestsPage().setCallback(new SimpleCallback<FriendsGetRequestsPage.Result>(this) { // from class: com.vkontakte.android.fragments.FriendRequestsFragment.2
            @Override // com.vkontakte.android.api.Callback
            public void success(FriendsGetRequestsPage.Result res) {
                if (FriendRequestsFragment.this.reqs.size() == 0 || FriendRequestsFragment.this.refreshing) {
                    FriendRequestsFragment.this.reqs.clear();
                    FriendRequestsFragment.this.suggestions.clear();
                }
                if (FriendRequestsFragment.this.refreshing) {
                    FriendRequestsFragment.this.recommends.clear();
                }
                FriendRequestsFragment.this.recommends.addAll(res.recommends);
                FriendRequestsFragment.this.showMoreRecommends = res.numRecoms > 3 && !FriendRequestsFragment.this.onlyRecommends;
                FriendRequestsFragment.this.showMoreRequests = res.numRequests > 3;
                ArrayList<FriendRequest> toDisplay = new ArrayList<>();
                ArrayList<Integer> ids = new ArrayList<>();
                Iterator it2 = FriendRequestsFragment.this.reqs.iterator();
                while (it2.hasNext()) {
                    ids.add(Integer.valueOf(((FriendRequest) it2.next()).profile.uid));
                }
                for (FriendRequest req : res.reqs) {
                    if (!ids.contains(Integer.valueOf(req.profile.uid))) {
                        ids.add(Integer.valueOf(req.profile.uid));
                        toDisplay.add(req);
                    }
                }
                FriendRequestsFragment.this.reqs.addAll(toDisplay);
                FriendRequestsFragment.this.dataLoading = false;
                FriendRequestsFragment.this.suggestions.clear();
                FriendRequestsFragment.this.suggestions.addAll(res.suggested);
                FriendRequestsFragment.this.loaded = true;
                FriendRequestsFragment.this.showContent();
                FriendRequestsFragment.this.updateList();
                if (FriendRequestsFragment.this.refreshing) {
                    FriendRequestsFragment.this.refreshDone();
                }
            }
        }).exec(getActivity());
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        int uid = ((Integer) ((View) v.getTag(R.id.freqs_tag_parent)).getTag()).intValue();
        boolean _isSuggestion = false;
        FriendRequest _req = null;
        Iterator<FriendRequest> it2 = this.reqs.iterator();
        while (true) {
            if (!it2.hasNext()) {
                break;
            }
            FriendRequest req = it2.next();
            if (req.profile.uid == uid) {
                _req = req;
                break;
            }
        }
        if (_req == null) {
            Iterator<FriendRequest> it3 = this.recommends.iterator();
            while (true) {
                if (!it3.hasNext()) {
                    break;
                }
                FriendRequest req2 = it3.next();
                if (req2.profile.uid == uid) {
                    _req = req2;
                    _isSuggestion = true;
                    break;
                }
            }
        }
        FriendRequest req3 = _req;
        boolean isSuggestion = _isSuggestion;
        if (req3.state == 0) {
            if (ProductAction.ACTION_ADD.equals(v.getTag().toString())) {
                req3.state = 2;
                animateStateTransition((View) v.getTag(R.id.freqs_tag_parent), true, isSuggestion);
                Friends.add(req3.profile);
            }
            if ("decline".equals(v.getTag().toString())) {
                animateStateTransition((View) v.getTag(R.id.freqs_tag_parent), false, isSuggestion);
                req3.state = 3;
                Friends.delete(uid);
            }
        }
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        if (id == -1) {
            Navigate.to("SuggestedFriendsFragment", new Bundle(), getActivity());
        } else {
            if (id == -2) {
                Navigate.to("IncomingFriendRequestsFragment", new Bundle(), getActivity());
                return;
            }
            Bundle args = new Bundle();
            args.putInt("id", (int) id);
            Navigate.to("ProfileFragment", args, getActivity());
        }
    }

    private void animateStateTransition(View view, boolean accepted, boolean suggestion) {
        int i = R.string.friend_req_declined;
        ViewFlipper flipper = (ViewFlipper) view.findViewById(R.id.friend_req_flipper);
        TextView textView = (TextView) flipper.findViewById(R.id.friend_req_result_text);
        if (suggestion) {
            if (accepted) {
                i = R.string.friend_req_sent;
            }
        } else if (accepted) {
            i = R.string.friend_req_accepted;
        }
        textView.setText(i);
        ((TextView) flipper.findViewById(R.id.friend_req_result_text)).setTextColor(-6710887);
        flipper.setDisplayedChild(2);
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, uk.co.senab.actionbarpulltorefresh.library.listeners.OnRefreshListener
    public void onRefreshStarted(View view) {
        this.refreshing = true;
        loadData();
    }

    @Override // android.app.Fragment
    public void onResume() {
        super.onResume();
        this.adapter.notifyDataSetInvalidated();
        if (this.refreshAfterResume) {
            this.refreshAfterResume = false;
        }
    }

    protected void onSubscribeClick(int pos) {
        final boolean needSubscribe;
        final UserProfile p = this.suggestions.get(pos);
        if (p.online != 2 && p.online != -2) {
            if (p.online == 0) {
                p.online = 2;
                this.adapter.notifyDataSetChanged();
                needSubscribe = true;
            } else {
                p.online = -2;
                this.adapter.notifyDataSetChanged();
                needSubscribe = false;
            }
            new SetSubscriptionStatus(p.uid, needSubscribe).setCallback(new SimpleCallback<Integer>(getActivity()) { // from class: com.vkontakte.android.fragments.FriendRequestsFragment.3
                @Override // com.vkontakte.android.api.Callback
                public void success(Integer result) {
                    p.online = needSubscribe ? 1 : 0;
                }

                @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse err) {
                    p.online = needSubscribe ? 0 : 1;
                    FriendRequestsFragment.this.adapter.notifyDataSetChanged();
                    super.fail(err);
                }
            }).exec(getActivity());
        }
    }

    private class FriendRequestsAdapter extends MultiSectionAdapter {
        private FriendRequestsAdapter() {
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public View getView(int section, int pos, View view) {
            boolean added;
            if (section == 2) {
                if (view == null) {
                    view = View.inflate(FriendRequestsFragment.this.getActivity(), R.layout.suggest_list_item, null);
                    view.findViewById(R.id.flist_item_online).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.FriendRequestsFragment.FriendRequestsAdapter.1
                        @Override // android.view.View.OnClickListener
                        public void onClick(View v) {
                            int p = ((Integer) v.getTag()).intValue();
                            FriendRequestsFragment.this.onSubscribeClick(p);
                        }
                    });
                }
                if (pos == 0) {
                    view.setBackgroundResource(R.drawable.bg_post_comments_top);
                } else if (pos == FriendRequestsFragment.this.suggestions.size() - 1) {
                    view.setBackgroundResource(R.drawable.bg_post_comments_btm);
                } else {
                    view.setBackgroundResource(R.drawable.bg_post_comments_mid);
                }
                UserProfile u = FriendRequestsFragment.this.suggestions.get(pos);
                ((TextView) view.findViewById(R.id.flist_item_text)).setText(u.fullName);
                ((TextView) view.findViewById(R.id.flist_item_subtext)).setText(u.university);
                if (FriendRequestsFragment.this.imgLoader.isAlreadyLoaded(u.photo)) {
                    ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageBitmap(FriendRequestsFragment.this.imgLoader.get(u.photo));
                } else {
                    ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageResource(u.uid < 0 ? R.drawable.group_placeholder : R.drawable.user_placeholder);
                }
                view.findViewById(R.id.flist_item_online).setTag(Integer.valueOf(pos));
                if (u.online == 0) {
                    added = u.isFriend;
                } else {
                    added = u.online > 0;
                }
                ((ImageView) view.findViewById(R.id.flist_item_online)).setImageResource((added || u.isFriend) ? R.drawable.ic_suggest_added : R.drawable.ic_suggest_add);
                view.findViewById(R.id.flist_item_online).setEnabled(!u.isFriend);
                return view;
            }
            if ((section == 0 && pos == FriendRequestsFragment.this.recommends.size()) || (section == 1 && pos == FriendRequestsFragment.this.reqs.size())) {
                if (view == null) {
                    view = View.inflate(FriendRequestsFragment.this.getActivity(), R.layout.friend_req_show_all, null);
                }
                if (section == 0) {
                    ((TextView) view.findViewById(R.id.text)).setText(R.string.friends_show_all_recommends);
                }
                if (section == 1) {
                    ((TextView) view.findViewById(R.id.text)).setText(R.string.friends_show_all_requests);
                }
                return view;
            }
            if (view == null) {
                view = View.inflate(FriendRequestsFragment.this.getActivity(), R.layout.friends_req_item, null);
                view.findViewById(R.id.friend_req_btn_add).setTag(ProductAction.ACTION_ADD);
                view.findViewById(R.id.friend_req_btn_add).setOnClickListener(FriendRequestsFragment.this);
                view.findViewById(R.id.friend_req_btn_decline).setTag("decline");
                view.findViewById(R.id.friend_req_btn_decline).setOnClickListener(FriendRequestsFragment.this);
                view.findViewById(R.id.friend_req_btn_add).setTag(R.id.freqs_tag_parent, view);
                view.findViewById(R.id.friend_req_btn_decline).setTag(R.id.freqs_tag_parent, view);
            }
            FriendRequest req = null;
            switch (section) {
                case 0:
                    FriendRequest req2 = FriendRequestsFragment.this.recommends.get(pos);
                    req = req2;
                    break;
                case 1:
                    req = (FriendRequest) FriendRequestsFragment.this.reqs.get(pos);
                    break;
            }
            ((TextView) view.findViewById(R.id.friend_req_name)).setText(req.profile.fullName);
            if (req.info != null) {
                ((TextView) view.findViewById(R.id.friend_req_info)).setText(req.info);
                ((TextView) view.findViewById(R.id.friend_req_info)).setMaxHeight(9000);
            } else {
                ((TextView) view.findViewById(R.id.friend_req_info)).setMaxHeight(0);
            }
            if (req.message != null && req.message.length() > 0) {
                view.findViewById(R.id.friend_req_message).setVisibility(0);
                ((TextView) view.findViewById(R.id.friend_req_message)).setText(req.message);
            } else {
                view.findViewById(R.id.friend_req_message).setVisibility(8);
            }
            if (req.numMutualFriends > 0) {
                view.findViewById(R.id.friend_req_nmutual).setVisibility(0);
                view.findViewById(R.id.friend_req_mutual_photos).setVisibility(0);
                ((TextView) view.findViewById(R.id.friend_req_nmutual)).setText(FriendRequestsFragment.this.getResources().getQuantityString(R.plurals.num_mutual_friends_req, req.numMutualFriends, Integer.valueOf(req.numMutualFriends)));
                PhotoStripView psv = (PhotoStripView) view.findViewById(R.id.friend_req_mutual_photos);
                psv.setCount(Math.min(req.mutualFriends.length, 5));
                for (int i = 0; i < Math.min(req.mutualFriends.length, 5); i++) {
                    if (FriendRequestsFragment.this.imgLoader.isAlreadyLoaded(req.mutualFriends[i].photo)) {
                        psv.setBitmap(i, FriendRequestsFragment.this.imgLoader.get(req.mutualFriends[i].photo));
                    } else {
                        psv.setBitmap(i, Global.getResBitmap(FriendRequestsFragment.this.getResources(), R.drawable.user_placeholder));
                    }
                }
            } else {
                view.findViewById(R.id.friend_req_nmutual).setVisibility(8);
                view.findViewById(R.id.friend_req_mutual_photos).setVisibility(8);
            }
            ViewFlipper flipper = (ViewFlipper) view.findViewById(R.id.friend_req_flipper);
            flipper.setInAnimation(null);
            flipper.setOutAnimation(null);
            switch (req.state) {
                case 0:
                    flipper.setDisplayedChild(0);
                    break;
                case 1:
                    flipper.setDisplayedChild(1);
                    break;
                case 2:
                case 3:
                    flipper.setDisplayedChild(2);
                    break;
            }
            flipper.setInAnimation(FriendRequestsFragment.this.getActivity(), R.anim.push_up_in);
            flipper.setOutAnimation(FriendRequestsFragment.this.getActivity(), R.anim.push_up_out);
            if (req.state == 2) {
                ((TextView) flipper.findViewById(R.id.friend_req_result_text)).setText(section == 1 ? R.string.friend_req_accepted : R.string.friend_req_sent);
            }
            if (req.state == 3) {
                ((TextView) flipper.findViewById(R.id.friend_req_result_text)).setText(R.string.friend_req_declined);
            }
            if (FriendRequestsFragment.this.imgLoader.isAlreadyLoaded(req.profile.photo)) {
                ((ImageView) view.findViewById(R.id.friend_req_photo)).setImageBitmap(FriendRequestsFragment.this.imgLoader.get(req.profile.photo));
            } else {
                ((ImageView) view.findViewById(R.id.friend_req_photo)).setImageResource(R.drawable.user_placeholder);
            }
            view.setTag(Integer.valueOf(req.profile.uid));
            view.setTag(R.id.freqs_tag_is_req, Boolean.valueOf(section == 1));
            return view;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public String getSectionTitle(int section) {
            if (section == 0) {
                return FriendRequestsFragment.this.getResources().getString(R.string.friends_recommend);
            }
            if (section == 1) {
                return FriendRequestsFragment.this.getResources().getString(R.string.friend_requests);
            }
            if (section == 2) {
                return FriendRequestsFragment.this.getResources().getString(R.string.suggest_friends);
            }
            return null;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getItemViewType(int section, int item) {
            if (section == 0 && item == FriendRequestsFragment.this.recommends.size()) {
                return 2;
            }
            if (section == 1 && item == FriendRequestsFragment.this.reqs.size()) {
                return 2;
            }
            return section == 2 ? 3 : 0;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getExtraViewTypeCount() {
            return 2;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getSectionCount() {
            return 3;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getItemCount(int section) {
            switch (section) {
                case 0:
                    return (FriendRequestsFragment.this.showMoreRecommends ? 1 : 0) + FriendRequestsFragment.this.recommends.size();
                case 1:
                    return (FriendRequestsFragment.this.showMoreRequests ? 1 : 0) + FriendRequestsFragment.this.reqs.size();
                case 2:
                    return FriendRequestsFragment.this.suggestions.size();
                default:
                    return FriendRequestsFragment.this.suggestions.size();
            }
        }

        /* JADX WARN: Removed duplicated region for block: B:16:0x003d  */
        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public long getItemId(int r4, int r5) {
            /*
                r3 = this;
                r2 = 1
                if (r4 != 0) goto L10
                com.vkontakte.android.fragments.FriendRequestsFragment r1 = com.vkontakte.android.fragments.FriendRequestsFragment.this
                java.util.ArrayList<com.vkontakte.android.api.FriendRequest> r1 = r1.recommends
                int r1 = r1.size()
                if (r5 != r1) goto L10
                r1 = -1
            Lf:
                return r1
            L10:
                if (r4 != r2) goto L21
                com.vkontakte.android.fragments.FriendRequestsFragment r1 = com.vkontakte.android.fragments.FriendRequestsFragment.this
                java.util.ArrayList r1 = com.vkontakte.android.fragments.FriendRequestsFragment.access$300(r1)
                int r1 = r1.size()
                if (r5 != r1) goto L21
                r1 = -2
                goto Lf
            L21:
                if (r4 != 0) goto L3d
                com.vkontakte.android.fragments.FriendRequestsFragment r1 = com.vkontakte.android.fragments.FriendRequestsFragment.this     // Catch: java.lang.Exception -> L6b
                java.util.ArrayList<com.vkontakte.android.api.FriendRequest> r1 = r1.recommends     // Catch: java.lang.Exception -> L6b
                int r1 = r1.size()     // Catch: java.lang.Exception -> L6b
                if (r1 <= 0) goto L3d
                com.vkontakte.android.fragments.FriendRequestsFragment r1 = com.vkontakte.android.fragments.FriendRequestsFragment.this     // Catch: java.lang.Exception -> L6b
                java.util.ArrayList<com.vkontakte.android.api.FriendRequest> r1 = r1.recommends     // Catch: java.lang.Exception -> L6b
                java.lang.Object r1 = r1.get(r5)     // Catch: java.lang.Exception -> L6b
                com.vkontakte.android.api.FriendRequest r1 = (com.vkontakte.android.api.FriendRequest) r1     // Catch: java.lang.Exception -> L6b
                com.vkontakte.android.UserProfile r1 = r1.profile     // Catch: java.lang.Exception -> L6b
                int r1 = r1.uid     // Catch: java.lang.Exception -> L6b
                long r1 = (long) r1     // Catch: java.lang.Exception -> L6b
                goto Lf
            L3d:
                if (r4 != r2) goto L5d
                com.vkontakte.android.fragments.FriendRequestsFragment r1 = com.vkontakte.android.fragments.FriendRequestsFragment.this     // Catch: java.lang.Exception -> L6b
                java.util.ArrayList r1 = com.vkontakte.android.fragments.FriendRequestsFragment.access$300(r1)     // Catch: java.lang.Exception -> L6b
                int r1 = r1.size()     // Catch: java.lang.Exception -> L6b
                if (r1 <= 0) goto L5d
                com.vkontakte.android.fragments.FriendRequestsFragment r1 = com.vkontakte.android.fragments.FriendRequestsFragment.this     // Catch: java.lang.Exception -> L6b
                java.util.ArrayList r1 = com.vkontakte.android.fragments.FriendRequestsFragment.access$300(r1)     // Catch: java.lang.Exception -> L6b
                java.lang.Object r1 = r1.get(r5)     // Catch: java.lang.Exception -> L6b
                com.vkontakte.android.api.FriendRequest r1 = (com.vkontakte.android.api.FriendRequest) r1     // Catch: java.lang.Exception -> L6b
                com.vkontakte.android.UserProfile r1 = r1.profile     // Catch: java.lang.Exception -> L6b
                int r1 = r1.uid     // Catch: java.lang.Exception -> L6b
                long r1 = (long) r1     // Catch: java.lang.Exception -> L6b
                goto Lf
            L5d:
                com.vkontakte.android.fragments.FriendRequestsFragment r1 = com.vkontakte.android.fragments.FriendRequestsFragment.this     // Catch: java.lang.Exception -> L6b
                java.util.ArrayList<com.vkontakte.android.UserProfile> r1 = r1.suggestions     // Catch: java.lang.Exception -> L6b
                java.lang.Object r1 = r1.get(r5)     // Catch: java.lang.Exception -> L6b
                com.vkontakte.android.UserProfile r1 = (com.vkontakte.android.UserProfile) r1     // Catch: java.lang.Exception -> L6b
                int r1 = r1.uid     // Catch: java.lang.Exception -> L6b
                long r1 = (long) r1
                goto Lf
            L6b:
                r0 = move-exception
                r1 = 0
                goto Lf
            */
            throw new UnsupportedOperationException("Method not decompiled: com.vkontakte.android.fragments.FriendRequestsFragment.FriendRequestsAdapter.getItemId(int, int):long");
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public boolean isSectionHeaderVisible(int section) {
            if (section == 0 && !FriendRequestsFragment.this.onlyRecommends) {
                return FriendRequestsFragment.this.recommends.size() > 0;
            }
            if (section == 1) {
                return FriendRequestsFragment.this.recommends.size() > 0 && FriendRequestsFragment.this.reqs.size() > 0;
            }
            if (section == 2) {
                return FriendRequestsFragment.this.reqs.size() > 0 && FriendRequestsFragment.this.suggestions.size() > 0;
            }
            return false;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getHeaderLayoutResource() {
            return R.layout.list_cards_section_header;
        }
    }

    private class FriendReqPhotosAdapter extends MultiSectionImageLoaderAdapter {
        private FriendReqPhotosAdapter() {
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter, com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            int item2;
            View view;
            if (FriendRequestsFragment.this.getActivity() != null && (item2 = item + FriendRequestsFragment.this.list.getHeaderViewsCount()) >= FriendRequestsFragment.this.list.getFirstVisiblePosition() && item2 <= FriendRequestsFragment.this.list.getLastVisiblePosition() && (view = FriendRequestsFragment.this.list.getChildAt(item2 - FriendRequestsFragment.this.list.getFirstVisiblePosition())) != null) {
                ImageView iv = (ImageView) view.findViewById(R.id.friend_req_photo);
                if (iv == null) {
                    iv = (ImageView) view.findViewById(R.id.flist_item_photo);
                }
                if (iv != null) {
                    if (image == 0) {
                        iv.setImageBitmap(bitmap);
                    } else {
                        PhotoStripView psv = (PhotoStripView) view.findViewById(R.id.friend_req_mutual_photos);
                        psv.setBitmap(image - 1, bitmap);
                    }
                }
            }
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getSectionCount() {
            return 3;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getItemCount(int section) {
            return FriendRequestsFragment.this.adapter.getItemCount(section);
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public boolean isSectionHeaderVisible(int section) {
            if (FriendRequestsFragment.this.adapter == null) {
                return false;
            }
            return FriendRequestsFragment.this.adapter.isSectionHeaderVisible(section);
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getImageCountForItem(int section, int item) {
            if (section == 0 && item == FriendRequestsFragment.this.recommends.size()) {
                return 0;
            }
            FriendRequest req = null;
            switch (section) {
                case 0:
                    FriendRequest req2 = FriendRequestsFragment.this.recommends.get(item);
                    req = req2;
                    break;
                case 1:
                    req = (FriendRequest) FriendRequestsFragment.this.reqs.get(item);
                    break;
                case 2:
                    return 1;
            }
            if (req != null) {
                return Math.min(req.mutualFriends != null ? req.mutualFriends.length : 0, 5) + 1;
            }
            return 0;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public String getImageURL(int section, int item, int image) {
            FriendRequest req = null;
            switch (section) {
                case 0:
                    FriendRequest req2 = FriendRequestsFragment.this.recommends.get(item);
                    req = req2;
                    break;
                case 1:
                    req = (FriendRequest) FriendRequestsFragment.this.reqs.get(item);
                    break;
                case 2:
                    return FriendRequestsFragment.this.suggestions.get(item).photo;
            }
            return image == 0 ? req.profile.photo : req.mutualFriends[image - 1].photo;
        }
    }
}

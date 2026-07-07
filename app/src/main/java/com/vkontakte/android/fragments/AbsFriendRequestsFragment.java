package com.vkontakte.android.fragments;

import android.app.Activity;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.ViewFlipper;
import com.google.android.gms.analytics.ecommerce.ProductAction;
import com.vkontakte.android.Global;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.api.FriendRequest;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.ui.PhotoStripView;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;
import java.util.Iterator;

/* JADX INFO: loaded from: classes.dex */
public abstract class AbsFriendRequestsFragment extends PreloadingListFragment<FriendRequest> {
    private FriendRequestsAdapter adapter;
    private View.OnClickListener reqButtonsClickListener;

    public AbsFriendRequestsFragment() {
        super(20);
        this.reqButtonsClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.AbsFriendRequestsFragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                int uid = ((Integer) ((View) v.getTag(R.id.freqs_tag_parent)).getTag()).intValue();
                FriendRequest req = null;
                Iterator it2 = AbsFriendRequestsFragment.this.data.iterator();
                while (true) {
                    if (!it2.hasNext()) {
                        break;
                    }
                    FriendRequest _req = (FriendRequest) it2.next();
                    if (_req.profile.uid == uid) {
                        req = _req;
                        break;
                    }
                }
                if (req.state == 0) {
                    if (ProductAction.ACTION_ADD.equals(v.getTag().toString())) {
                        req.state = 2;
                        AbsFriendRequestsFragment.this.animateStateTransition((View) v.getTag(R.id.freqs_tag_parent), true);
                        Friends.add(req.profile);
                    }
                    if ("decline".equals(v.getTag().toString())) {
                        AbsFriendRequestsFragment.this.animateStateTransition((View) v.getTag(R.id.freqs_tag_parent), false);
                        req.state = 3;
                        Friends.delete(uid);
                    }
                }
            }
        };
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        loadData();
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListAdapter getAdapter() {
        if (this.adapter == null) {
            this.adapter = new FriendRequestsAdapter();
        }
        return this.adapter;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListImageLoaderAdapter getImageLoaderAdapter() {
        return new FriendRequestsImageLoaderAdapter();
    }

    protected CharSequence getRequestAcceptedText() {
        return getString(R.string.friend_req_accepted);
    }

    protected CharSequence getRequestDeclinedText() {
        return getString(R.string.friend_req_declined);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void animateStateTransition(View view, boolean accepted) {
        ViewFlipper flipper = (ViewFlipper) view.findViewById(R.id.friend_req_flipper);
        ((TextView) flipper.findViewById(R.id.friend_req_result_text)).setText(accepted ? getRequestAcceptedText() : getRequestDeclinedText());
        ((TextView) flipper.findViewById(R.id.friend_req_result_text)).setTextColor(-6710887);
        flipper.setDisplayedChild(2);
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

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        Bundle args = new Bundle();
        args.putInt("id", (int) id);
        Navigate.to("ProfileFragment", args, getActivity());
    }

    private class FriendRequestsAdapter extends BaseAdapter {
        private FriendRequestsAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return AbsFriendRequestsFragment.this.data.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int position) {
            return AbsFriendRequestsFragment.this.data.get(position);
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return ((FriendRequest) AbsFriendRequestsFragment.this.data.get(position)).profile.uid;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View view, ViewGroup parent) {
            if (view == null) {
                view = View.inflate(AbsFriendRequestsFragment.this.getActivity(), R.layout.friends_req_item, null);
                view.findViewById(R.id.friend_req_btn_add).setTag(ProductAction.ACTION_ADD);
                view.findViewById(R.id.friend_req_btn_add).setOnClickListener(AbsFriendRequestsFragment.this.reqButtonsClickListener);
                view.findViewById(R.id.friend_req_btn_decline).setTag("decline");
                view.findViewById(R.id.friend_req_btn_decline).setOnClickListener(AbsFriendRequestsFragment.this.reqButtonsClickListener);
                view.findViewById(R.id.friend_req_btn_add).setTag(R.id.freqs_tag_parent, view);
                view.findViewById(R.id.friend_req_btn_decline).setTag(R.id.freqs_tag_parent, view);
            }
            FriendRequest req = (FriendRequest) AbsFriendRequestsFragment.this.data.get(position);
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
                ((TextView) view.findViewById(R.id.friend_req_nmutual)).setText(AbsFriendRequestsFragment.this.getResources().getQuantityString(R.plurals.num_mutual_friends_req, req.numMutualFriends, Integer.valueOf(req.numMutualFriends)));
                PhotoStripView psv = (PhotoStripView) view.findViewById(R.id.friend_req_mutual_photos);
                psv.setCount(Math.min(req.mutualFriends.length, 5));
                for (int i = 0; i < Math.min(req.mutualFriends.length, 5); i++) {
                    if (AbsFriendRequestsFragment.this.imgLoader.isAlreadyLoaded(req.mutualFriends[i].photo)) {
                        psv.setBitmap(i, AbsFriendRequestsFragment.this.imgLoader.get(req.mutualFriends[i].photo));
                    } else {
                        psv.setBitmap(i, Global.getResBitmap(AbsFriendRequestsFragment.this.getResources(), R.drawable.user_placeholder));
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
            flipper.setInAnimation(AbsFriendRequestsFragment.this.getActivity(), R.anim.push_up_in);
            flipper.setOutAnimation(AbsFriendRequestsFragment.this.getActivity(), R.anim.push_up_out);
            if (req.state == 2) {
                ((TextView) flipper.findViewById(R.id.friend_req_result_text)).setText(AbsFriendRequestsFragment.this.getRequestAcceptedText());
            }
            if (req.state == 3) {
                ((TextView) flipper.findViewById(R.id.friend_req_result_text)).setText(AbsFriendRequestsFragment.this.getRequestDeclinedText());
            }
            if (AbsFriendRequestsFragment.this.imgLoader.isAlreadyLoaded(req.profile.photo)) {
                ((ImageView) view.findViewById(R.id.friend_req_photo)).setImageBitmap(AbsFriendRequestsFragment.this.imgLoader.get(req.profile.photo));
            } else {
                ((ImageView) view.findViewById(R.id.friend_req_photo)).setImageResource(R.drawable.user_placeholder);
            }
            view.setTag(Integer.valueOf(req.profile.uid));
            return view;
        }
    }

    private class FriendRequestsImageLoaderAdapter implements ListImageLoaderAdapter {
        private FriendRequestsImageLoaderAdapter() {
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return AbsFriendRequestsFragment.this.data.size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            FriendRequest req = (FriendRequest) AbsFriendRequestsFragment.this.data.get(item);
            return Math.min(req.mutualFriends == null ? 0 : req.mutualFriends.length, 5) + 1;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            FriendRequest req = (FriendRequest) AbsFriendRequestsFragment.this.data.get(item);
            return image == 0 ? req.profile.photo : req.mutualFriends[image - 1].photo;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            int item2;
            View view;
            ImageView iv;
            if (AbsFriendRequestsFragment.this.getActivity() != null && (item2 = item + AbsFriendRequestsFragment.this.list.getHeaderViewsCount()) >= AbsFriendRequestsFragment.this.list.getFirstVisiblePosition() && item2 <= AbsFriendRequestsFragment.this.list.getLastVisiblePosition() && (view = AbsFriendRequestsFragment.this.list.getChildAt(item2 - AbsFriendRequestsFragment.this.list.getFirstVisiblePosition())) != null && (iv = (ImageView) view.findViewById(R.id.friend_req_photo)) != null) {
                if (image == 0) {
                    iv.setImageBitmap(bitmap);
                } else {
                    PhotoStripView psv = (PhotoStripView) view.findViewById(R.id.friend_req_mutual_photos);
                    psv.setBitmap(image - 1, bitmap);
                }
            }
        }
    }
}

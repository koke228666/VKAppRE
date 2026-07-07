package com.vkontakte.android.fragments.groupadmin;

import android.graphics.Bitmap;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.ViewFlipper;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.SimpleListCallback;
import com.vkontakte.android.api.groups.GroupsApproveRequest;
import com.vkontakte.android.api.groups.GroupsGetRequests;
import com.vkontakte.android.api.groups.GroupsRemoveUser;
import com.vkontakte.android.fragments.PreloadingListFragment;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;
import java.util.Iterator;

/* JADX INFO: loaded from: classes.dex */
public class RequestsFragment extends PreloadingListFragment<UserProfile> {
    private RequestsAdapter adapter;
    private View.OnClickListener clickListener;

    public RequestsFragment() {
        super(50);
        this.clickListener = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.groupadmin.RequestsFragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                boolean accept = v.getId() == R.id.friend_req_btn_add;
                View item = (View) v.getTag(R.id.freqs_tag_parent);
                RequestsFragment.this.animateStateTransition(item, accept);
                int uid = ((Integer) item.getTag(R.id.id)).intValue();
                Iterator it2 = RequestsFragment.this.data.iterator();
                while (true) {
                    if (!it2.hasNext()) {
                        break;
                    }
                    UserProfile p = (UserProfile) it2.next();
                    if (p.uid == uid) {
                        p.online = accept ? 1 : 2;
                    }
                }
                if (accept) {
                    new GroupsApproveRequest(RequestsFragment.this.getArguments().getInt("id"), uid).persist(null, null).exec();
                } else {
                    new GroupsRemoveUser(RequestsFragment.this.getArguments().getInt("id"), uid).persist(null, null).exec();
                }
            }
        };
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int offset, int count) {
        new GroupsGetRequests(getArguments().getInt("id"), offset, count).setCallback(new SimpleListCallback(this)).exec(getActivity());
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListAdapter getAdapter() {
        if (this.adapter == null) {
            this.adapter = new RequestsAdapter();
        }
        return this.adapter;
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

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListImageLoaderAdapter getImageLoaderAdapter() {
        return new RequestsPhotosAdapter();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void animateStateTransition(View view, boolean accepted) {
        ViewFlipper flipper = (ViewFlipper) view.findViewById(R.id.friend_req_flipper);
        ((TextView) flipper.findViewById(R.id.friend_req_result_text)).setText(accepted ? R.string.friend_req_accepted : R.string.friend_req_declined);
        ((TextView) flipper.findViewById(R.id.friend_req_result_text)).setTextColor(-6710887);
        flipper.setDisplayedChild(2);
    }

    private class RequestsAdapter extends BaseAdapter {
        private RequestsAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return RequestsFragment.this.data.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int position) {
            return null;
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return ((UserProfile) RequestsFragment.this.data.get(position)).uid;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            View view = convertView;
            if (view == null) {
                view = View.inflate(RequestsFragment.this.getActivity(), R.layout.group_req_item, null);
                ViewHolder holder = new ViewHolder();
                holder.title = (TextView) view.findViewById(R.id.friend_req_name);
                holder.subtitle = (TextView) view.findViewById(R.id.friend_req_info);
                holder.resultText = (TextView) view.findViewById(R.id.friend_req_result_text);
                holder.photo = (ImageView) view.findViewById(R.id.friend_req_photo);
                holder.flipper = (ViewFlipper) view.findViewById(R.id.friend_req_flipper);
                view.setTag(holder);
                view.findViewById(R.id.friend_req_btn_add).setOnClickListener(RequestsFragment.this.clickListener);
                view.findViewById(R.id.friend_req_btn_decline).setOnClickListener(RequestsFragment.this.clickListener);
                view.findViewById(R.id.friend_req_btn_add).setTag(R.id.freqs_tag_parent, view);
                view.findViewById(R.id.friend_req_btn_decline).setTag(R.id.freqs_tag_parent, view);
            }
            ViewHolder holder2 = (ViewHolder) view.getTag();
            UserProfile profile = (UserProfile) RequestsFragment.this.data.get(position);
            holder2.title.setText(profile.fullName);
            holder2.subtitle.setText(profile.university);
            if (RequestsFragment.this.imgLoader.isAlreadyLoaded(profile.photo)) {
                holder2.photo.setImageBitmap(RequestsFragment.this.imgLoader.get(profile.photo));
            } else {
                holder2.photo.setImageResource(R.drawable.user_placeholder);
            }
            switch (profile.online) {
                case 0:
                    holder2.flipper.setDisplayedChild(0);
                    break;
                case 1:
                    holder2.flipper.setDisplayedChild(2);
                    holder2.resultText.setText(R.string.friend_req_accepted);
                    break;
                case 2:
                    holder2.flipper.setDisplayedChild(2);
                    holder2.resultText.setText(R.string.friend_req_declined);
                    break;
            }
            view.setTag(R.id.id, Integer.valueOf(profile.uid));
            return view;
        }
    }

    private static class ViewHolder {
        ViewFlipper flipper;
        ImageView photo;
        TextView resultText;
        TextView subtitle;
        TextView title;

        private ViewHolder() {
        }
    }

    private class RequestsPhotosAdapter implements ListImageLoaderAdapter {
        private RequestsPhotosAdapter() {
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return RequestsFragment.this.data.size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            return 1;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            return ((UserProfile) RequestsFragment.this.data.get(item)).photo;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            View v;
            View vv;
            int item2 = item + RequestsFragment.this.list.getHeaderViewsCount();
            if (item2 >= RequestsFragment.this.list.getFirstVisiblePosition() && item2 <= RequestsFragment.this.list.getLastVisiblePosition() && (v = RequestsFragment.this.list.getChildAt(item2 - RequestsFragment.this.list.getFirstVisiblePosition())) != null && (vv = v.findViewById(R.id.friend_req_photo)) != null) {
                ((ImageView) vv).setImageBitmap(bitmap);
            }
        }
    }
}

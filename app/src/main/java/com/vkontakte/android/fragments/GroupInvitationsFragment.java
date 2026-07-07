package com.vkontakte.android.fragments;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.TextView;
import android.widget.ViewFlipper;
import com.google.android.gms.analytics.ecommerce.ProductAction;
import com.vkontakte.android.LongPollService;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.GroupInvitation;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.SimpleListCallback;
import com.vkontakte.android.api.groups.GroupsGetInvites;
import com.vkontakte.android.api.groups.GroupsJoin;
import com.vkontakte.android.api.groups.GroupsLeave;
import com.vkontakte.android.cache.GroupsCache;
import com.vkontakte.android.data.Groups;
import com.vkontakte.android.data.VKList;
import com.vkontakte.android.ui.MultiSectionAdapter;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;
import java.util.Iterator;

/* JADX INFO: loaded from: classes.dex */
public class GroupInvitationsFragment extends PreloadingListFragment<GroupInvitation> implements View.OnClickListener {
    private InvitationsAdapter adapter;

    public GroupInvitationsFragment() {
        super(50);
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment, android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = super.onCreateView(inflater, container, savedInstanceState);
        v.setBackgroundColor(-1710619);
        return v;
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    public void doLoadData(int offset, int count) {
        this.currentRequest = new GroupsGetInvites(offset, count).setCallback(new SimpleListCallback<GroupInvitation>(this) { // from class: com.vkontakte.android.fragments.GroupInvitationsFragment.1
            @Override // com.vkontakte.android.api.SimpleListCallback, com.vkontakte.android.api.Callback
            public void success(VKList<GroupInvitation> list) {
                super.success((VKList) list);
                VKApplication.context.sendBroadcast(new Intent(Groups.ACTION_GROUP_INVITES_CHANGED), "com.vkontakte.android.permission.ACCESS_DATA");
            }
        }).exec(getActivity());
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        int gid = ((Integer) ((View) v.getTag(R.id.freqs_tag_parent)).getTag()).intValue();
        GroupInvitation _req = null;
        Iterator it2 = this.data.iterator();
        while (true) {
            if (!it2.hasNext()) {
                break;
            }
            GroupInvitation req = (GroupInvitation) it2.next();
            if (req.group.id == gid) {
                _req = req;
                break;
            }
        }
        final GroupInvitation req2 = _req;
        req2.state = 1;
        if (ProductAction.ACTION_ADD.equals(v.getTag().toString()) || "unsure".equals(v.getTag().toString())) {
            animateStateTransition((View) v.getTag(R.id.freqs_tag_parent), true, false);
            boolean unsure = "unsure".equals(v.getTag().toString());
            req2.state = unsure ? 4 : 2;
            new GroupsJoin(req2.group.id, unsure).setCallback(new ResultlessCallback((Activity) null) { // from class: com.vkontakte.android.fragments.GroupInvitationsFragment.2
                @Override // com.vkontakte.android.api.ResultlessCallback
                public void success() {
                    GroupsCache.add(req2.group, GroupInvitationsFragment.this.getActivity());
                    VKApplication.context.sendBroadcast(new Intent(Groups.ACTION_GROUP_INVITES_CHANGED));
                    VKApplication.context.sendBroadcast(new Intent(Groups.ACTION_GROUP_LIST_CHANGED));
                    LongPollService.numGroupInvitations--;
                    VKApplication.context.sendBroadcast(new Intent(LongPollService.ACTION_COUNTERS_UPDATED));
                }
            }).persist(null, null).exec();
        }
        if ("decline".equals(v.getTag().toString())) {
            animateStateTransition((View) v.getTag(R.id.freqs_tag_parent), false, false);
            req2.state = 3;
            new GroupsLeave(gid).setCallback(new ResultlessCallback((Activity) null) { // from class: com.vkontakte.android.fragments.GroupInvitationsFragment.3
                @Override // com.vkontakte.android.api.ResultlessCallback
                public void success() {
                    LongPollService.numGroupInvitations--;
                    VKApplication.context.sendBroadcast(new Intent(LongPollService.ACTION_COUNTERS_UPDATED));
                }
            }).persist(null, null).exec();
        }
    }

    private void animateStateTransition(View view, boolean accepted, boolean suggestion) {
        int i;
        ViewFlipper flipper = (ViewFlipper) view.findViewById(R.id.friend_req_flipper);
        TextView textView = (TextView) flipper.findViewById(R.id.friend_req_result_text);
        if (suggestion) {
            i = R.string.friend_req_sent;
        } else {
            i = accepted ? R.string.friend_req_accepted : R.string.friend_req_declined;
        }
        textView.setText(i);
        ((TextView) flipper.findViewById(R.id.friend_req_result_text)).setTextColor(-6710887);
        flipper.setDisplayedChild(2);
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListAdapter getAdapter() {
        if (this.adapter == null) {
            this.adapter = new InvitationsAdapter();
        }
        return this.adapter;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListImageLoaderAdapter getImageLoaderAdapter() {
        return new InvitationsPhotosAdapter();
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        Bundle args = new Bundle();
        args.putInt("id", -((GroupInvitation) this.data.get(position)).group.id);
        Navigate.to("ProfileFragment", args, getActivity());
    }

    private class InvitationsAdapter extends MultiSectionAdapter {
        private InvitationsAdapter() {
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public View getView(int section, int pos, View view) {
            if (view == null) {
                view = View.inflate(GroupInvitationsFragment.this.getActivity(), R.layout.groups_invite_item, null);
                view.findViewById(R.id.friend_req_btn_add).setTag(ProductAction.ACTION_ADD);
                view.findViewById(R.id.friend_req_btn_add).setOnClickListener(GroupInvitationsFragment.this);
                view.findViewById(R.id.friend_req_btn_add2).setTag("unsure");
                view.findViewById(R.id.friend_req_btn_add2).setOnClickListener(GroupInvitationsFragment.this);
                view.findViewById(R.id.friend_req_btn_decline).setTag("decline");
                view.findViewById(R.id.friend_req_btn_decline).setOnClickListener(GroupInvitationsFragment.this);
                view.findViewById(R.id.friend_req_btn_add).setTag(R.id.freqs_tag_parent, view);
                view.findViewById(R.id.friend_req_btn_add2).setTag(R.id.freqs_tag_parent, view);
                view.findViewById(R.id.friend_req_btn_decline).setTag(R.id.freqs_tag_parent, view);
            }
            GroupInvitation req = (GroupInvitation) GroupInvitationsFragment.this.data.get(pos);
            ((TextView) view.findViewById(R.id.friend_req_name)).setText(req.group.name);
            if (req.group.type == 1) {
                view.findViewById(R.id.friend_req_btn_add2).setVisibility(0);
                ((TextView) view.findViewById(R.id.req_add_btn_text)).setText(R.string.group_inv_event_accept);
            } else {
                view.findViewById(R.id.friend_req_btn_add2).setVisibility(8);
                ((TextView) view.findViewById(R.id.req_add_btn_text)).setText(R.string.group_inv_accept);
            }
            ((TextView) view.findViewById(R.id.friend_req_info)).setText(GroupInvitationsFragment.this.getResources().getString(R.string.group_invites_you, req.inviter.fullName));
            ((TextView) view.findViewById(R.id.friend_req_nmutual)).setText(GroupInvitationsFragment.this.getResources().getQuantityString(R.plurals.group_members, req.size, Integer.valueOf(req.size)));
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
                case 4:
                    flipper.setDisplayedChild(2);
                    break;
            }
            flipper.setInAnimation(GroupInvitationsFragment.this.getActivity(), R.anim.push_up_in);
            flipper.setOutAnimation(GroupInvitationsFragment.this.getActivity(), R.anim.push_up_out);
            if (req.state == 2 || req.state == 4) {
                ((TextView) flipper.findViewById(R.id.friend_req_result_text)).setText(R.string.friend_req_accepted);
            }
            if (req.state == 3) {
                ((TextView) flipper.findViewById(R.id.friend_req_result_text)).setText(R.string.friend_req_declined);
            }
            if (GroupInvitationsFragment.this.imgLoader.isAlreadyLoaded(req.group.photo)) {
                ((ImageView) view.findViewById(R.id.friend_req_photo)).setImageBitmap(GroupInvitationsFragment.this.imgLoader.get(req.group.photo));
            } else {
                ((ImageView) view.findViewById(R.id.friend_req_photo)).setImageResource(R.drawable.group_placeholder);
            }
            view.setTag(Integer.valueOf(req.group.id));
            return view;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public String getSectionTitle(int section) {
            if (section == 1) {
                return GroupInvitationsFragment.this.getResources().getString(R.string.suggest_friends);
            }
            return null;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getSectionCount() {
            return 1;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getItemCount(int section) {
            return GroupInvitationsFragment.this.data.size();
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public long getItemId(int section, int item) {
            try {
                return ((GroupInvitation) GroupInvitationsFragment.this.data.get(item)).group.id;
            } catch (Exception e) {
                return 0L;
            }
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public boolean isSectionHeaderVisible(int section) {
            return false;
        }
    }

    private class InvitationsPhotosAdapter implements ListImageLoaderAdapter {
        private InvitationsPhotosAdapter() {
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return GroupInvitationsFragment.this.data.size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            return 1;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            if (image == 0) {
                return ((GroupInvitation) GroupInvitationsFragment.this.data.get(item)).group.photo;
            }
            return null;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            View view;
            if (GroupInvitationsFragment.this.getActivity() != null && GroupInvitationsFragment.this.list != null) {
                int vstart = GroupInvitationsFragment.this.list.getFirstVisiblePosition() - GroupInvitationsFragment.this.list.getHeaderViewsCount();
                int vend = GroupInvitationsFragment.this.list.getLastVisiblePosition() - GroupInvitationsFragment.this.list.getHeaderViewsCount();
                if (item >= vstart && item <= vend && (view = GroupInvitationsFragment.this.list.getChildAt(item - GroupInvitationsFragment.this.list.getFirstVisiblePosition())) != null && view.findViewById(R.id.friend_req_photo) != null && image == 0) {
                    ((ImageView) view.findViewById(R.id.friend_req_photo)).setImageBitmap(bitmap);
                }
            }
        }
    }
}

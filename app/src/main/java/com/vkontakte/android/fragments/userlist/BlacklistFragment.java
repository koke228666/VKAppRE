package com.vkontakte.android.fragments.userlist;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListAdapter;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.SimpleListCallback;
import com.vkontakte.android.api.account.AccountBanUser;
import com.vkontakte.android.api.account.AccountGetBanned;
import com.vkontakte.android.fragments.AbsUserListFragment;

/* JADX INFO: loaded from: classes.dex */
public class BlacklistFragment extends AbsUserListFragment {
    private EditableUserAdapter adapter;
    private View.OnClickListener removeClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.userlist.BlacklistFragment.1
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            UserProfile user = (UserProfile) v.getTag();
            BlacklistFragment.this.unban(user);
        }
    };

    @Override // com.vkontakte.android.fragments.AbsUserListFragment, com.vkontakte.android.fragments.BaseListFragment, android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        setTitle(R.string.blacklist);
    }

    @Override // com.vkontakte.android.fragments.AbsUserListFragment, com.vkontakte.android.fragments.BaseListFragment
    public ListAdapter getAdapter() {
        if (this.adapter == null) {
            this.adapter = new EditableUserAdapter();
        }
        return this.adapter;
    }

    @Override // com.vkontakte.android.fragments.AbsUserListFragment
    protected boolean hasExtended() {
        return false;
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int offset, int count) {
        this.currentRequest = new AccountGetBanned(offset, count).setCallback(new SimpleListCallback(this)).exec(getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unban(final UserProfile user) {
        new AccountBanUser(user.uid, false).setCallback(new ResultlessCallback(this) { // from class: com.vkontakte.android.fragments.userlist.BlacklistFragment.2
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                BlacklistFragment.this.data.remove(user);
                BlacklistFragment.this.updateList();
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    protected class EditableUserAdapter extends AbsUserListFragment.UserListAdapter {
        protected EditableUserAdapter() {
            super();
        }

        @Override // com.vkontakte.android.fragments.AbsUserListFragment.UserListAdapter, android.widget.Adapter
        public View getView(int pos, View view, ViewGroup group) {
            if (view == null) {
                view = View.inflate(BlacklistFragment.this.getActivity(), R.layout.news_banlist_item, null);
                view.findViewById(R.id.flist_item_btn).setOnClickListener(BlacklistFragment.this.removeClickListener);
            }
            view.findViewById(R.id.flist_item_btn).setTag(BlacklistFragment.this.data.get(pos));
            return super.getView(pos, view, group);
        }
    }
}

package com.vkontakte.android.fragments.userlist;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListAdapter;
import android.widget.Toast;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.SimpleListCallback;
import com.vkontakte.android.api.fave.FaveGetUsers;
import com.vkontakte.android.api.fave.FaveRemoveUser;
import com.vkontakte.android.fragments.AbsUserListFragment;

/* JADX INFO: loaded from: classes.dex */
public class FaveUserListFragment extends AbsUserListFragment {
    private EditableUserAdapter adapter;
    private View.OnClickListener removeClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.userlist.FaveUserListFragment.1
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            FaveUserListFragment.this.showFavoritesRemoveDialog((UserProfile) v.getTag());
        }
    };

    @Override // com.vkontakte.android.fragments.AbsUserListFragment
    protected boolean hasExtended() {
        return false;
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int offset, int count) {
        this.currentRequest = new FaveGetUsers(offset, count).setCallback(new SimpleListCallback(this)).exec(getActivity());
    }

    @Override // com.vkontakte.android.fragments.AbsUserListFragment, com.vkontakte.android.fragments.BaseListFragment
    public ListAdapter getAdapter() {
        if (this.adapter == null) {
            this.adapter = new EditableUserAdapter();
        }
        return this.adapter;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showFavoritesRemoveDialog(final UserProfile user) {
        new AlertDialog.Builder(getActivity()).setTitle(R.string.confirm).setMessage(R.string.favorite_remove_confirm).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.userlist.FaveUserListFragment.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                FaveUserListFragment.this.deleteBookmark(user);
            }
        }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteBookmark(final UserProfile user) {
        new FaveRemoveUser(user.uid).setCallback(new SimpleCallback<Boolean>() { // from class: com.vkontakte.android.fragments.userlist.FaveUserListFragment.3
            @Override // com.vkontakte.android.api.Callback
            public void success(Boolean result) {
                FaveUserListFragment.this.data.remove(user);
                if (FaveUserListFragment.this.getActivity() != null) {
                    FaveUserListFragment.this.updateList();
                    Toast.makeText(FaveUserListFragment.this.getActivity(), R.string.favorites_remove_success, 0).show();
                }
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
                view = View.inflate(FaveUserListFragment.this.getActivity(), R.layout.news_banlist_item, null);
                view.findViewById(R.id.flist_item_btn).setOnClickListener(FaveUserListFragment.this.removeClickListener);
            }
            view.findViewById(R.id.flist_item_btn).setTag(FaveUserListFragment.this.data.get(pos));
            return super.getView(pos, view, group);
        }
    }
}

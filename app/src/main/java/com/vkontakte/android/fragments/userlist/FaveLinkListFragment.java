package com.vkontakte.android.fragments.userlist;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ListAdapter;
import android.widget.Toast;
import com.vkontakte.android.LinkRedirActivity;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.SimpleListCallback;
import com.vkontakte.android.api.fave.FaveGetLinks;
import com.vkontakte.android.api.fave.FaveRemoveLink;
import com.vkontakte.android.fragments.AbsUserListFragment;

/* JADX INFO: loaded from: classes.dex */
public class FaveLinkListFragment extends AbsUserListFragment {
    private EditableUserAdapter adapter;
    private View.OnClickListener removeClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.userlist.FaveLinkListFragment.1
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            FaveLinkListFragment.this.showFavoritesRemoveDialog((UserProfile) v.getTag());
        }
    };

    @Override // com.vkontakte.android.fragments.AbsUserListFragment
    protected boolean hasExtended() {
        return true;
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int offset, int count) {
        this.currentRequest = new FaveGetLinks(offset, count).setCallback(new SimpleListCallback(this)).exec(getActivity());
    }

    @Override // com.vkontakte.android.fragments.AbsUserListFragment, com.vkontakte.android.fragments.BaseListFragment, android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> aview, View view, int pos, long id) {
        int pos2 = pos - this.list.getHeaderViewsCount();
        Intent intent = new Intent(getActivity(), (Class<?>) LinkRedirActivity.class);
        intent.setData(Uri.parse(((UserProfile) this.data.get(pos2)).lastName));
        startActivity(intent);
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
        new AlertDialog.Builder(getActivity()).setTitle(R.string.confirm).setMessage(R.string.favorite_remove_confirm).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.userlist.FaveLinkListFragment.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                FaveLinkListFragment.this.deleteBookmark(user);
            }
        }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteBookmark(final UserProfile user) {
        new FaveRemoveLink(user.extra.getString("id")).setCallback(new SimpleCallback<Boolean>() { // from class: com.vkontakte.android.fragments.userlist.FaveLinkListFragment.3
            @Override // com.vkontakte.android.api.Callback
            public void success(Boolean result) {
                FaveLinkListFragment.this.data.remove(user);
                if (FaveLinkListFragment.this.getActivity() != null) {
                    FaveLinkListFragment.this.updateList();
                    Toast.makeText(FaveLinkListFragment.this.getActivity(), R.string.favorites_remove_success, 0).show();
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
                view = View.inflate(FaveLinkListFragment.this.getActivity(), R.layout.fave_list_item_subtitle, null);
                view.findViewById(R.id.flist_item_btn).setOnClickListener(FaveLinkListFragment.this.removeClickListener);
            }
            view.findViewById(R.id.flist_item_btn).setTag(FaveLinkListFragment.this.data.get(pos));
            return super.getView(pos, view, group);
        }
    }
}

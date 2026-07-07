package com.vkontakte.android.fragments.groupadmin;

import android.app.Activity;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Html;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.RelativeLayout;
import com.google.android.gms.common.Scopes;
import com.vkontakte.android.Global;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.SimpleListCallback;
import com.vkontakte.android.api.groups.GroupsEditManager;
import com.vkontakte.android.api.groups.GroupsGetAdminMembers;
import com.vkontakte.android.api.groups.GroupsRemoveUser;
import com.vkontakte.android.ui.SearchViewWrapper;

/* JADX INFO: loaded from: classes.dex */
public class AllMembersFragment extends AbsAdminUserListFragment {
    private String searchQuery;
    private SearchViewWrapper searchView;

    @Override // com.vkontakte.android.fragments.groupadmin.AbsAdminUserListFragment
    protected void onItemButtonClick(int pos, View button) {
        final UserProfile user = (UserProfile) this.data.get(pos);
        PopupMenu menu = new PopupMenu(getActivity(), button);
        if (!user.extra.containsKey("role")) {
            menu.getMenu().add(0, 0, 0, getString(R.string.group_make_manager));
            menu.getMenu().add(0, 1, 0, getString(R.string.group_remove_user));
            menu.getMenu().add(0, 3, 0, getString(R.string.block_user));
        } else {
            menu.getMenu().add(0, 0, 0, getString(R.string.edit));
            menu.getMenu().add(0, 2, 0, getString(R.string.group_remove_manager));
        }
        menu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() { // from class: com.vkontakte.android.fragments.groupadmin.AllMembersFragment.1
            @Override // android.widget.PopupMenu.OnMenuItemClickListener
            public boolean onMenuItemClick(MenuItem item) {
                switch (item.getItemId()) {
                    case 0:
                        AllMembersFragment.this.openMakeManager(user);
                        break;
                    case 1:
                        AllMembersFragment.this.removeFromGroup(user);
                        break;
                    case 2:
                        AllMembersFragment.this.removeManager(user);
                        break;
                    case 3:
                        AllMembersFragment.this.banUser(user);
                        break;
                }
                return true;
            }
        });
        menu.show();
    }

    @Override // com.vkontakte.android.fragments.AbsUserListFragment, com.vkontakte.android.fragments.BaseListFragment, android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        setHasOptionsMenu(true);
        this.searchView = new SearchViewWrapper(act, new SearchViewWrapper.SearchListener() { // from class: com.vkontakte.android.fragments.groupadmin.AllMembersFragment.2
            @Override // com.vkontakte.android.ui.SearchViewWrapper.SearchListener
            public void onQueryConfirmed(String query) {
                AllMembersFragment.this.performSearch(query);
            }

            @Override // com.vkontakte.android.ui.SearchViewWrapper.SearchListener
            public void onQuerySubmitted(String query) {
                AllMembersFragment.this.performSearch(query);
            }

            @Override // com.vkontakte.android.ui.SearchViewWrapper.SearchListener
            public void onQueryChanged(String query) {
            }
        });
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        this.searchView.onCreateOptionsMenu(menu);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void performSearch(String q) {
        String prevQuery = this.searchQuery;
        if (q != null && q.length() > 0) {
            this.searchQuery = q;
        } else {
            this.searchQuery = null;
        }
        if ((prevQuery == null && this.searchQuery != null) || ((prevQuery != null && this.searchQuery == null) || (prevQuery != null && !prevQuery.equals(this.searchQuery)))) {
            reload();
        }
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int offset, int count) {
        this.currentRequest = new GroupsGetAdminMembers(getArguments().getInt("id", 0), offset, count, null, "photo_100,photo_50,first_name_acc,last_name_acc,education,city", this.searchQuery == null ? "time_desc" : null, this.searchQuery).setCallback(new SimpleListCallback(this)).exec(getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openMakeManager(UserProfile user) {
        Bundle args = new Bundle();
        args.putInt("id", getArguments().getInt("id"));
        args.putParcelable(Scopes.PROFILE, user);
        ManagerEditFragment.open(args, getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeManager(final UserProfile user) {
        new VKAlertDialog.Builder(getActivity()).setTitle(R.string.confirm).setMessage(Html.fromHtml(getString(R.string.group_remove_manager_confirm, new Object[]{"<b>" + user.getNameInCase(3) + "</b>"}))).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.groupadmin.AllMembersFragment.3
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                new GroupsEditManager(AllMembersFragment.this.getArguments().getInt("id"), user.uid, null, false, null).setCallback(new ResultlessCallback(AllMembersFragment.this.getActivity()) { // from class: com.vkontakte.android.fragments.groupadmin.AllMembersFragment.3.1
                    @Override // com.vkontakte.android.api.ResultlessCallback
                    public void success() {
                        user.extra.remove("role");
                        user.extra.remove("contact_title");
                        AllMembersFragment.this.updateList();
                    }
                }).wrapProgress(AllMembersFragment.this.getActivity()).exec(AllMembersFragment.this.getActivity());
            }
        }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeFromGroup(final UserProfile user) {
        new VKAlertDialog.Builder(getActivity()).setTitle(R.string.confirm).setMessage(Html.fromHtml(getString(R.string.group_remove_user_confirmation, new Object[]{"<b>" + user.getNameInCase(3) + "</b>"}))).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.groupadmin.AllMembersFragment.4
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                new GroupsRemoveUser(AllMembersFragment.this.getArguments().getInt("id"), user.uid).setCallback(new ResultlessCallback(AllMembersFragment.this.getActivity()) { // from class: com.vkontakte.android.fragments.groupadmin.AllMembersFragment.4.1
                    @Override // com.vkontakte.android.api.ResultlessCallback
                    public void success() {
                        AllMembersFragment.this.data.remove(user);
                        AllMembersFragment.this.updateList();
                    }
                }).wrapProgress(AllMembersFragment.this.getActivity()).exec(AllMembersFragment.this.getActivity());
            }
        }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void banUser(UserProfile user) {
        Bundle args = new Bundle();
        args.putInt("id", getArguments().getInt("id"));
        args.putParcelable(Scopes.PROFILE, user);
        args.putBoolean("is_group_member", true);
        BannedUserSettingsFragment.open(args, getActivity());
    }

    @Override // com.vkontakte.android.fragments.groupadmin.AbsAdminUserListFragment
    protected void modifyItemLayout(View item) {
        ImageView btn = (ImageView) item.findViewById(R.id.flist_item_online);
        btn.setImageResource(R.drawable.ic_card_menu);
        RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(Global.scale(45.0f), Global.scale(45.0f));
        lp.addRule(11);
        lp.addRule(10);
        btn.setLayoutParams(lp);
    }

    @Override // com.vkontakte.android.fragments.groupadmin.AbsAdminUserListFragment
    protected void applyAdditionalData(View item, int position, UserProfile user) {
        item.findViewById(R.id.flist_item_online).setVisibility("creator".equals(user.extra.getString("role")) ? 8 : 0);
    }
}

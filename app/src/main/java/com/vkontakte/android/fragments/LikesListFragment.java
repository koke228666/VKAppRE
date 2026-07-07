package com.vkontakte.android.fragments;

import android.app.Activity;
import android.app.Fragment;
import android.os.Bundle;
import com.vkontakte.android.Global;
import com.vkontakte.android.R;
import com.vkontakte.android.fragments.userlist.LikesUserListFragment;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class LikesListFragment extends TabbedFragment {
    private LikesUserListFragment friendsView;
    private LikesUserListFragment likesView;
    private LikesUserListFragment repostsView;

    @Override // android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        String title = getArguments().containsKey("title") ? getArguments().getCharSequence("title").toString() : "";
        act.setTitle(title);
        Bundle likesArgs = (Bundle) getArguments().clone();
        Bundle friendsArgs = (Bundle) getArguments().clone();
        Bundle repostsArgs = (Bundle) getArguments().clone();
        friendsArgs.putBoolean("friends_only", true);
        friendsArgs.putBoolean("no_autoload", true);
        repostsArgs.putString("filter", "copies");
        repostsArgs.putBoolean("no_autoload", true);
        this.likesView = new LikesUserListFragment();
        this.likesView.setArguments(likesArgs);
        this.friendsView = new LikesUserListFragment();
        this.friendsView.setArguments(friendsArgs);
        this.repostsView = new LikesUserListFragment();
        this.repostsView.setArguments(repostsArgs);
        ArrayList<Fragment> tabs = new ArrayList<>();
        tabs.add(this.likesView);
        if (Global.uid > 0) {
            tabs.add(this.friendsView);
        }
        tabs.add(this.repostsView);
        ArrayList<String> titles = new ArrayList<>();
        titles.add(getString(R.string.liked));
        if (Global.uid > 0) {
            titles.add(getString(R.string.friends));
        }
        titles.add(getString(R.string.reposters));
        setTabs(tabs, titles);
    }
}

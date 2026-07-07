package com.vkontakte.android.fragments;

import android.app.Activity;
import android.app.Fragment;
import android.os.Bundle;
import android.support.v13.app.FragmentPagerAdapter;
import android.support.v4.view.ViewPager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import com.astuetz.viewpager.extensions.PagerSlidingTabStrip;
import com.vkontakte.android.Global;
import com.vkontakte.android.R;
import com.vkontakte.android.fragments.userlist.GroupMembersListFragment;

/* JADX INFO: loaded from: classes.dex */
public class GroupMembersFragment extends ContainerFragment {
    private GroupMembersListFragment friendsFragment;
    private GroupMembersListFragment membersFragment;
    private ViewPager pager;
    private PagerSlidingTabStrip tabbar;
    private GroupMembersListFragment unsureFragment;
    private LinearLayout view;
    private boolean friendsLoaded = false;
    private boolean repostsLoaded = false;

    @Override // android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        Activity sa = getActivity();
        sa.getActionBar().setDisplayShowTitleEnabled(true);
        sa.getActionBar().setNavigationMode(0);
        String title = getArguments().containsKey("title") ? getArguments().getCharSequence("title").toString() : "";
        sa.setTitle(title);
        Bundle likesArgs = (Bundle) getArguments().clone();
        Bundle friendsArgs = (Bundle) getArguments().clone();
        Bundle repostsArgs = (Bundle) getArguments().clone();
        friendsArgs.putString("filter", "friends");
        friendsArgs.remove("title");
        friendsArgs.putBoolean("no_autoload", true);
        repostsArgs.putString("filter", "unsure");
        repostsArgs.remove("title");
        repostsArgs.putBoolean("no_autoload", true);
        this.membersFragment = new GroupMembersListFragment();
        this.membersFragment.setArguments(likesArgs);
        this.friendsFragment = new GroupMembersListFragment();
        this.friendsFragment.setArguments(friendsArgs);
        if (getArguments().getInt("type") == 1) {
            this.unsureFragment = new GroupMembersListFragment();
            this.unsureFragment.setArguments(repostsArgs);
        }
        this.view = new LinearLayout(getActivity());
        this.view.setOrientation(1);
        this.pager = new ViewPager(getActivity());
        this.pager.setId(R.id.inner_fragment_wrapper);
        this.pager.setAdapter(new LikesPagerAdapter());
        this.tabbar = new PagerSlidingTabStrip(act);
        this.tabbar.setBackgroundResource(R.color.tab_bg);
        this.tabbar.setIndicatorColorResource(R.color.tab_indicator);
        this.tabbar.setViewPager(this.pager);
        this.tabbar.setOnPageChangeListener(new ViewPager.OnPageChangeListener() { // from class: com.vkontakte.android.fragments.GroupMembersFragment.1
            @Override // android.support.v4.view.ViewPager.OnPageChangeListener
            public void onPageSelected(int pos) {
                if (pos == 1 && !GroupMembersFragment.this.friendsLoaded) {
                    GroupMembersFragment.this.friendsFragment.loadData();
                    GroupMembersFragment.this.friendsLoaded = true;
                }
                if (pos == 2 && !GroupMembersFragment.this.repostsLoaded) {
                    GroupMembersFragment.this.unsureFragment.loadData();
                    GroupMembersFragment.this.repostsLoaded = true;
                }
            }

            @Override // android.support.v4.view.ViewPager.OnPageChangeListener
            public void onPageScrolled(int arg0, float arg1, int arg2) {
            }

            @Override // android.support.v4.view.ViewPager.OnPageChangeListener
            public void onPageScrollStateChanged(int arg0) {
            }
        });
        this.view.addView(this.tabbar, new LinearLayout.LayoutParams(-1, Global.scale(48.0f)));
        this.view.addView(this.pager);
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return this.view;
    }

    @Override // android.app.Fragment
    public void onPause() {
        super.onPause();
    }

    @Override // android.app.Fragment
    public void onResume() {
        super.onResume();
    }

    private class LikesPagerAdapter extends FragmentPagerAdapter {
        public LikesPagerAdapter() {
            super(GroupMembersFragment.this.getInnerFragmentManager());
        }

        @Override // android.support.v4.view.PagerAdapter
        public int getCount() {
            return GroupMembersFragment.this.unsureFragment != null ? 3 : 2;
        }

        @Override // android.support.v13.app.FragmentPagerAdapter
        public Fragment getItem(int position) {
            switch (position) {
                case 0:
                    return GroupMembersFragment.this.membersFragment;
                case 1:
                    return GroupMembersFragment.this.friendsFragment;
                case 2:
                    return GroupMembersFragment.this.unsureFragment;
                default:
                    return null;
            }
        }

        @Override // android.support.v4.view.PagerAdapter
        public CharSequence getPageTitle(int pos) {
            switch (pos) {
                case 0:
                    return GroupMembersFragment.this.getString(GroupMembersFragment.this.getArguments().getInt("type") == 2 ? R.string.followers : R.string.members);
                case 1:
                    return GroupMembersFragment.this.getString(R.string.friends);
                case 2:
                    return GroupMembersFragment.this.getString(R.string.unsure_members);
                default:
                    return "qwe";
            }
        }
    }
}

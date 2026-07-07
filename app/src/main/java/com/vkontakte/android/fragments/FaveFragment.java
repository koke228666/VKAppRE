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
import com.vkontakte.android.api.PhotoAlbum;
import com.vkontakte.android.fragments.userlist.FaveLinkListFragment;
import com.vkontakte.android.fragments.userlist.FaveUserListFragment;

/* JADX INFO: loaded from: classes.dex */
public class FaveFragment extends ContainerFragment {
    private LinearLayout contentView;
    private FaveLinkListFragment links;
    private ViewPager pager;
    private PhotoListFragment photos;
    private Runnable postedLoad;
    private FavePostListFragment posts;
    private PagerSlidingTabStrip tabbar;
    private FaveUserListFragment users;
    private FaveVideoListFragment videos;
    private boolean usersLoaded = false;
    private boolean postsLoaded = false;
    private boolean linksLoaded = false;
    private boolean videosLoaded = false;
    private int prev = 0;

    @Override // android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        Activity sa = getActivity();
        sa.getActionBar().setNavigationMode(0);
        sa.getActionBar().setDisplayShowTitleEnabled(true);
        setTitle(R.string.fave_title);
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        Bundle b1 = new Bundle();
        b1.putString("emptyText", getString(R.string.no_users));
        Bundle b2 = new Bundle();
        b2.putString("emptyText", getString(R.string.no_links));
        this.users = new FaveUserListFragment();
        this.videos = new FaveVideoListFragment();
        this.posts = new FavePostListFragment();
        Bundle pargs = new Bundle();
        pargs.putBoolean("no_autoload", true);
        this.posts.setArguments(pargs);
        this.photos = new PhotoListFragment();
        Bundle args = new Bundle();
        PhotoAlbum a = new PhotoAlbum();
        a.id = -9001;
        a.title = getString(R.string.fave_title);
        a.numPhotos = 9000;
        args.putParcelable("album", a);
        args.putBoolean("nohead", true);
        this.photos.setArguments(args);
        this.links = new FaveLinkListFragment();
        Bundle args2 = new Bundle();
        args2.putBoolean("no_autoload", true);
        this.links.setArguments(args2);
        this.tabbar = new PagerSlidingTabStrip(getActivity());
        this.pager = new ViewPager(getActivity());
        this.pager.setId(R.id.inner_fragment_wrapper);
        this.pager.setAdapter(new FavePagerAdapter());
        this.tabbar.setViewPager(this.pager);
        this.tabbar.setOnPageChangeListener(new ViewPager.OnPageChangeListener() { // from class: com.vkontakte.android.fragments.FaveFragment.1
            @Override // android.support.v4.view.ViewPager.OnPageChangeListener
            public void onPageSelected(final int page) {
                if (FaveFragment.this.postedLoad != null) {
                    FaveFragment.this.pager.removeCallbacks(FaveFragment.this.postedLoad);
                }
                FaveFragment.this.postedLoad = new Runnable() { // from class: com.vkontakte.android.fragments.FaveFragment.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        FaveFragment.this.postedLoad = null;
                        switch (page) {
                            case 0:
                                if (!FaveFragment.this.usersLoaded) {
                                    FaveFragment.this.users.loadData();
                                    FaveFragment.this.usersLoaded = true;
                                }
                                break;
                            case 1:
                                if (!FaveFragment.this.postsLoaded) {
                                    FaveFragment.this.posts.loadData();
                                    FaveFragment.this.postsLoaded = true;
                                }
                                break;
                            case 2:
                                if (!FaveFragment.this.linksLoaded) {
                                    FaveFragment.this.links.loadData();
                                    FaveFragment.this.linksLoaded = true;
                                }
                                break;
                            case 4:
                                if (!FaveFragment.this.videosLoaded) {
                                    FaveFragment.this.videos.loadData();
                                    FaveFragment.this.videosLoaded = true;
                                }
                                break;
                        }
                    }
                };
                FaveFragment.this.pager.postDelayed(FaveFragment.this.postedLoad, 300L);
                FaveFragment.this.prev = page;
            }

            @Override // android.support.v4.view.ViewPager.OnPageChangeListener
            public void onPageScrolled(int arg0, float arg1, int arg2) {
            }

            @Override // android.support.v4.view.ViewPager.OnPageChangeListener
            public void onPageScrollStateChanged(int arg0) {
            }
        });
        this.tabbar.setBackgroundResource(R.color.tab_bg);
        this.tabbar.setIndicatorColorResource(R.color.tab_indicator);
        this.users.loadData();
        this.usersLoaded = true;
        this.contentView = new LinearLayout(getActivity());
        this.contentView.setOrientation(1);
        this.contentView.addView(this.tabbar, new LinearLayout.LayoutParams(-1, Global.scale(48.0f)));
        this.contentView.addView(this.pager, new LinearLayout.LayoutParams(-1, -1));
        return this.contentView;
    }

    private class FavePagerAdapter extends FragmentPagerAdapter {
        public FavePagerAdapter() {
            super(FaveFragment.this.getInnerFragmentManager());
        }

        @Override // android.support.v4.view.PagerAdapter
        public int getCount() {
            return 5;
        }

        @Override // android.support.v13.app.FragmentPagerAdapter
        public Fragment getItem(int position) {
            switch (position) {
                case 0:
                    return FaveFragment.this.users;
                case 1:
                    return FaveFragment.this.posts;
                case 2:
                    return FaveFragment.this.links;
                case 3:
                    return FaveFragment.this.photos;
                case 4:
                    return FaveFragment.this.videos;
                default:
                    return null;
            }
        }

        @Override // android.support.v4.view.PagerAdapter
        public CharSequence getPageTitle(int pos) {
            return FaveFragment.this.getResources().getStringArray(R.array.fave_tabs)[pos];
        }
    }
}

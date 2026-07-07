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
import com.vkontakte.android.ActivityUtils;
import com.vkontakte.android.Global;
import com.vkontakte.android.R;
import com.vkontakte.android.fragments.GiftCategoryFragment;

/* JADX INFO: loaded from: classes.dex */
public class PhotosFragment extends ContainerFragment {
    private PhotoNewsFragment newsFragment;
    private ViewPager pager;
    private LinearLayout pagerWrap;
    private PhotoAlbumsFragment photosFragment;
    private boolean showCreate = true;
    private PagerSlidingTabStrip tabStrip;
    private int uid;

    @Override // android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        this.uid = getArguments().getInt(GiftCategoryFragment.Extra.User, Global.uid);
        ActivityUtils.setBeamLink(act, "albums" + this.uid);
        Activity sa = getActivity();
        sa.getActionBar().setDisplayShowTitleEnabled(true);
        if (getArguments().containsKey("title")) {
            sa.setTitle(getArguments().getCharSequence("title"));
        } else {
            sa.setTitle(getString(R.string.photos));
        }
        this.pager = new ViewPager(act);
        this.pager.setAdapter(new PhotosPagerAdapter());
        this.pager.setId(R.id.inner_fragment_wrapper);
        this.newsFragment = new PhotoNewsFragment();
        this.tabStrip = new PagerSlidingTabStrip(getActivity());
        this.tabStrip.setBackgroundResource(R.color.tab_bg);
        this.tabStrip.setIndicatorColorResource(R.color.tab_indicator);
        this.tabStrip.setViewPager(this.pager);
        this.tabStrip.setOnPageChangeListener(new ViewPager.OnPageChangeListener() { // from class: com.vkontakte.android.fragments.PhotosFragment.1
            @Override // android.support.v4.view.ViewPager.OnPageChangeListener
            public void onPageSelected(int page) {
                PhotosFragment.this.showCreate = page == 1;
                PhotosFragment.this.getActivity().invalidateOptionsMenu();
            }

            @Override // android.support.v4.view.ViewPager.OnPageChangeListener
            public void onPageScrolled(int arg0, float arg1, int arg2) {
            }

            @Override // android.support.v4.view.ViewPager.OnPageChangeListener
            public void onPageScrollStateChanged(int arg0) {
            }
        });
        this.pagerWrap = new LinearLayout(getActivity());
        this.pagerWrap.setOrientation(1);
        this.pagerWrap.addView(this.tabStrip, -1, Global.scale(48.0f));
        this.pagerWrap.addView(this.pager, -1, -1);
        this.showCreate = false;
        this.photosFragment = new PhotoAlbumsFragment();
        Bundle args = new Bundle();
        args.putInt(GiftCategoryFragment.Extra.User, this.uid);
        args.putBoolean("no_title", true);
        args.putBoolean("need_system", true);
        this.photosFragment.setArguments(args);
    }

    @Override // com.vkontakte.android.fragments.ContainerFragment, android.app.DialogFragment, android.app.Fragment
    public void onDetach() {
        getActivity().getActionBar().removeAllTabs();
        super.onDetach();
    }

    @Override // android.app.Fragment
    public void onPause() {
        super.onPause();
    }

    @Override // android.app.Fragment
    public void onResume() {
        super.onResume();
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return this.pagerWrap;
    }

    private class PhotosPagerAdapter extends FragmentPagerAdapter {
        public PhotosPagerAdapter() {
            super(PhotosFragment.this.getInnerFragmentManager());
        }

        @Override // android.support.v4.view.PagerAdapter
        public int getCount() {
            return 2;
        }

        @Override // android.support.v13.app.FragmentPagerAdapter
        public Fragment getItem(int pos) {
            switch (pos) {
                case 0:
                    return PhotosFragment.this.newsFragment;
                case 1:
                    return PhotosFragment.this.photosFragment;
                default:
                    return null;
            }
        }

        @Override // android.support.v4.view.PagerAdapter
        public CharSequence getPageTitle(int pos) {
            switch (pos) {
                case 0:
                    return PhotosFragment.this.getString(R.string.friends);
                case 1:
                    return PhotosFragment.this.getString(R.string.albums);
                default:
                    return "";
            }
        }
    }
}

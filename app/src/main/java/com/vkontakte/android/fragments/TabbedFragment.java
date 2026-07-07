package com.vkontakte.android.fragments;

import android.app.Fragment;
import android.os.Bundle;
import android.support.v13.app.FragmentPagerAdapter;
import android.support.v4.view.ViewPager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import com.astuetz.viewpager.extensions.PagerSlidingTabStrip;
import com.vkontakte.android.Global;
import com.vkontakte.android.R;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class TabbedFragment extends ContainerFragment {
    protected ViewPager pager;
    protected PagerSlidingTabStrip tabbar;
    protected RelativeLayout view;
    private List<Fragment> fragments = new ArrayList();
    private List<String> titles = new ArrayList();
    private List<Boolean> loaded = new ArrayList();

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        this.view = new RelativeLayout(getActivity());
        this.pager = new ViewPager(getActivity());
        this.pager.setId(R.id.inner_fragment_wrapper);
        this.pager.setOffscreenPageLimit(3);
        this.pager.setAdapter(new PagesAdapter());
        this.tabbar = new PagerSlidingTabStrip(getActivity());
        this.tabbar.setBackgroundResource(R.color.tab_bg);
        this.tabbar.setIndicatorColorResource(R.color.tab_indicator);
        this.tabbar.setViewPager(this.pager);
        this.tabbar.setId(R.id.tabbar);
        this.tabbar.setOnPageChangeListener(new ViewPager.OnPageChangeListener() { // from class: com.vkontakte.android.fragments.TabbedFragment.1
            @Override // android.support.v4.view.ViewPager.OnPageChangeListener
            public void onPageSelected(int pos) {
                Fragment f = (Fragment) TabbedFragment.this.fragments.get(pos);
                if ((f instanceof LoaderFragment) && !((Boolean) TabbedFragment.this.loaded.get(pos)).booleanValue() && !((LoaderFragment) f).loaded) {
                    ((LoaderFragment) f).loadData();
                    TabbedFragment.this.loaded.set(pos, true);
                }
                TabbedFragment.this.onPageSelected(pos);
            }

            @Override // android.support.v4.view.ViewPager.OnPageChangeListener
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                TabbedFragment.this.onPageScrolled(position, positionOffset, positionOffsetPixels);
            }

            @Override // android.support.v4.view.ViewPager.OnPageChangeListener
            public void onPageScrollStateChanged(int state) {
                TabbedFragment.this.onPageScrollStateChanged(state);
            }
        });
        this.view.addView(this.tabbar, new RelativeLayout.LayoutParams(-1, Global.scale(48.0f)));
        RelativeLayout.LayoutParams contentParams = new RelativeLayout.LayoutParams(-1, -1);
        contentParams.addRule(3, R.id.tabbar);
        this.view.addView(this.pager, contentParams);
        return this.view;
    }

    protected void onPageSelected(int pos) {
    }

    protected void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
    }

    protected void onPageScrollStateChanged(int state) {
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onDestroyView() {
        super.onDestroyView();
        this.pager = null;
        this.view = null;
        this.tabbar = null;
    }

    protected Fragment getFragment(int position) {
        return this.fragments.get(position);
    }

    protected void setTabs(List<Fragment> fragments, List<String> titles) {
        if (titles.size() != fragments.size()) {
            throw new IllegalArgumentException("Fragments and titles arrays must be the same size");
        }
        this.fragments.clear();
        this.fragments.addAll(fragments);
        this.titles.clear();
        this.titles.addAll(titles);
        this.loaded.clear();
        for (Fragment f : fragments) {
            if (f instanceof LoaderFragment) {
                this.loaded.add(Boolean.valueOf(((LoaderFragment) f).loaded));
            } else {
                this.loaded.add(true);
            }
        }
        if (this.pager != null) {
            this.pager.getAdapter().notifyDataSetChanged();
            this.tabbar.notifyDataSetChanged();
        }
    }

    private class PagesAdapter extends FragmentPagerAdapter {
        public PagesAdapter() {
            super(TabbedFragment.this.getInnerFragmentManager());
        }

        @Override // android.support.v13.app.FragmentPagerAdapter
        public Fragment getItem(int i) {
            return (Fragment) TabbedFragment.this.fragments.get(i);
        }

        @Override // android.support.v4.view.PagerAdapter
        public int getCount() {
            return TabbedFragment.this.fragments.size();
        }

        @Override // android.support.v4.view.PagerAdapter
        public CharSequence getPageTitle(int position) {
            return (CharSequence) TabbedFragment.this.titles.get(position);
        }
    }
}

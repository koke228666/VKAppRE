package com.vkontakte.android.fragments;

import android.app.Activity;
import android.app.Fragment;
import android.app.NotificationManager;
import android.os.Bundle;
import android.support.v13.app.FragmentPagerAdapter;
import android.support.v4.view.ViewPager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import com.astuetz.viewpager.extensions.PagerSlidingTabStrip;
import com.vkontakte.android.GCMBroadcastReceiver;
import com.vkontakte.android.Global;
import com.vkontakte.android.LongPollService;
import com.vkontakte.android.R;

/* JADX INFO: loaded from: classes.dex */
public class FeedbackFragment extends ContainerFragment {
    private CommentsPostListFragment commentsView;
    private LinearLayout contentView;
    private NotificationsFragment notifyFragment;
    private ViewPager pager;
    private PagerSlidingTabStrip tabs;
    private boolean commentsLoaded = false;
    private boolean showFilter = true;

    @Override // android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        Activity sa = getActivity();
        sa.getActionBar().setNavigationMode(0);
        sa.getActionBar().setDisplayShowTitleEnabled(true);
        setTitle(R.string.feedback);
        NotificationManager nm = (NotificationManager) act.getSystemService("notification");
        nm.cancel(GCMBroadcastReceiver.ID_REPLY_NOTIFICATION);
        this.contentView = new LinearLayout(act);
        this.commentsView = new CommentsPostListFragment();
        this.notifyFragment = new NotificationsFragment();
        this.notifyFragment.loadData();
        Bundle cargs = new Bundle();
        cargs.putBoolean("no_autoload", true);
        this.commentsView.setArguments(cargs);
        if (LongPollService.numNotifications > 0) {
        }
        this.pager = new ViewPager(act);
        this.pager.setId(R.id.inner_fragment_wrapper);
        this.pager.setAdapter(new FeedbackPagerAdapter());
        this.tabs = new PagerSlidingTabStrip(act);
        this.tabs.setViewPager(this.pager);
        this.tabs.setOnPageChangeListener(new ViewPager.OnPageChangeListener() { // from class: com.vkontakte.android.fragments.FeedbackFragment.1
            @Override // android.support.v4.view.ViewPager.OnPageChangeListener
            public void onPageSelected(int page) {
                if (page == 1 && !FeedbackFragment.this.commentsLoaded) {
                    FeedbackFragment.this.commentsView.loadData();
                    FeedbackFragment.this.commentsLoaded = true;
                }
                FeedbackFragment.this.showFilter = page == 0;
                FeedbackFragment.this.getActivity().invalidateOptionsMenu();
            }

            @Override // android.support.v4.view.ViewPager.OnPageChangeListener
            public void onPageScrolled(int arg0, float arg1, int arg2) {
            }

            @Override // android.support.v4.view.ViewPager.OnPageChangeListener
            public void onPageScrollStateChanged(int page) {
            }
        });
        this.tabs.setBackgroundResource(R.color.tab_bg);
        this.tabs.setIndicatorColorResource(R.color.tab_indicator);
        this.contentView.setOrientation(1);
        this.contentView.addView(this.tabs, new LinearLayout.LayoutParams(-1, Global.scale(48.0f)));
        this.contentView.addView(this.pager, new LinearLayout.LayoutParams(-1, -1));
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return this.contentView;
    }

    private class FeedbackPagerAdapter extends FragmentPagerAdapter {
        public FeedbackPagerAdapter() {
            super(FeedbackFragment.this.getInnerFragmentManager());
        }

        @Override // android.support.v4.view.PagerAdapter
        public int getCount() {
            return 2;
        }

        @Override // android.support.v13.app.FragmentPagerAdapter
        public Fragment getItem(int pos) {
            switch (pos) {
                case 0:
                    return FeedbackFragment.this.notifyFragment;
                case 1:
                    return FeedbackFragment.this.commentsView;
                default:
                    return null;
            }
        }

        @Override // android.support.v4.view.PagerAdapter
        public CharSequence getPageTitle(int pos) {
            switch (pos) {
                case 0:
                    return FeedbackFragment.this.getString(R.string.replies);
                case 1:
                    return FeedbackFragment.this.getString(R.string.comments);
                default:
                    return null;
            }
        }
    }

    @Override // android.app.Fragment
    public void onPause() {
        super.onPause();
    }

    @Override // android.app.Fragment
    public void onResume() {
        super.onResume();
    }
}

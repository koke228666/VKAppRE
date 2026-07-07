package com.vkontakte.android.ui;

import android.app.ActionBar;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Build;
import android.support.v4.app.ActionBarDrawerToggle;
import android.support.v4.widget.DrawerLayout;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;
import android.widget.SearchView;
import com.vkontakte.android.EmojiPopup;
import com.vkontakte.android.FragmentWrapperActivity;
import com.vkontakte.android.Global;
import com.vkontakte.android.MenuListView;
import com.vkontakte.android.QuickSearchActivity;
import com.vkontakte.android.R;
import com.vkontakte.android.ui.TabletAwareDrawerLayout;

/* JADX INFO: loaded from: classes.dex */
public class NavigationDrawerDelegate implements DrawerLayout.DrawerListener {
    private Activity activity;
    private boolean drawerOpen;
    private DrawerToggle drawerToggle;
    private ActionBarState mLastActionBarState;
    private boolean mStartDragging;
    private TabletAwareDrawerLayout menu;
    private MenuListView menuList;
    private View tabletSearchView;
    private boolean topLevel;
    private boolean useToggle;

    public NavigationDrawerDelegate(Activity act, boolean useToggle, boolean topLevel) {
        this.activity = act;
        this.useToggle = useToggle;
        this.topLevel = topLevel;
    }

    public View setContentView(View contentView) {
        if (Global.uid == 0 && (this.activity instanceof FragmentWrapperActivity)) {
            this.activity.setContentView(contentView);
            return contentView;
        }
        this.menu = new TabletAwareDrawerLayout(this.activity);
        if (Build.VERSION.SDK_INT >= 21 && (this.activity.getResources().getConfiguration().screenLayout & 15) < 3) {
            this.activity.setContentView(contentView);
            FrameLayout decorView = (FrameLayout) this.activity.getWindow().getDecorView();
            View content = decorView.getChildAt(0);
            decorView.removeView(content);
            this.menu.addView(content);
            decorView.addView(this.menu);
        } else {
            this.menu.addView(contentView);
        }
        this.menuList = new MenuListView(this.activity, this, this.topLevel);
        this.menu.addView(this.menuList, new DrawerLayout.LayoutParams(MenuListView.getRecommendedWidth(this.activity), -1, 3));
        this.menu.setOnFixedStateChangedListener(new TabletAwareDrawerLayout.OnFixedStateChangedListener() { // from class: com.vkontakte.android.ui.NavigationDrawerDelegate.1
            @Override // com.vkontakte.android.ui.TabletAwareDrawerLayout.OnFixedStateChangedListener
            public void onFixedStateChanged(boolean state) {
                NavigationDrawerDelegate.this.updateMenuMode();
                if (state) {
                    if (NavigationDrawerDelegate.this.drawerOpen) {
                        NavigationDrawerDelegate.this.onDrawerClosed(NavigationDrawerDelegate.this.menu);
                        NavigationDrawerDelegate.this.drawerOpen = true;
                        return;
                    }
                    return;
                }
                if (NavigationDrawerDelegate.this.drawerOpen) {
                    NavigationDrawerDelegate.this.onDrawerOpened(NavigationDrawerDelegate.this.menu);
                }
            }
        });
        if (this.useToggle) {
            this.drawerToggle = new DrawerToggle();
            this.menu.setDrawerListener(this.drawerToggle);
        } else {
            this.menu.setDrawerListener(this);
        }
        int scrSize = this.activity.getResources().getConfiguration().screenLayout & 15;
        if (scrSize >= 3) {
            this.tabletSearchView = View.inflate(this.activity, R.layout.tablet_quick_search, null);
            ((ViewGroup) this.activity.getWindow().getDecorView()).addView(this.tabletSearchView);
            this.tabletSearchView.setVisibility(8);
            this.tabletSearchView.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.ui.NavigationDrawerDelegate.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    NavigationDrawerDelegate.this.activity.startActivity(new Intent(NavigationDrawerDelegate.this.activity, (Class<?>) QuickSearchActivity.class));
                }
            });
        }
        if (Build.VERSION.SDK_INT < 21 || (this.activity.getResources().getConfiguration().screenLayout & 15) >= 3) {
            this.activity.setContentView(this.menu);
        }
        return Build.VERSION.SDK_INT < 21 ? this.menu : contentView;
    }

    public void notifyContentHasChanged() {
        this.mLastActionBarState = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateMenuMode() {
        if (this.menuList != null) {
            this.menuList.getLayoutParams().width = MenuListView.getRecommendedWidth(this.activity);
            if (this.useToggle) {
                this.drawerToggle.setDrawerIndicatorEnabled(!this.menu.isShownFixed());
            }
            this.activity.getActionBar().setHomeButtonEnabled((this.menu.isShownFixed() && this.activity.isTaskRoot()) ? false : true);
            this.activity.getActionBar().setDisplayHomeAsUpEnabled((this.menu.isShownFixed() && this.activity.isTaskRoot()) ? false : true);
            if (this.tabletSearchView != null) {
                this.menuList.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() { // from class: com.vkontakte.android.ui.NavigationDrawerDelegate.3
                    @Override // android.view.ViewTreeObserver.OnPreDrawListener
                    public boolean onPreDraw() {
                        NavigationDrawerDelegate.this.menuList.getViewTreeObserver().removeOnPreDrawListener(this);
                        View actionbar = ActionBarHacks.getActionBar(NavigationDrawerDelegate.this.activity);
                        if (actionbar != null) {
                            actionbar.setPadding(NavigationDrawerDelegate.this.menu.isShownFixed() ? MenuListView.getRecommendedWidth(NavigationDrawerDelegate.this.activity) : 0, 0, 0, 0);
                            if (!NavigationDrawerDelegate.this.menu.isShownFixed()) {
                                if (!NavigationDrawerDelegate.this.menu.isShownFixed() && NavigationDrawerDelegate.this.tabletSearchView != null) {
                                    NavigationDrawerDelegate.this.tabletSearchView.setVisibility(8);
                                    NavigationDrawerDelegate.this.menuList.setQuickSearchVisible(true);
                                }
                            } else {
                                int[] loc = {0, 0};
                                actionbar.getLocationInWindow(loc);
                                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(actionbar.getPaddingLeft(), NavigationDrawerDelegate.this.activity.getActionBar().getHeight(), 51);
                                lp.topMargin = loc[1];
                                NavigationDrawerDelegate.this.tabletSearchView.setLayoutParams(lp);
                                NavigationDrawerDelegate.this.tabletSearchView.setVisibility(0);
                                NavigationDrawerDelegate.this.menuList.setQuickSearchVisible(false);
                            }
                        }
                        return true;
                    }
                });
            }
        }
    }

    public boolean isDrawerOpen() {
        return this.drawerOpen;
    }

    public void updateUserInfo() {
        if (this.menuList != null) {
            this.menuList.updateUserInfo();
        }
    }

    public void onConfigurationChanged(Configuration cfg) {
        updateMenuMode();
        if (this.useToggle) {
            this.drawerToggle.syncState();
            this.drawerToggle.onDrawerSlide(this.menuList, 0.0f);
        }
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        if (!this.useToggle || this.drawerToggle == null) {
            return false;
        }
        return this.drawerToggle.onOptionsItemSelected(item);
    }

    public void onPrepareOptionsMenu(Menu m) {
        Object tag;
        for (int i = 0; i < m.size(); i++) {
            MenuItem item = m.getItem(i);
            if (item.getActionView() != null) {
                View actionView = item.getActionView();
                if ((actionView instanceof SearchView) && (tag = item.getActionView().getTag()) != null && (tag instanceof SearchViewWrapper)) {
                    ((SearchViewWrapper) tag).onVisibilityChanged(!this.drawerOpen);
                }
            }
        }
        if (this.drawerOpen) {
            m.setGroupVisible(0, false);
        }
    }

    public void onPostCreate() {
        if (this.useToggle && this.drawerToggle != null) {
            this.drawerToggle.syncState();
        }
    }

    @Override // android.support.v4.widget.DrawerLayout.DrawerListener
    public void onDrawerSlide(View view, float offset) {
        if (!this.mStartDragging) {
            this.mStartDragging = true;
            hideKeyboard();
            if (Build.VERSION.SDK_INT > 15) {
                this.menuList.setLayerType(2, null);
            }
        }
    }

    private void hideKeyboard() {
        if (this.activity.getCurrentFocus() != null) {
            InputMethodManager imm = (InputMethodManager) this.activity.getSystemService("input_method");
            imm.hideSoftInputFromWindow(this.activity.getCurrentFocus().getWindowToken(), 0);
            this.activity.getCurrentFocus().clearFocus();
        }
        this.activity.sendBroadcast(new Intent(EmojiPopup.ACTION_HIDE_POPUP), "com.vkontakte.android.permission.ACCESS_DATA");
    }

    @Override // android.support.v4.widget.DrawerLayout.DrawerListener
    public void onDrawerOpened(View view) {
        this.drawerOpen = true;
        this.mStartDragging = false;
        this.mLastActionBarState = new ActionBarState(this.activity.getActionBar());
        this.activity.invalidateOptionsMenu();
        ActionBarState.defaultState(this.activity).apply(this.activity.getActionBar());
        if (Build.VERSION.SDK_INT > 15) {
            this.menuList.setLayerType(0, null);
        }
    }

    @Override // android.support.v4.widget.DrawerLayout.DrawerListener
    public void onDrawerClosed(View view) {
        this.drawerOpen = false;
        this.mStartDragging = false;
        if (this.mLastActionBarState != null) {
            this.mLastActionBarState.apply(this.activity.getActionBar());
        }
        this.activity.invalidateOptionsMenu();
        if (Build.VERSION.SDK_INT > 15) {
            this.menuList.setLayerType(0, null);
        }
    }

    @Override // android.support.v4.widget.DrawerLayout.DrawerListener
    public void onDrawerStateChanged(int i) {
    }

    public boolean onBackPressed() {
        if (!this.drawerOpen) {
            return false;
        }
        this.menu.closeDrawers();
        return true;
    }

    private static class ActionBarState {
        private static ActionBarState sDefaultState;
        final int mNavigationMode;
        final boolean mShowCustomView;
        final boolean mShowTitle;
        final CharSequence mSubtitle;
        final CharSequence mTitle;

        public ActionBarState(Context context) {
            this.mTitle = context.getString(R.string.app_name);
            this.mSubtitle = null;
            this.mShowCustomView = false;
            this.mShowTitle = true;
            this.mNavigationMode = 0;
        }

        public static ActionBarState defaultState(Context context) {
            if (sDefaultState == null) {
                sDefaultState = new ActionBarState(context);
            }
            return sDefaultState;
        }

        ActionBarState(ActionBar actionBar) {
            this.mTitle = actionBar.getTitle();
            this.mSubtitle = actionBar.getSubtitle();
            int displayOptions = actionBar.getDisplayOptions();
            this.mShowCustomView = (displayOptions & 16) == 16;
            this.mShowTitle = (displayOptions & 8) == 8;
            this.mNavigationMode = actionBar.getNavigationMode();
        }

        public void apply(ActionBar actionBar) {
            actionBar.setTitle(this.mTitle);
            actionBar.setSubtitle(this.mSubtitle);
            actionBar.setDisplayShowCustomEnabled(this.mShowCustomView);
            actionBar.setDisplayShowTitleEnabled(this.mShowTitle);
            actionBar.setNavigationMode(this.mNavigationMode);
        }
    }

    private class DrawerToggle extends ActionBarDrawerToggle {
        public DrawerToggle() {
            super(NavigationDrawerDelegate.this.activity, NavigationDrawerDelegate.this.menu, R.drawable.ic_drawer, 0, 0);
        }

        @Override // android.support.v4.app.ActionBarDrawerToggle, android.support.v4.widget.DrawerLayout.DrawerListener
        public void onDrawerClosed(View view) {
            super.onDrawerClosed(view);
            NavigationDrawerDelegate.this.onDrawerClosed(view);
        }

        @Override // android.support.v4.app.ActionBarDrawerToggle, android.support.v4.widget.DrawerLayout.DrawerListener
        public void onDrawerOpened(View view) {
            super.onDrawerOpened(view);
            NavigationDrawerDelegate.this.onDrawerOpened(view);
        }

        @Override // android.support.v4.app.ActionBarDrawerToggle, android.support.v4.widget.DrawerLayout.DrawerListener
        public void onDrawerSlide(View view, float offset) {
            super.onDrawerSlide(view, offset);
            NavigationDrawerDelegate.this.onDrawerSlide(view, offset);
        }
    }
}

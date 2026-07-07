package com.vkontakte.android.ui;

import android.app.Activity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SearchView;
import android.widget.TextView;
import com.vkontakte.android.R;
import java.lang.reflect.Field;

/* JADX INFO: loaded from: classes.dex */
public class SearchViewWrapper {
    private static final int CONFIRM_TIMEOUT = 400;
    private Activity activity;
    private boolean collapseCalled;
    private Runnable confirmRunnable;
    private boolean expanded;
    private SearchListener listener;
    private MenuItem menuItem;
    private String newText;
    private SearchView searchView;
    private ViewStateListener stateListener;
    private boolean wasExpanded;

    public interface SearchListener {
        void onQueryChanged(String str);

        void onQueryConfirmed(String str);

        void onQuerySubmitted(String str);
    }

    public interface ViewStateListener {
        void onViewExpansionStateChanged(boolean z);
    }

    public SearchViewWrapper(Activity act, SearchListener listener) {
        this(act, listener, CONFIRM_TIMEOUT);
    }

    public SearchViewWrapper(final Activity act, SearchListener _listener, final int timeout) {
        this.expanded = false;
        this.collapseCalled = false;
        this.wasExpanded = false;
        this.activity = act;
        this.searchView = new SearchView(act.getActionBar().getThemedContext()) { // from class: com.vkontakte.android.ui.SearchViewWrapper.1
            @Override // android.widget.SearchView, android.view.CollapsibleActionView
            public void onActionViewCollapsed() {
                if (SearchViewWrapper.this.collapseCalled) {
                    super.onActionViewCollapsed();
                    SearchViewWrapper.this.collapseCalled = false;
                }
            }
        };
        this.searchView.setTag(this);
        this.searchView.setQueryHint(act.getResources().getString(R.string.search));
        this.listener = _listener;
        try {
            Field searchField = SearchView.class.getDeclaredField("mSearchButton");
            searchField.setAccessible(true);
            ImageView searchBtn = (ImageView) searchField.get(this.searchView);
            searchBtn.setImageResource(R.drawable.ic_ab_search);
            Field searchField2 = SearchView.class.getDeclaredField("mSearchPlate");
            searchField2.setAccessible(true);
            LinearLayout searchPlate = (LinearLayout) searchField2.get(this.searchView);
            ((TextView) searchPlate.getChildAt(0)).setHintTextColor(-2130706433);
        } catch (Exception e) {
        }
        this.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() { // from class: com.vkontakte.android.ui.SearchViewWrapper.2
            @Override // android.widget.SearchView.OnQueryTextListener
            public boolean onQueryTextSubmit(String query) {
                View focus = act.getCurrentFocus();
                if (focus != null) {
                    InputMethodManager imm = (InputMethodManager) act.getSystemService("input_method");
                    imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
                    focus.clearFocus();
                }
                SearchViewWrapper.this.searchView.clearFocus();
                SearchViewWrapper.this.listener.onQuerySubmitted(query);
                return false;
            }

            @Override // android.widget.SearchView.OnQueryTextListener
            public boolean onQueryTextChange(final String newText) {
                boolean ns = newText != null && newText.length() > 0;
                if (!ns) {
                    SearchViewWrapper.this.listener.onQuerySubmitted(null);
                }
                SearchViewWrapper.this.listener.onQueryChanged(newText);
                if (SearchViewWrapper.this.confirmRunnable != null) {
                    SearchViewWrapper.this.searchView.removeCallbacks(SearchViewWrapper.this.confirmRunnable);
                }
                SearchViewWrapper.this.confirmRunnable = new Runnable() { // from class: com.vkontakte.android.ui.SearchViewWrapper.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        SearchViewWrapper.this.listener.onQueryConfirmed(newText);
                        SearchViewWrapper.this.confirmRunnable = null;
                    }
                };
                SearchViewWrapper.this.searchView.postDelayed(SearchViewWrapper.this.confirmRunnable, timeout);
                return false;
            }
        });
    }

    public void onCreateOptionsMenu(Menu menu) {
        MenuItem search = menu.add(R.string.search);
        search.setIcon(R.drawable.ic_ab_search);
        search.setShowAsAction(10);
        search.setActionView(this.searchView);
        if (this.expanded) {
            search.expandActionView();
            this.searchView.clearFocus();
        }
        if (this.newText != null) {
            this.searchView.setQuery(this.newText, false);
            this.newText = null;
        }
        search.setOnActionExpandListener(new MenuItem.OnActionExpandListener() { // from class: com.vkontakte.android.ui.SearchViewWrapper.3
            @Override // android.view.MenuItem.OnActionExpandListener
            public boolean onMenuItemActionExpand(MenuItem item) {
                SearchViewWrapper.this.wasExpanded = true;
                if (SearchViewWrapper.this.stateListener != null) {
                    SearchViewWrapper.this.stateListener.onViewExpansionStateChanged(true);
                }
                return true;
            }

            @Override // android.view.MenuItem.OnActionExpandListener
            public boolean onMenuItemActionCollapse(MenuItem item) {
                SearchViewWrapper.this.wasExpanded = false;
                SearchViewWrapper.this.collapseCalled = true;
                if (SearchViewWrapper.this.stateListener != null) {
                    SearchViewWrapper.this.stateListener.onViewExpansionStateChanged(false);
                }
                return true;
            }
        });
        this.menuItem = search;
    }

    public void onVisibilityChanged(boolean visible) {
        if (visible && this.wasExpanded) {
            this.menuItem.expandActionView();
            this.searchView.clearFocus();
        }
    }

    public void setExpanded(boolean expanded) {
        if (this.menuItem == null) {
            this.expanded = expanded;
        } else if (expanded) {
            this.menuItem.expandActionView();
        } else {
            this.menuItem.collapseActionView();
        }
        this.searchView.setIconified(!expanded);
    }

    public void setText(String text) {
        if (this.menuItem == null) {
            this.newText = text;
        }
        this.searchView.setQuery(text, false);
    }

    public String getText() {
        return this.searchView.getQuery().toString();
    }

    public void clearFocus() {
        this.searchView.clearFocus();
    }

    public void setStateListener(ViewStateListener l) {
        this.stateListener = l;
    }

    public void submitQuery() {
        View focus = this.activity.getCurrentFocus();
        if (focus != null) {
            InputMethodManager imm = (InputMethodManager) this.activity.getSystemService("input_method");
            imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
            focus.clearFocus();
        }
        this.searchView.clearFocus();
        this.listener.onQuerySubmitted(getText());
    }
}

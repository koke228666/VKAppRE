package com.vkontakte.android.ui;

import android.app.Fragment;
import android.app.FragmentManager;
import android.app.FragmentTransaction;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcelable;
import android.view.View;
import com.vkontakte.android.Log;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public abstract class FragmentStatePagerAdapter extends PagerAdapter {
    private static final boolean DEBUG = false;
    private static final String TAG = "FragmentStatePagerAdapter";
    private final FragmentManager mFragmentManager;
    private FragmentTransaction mCurTransaction = null;
    private ArrayList<Fragment.SavedState> mSavedState = new ArrayList<>();
    private ArrayList<Fragment> mFragments = new ArrayList<>();
    private Fragment mCurrentPrimaryItem = null;

    public abstract Fragment getItem(int i);

    public FragmentStatePagerAdapter(FragmentManager fm) {
        this.mFragmentManager = fm;
    }

    @Override // com.vkontakte.android.ui.PagerAdapter
    public void startUpdate(View container) {
    }

    @Override // com.vkontakte.android.ui.PagerAdapter
    public Object instantiateItem(View container, int position) {
        Fragment.SavedState fss;
        Fragment f;
        if (this.mFragments.size() <= position || (f = this.mFragments.get(position)) == null) {
            if (this.mCurTransaction == null) {
                this.mCurTransaction = this.mFragmentManager.beginTransaction();
            }
            Fragment fragment = getItem(position);
            if (this.mSavedState.size() > position && (fss = this.mSavedState.get(position)) != null) {
                fragment.setInitialSavedState(fss);
            }
            while (this.mFragments.size() <= position) {
                this.mFragments.add(null);
            }
            this.mFragments.set(position, fragment);
            this.mCurTransaction.add(container.getId(), fragment, "page" + position);
            return fragment;
        }
        return f;
    }

    @Override // com.vkontakte.android.ui.PagerAdapter
    public void destroyItem(View container, int position, Object object) {
        try {
            Fragment fragment = (Fragment) object;
            if (this.mCurTransaction == null) {
                this.mCurTransaction = this.mFragmentManager.beginTransaction();
            }
            while (this.mSavedState.size() <= position) {
                this.mSavedState.add(null);
            }
            if (Build.VERSION.SDK_INT >= 13) {
                this.mSavedState.set(position, this.mFragmentManager.saveFragmentInstanceState(fragment));
            }
            this.mFragments.set(position, null);
            this.mCurTransaction.remove(fragment);
        } catch (Exception e) {
        }
    }

    @Override // com.vkontakte.android.ui.PagerAdapter
    public void finishUpdate(View container) {
        if (this.mCurTransaction != null) {
            this.mCurTransaction.commitAllowingStateLoss();
            this.mCurTransaction = null;
            this.mFragmentManager.executePendingTransactions();
        }
    }

    @Override // com.vkontakte.android.ui.PagerAdapter
    public boolean isViewFromObject(View view, Object object) {
        return ((Fragment) object).getView() == view;
    }

    @Override // com.vkontakte.android.ui.PagerAdapter
    public Parcelable saveState() {
        Bundle state = null;
        if (this.mSavedState.size() > 0) {
            state = new Bundle();
            Fragment.SavedState[] fss = new Fragment.SavedState[this.mSavedState.size()];
            this.mSavedState.toArray(fss);
            state.putParcelableArray("states", fss);
        }
        for (int i = 0; i < this.mFragments.size(); i++) {
            Fragment f = this.mFragments.get(i);
            if (f != null) {
                if (state == null) {
                    state = new Bundle();
                }
                String key = "f" + i;
                this.mFragmentManager.putFragment(state, key, f);
            }
        }
        return state;
    }

    @Override // com.vkontakte.android.ui.PagerAdapter
    public void restoreState(Parcelable state, ClassLoader loader) {
        if (state != null) {
            Bundle bundle = (Bundle) state;
            bundle.setClassLoader(loader);
            Parcelable[] fss = bundle.getParcelableArray("states");
            this.mSavedState.clear();
            this.mFragments.clear();
            if (fss != null) {
                for (Parcelable parcelable : fss) {
                    this.mSavedState.add((Fragment.SavedState) parcelable);
                }
            }
            Iterable<String> keys = bundle.keySet();
            for (String key : keys) {
                if (key.startsWith("f")) {
                    int index = Integer.parseInt(key.substring(1));
                    Fragment f = this.mFragmentManager.getFragment(bundle, key);
                    if (f != null) {
                        while (this.mFragments.size() <= index) {
                            this.mFragments.add(null);
                        }
                        f.setMenuVisibility(false);
                        this.mFragments.set(index, f);
                    } else {
                        Log.w(TAG, "Bad fragment at key " + key);
                    }
                }
            }
        }
    }
}

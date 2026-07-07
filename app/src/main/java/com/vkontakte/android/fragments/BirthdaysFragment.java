package com.vkontakte.android.fragments;

import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.TimeUtils;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.background.AsyncTask;
import com.vkontakte.android.cache.Cache;
import com.vkontakte.android.ui.MergeAdapter;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;
import com.vkontakte.android.ui.imageloader.MergeImageLoaderAdapter;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class BirthdaysFragment extends BaseListFragment {
    private MergeImageLoaderAdapter imageLoaderAdapter;
    private boolean mActive;
    private MergeAdapter mAdapter;
    private String[] mMonths;
    private TodayAdapter mTodayAdapter;
    private UpcomingAdapter mUpcomingAdapter;
    private Result result;

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRefreshEnabled(false);
        this.mMonths = getResources().getStringArray(R.array.months_full);
        if (this.mAdapter == null) {
            this.mAdapter = new MergeAdapter();
            MergeAdapter mergeAdapter = this.mAdapter;
            TodayAdapter todayAdapter = new TodayAdapter();
            this.mTodayAdapter = todayAdapter;
            mergeAdapter.addAdapter(todayAdapter);
            MergeAdapter mergeAdapter2 = this.mAdapter;
            UpcomingAdapter upcomingAdapter = new UpcomingAdapter();
            this.mUpcomingAdapter = upcomingAdapter;
            mergeAdapter2.addAdapter(upcomingAdapter);
        }
        if (this.imageLoaderAdapter == null) {
            this.imageLoaderAdapter = new MergeImageLoaderAdapter();
            this.imageLoaderAdapter.addAdapter(new ImagesAdapter(this.mTodayAdapter));
            this.imageLoaderAdapter.addAdapter(new ImagesAdapter(this.mUpcomingAdapter));
        }
    }

    @Override // com.vkontakte.android.fragments.VKFragment, android.app.Fragment
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        getActivity().getActionBar().setNavigationMode(0);
        getActivity().getActionBar().setDisplayShowTitleEnabled(true);
        setTitle(R.string.birthdays_title);
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onStart() {
        super.onStart();
        this.mActive = true;
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onStop() {
        super.onStop();
        this.mActive = false;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    public void setListViewAppearance(ListView l) {
        super.setListViewAppearance(l);
        this.contentView.setBackgroundColor(getResources().getColor(R.color.cards_bg));
        l.setDivider(null);
        l.setDividerHeight(0);
        l.setHeaderDividersEnabled(false);
        l.setSelector(android.R.color.transparent);
        l.setDrawSelectorOnTop(true);
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected void onDataLoaded(List d) {
        super.onDataLoaded(d);
        invalidate();
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListAdapter getAdapter() {
        return this.mAdapter;
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment
    protected void doLoadData() {
        new Loader(this).execPool();
    }

    @Override // com.vkontakte.android.fragments.ContainerFragment, android.app.DialogFragment, android.app.Fragment
    public void onActivityCreated(Bundle state) {
        super.onActivityCreated(state);
        if (this.result == null) {
            loadData();
        } else {
            invalidate();
        }
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView parent, View view, int position, long id) {
        UserProfile profile = (UserProfile) this.mAdapter.getItem(position);
        if (profile != null) {
            openProfile(profile.uid);
        }
    }

    private void invalidate() {
        this.mAdapter.notifyDataSetChanged();
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListImageLoaderAdapter getImageLoaderAdapter() {
        return this.imageLoaderAdapter;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showGiftsCatalog(UserProfile user) {
        Bundle args = new Bundle();
        args.putParcelable("user", user);
        Navigate.to("GiftsCatalogFragment", args, getActivity());
    }

    private void openProfile(int user_id) {
        Bundle args = new Bundle();
        args.putInt("id", user_id);
        Navigate.to("ProfileFragment", args, getActivity());
    }

    private class TodayAdapter extends BaseAdapter {
        private static final int TYPE_HEADER = 0;
        private static final int TYPE_ITEM = 1;

        private TodayAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            if (isEmpty()) {
                return 0;
            }
            return BirthdaysFragment.this.result.today.size() + 1;
        }

        @Override // android.widget.Adapter
        public Cache.BirthdayEntry getItem(int position) {
            return BirthdaysFragment.this.result.today.get(position - 1);
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return position;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public boolean isEmpty() {
            return BirthdaysFragment.this.result == null || BirthdaysFragment.this.result.today == null || BirthdaysFragment.this.result.today.isEmpty();
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public int getItemViewType(int position) {
            return position > 0 ? 1 : 0;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public int getViewTypeCount() {
            return 3;
        }

        @Override // android.widget.BaseAdapter, android.widget.ListAdapter
        public boolean isEnabled(int position) {
            return getItemViewType(position) != 0;
        }

        @Override // android.widget.BaseAdapter, android.widget.ListAdapter
        public boolean areAllItemsEnabled() {
            return false;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            switch (getItemViewType(position)) {
                case 0:
                    TextView view = (TextView) convertView;
                    if (view == null) {
                        view = (TextView) LayoutInflater.from(parent.getContext()).inflate(R.layout.list_cards_section_header, parent, false);
                    }
                    view.setText(R.string.today);
                    return view;
                case 1:
                    return (convertView == null ? new TodayHolder().inflate(parent) : (TodayHolder) convertView.getTag()).setData(getItem(position));
                default:
                    return null;
            }
        }
    }

    private class UpcomingAdapter extends BaseAdapter {
        private static final int TYPE_HEADER = 0;
        private static final int TYPE_ITEM = 2;

        private UpcomingAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            if (isEmpty()) {
                return 0;
            }
            return BirthdaysFragment.this.result.upcoming.size() + 1;
        }

        @Override // android.widget.Adapter
        public Cache.BirthdayEntry getItem(int position) {
            return BirthdaysFragment.this.result.upcoming.get(position - 1);
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return position;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public boolean isEmpty() {
            return BirthdaysFragment.this.result == null || BirthdaysFragment.this.result.upcoming == null || BirthdaysFragment.this.result.upcoming.isEmpty();
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public int getItemViewType(int position) {
            return position > 0 ? 2 : 0;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public int getViewTypeCount() {
            return 3;
        }

        @Override // android.widget.BaseAdapter, android.widget.ListAdapter
        public boolean isEnabled(int position) {
            return getItemViewType(position) != 0;
        }

        @Override // android.widget.BaseAdapter, android.widget.ListAdapter
        public boolean areAllItemsEnabled() {
            return false;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            int i;
            switch (getItemViewType(position)) {
                case 0:
                    if (convertView == null) {
                        convertView = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_cards_section_header, parent, false);
                    }
                    ((TextView) convertView).setText(R.string.upcoming_birthdays);
                    return convertView;
                case 1:
                default:
                    return null;
                case 2:
                    View convertView2 = (convertView == null ? new UpcomingHolder().inflate(parent) : (UpcomingHolder) convertView.getTag()).setData(getItem(position));
                    if (BirthdaysFragment.this.result.upcoming.size() == 1) {
                        i = R.drawable.bg_post;
                    } else {
                        i = position == 1 ? R.drawable.bg_post_comments_top : position == getCount() + (-1) ? R.drawable.bg_post_comments_btm : R.drawable.bg_post_comments_mid;
                    }
                    convertView2.setBackgroundResource(i);
                    return convertView2;
            }
        }
    }

    private class TodayHolder implements View.OnClickListener {
        private View action;
        private ImageView avatar;
        private View convertView;
        private TextView subtitle;
        private TextView title;

        private TodayHolder() {
        }

        public TodayHolder inflate(ViewGroup parent) {
            this.convertView = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_today_birthday, parent, false);
            this.avatar = (ImageView) this.convertView.findViewById(R.id.avatar);
            this.title = (TextView) this.convertView.findViewById(R.id.title);
            this.subtitle = (TextView) this.convertView.findViewById(R.id.subtitle);
            this.action = this.convertView.findViewById(R.id.action);
            this.action.setOnClickListener(this);
            this.convertView.setTag(this);
            return this;
        }

        public View setData(Cache.BirthdayEntry data) {
            this.avatar.setImageDrawable(BirthdaysFragment.this.imgLoader.isAlreadyLoaded(data.photo) ? new BitmapDrawable(BirthdaysFragment.this.imgLoader.get(data.photo)) : this.avatar.getResources().getDrawable(R.drawable.user_placeholder));
            this.title.setText(data.fullName);
            SpannableStringBuilder sb = (SpannableStringBuilder) data.getTag();
            if (sb == null) {
                sb = new SpannableStringBuilder();
                if (data.bYear > 0) {
                    sb.append((CharSequence) BirthdaysFragment.this.getString(R.string.birthday_subtitle_today));
                    int years = TimeUtils.getAge(data.bDay, data.bMonth, data.bYear);
                    CharSequence yearsString = BirthdaysFragment.this.getResources().getQuantityString(R.plurals.profile_age_years, years, Integer.valueOf(years));
                    sb.append(yearsString);
                    sb.setSpan(new StyleSpan(1), sb.length() - yearsString.length(), sb.length(), 0);
                } else {
                    sb.append((CharSequence) BirthdaysFragment.this.getString(R.string.today));
                }
                data.setTag(sb);
            }
            this.subtitle.setText(sb);
            this.action.setTag(data);
            return this.convertView;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            if (v == this.action) {
                UserProfile profile = (UserProfile) v.getTag();
                BirthdaysFragment.this.showGiftsCatalog(profile);
            }
        }
    }

    private class UpcomingHolder {
        private ImageView avatar;
        private View convertView;
        private TextView subtitle;
        private TextView title;

        private UpcomingHolder() {
        }

        public UpcomingHolder inflate(ViewGroup parent) {
            this.convertView = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_upcoming_birthday, parent, false);
            this.avatar = (ImageView) this.convertView.findViewById(R.id.avatar);
            this.title = (TextView) this.convertView.findViewById(R.id.title);
            this.subtitle = (TextView) this.convertView.findViewById(R.id.subtitle);
            this.convertView.setTag(this);
            return this;
        }

        public View setData(Cache.BirthdayEntry data) {
            this.avatar.setImageDrawable(BirthdaysFragment.this.imgLoader.isAlreadyLoaded(data.photo) ? new BitmapDrawable(BirthdaysFragment.this.imgLoader.get(data.photo)) : this.avatar.getResources().getDrawable(R.drawable.user_placeholder));
            this.title.setText(data.fullName);
            SpannableStringBuilder sb = (SpannableStringBuilder) data.getTag();
            if (sb == null) {
                sb = new SpannableStringBuilder();
                Calendar nextMidnight = Calendar.getInstance();
                nextMidnight.set(12, 0);
                nextMidnight.set(11, 0);
                nextMidnight.set(13, 0);
                nextMidnight.set(14, 0);
                nextMidnight.set(6, nextMidnight.get(6) + 1);
                Calendar date = Calendar.getInstance();
                date.set(2, data.bMonth - 1);
                date.set(5, data.bDay);
                date.set(12, 0);
                date.set(11, 0);
                date.set(13, 0);
                date.set(14, 0);
                date.set(1, nextMidnight.get(1));
                if (date.getTimeInMillis() == nextMidnight.getTimeInMillis()) {
                    sb.append((CharSequence) BirthdaysFragment.this.getString(R.string.tomorrow));
                } else {
                    sb.append((CharSequence) String.valueOf(data.bDay));
                    sb.append(' ');
                    sb.append((CharSequence) BirthdaysFragment.this.mMonths[data.bMonth - 1]);
                }
                if (data.bYear > 0) {
                    sb.append((CharSequence) BirthdaysFragment.this.getString(R.string.birthday_subtitle_upcoming));
                    int years = TimeUtils.getAge(data.bDay, data.bMonth, data.bYear) + 1;
                    CharSequence yearsString = BirthdaysFragment.this.getResources().getQuantityString(R.plurals.profile_age_years, years, Integer.valueOf(years));
                    sb.append(yearsString);
                    sb.setSpan(new StyleSpan(1), sb.length() - yearsString.length(), sb.length(), 0);
                }
                data.setTag(sb);
            }
            this.subtitle.setText(sb);
            return this.convertView;
        }
    }

    private class ImagesAdapter implements ListImageLoaderAdapter {
        private final ListAdapter mAdapter;

        private ImagesAdapter(ListAdapter adapter) {
            this.mAdapter = adapter;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return this.mAdapter.getCount();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            return 1;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            Cache.BirthdayEntry entry = (Cache.BirthdayEntry) this.mAdapter.getItem(item);
            if (entry != null) {
                return entry.photo;
            }
            return null;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            View v;
            View photo;
            int item2 = item + BirthdaysFragment.this.list.getHeaderViewsCount();
            if (item2 >= BirthdaysFragment.this.list.getFirstVisiblePosition() && item2 <= BirthdaysFragment.this.list.getLastVisiblePosition() && (v = BirthdaysFragment.this.list.getChildAt(item2 - BirthdaysFragment.this.list.getFirstVisiblePosition())) != null && v != null && (photo = v.findViewById(R.id.avatar)) != null) {
                ((ImageView) photo).setImageBitmap(bitmap);
            }
        }
    }

    private static class Result {
        public final List<Cache.BirthdayEntry> today;
        public final List<Cache.BirthdayEntry> upcoming;

        private Result(List<Cache.BirthdayEntry> today, List<Cache.BirthdayEntry> upcoming) {
            this.today = today;
            this.upcoming = upcoming;
        }
    }

    private static class Loader extends AsyncTask<Void, Void, Result> {
        private final WeakReference<BirthdaysFragment> mFragment;

        private Loader(BirthdaysFragment fragment) {
            this.mFragment = new WeakReference<>(fragment);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.vkontakte.android.background.AsyncTask
        public Result doInBackground(Void... args) throws Throwable {
            return new Result(Cache.getTodayBirthdays(), Cache.getUpcomingBirthdays());
        }

        @Override // com.vkontakte.android.background.AsyncTask
        protected void onError(Throwable t) {
            BirthdaysFragment fragment = this.mFragment.get();
            if (fragment != null && fragment.mActive) {
                fragment.onError(new APIRequest.ErrorResponse(0, ""));
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.vkontakte.android.background.AsyncTask
        public void onPostExecute(Result result) {
            BirthdaysFragment fragment = this.mFragment.get();
            if (fragment != null && fragment.mActive) {
                fragment.result = result;
                fragment.onDataLoaded(new ArrayList());
            }
        }
    }
}

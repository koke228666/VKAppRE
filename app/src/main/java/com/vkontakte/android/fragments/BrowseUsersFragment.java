package com.vkontakte.android.fragments;

import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.ImageSpan;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewPropertyAnimator;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.SearchView;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import com.vkontakte.android.Global;
import com.vkontakte.android.MultiSectionImageLoaderAdapter;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.ViewUtils;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.execute.SetSubscriptionStatus;
import com.vkontakte.android.api.users.UsersSearch;
import com.vkontakte.android.data.VKList;
import com.vkontakte.android.data.database.City;
import com.vkontakte.android.data.database.Country;
import com.vkontakte.android.fragments.CitySelectFragment;
import com.vkontakte.android.ui.EmptyView;
import com.vkontakte.android.ui.Fonts;
import com.vkontakte.android.ui.LoadMoreFooterView;
import com.vkontakte.android.ui.MultiSectionAdapter;
import com.vkontakte.android.ui.OverlayTextView;
import com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public class BrowseUsersFragment extends VKFragment implements BackListener {
    private UsersAdapter adapter;
    private int ageFrom;
    private int ageTo;
    private int city;
    private FrameLayout content;
    private int country;
    private APIRequest currentReq;
    private boolean dataLoading;
    private Runnable delayedSearch;
    private EmptyView empty;
    private View extParamsView;
    private ListImageLoaderWrapper imgLoader;
    private ListView list;
    private LoadMoreFooterView loadMoreView;
    private boolean moreAvailable;
    private int offset;
    private OverlayTextView paramsBtn;
    private boolean preloadOnReady;
    private boolean preloading;
    private ProgressBar progress;
    private int relation;
    private SearchView searchView;
    private int total;
    private FrameLayout wrap;
    private ArrayList<UserProfile> searchResults = new ArrayList<>();
    private ArrayList<UserProfile> preloadedResults = new ArrayList<>();
    private boolean isEmpty = false;
    private String query = "";
    private int prevHash = -1;
    private Handler handler = new Handler();

    @Override // android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        getActivity().getActionBar().setNavigationMode(0);
        getActivity().getActionBar().setDisplayShowTitleEnabled(false);
        setTitle(R.string.search);
        this.searchView = new SearchView(getActivity().getActionBar().getThemedContext());
        this.searchView.setQueryHint(getString(R.string.search_people));
        this.searchView.setIconified(false);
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
        this.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() { // from class: com.vkontakte.android.fragments.BrowseUsersFragment.1
            @Override // android.widget.SearchView.OnQueryTextListener
            public boolean onQueryTextSubmit(String query) {
                View focus = BrowseUsersFragment.this.getActivity().getCurrentFocus();
                BrowseUsersFragment.this.query = query;
                if (focus != null) {
                    InputMethodManager imm = (InputMethodManager) BrowseUsersFragment.this.getActivity().getSystemService("input_method");
                    imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
                    focus.clearFocus();
                }
                if (BrowseUsersFragment.this.delayedSearch != null) {
                    BrowseUsersFragment.this.handler.removeCallbacks(BrowseUsersFragment.this.delayedSearch);
                    BrowseUsersFragment.this.delayedSearch.run();
                    BrowseUsersFragment.this.delayedSearch = null;
                    return true;
                }
                new SearchRunner().run();
                return true;
            }

            @Override // android.widget.SearchView.OnQueryTextListener
            public boolean onQueryTextChange(String newText) {
                if (newText.length() == 0 && !BrowseUsersFragment.this.dataLoading) {
                    BrowseUsersFragment.this.query = newText;
                    BrowseUsersFragment.this.searchDelayed();
                    return false;
                }
                return false;
            }
        });
        this.searchView.setOnCloseListener(new SearchView.OnCloseListener() { // from class: com.vkontakte.android.fragments.BrowseUsersFragment.2
            @Override // android.widget.SearchView.OnCloseListener
            public boolean onClose() {
                return true;
            }
        });
        this.searchView.setMaxWidth(2147483637);
        this.searchView.onActionViewExpanded();
        getActivity().getActionBar().setCustomView(this.searchView);
        getActivity().getActionBar().setDisplayShowCustomEnabled(true);
        setHasOptionsMenu(true);
        if (getArguments() != null && getArguments().containsKey("q")) {
            this.query = getArguments().getString("q");
            this.searchView.setQuery(this.query, false);
        }
        loadData(true);
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onDetach() {
        getActivity().getActionBar().setCustomView((View) null);
        getActivity().getActionBar().setDisplayShowCustomEnabled(false);
        super.onDetach();
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override // android.app.Fragment, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration cfg) {
        super.onConfigurationChanged(cfg);
        if (Global.isTablet) {
            DisplayMetrics dm = getResources().getDisplayMetrics();
            ((LinearLayout) this.extParamsView.findViewById(R.id.region_wrap)).setOrientation(dm.widthPixels < dm.heightPixels ? 1 : 0);
            ((LinearLayout) this.extParamsView.findViewById(R.id.gender_wrap)).setOrientation(dm.widthPixels >= dm.heightPixels ? 0 : 1);
            int size = dm.widthPixels < dm.heightPixels ? Global.scale(200.0f) : Global.scale(370.0f);
            FrameLayout.LayoutParams wlp = new FrameLayout.LayoutParams(-1, -1, 3);
            wlp.rightMargin = size;
            this.wrap.setLayoutParams(wlp);
            FrameLayout.LayoutParams xlp = new FrameLayout.LayoutParams(size, -1, 53);
            this.extParamsView.setLayoutParams(xlp);
            ((ViewGroup.MarginLayoutParams) this.progress.getLayoutParams()).rightMargin = size / 2;
        }
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        this.content = new FrameLayout(getActivity());
        this.content.setBackgroundColor(getResources().getColor(R.color.cards_bg));
        this.wrap = new FrameLayout(getActivity());
        this.list = new ListView(getActivity());
        this.wrap.addView(this.list);
        this.empty = EmptyView.create(getActivity());
        this.empty.setText(R.string.nothing_found);
        this.empty.setButtonVisible(false);
        this.wrap.addView(this.empty);
        this.list.setEmptyView(this.empty);
        this.list.setDividerHeight(0);
        this.list.setSelector(new ColorDrawable(0));
        this.content.addView(this.wrap);
        this.loadMoreView = new LoadMoreFooterView(getActivity());
        this.list.addFooterView(this.loadMoreView, null, false);
        this.progress = new ProgressBar(getActivity());
        this.progress.setVisibility(this.dataLoading ? 0 : 8);
        this.wrap.setVisibility(this.dataLoading ? 8 : 0);
        this.content.addView(this.progress, new FrameLayout.LayoutParams(Global.scale(40.0f), Global.scale(40.0f), 17));
        this.list.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.vkontakte.android.fragments.BrowseUsersFragment.3
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> arg0, View arg1, int arg2, long id) {
                Bundle args = new Bundle();
                args.putInt("id", (int) id);
                Navigate.to("ProfileFragment", args, BrowseUsersFragment.this.getActivity());
            }
        });
        this.extParamsView = inflater.inflate(R.layout.search_ext_params, (ViewGroup) null);
        this.extParamsView.setBackgroundColor(-1);
        if (!Global.isTablet) {
            LinearLayout ll = new LinearLayout(getActivity()) { // from class: com.vkontakte.android.fragments.BrowseUsersFragment.4
                @Override // android.view.View
                public boolean onTouchEvent(MotionEvent ev) {
                    if (ev.getAction() == 0) {
                        BrowseUsersFragment.this.toggleExtParams();
                        requestDisallowInterceptTouchEvent(true);
                    }
                    return true;
                }
            };
            ll.setOrientation(1);
            ll.addView(this.extParamsView, -1, -2);
            ImageView shadow = new ImageView(getActivity());
            shadow.setImageResource(R.drawable.full_width_shadow);
            shadow.setScaleType(ImageView.ScaleType.FIT_XY);
            ll.addView(shadow, -1, -2);
            ll.setPadding(0, Global.scale(48.0f), 0, 0);
            this.extParamsView = ll;
            this.extParamsView.setVisibility(8);
            ImageView btnShadow = new ImageView(getActivity());
            btnShadow.setImageResource(R.drawable.full_width_shadow);
            btnShadow.setScaleType(ImageView.ScaleType.FIT_XY);
            FrameLayout.LayoutParams bslp = new FrameLayout.LayoutParams(-1, -2, 48);
            bslp.topMargin = Global.scale(48.0f);
            btnShadow.setLayoutParams(bslp);
            this.paramsBtn = new OverlayTextView(getActivity());
            this.paramsBtn.setText(R.string.search_params);
            this.paramsBtn.setTextColor(-7960438);
            this.paramsBtn.setBackgroundColor(-986638);
            this.paramsBtn.setTextSize(1, 16.0f);
            this.paramsBtn.setGravity(19);
            this.paramsBtn.setPadding(Global.scale(12.0f), 0, Global.scale(12.0f), 0);
            this.paramsBtn.setOverlay(R.drawable.highlight);
            Drawable arrow = getResources().getDrawable(R.drawable.ic_search_arrow_down);
            arrow.setBounds(0, 0, arrow.getIntrinsicWidth(), arrow.getIntrinsicHeight());
            this.paramsBtn.setCompoundDrawables(null, null, arrow, null);
            FrameLayout.LayoutParams wlp = new FrameLayout.LayoutParams(-1, -1, 3);
            wlp.topMargin = Global.scale(48.0f);
            this.wrap.setLayoutParams(wlp);
            this.paramsBtn.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.BrowseUsersFragment.5
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    BrowseUsersFragment.this.toggleExtParams();
                }
            });
            this.content.addView(btnShadow);
            this.content.addView(this.extParamsView, new FrameLayout.LayoutParams(-1, -1));
            this.content.addView(this.paramsBtn, new FrameLayout.LayoutParams(-1, Global.scale(48.0f), 48));
        } else {
            DisplayMetrics dm = getResources().getDisplayMetrics();
            ((LinearLayout) this.extParamsView.findViewById(R.id.region_wrap)).setOrientation(dm.widthPixels < dm.heightPixels ? 1 : 0);
            ((LinearLayout) this.extParamsView.findViewById(R.id.gender_wrap)).setOrientation(dm.widthPixels < dm.heightPixels ? 1 : 0);
            int size = dm.widthPixels < dm.heightPixels ? Global.scale(200.0f) : Global.scale(370.0f);
            FrameLayout.LayoutParams wlp2 = new FrameLayout.LayoutParams(-1, -1, 3);
            wlp2.rightMargin = size;
            this.wrap.setLayoutParams(wlp2);
            FrameLayout.LayoutParams xlp = new FrameLayout.LayoutParams(size, -1, 53);
            ((ViewGroup.MarginLayoutParams) this.progress.getLayoutParams()).rightMargin = size / 2;
            this.content.addView(this.extParamsView, xlp);
        }
        ListView listView = this.list;
        UsersAdapter usersAdapter = new UsersAdapter();
        this.adapter = usersAdapter;
        listView.setAdapter((ListAdapter) usersAdapter);
        this.imgLoader = new ListImageLoaderWrapper(new UserPhotosAdapter(), this.list, new ListImageLoaderWrapper.Listener() { // from class: com.vkontakte.android.fragments.BrowseUsersFragment.6
            @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
            public void onScrolledToLastItem() {
                if ((!BrowseUsersFragment.this.dataLoading || BrowseUsersFragment.this.preloading) && BrowseUsersFragment.this.moreAvailable) {
                    if (BrowseUsersFragment.this.preloading) {
                        BrowseUsersFragment.this.preloading = false;
                        BrowseUsersFragment.this.preloadOnReady = true;
                    } else {
                        if (BrowseUsersFragment.this.preloadedResults.size() > 0) {
                            BrowseUsersFragment.this.searchResults.addAll(BrowseUsersFragment.this.preloadedResults);
                            BrowseUsersFragment.this.updateList();
                            BrowseUsersFragment.this.preloadedResults.clear();
                            BrowseUsersFragment.this.preloading = true;
                            BrowseUsersFragment.this.loadData(false);
                            return;
                        }
                        BrowseUsersFragment.this.loadData(false);
                    }
                }
            }

            @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
            public void onScrollStopped() {
            }

            @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
            public void onScrollStarted() {
                InputMethodManager imm = (InputMethodManager) BrowseUsersFragment.this.getActivity().getSystemService("input_method");
                imm.hideSoftInputFromWindow(BrowseUsersFragment.this.getActivity().getCurrentFocus().getWindowToken(), 0);
                BrowseUsersFragment.this.getActivity().getCurrentFocus().clearFocus();
            }
        });
        Spinner countrySpinner = (Spinner) this.extParamsView.findViewById(R.id.country_spinner);
        ArrayList<Country> countries = Country.getCountries(true, true, getString(R.string.edit_choose_country));
        ArrayAdapter<Country> countryAdapter = new ArrayAdapter<Country>(getActivity(), android.R.layout.simple_spinner_item, (Country[]) countries.toArray(new Country[0])) { // from class: com.vkontakte.android.fragments.BrowseUsersFragment.7
            @Override // android.widget.ArrayAdapter, android.widget.Adapter
            public long getItemId(int pos) {
                return getItem(pos).id;
            }

            @Override // android.widget.ArrayAdapter, android.widget.BaseAdapter, android.widget.SpinnerAdapter
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View v = super.getDropDownView(position, convertView, parent);
                if (v instanceof TextView) {
                    ((TextView) v).setTypeface(getItem(position).important ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                }
                return v;
            }
        };
        countryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        countrySpinner.setAdapter((SpinnerAdapter) countryAdapter);
        countrySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: com.vkontakte.android.fragments.BrowseUsersFragment.8
            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(AdapterView<?> arg0, View arg1, int arg2, long id) {
                if (BrowseUsersFragment.this.country != id) {
                    BrowseUsersFragment.this.country = (int) id;
                    BrowseUsersFragment.this.city = 0;
                    ((TextView) BrowseUsersFragment.this.extParamsView.findViewById(R.id.city_btn)).setText(R.string.edit_choose_city);
                    BrowseUsersFragment.this.extParamsView.findViewById(R.id.city_btn).setEnabled(BrowseUsersFragment.this.country > 0);
                    BrowseUsersFragment.this.searchDelayed();
                }
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(AdapterView<?> arg0) {
            }
        });
        View.OnClickListener genderClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.BrowseUsersFragment.9
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                View[] views = {BrowseUsersFragment.this.extParamsView.findViewById(R.id.gender_any), BrowseUsersFragment.this.extParamsView.findViewById(R.id.gender_male), BrowseUsersFragment.this.extParamsView.findViewById(R.id.gender_female)};
                int length = views.length;
                for (int i = 0; i < length; i++) {
                    View view = views[i];
                    view.setSelected(view == v);
                }
                if (Global.isTablet) {
                    BrowseUsersFragment.this.searchDelayed();
                }
            }
        };
        this.extParamsView.findViewById(R.id.gender_any).setSelected(true);
        this.extParamsView.findViewById(R.id.gender_any).setOnClickListener(genderClickListener);
        this.extParamsView.findViewById(R.id.gender_male).setOnClickListener(genderClickListener);
        this.extParamsView.findViewById(R.id.gender_female).setOnClickListener(genderClickListener);
        ArrayAdapter<String> ageAdapterFrom = new ArrayAdapter<>(getActivity(), android.R.layout.simple_spinner_item);
        ageAdapterFrom.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        ageAdapterFrom.add(getResources().getString(R.string.from));
        ArrayAdapter<String> ageAdapterTo = new ArrayAdapter<>(getActivity(), android.R.layout.simple_spinner_item);
        ageAdapterTo.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        ageAdapterTo.add(getResources().getString(R.string.to));
        for (int i = 14; i <= 80; i++) {
            ageAdapterFrom.add(getString(R.string.age_from, new Object[]{Integer.valueOf(i)}));
            ageAdapterTo.add(getString(R.string.age_to, new Object[]{Integer.valueOf(i)}));
        }
        ((Spinner) this.extParamsView.findViewById(R.id.age_from)).setAdapter((SpinnerAdapter) ageAdapterFrom);
        ((Spinner) this.extParamsView.findViewById(R.id.age_to)).setAdapter((SpinnerAdapter) ageAdapterTo);
        AdapterView.OnItemSelectedListener ageSelListener = new AdapterView.OnItemSelectedListener() { // from class: com.vkontakte.android.fragments.BrowseUsersFragment.10
            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(AdapterView<?> v, View arg1, int pos, long arg3) {
                int age = pos > 0 ? pos + 13 : 0;
                if (v.getId() == R.id.age_from) {
                    if (BrowseUsersFragment.this.ageFrom != age) {
                        BrowseUsersFragment.this.ageFrom = age;
                        if (BrowseUsersFragment.this.ageTo < BrowseUsersFragment.this.ageFrom && BrowseUsersFragment.this.ageTo > 0) {
                            ((Spinner) BrowseUsersFragment.this.extParamsView.findViewById(R.id.age_to)).setSelection(BrowseUsersFragment.this.ageFrom - 13);
                        }
                    } else {
                        return;
                    }
                } else if (BrowseUsersFragment.this.ageTo != age) {
                    BrowseUsersFragment.this.ageTo = age;
                    if (BrowseUsersFragment.this.ageFrom > BrowseUsersFragment.this.ageTo && BrowseUsersFragment.this.ageTo > 0) {
                        ((Spinner) BrowseUsersFragment.this.extParamsView.findViewById(R.id.age_from)).setSelection(BrowseUsersFragment.this.ageTo - 13);
                    }
                } else {
                    return;
                }
                if (Global.isTablet) {
                    BrowseUsersFragment.this.searchDelayed();
                }
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(AdapterView<?> arg0) {
            }
        };
        ((Spinner) this.extParamsView.findViewById(R.id.age_from)).setOnItemSelectedListener(ageSelListener);
        ((Spinner) this.extParamsView.findViewById(R.id.age_to)).setOnItemSelectedListener(ageSelListener);
        ArrayAdapter<CharSequence> relationAdapter = ArrayAdapter.createFromResource(getActivity(), R.array.edit_relation_m, android.R.layout.simple_spinner_item);
        relationAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        ((Spinner) this.extParamsView.findViewById(R.id.relation_spinner)).setAdapter((SpinnerAdapter) relationAdapter);
        ((Spinner) this.extParamsView.findViewById(R.id.relation_spinner)).setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: com.vkontakte.android.fragments.BrowseUsersFragment.11
            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(AdapterView<?> arg0, View arg1, int pos, long arg3) {
                if (BrowseUsersFragment.this.relation != pos) {
                    BrowseUsersFragment.this.relation = pos;
                    if (Global.isTablet) {
                        BrowseUsersFragment.this.searchDelayed();
                    }
                }
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(AdapterView<?> arg0) {
            }
        });
        this.extParamsView.findViewById(R.id.city_btn).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.BrowseUsersFragment.12
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                BrowseUsersFragment.this.selectCity();
            }
        });
        return this.content;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void selectCity() {
        CitySelectFragment fragment = new CitySelectFragment();
        Bundle args = new Bundle();
        args.putString("hint", getString(R.string.edit_choose_city));
        args.putInt("country", this.country);
        args.putBoolean("show_none", this.city > 0);
        fragment.setArguments(args);
        fragment.setCallback(new CitySelectFragment.CityCallback() { // from class: com.vkontakte.android.fragments.BrowseUsersFragment.13
            @Override // com.vkontakte.android.fragments.DatabaseSearchFragment.Callback
            public void onItemSelected(City item) {
                BrowseUsersFragment.this.city = item.id;
                if (BrowseUsersFragment.this.city > 0) {
                    ((TextView) BrowseUsersFragment.this.extParamsView.findViewById(R.id.city_btn)).setText(item.title);
                } else {
                    ((TextView) BrowseUsersFragment.this.extParamsView.findViewById(R.id.city_btn)).setText(R.string.edit_choose_city);
                }
                if (Global.isTablet) {
                    BrowseUsersFragment.this.searchDelayed();
                }
            }
        });
        fragment.show(getFragmentManager(), "city");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void searchDelayed() {
        if (this.delayedSearch != null) {
            this.handler.removeCallbacks(this.delayedSearch);
        } else {
            this.delayedSearch = new SearchRunner();
        }
        this.handler.postDelayed(this.delayedSearch, 700L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toggleExtParams() {
        if (this.extParamsView != null) {
            if (this.extParamsView.getVisibility() == 8) {
                this.extParamsView.setVisibility(0);
                if (Build.VERSION.SDK_INT >= 14) {
                    this.extParamsView.setAlpha(0.0f);
                    this.extParamsView.setTranslationY(Global.scale(-100.0f));
                    ViewPropertyAnimator a = this.extParamsView.animate().alpha(1.0f).translationY(0.0f).setDuration(250L);
                    if (Build.VERSION.SDK_INT >= 16) {
                        a.withLayer();
                    }
                    a.start();
                    ViewPropertyAnimator a2 = this.wrap.animate().alpha(0.15f).setDuration(250L);
                    if (Build.VERSION.SDK_INT >= 16) {
                        a2.withLayer();
                    }
                    a2.start();
                }
                Drawable arrow = getResources().getDrawable(R.drawable.ic_search_arrow_up);
                arrow.setBounds(0, 0, arrow.getIntrinsicWidth(), arrow.getIntrinsicHeight());
                this.paramsBtn.setCompoundDrawables(null, null, arrow, null);
                if (getActivity().getCurrentFocus() != null) {
                    InputMethodManager imm = (InputMethodManager) getActivity().getSystemService("input_method");
                    imm.hideSoftInputFromWindow(getActivity().getCurrentFocus().getWindowToken(), 0);
                    getActivity().getCurrentFocus().clearFocus();
                    return;
                }
                return;
            }
            if (Build.VERSION.SDK_INT >= 14) {
                ViewPropertyAnimator a3 = this.extParamsView.animate().alpha(0.0f).translationY(Global.scale(-100.0f)).setDuration(200L);
                if (Build.VERSION.SDK_INT >= 16) {
                    a3.withLayer();
                }
                a3.start();
                ViewPropertyAnimator a4 = this.wrap.animate().alpha(1.0f).setDuration(200L);
                if (Build.VERSION.SDK_INT >= 16) {
                    a4.withEndAction(new Runnable() { // from class: com.vkontakte.android.fragments.BrowseUsersFragment.14
                        @Override // java.lang.Runnable
                        public void run() {
                            BrowseUsersFragment.this.extParamsView.setVisibility(8);
                        }
                    }).withLayer();
                } else {
                    this.extParamsView.postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.BrowseUsersFragment.15
                        @Override // java.lang.Runnable
                        public void run() {
                            BrowseUsersFragment.this.extParamsView.setVisibility(8);
                        }
                    }, 200L);
                }
                a4.start();
            } else {
                this.extParamsView.setVisibility(8);
            }
            Drawable arrow2 = getResources().getDrawable(R.drawable.ic_search_arrow_down);
            arrow2.setBounds(0, 0, arrow2.getIntrinsicWidth(), arrow2.getIntrinsicHeight());
            this.paramsBtn.setCompoundDrawables(null, null, arrow2, null);
            new SearchRunner().run();
        }
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onDestroyView() {
        super.onDestroyView();
        this.imgLoader.deactivate();
        this.list = null;
        this.wrap = null;
        this.content = null;
        this.extParamsView = null;
        this.imgLoader = null;
        this.adapter = null;
        this.progress = null;
        this.loadMoreView = null;
        this.empty = null;
        if (this.currentReq != null) {
            this.currentReq.cancel();
            this.currentReq = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateList() {
        getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.BrowseUsersFragment.16
            @Override // java.lang.Runnable
            public void run() {
                if (BrowseUsersFragment.this.adapter != null) {
                    BrowseUsersFragment.this.adapter.notifyDataSetChanged();
                    BrowseUsersFragment.this.imgLoader.updateImages();
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean loadData(final boolean reload) {
        Bundle xparams = new Bundle();
        if (this.extParamsView != null) {
            int country = (int) ((Spinner) this.extParamsView.findViewById(R.id.country_spinner)).getSelectedItemId();
            if (country > 0) {
                xparams.putInt("country", country);
                if (this.city > 0) {
                    xparams.putInt("city", this.city);
                }
            }
            if (this.ageFrom > 0) {
                xparams.putInt("age_from", this.ageFrom);
            }
            if (this.ageTo > 0) {
                xparams.putInt("age_to", this.ageTo);
            }
            if (this.extParamsView.findViewById(R.id.gender_male).isSelected()) {
                xparams.putInt("sex", 2);
            } else if (this.extParamsView.findViewById(R.id.gender_female).isSelected()) {
                xparams.putInt("sex", 1);
            }
            if (this.relation > 0) {
                xparams.putInt("status", this.relation);
            }
        }
        if (reload) {
            int hash = this.query.hashCode();
            Set<String> keys = xparams.keySet();
            for (String key : keys) {
                hash += key.hashCode() + xparams.get(key).hashCode();
            }
            if (hash == this.prevHash) {
                return false;
            }
            this.prevHash = hash;
        }
        this.isEmpty = this.query.length() == 0 && xparams.size() == 0;
        this.dataLoading = true;
        this.currentReq = new UsersSearch(this.searchView.getQuery().toString(), xparams, reload ? 0 : this.offset, this.preloading ? 50 : 100).setCallback(new Callback<VKList<UserProfile>>() { // from class: com.vkontakte.android.fragments.BrowseUsersFragment.17
            @Override // com.vkontakte.android.api.Callback
            public void success(VKList<UserProfile> results) {
                BrowseUsersFragment.this.dataLoading = false;
                BrowseUsersFragment.this.currentReq = null;
                if (BrowseUsersFragment.this.getActivity() != null) {
                    if (reload) {
                        BrowseUsersFragment.this.offset = BrowseUsersFragment.this.preloading ? 50 : 100;
                    } else {
                        BrowseUsersFragment.this.offset = (BrowseUsersFragment.this.preloading ? 50 : 100) + BrowseUsersFragment.this.offset;
                    }
                    ViewUtils.setVisibilityAnimated(BrowseUsersFragment.this.wrap, 0);
                    ViewUtils.setVisibilityAnimated(BrowseUsersFragment.this.progress, 8);
                    BrowseUsersFragment.this.total = results.total();
                    if (BrowseUsersFragment.this.preloading) {
                        BrowseUsersFragment.this.preloadedResults.addAll(results);
                    } else if (results.size() > 50) {
                        BrowseUsersFragment.this.searchResults.addAll(results.subList(0, 50));
                        BrowseUsersFragment.this.preloadedResults.addAll(results.subList(50, results.size()));
                    } else {
                        BrowseUsersFragment.this.searchResults.addAll(results);
                    }
                    BrowseUsersFragment.this.preloading = false;
                    if (BrowseUsersFragment.this.preloadOnReady) {
                        BrowseUsersFragment.this.preloading = true;
                        BrowseUsersFragment.this.preloadOnReady = false;
                        BrowseUsersFragment.this.loadData(false);
                    }
                    BrowseUsersFragment.this.total = Math.min(1000, BrowseUsersFragment.this.total);
                    BrowseUsersFragment.this.moreAvailable = BrowseUsersFragment.this.total > BrowseUsersFragment.this.searchResults.size() && results.size() > 0;
                    BrowseUsersFragment.this.loadMoreView.setVisible(BrowseUsersFragment.this.moreAvailable);
                    BrowseUsersFragment.this.updateList();
                }
            }

            @Override // com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse err) {
                BrowseUsersFragment.this.dataLoading = false;
                BrowseUsersFragment.this.currentReq = null;
                if (BrowseUsersFragment.this.getActivity() != null) {
                    BrowseUsersFragment.this.wrap.setVisibility(0);
                    BrowseUsersFragment.this.progress.setVisibility(8);
                }
            }
        }).exec(getActivity());
        return true;
    }

    protected void onSubscribeClick(int pos) {
        final boolean needSubscribe;
        final UserProfile p = this.searchResults.get(pos);
        if (p.online != 2 && p.online != -2) {
            if (p.online == 0) {
                p.online = 2;
                this.adapter.notifyDataSetChanged();
                needSubscribe = true;
            } else {
                p.online = -2;
                this.adapter.notifyDataSetChanged();
                needSubscribe = false;
            }
            new SetSubscriptionStatus(p.uid, needSubscribe).setCallback(new SimpleCallback<Integer>(getActivity()) { // from class: com.vkontakte.android.fragments.BrowseUsersFragment.18
                @Override // com.vkontakte.android.api.Callback
                public void success(Integer result) {
                    p.online = needSubscribe ? 1 : 0;
                }

                @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse err) {
                    p.online = needSubscribe ? 0 : 1;
                    BrowseUsersFragment.this.adapter.notifyDataSetChanged();
                    super.fail(err);
                }
            }).exec(getActivity());
        }
    }

    private class SearchRunner implements Runnable {
        private SearchRunner() {
        }

        @Override // java.lang.Runnable
        public void run() {
            BrowseUsersFragment.this.delayedSearch = null;
            if (BrowseUsersFragment.this.getActivity() != null && BrowseUsersFragment.this.loadData(true)) {
                BrowseUsersFragment.this.searchResults.clear();
                BrowseUsersFragment.this.preloadedResults.clear();
                BrowseUsersFragment.this.wrap.setVisibility(8);
                BrowseUsersFragment.this.progress.setVisibility(0);
                BrowseUsersFragment.this.updateList();
            }
        }
    }

    protected class UsersAdapter extends MultiSectionAdapter {
        protected UsersAdapter() {
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getItemCount(int section) {
            return BrowseUsersFragment.this.searchResults.size();
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public Object getItem(int section, int position) {
            return BrowseUsersFragment.this.searchResults.get(position);
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public long getItemId(int section, int position) {
            if (position < 0 || position >= BrowseUsersFragment.this.searchResults.size()) {
                return 0L;
            }
            return ((UserProfile) BrowseUsersFragment.this.searchResults.get(position)).uid;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public View getView(int section, int position, View convertView) {
            boolean added;
            View view = convertView;
            if (view == null) {
                view = View.inflate(BrowseUsersFragment.this.getActivity(), R.layout.suggest_list_item, null);
                ((TextView) view.findViewById(R.id.flist_item_subtext)).setTypeface(Fonts.getRobotoLight());
                view.findViewById(R.id.flist_item_online).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.BrowseUsersFragment.UsersAdapter.1
                    @Override // android.view.View.OnClickListener
                    public void onClick(View v) {
                        int p = ((Integer) v.getTag()).intValue();
                        BrowseUsersFragment.this.onSubscribeClick(p);
                    }
                });
            }
            if (position != 0) {
                if (position == BrowseUsersFragment.this.searchResults.size() - 1) {
                    view.setBackgroundResource(R.drawable.bg_post_comments_btm);
                } else {
                    view.setBackgroundResource(R.drawable.bg_post_comments_mid);
                }
            } else {
                view.setBackgroundResource(R.drawable.bg_post_comments_top);
            }
            UserProfile u = (UserProfile) BrowseUsersFragment.this.searchResults.get(position);
            CharSequence name = u.fullName;
            if (u.extra != null && u.extra.getBoolean("verified")) {
                SpannableStringBuilder bldr = new SpannableStringBuilder(name);
                Spannable sp = Spannable.Factory.getInstance().newSpannable("F");
                Drawable d = BrowseUsersFragment.this.getResources().getDrawable(R.drawable.ic_user_verified);
                d.setBounds(0, 0, d.getIntrinsicWidth(), d.getIntrinsicHeight());
                sp.setSpan(new ImageSpan(d, 1), 0, 1, 0);
                bldr.append(" ");
                bldr.append((CharSequence) sp);
                name = bldr;
            }
            ((TextView) view.findViewById(R.id.flist_item_text)).setText(name);
            ((TextView) view.findViewById(R.id.flist_item_subtext)).setText(u.university);
            if (BrowseUsersFragment.this.imgLoader.isAlreadyLoaded(u.photo)) {
                ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageBitmap(BrowseUsersFragment.this.imgLoader.get(u.photo));
            } else {
                ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageResource(u.uid < 0 ? R.drawable.group_placeholder : R.drawable.user_placeholder);
            }
            view.findViewById(R.id.flist_item_online).setTag(Integer.valueOf(position));
            if (u.online == 0) {
                added = u.isFriend;
            } else {
                added = u.online > 0;
            }
            ((ImageView) view.findViewById(R.id.flist_item_online)).setImageResource((added || u.isFriend) ? R.drawable.ic_suggest_added : R.drawable.ic_suggest_add);
            view.findViewById(R.id.flist_item_online).setVisibility(u.uid != Global.uid ? 0 : 8);
            view.findViewById(R.id.flist_item_online).setEnabled(!u.isFriend);
            return view;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public String getSectionTitle(int section) {
            return BrowseUsersFragment.this.isEmpty ? BrowseUsersFragment.this.getString(R.string.now_on_site) : BrowseUsersFragment.this.getResources().getQuantityString(R.plurals.people_found, BrowseUsersFragment.this.total, Integer.valueOf(BrowseUsersFragment.this.total));
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getSectionCount() {
            return 1;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public boolean isSectionHeaderVisible(int section) {
            return BrowseUsersFragment.this.searchResults.size() > 0;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getHeaderLayoutResource() {
            return R.layout.list_cards_section_header;
        }
    }

    protected class UserPhotosAdapter extends MultiSectionImageLoaderAdapter {
        protected UserPhotosAdapter() {
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getItemCount(int section) {
            return BrowseUsersFragment.this.searchResults.size();
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getImageCountForItem(int section, int item) {
            return 1;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public String getImageURL(int section, int item, int image) {
            return ((UserProfile) BrowseUsersFragment.this.searchResults.get(item)).photo;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter, com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            int item2;
            View v;
            View vv;
            if (BrowseUsersFragment.this.list != null && (item2 = item + BrowseUsersFragment.this.list.getHeaderViewsCount()) >= BrowseUsersFragment.this.list.getFirstVisiblePosition() && item2 <= BrowseUsersFragment.this.list.getLastVisiblePosition() && (v = BrowseUsersFragment.this.list.getChildAt(item2 - BrowseUsersFragment.this.list.getFirstVisiblePosition())) != null && (vv = v.findViewById(R.id.flist_item_photo)) != null) {
                ((ImageView) vv).setImageBitmap(bitmap);
            }
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getSectionCount() {
            return 1;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public boolean isSectionHeaderVisible(int section) {
            return BrowseUsersFragment.this.adapter.isSectionHeaderVisible(section);
        }
    }

    @Override // com.vkontakte.android.fragments.BackListener
    public boolean onBackPressed() {
        if (Global.isTablet || this.extParamsView.getVisibility() != 0) {
            return false;
        }
        toggleExtParams();
        return true;
    }
}

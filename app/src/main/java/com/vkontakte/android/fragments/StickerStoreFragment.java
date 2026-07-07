package com.vkontakte.android.fragments;

import android.app.Activity;
import android.app.DialogFragment;
import android.app.Fragment;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.ResolveInfo;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.support.v4.view.PagerAdapter;
import android.support.v4.view.ViewPager;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import com.android.vending.billing.IInAppBillingService;
import com.vkontakte.android.BillingActivity;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.StickerManagerActivity;
import com.vkontakte.android.api.APIController;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.store.StoreGetCatalog;
import com.vkontakte.android.data.Stickers;
import com.vkontakte.android.fragments.StickersStoreListFragment;
import com.vkontakte.android.ui.NetworkImageView;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class StickerStoreFragment extends LoaderFragment {
    private static boolean isTablet;
    private ContentFragment content;

    @Override // android.app.Fragment
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        setTitle(R.string.buy_stickers);
        loadData();
        if (getArguments().getBoolean("_dialog")) {
            setStyle(1, 0);
        } else {
            setHasOptionsMenu(true);
        }
        checkIncompleteTransactions();
        int scrSize = getResources().getConfiguration().screenLayout & 15;
        isTablet = scrSize >= 3 && Build.VERSION.SDK_INT >= 17;
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.store, menu);
    }

    @Override // android.app.Fragment, com.vkontakte.android.ui.FABHelper.OnOptionItemSelectedListener
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.settings) {
            startActivity(new Intent(getActivity(), (Class<?>) StickerManagerActivity.class));
        }
        return super.onOptionsItemSelected(item);
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment
    protected View createContentView() {
        FrameLayout fl = new FrameLayout(getActivity());
        fl.setId(R.id.id);
        return fl;
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment, android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = super.onCreateView(inflater, container, savedInstanceState);
        if (isTablet) {
            v.setBackgroundDrawable(new ColorDrawable(getResources().getColor(R.color.cards_bg)) { // from class: com.vkontakte.android.fragments.StickerStoreFragment.1
                @Override // android.graphics.drawable.ColorDrawable, android.graphics.drawable.Drawable
                public void draw(Canvas canvas) {
                    canvas.save();
                    canvas.clipRect(new Rect(0, Global.scale(32.0f), canvas.getWidth(), canvas.getHeight()));
                    super.draw(canvas);
                    canvas.restore();
                }
            });
        } else {
            v.setBackgroundColor(getResources().getColor(R.color.cards_bg));
        }
        return v;
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment
    protected void doLoadData() {
        this.currentRequest = new StoreGetCatalog().setCallback(new SimpleCallback<StoreGetCatalog.Result>(this) { // from class: com.vkontakte.android.fragments.StickerStoreFragment.2
            @Override // com.vkontakte.android.api.Callback
            public void success(StoreGetCatalog.Result result) {
                StickerStoreFragment.this.showContent();
                StickerStoreFragment.this.content = new ContentFragment();
                StickerStoreFragment.this.content.sections = result.sections;
                StickerStoreFragment.this.content.banners = result.banners;
                StickerStoreFragment.this.getInnerFragmentManager().beginTransaction().add(R.id.id, StickerStoreFragment.this.content).commit();
            }
        }).exec(getActivity());
    }

    public static void open(Bundle args, Activity act) {
        int scrSize = act.getResources().getConfiguration().screenLayout & 15;
        if (scrSize >= 3 && Build.VERSION.SDK_INT >= 17) {
            StickerStoreFragment fragment = new StickerStoreFragment();
            args.putBoolean("_dialog", true);
            fragment.setArguments(args);
            fragment.show(act.getFragmentManager(), "sticker_store");
            return;
        }
        Navigate.to("StickerStoreFragment", args, act);
    }

    @Override // android.app.Fragment
    public void onResume() {
        super.onResume();
        if (getArguments().getBoolean("_dialog")) {
            getDialog().getWindow().setLayout(Math.min(Global.scale(656.0f), getResources().getDisplayMetrics().widthPixels), -1);
            getDialog().getWindow().setBackgroundDrawable(new ColorDrawable(0));
        }
    }

    @Override // android.app.Fragment, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (getArguments().getBoolean("_dialog")) {
            getDialog().getWindow().setLayout(Math.min(Global.scale(656.0f), getResources().getDisplayMetrics().widthPixels), -1);
        }
    }

    private void checkIncompleteTransactions() {
        ServiceConnection serviceConn = new ServiceConnection() { // from class: com.vkontakte.android.fragments.StickerStoreFragment.3
            @Override // android.content.ServiceConnection
            public void onServiceDisconnected(ComponentName name) {
            }

            @Override // android.content.ServiceConnection
            public void onServiceConnected(ComponentName name, IBinder binder) {
                final IInAppBillingService service = IInAppBillingService.Stub.asInterface(binder);
                final ServiceConnection currentConnection = this;
                APIController.runInBg(new Runnable() { // from class: com.vkontakte.android.fragments.StickerStoreFragment.3.1
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            Bundle info = service.getPurchases(3, StickerStoreFragment.this.getActivity().getPackageName(), "inapp", null);
                            ArrayList<String> dataList = info.getStringArrayList("INAPP_PURCHASE_DATA_LIST");
                            boolean needRestore = false;
                            for (String d : dataList) {
                                Log.i("vk", d);
                                JSONObject o = new JSONObject(d);
                                String dp = o.getString("developerPayload");
                                o.getString("purchaseToken");
                                o.getString("orderId");
                                String[] t = dp.split(",");
                                int uid = Integer.parseInt(t[0]);
                                if (uid == Global.uid) {
                                    needRestore = true;
                                }
                            }
                            if (needRestore) {
                                Intent intent = new Intent(StickerStoreFragment.this.getActivity(), (Class<?>) BillingActivity.class);
                                intent.putExtra("restore", true);
                                intent.putExtra("cancelable", true);
                                StickerStoreFragment.this.startActivityForResult(intent, 102);
                            }
                        } catch (Exception x) {
                            Log.w("vk", x);
                        }
                        try {
                            StickerStoreFragment.this.getActivity().unbindService(currentConnection);
                        } catch (Exception e) {
                        }
                    }
                });
            }
        };
        Intent intent = new Intent("com.android.vending.billing.InAppBillingService.BIND");
        List<ResolveInfo> info = getActivity().getPackageManager().queryIntentServices(intent, 0);
        if (info.size() > 0) {
            intent.setComponent(new ComponentName(info.get(0).serviceInfo.packageName, info.get(0).serviceInfo.name));
            getActivity().bindService(intent, serviceConn, 1);
        }
    }

    public static class ContentFragment extends TabbedFragment implements StickersStoreListFragment.ScrollListener {
        private ViewPager bannerPager;
        private List<StoreGetCatalog.Banner> banners;
        private LinearLayout header;
        private List<StoreGetCatalog.Section> sections;
        private ArrayList<String> titles = new ArrayList<>();
        private ArrayList<Fragment> tabs = new ArrayList<>();
        private int newTabIndex = -1;
        private View.OnClickListener bannerClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.StickerStoreFragment.ContentFragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                StoreGetCatalog.Banner banner = (StoreGetCatalog.Banner) view.getTag();
                if (banner.sectionName != null) {
                    int i = 0;
                    for (StoreGetCatalog.Section s : ContentFragment.this.sections) {
                        if (banner.sectionName.equals(s.name)) {
                            ContentFragment.this.pager.setCurrentItem(i, true);
                            return;
                        }
                        i++;
                    }
                    return;
                }
                if (banner.pack != null) {
                    Stickers.showPackDetails(banner.pack, ContentFragment.this.getActivity());
                }
            }
        };

        @Override // android.app.Fragment
        public void onAttach(Activity activity) {
            super.onAttach(activity);
            boolean hasNew = Stickers.getNumNewStockItems() > 0;
            int i = 0;
            Iterator<StoreGetCatalog.Section> it2 = this.sections.iterator();
            while (true) {
                if (!it2.hasNext()) {
                    break;
                }
                if ("new".equals(it2.next().name)) {
                    this.newTabIndex = i;
                    break;
                }
                i++;
            }
            for (StoreGetCatalog.Section s : this.sections) {
                this.titles.add(s.title);
                StickersStoreListFragment f = new StickersStoreListFragment();
                Bundle args = new Bundle();
                args.putString("section", s.name);
                if (((this.newTabIndex == -1 || !hasNew) && this.tabs.size() == 0) || (this.newTabIndex != -1 && hasNew && "new".equals(s.name))) {
                    args.putBoolean("_autoload", true);
                }
                f.setArguments(args);
                this.tabs.add(f);
                f.setOnHeaderScrollListener(this);
            }
            setTabs(this.tabs, this.titles);
        }

        @Override // com.vkontakte.android.fragments.TabbedFragment, android.app.Fragment
        public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
            ViewGroup ll = (ViewGroup) super.onCreateView(inflater, container, savedInstanceState);
            FrameLayout fl = new FrameLayout(getActivity());
            this.header = new LinearLayout(getActivity());
            this.header.setOrientation(1);
            ll.removeView(this.tabbar);
            fl.addView(ll);
            this.bannerPager = new ViewPager(getActivity()) { // from class: com.vkontakte.android.fragments.StickerStoreFragment.ContentFragment.2
                @Override // android.support.v4.view.ViewPager, android.view.View
                protected void onMeasure(int wms, int hms) {
                    if (StickerStoreFragment.isTablet) {
                        super.onMeasure(View.MeasureSpec.getSize(wms) | APIRequest.ERROR_FLAG_LOCALIZED, (Math.round((View.MeasureSpec.getSize(wms) / 32.0f) * 11.0f) + Global.scale(32.0f)) | APIRequest.ERROR_FLAG_LOCALIZED);
                        setPadding(0, Global.scale(32.0f), 0, 0);
                    } else {
                        super.onMeasure(View.MeasureSpec.getSize(wms) | APIRequest.ERROR_FLAG_LOCALIZED, Math.round((View.MeasureSpec.getSize(wms) / 32.0f) * 15.0f) | APIRequest.ERROR_FLAG_LOCALIZED);
                    }
                    ContentFragment.this.updateListPaddings();
                }
            };
            this.bannerPager.setAdapter(new BannerPagerAdapter());
            int scrSize = getActivity().getResources().getConfiguration().screenLayout & 15;
            this.bannerPager.setVisibility((getResources().getConfiguration().screenWidthDp <= getResources().getConfiguration().screenHeightDp || scrSize >= 3) ? 0 : 8);
            if (StickerStoreFragment.isTablet) {
                FrameLayout bannerWrap = new FrameLayout(getActivity());
                bannerWrap.addView(this.bannerPager);
                ImageView closeBtn = new ImageView(getActivity());
                closeBtn.setScaleType(ImageView.ScaleType.CENTER);
                closeBtn.setImageResource(R.drawable.ic_store_close);
                closeBtn.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.StickerStoreFragment.ContentFragment.3
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        ((DialogFragment) ContentFragment.this.getActivity().getFragmentManager().findFragmentByTag("sticker_store")).dismiss();
                    }
                });
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(Global.scale(48.0f), Global.scale(48.0f), 51);
                lp.topMargin = Global.scale(32.0f);
                bannerWrap.addView(closeBtn, lp);
                ImageView settingsBtn = new ImageView(getActivity());
                settingsBtn.setScaleType(ImageView.ScaleType.CENTER);
                settingsBtn.setImageResource(R.drawable.ic_store_settings);
                settingsBtn.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.StickerStoreFragment.ContentFragment.4
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        ContentFragment.this.startActivity(new Intent(ContentFragment.this.getActivity(), (Class<?>) StickerManagerActivity.class));
                    }
                });
                FrameLayout.LayoutParams lp2 = new FrameLayout.LayoutParams(Global.scale(48.0f), Global.scale(48.0f), 53);
                lp2.topMargin = Global.scale(32.0f);
                bannerWrap.addView(settingsBtn, lp2);
                this.header.addView(bannerWrap);
            } else {
                this.header.addView(this.bannerPager);
            }
            this.header.addView(this.tabbar);
            updateListPaddings();
            fl.addView(this.header, new FrameLayout.LayoutParams(-1, -2, 48));
            if (this.newTabIndex != -1 && Stickers.getNumNewStockItems() > 0) {
                this.pager.setCurrentItem(this.newTabIndex, false);
            }
            return fl;
        }

        @Override // com.vkontakte.android.fragments.StickersStoreListFragment.ScrollListener
        public void onHeaderScroll(StickersStoreListFragment fragment, int offset) {
            if (fragment == this.tabs.get(this.pager.getCurrentItem())) {
                this.header.setTranslationY(Math.max(offset, -(this.header.getHeight() - this.tabbar.getHeight())));
            }
        }

        @Override // com.vkontakte.android.fragments.TabbedFragment
        protected void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
            if (this.tabs.size() > position + 1) {
                int from = Math.max(((StickersStoreListFragment) this.tabs.get(position)).getHeaderScrollOffset(), -(this.header.getHeight() - this.tabbar.getHeight()));
                int to = Math.max(((StickersStoreListFragment) this.tabs.get(position + 1)).getHeaderScrollOffset(), -(this.header.getHeight() - this.tabbar.getHeight()));
                this.header.setTranslationY(Math.round(from + ((to - from) * positionOffset)));
            }
        }

        @Override // android.app.Fragment, android.content.ComponentCallbacks
        public void onConfigurationChanged(Configuration newConfig) {
            super.onConfigurationChanged(newConfig);
            int scrSize = getActivity().getResources().getConfiguration().screenLayout & 15;
            this.bannerPager.setVisibility((newConfig.screenWidthDp <= newConfig.screenHeightDp || scrSize >= 3) ? 0 : 8);
            updateListPaddings();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void updateListPaddings() {
            this.header.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() { // from class: com.vkontakte.android.fragments.StickerStoreFragment.ContentFragment.5
                @Override // android.view.ViewTreeObserver.OnPreDrawListener
                public boolean onPreDraw() {
                    ContentFragment.this.header.getViewTreeObserver().removeOnPreDrawListener(this);
                    for (Fragment f : ContentFragment.this.tabs) {
                        ((StickersStoreListFragment) f).setTopPadding(ContentFragment.this.header.getMeasuredHeight());
                    }
                    return true;
                }
            });
        }

        private class BannerPagerAdapter extends PagerAdapter {
            private BannerPagerAdapter() {
            }

            @Override // android.support.v4.view.PagerAdapter
            public int getCount() {
                return ContentFragment.this.banners.size();
            }

            @Override // android.support.v4.view.PagerAdapter
            public boolean isViewFromObject(View view, Object object) {
                return view == object;
            }

            @Override // android.support.v4.view.PagerAdapter
            public Object instantiateItem(ViewGroup container, int position) {
                NetworkImageView img = new NetworkImageView(ContentFragment.this.getActivity());
                img.setImageDrawable(new ColorDrawable(-855310));
                img.setOverlay(R.drawable.highlight);
                int p = Global.displayDensity > 1.5f ? 1 : 0;
                img.load(((StoreGetCatalog.Banner) ContentFragment.this.banners.get(position)).images[(StickerStoreFragment.isTablet ? 2 : 0) + p]);
                img.setTag(ContentFragment.this.banners.get(position));
                img.setOnClickListener(ContentFragment.this.bannerClickListener);
                container.addView(img);
                return img;
            }

            @Override // android.support.v4.view.PagerAdapter
            public void destroyItem(ViewGroup container, int position, Object object) {
                container.removeView((View) object);
            }
        }
    }
}

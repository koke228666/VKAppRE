package com.vkontakte.android.fragments;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.IBinder;
import android.support.v4.view.MotionEventCompat;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.android.vending.billing.IInAppBillingService;
import com.vkontakte.android.BillingActivity;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.LongPollService;
import com.vkontakte.android.R;
import com.vkontakte.android.StickerDownloaderService;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIController;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.store.StoreGetInventory;
import com.vkontakte.android.data.StickerPack;
import com.vkontakte.android.data.Stickers;
import com.vkontakte.android.ui.CircularProgressDrawable;
import com.vkontakte.android.ui.MultiColumnListView;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class StickersStoreListFragment extends PreloadingListFragment<StickerPack> {
    private static final String SIZE = "|h" + Global.scale(178.0f);
    private StoreAdapter adapter;
    private View.OnClickListener btnClickListener;
    private View headerView;
    private boolean isTablet;
    private BroadcastReceiver receiver;
    private ScrollListener scrollListener;
    private int topPadding;

    public interface ScrollListener {
        void onHeaderScroll(StickersStoreListFragment stickersStoreListFragment, int i);
    }

    public StickersStoreListFragment() {
        super(20);
        this.btnClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.StickersStoreListFragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(final View v) {
                v.setEnabled(false);
                v.postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.StickersStoreListFragment.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        v.setEnabled(true);
                    }
                }, 300L);
                int pos = ((Integer) v.getTag()).intValue();
                final StickerPack pck = (StickerPack) StickersStoreListFragment.this.data.get(pos);
                if (pck.state == 3 || pck.state == 4 || pck.state == 5) {
                    StickersStoreListFragment.this.downloadPack(pck);
                    return;
                }
                if (pck.storeID != null && pck.storeID.length() > 0) {
                    Intent intent = new Intent(StickersStoreListFragment.this.getActivity(), (Class<?>) BillingActivity.class);
                    intent.putExtra("product", pck.id);
                    intent.putExtra("store_id", pck.storeID);
                    if (pck.payFromBalance) {
                        intent.putExtra("from_balance", true);
                        intent.putExtra("price_votes", pck.priceVotes);
                    }
                    StickersStoreListFragment.this.startActivityForResult(intent, 101);
                    return;
                }
                Stickers.activateFreePack(pck.id, StickersStoreListFragment.this.getActivity(), new Runnable() { // from class: com.vkontakte.android.fragments.StickersStoreListFragment.1.2
                    @Override // java.lang.Runnable
                    public void run() {
                        if (Stickers.getPackState(pck.id) == 3) {
                            StickersStoreListFragment.this.downloadPack(pck);
                        }
                    }
                });
            }
        };
        this.receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.fragments.StickersStoreListFragment.2
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context arg0, Intent intent) {
                if (Stickers.ACTION_STICKERS_UPDATED.equals(intent.getAction())) {
                    for (StickerPack pck : StickersStoreListFragment.this.data) {
                        pck.state = Stickers.getPackState(pck.id);
                    }
                    StickersStoreListFragment.this.updateList();
                }
                if (Stickers.ACTION_STICKERS_DOWNLOAD_PROGRESS.equals(intent.getAction())) {
                    int id = intent.getIntExtra("id", 0);
                    float progress = intent.getFloatExtra("progress", 0.0f);
                    int i = StickersStoreListFragment.this.isTablet ? 0 : StickersStoreListFragment.this.list.getHeaderViewsCount();
                    Iterator it2 = StickersStoreListFragment.this.data.iterator();
                    while (it2.hasNext()) {
                        if (((StickerPack) it2.next()).id == id && i >= StickersStoreListFragment.this.list.getFirstVisiblePosition() && i <= StickersStoreListFragment.this.list.getLastVisiblePosition()) {
                            View item = StickersStoreListFragment.this.isTablet ? ((MultiColumnListView) StickersStoreListFragment.this.list).getItemView(i) : StickersStoreListFragment.this.list.getChildAt(i - StickersStoreListFragment.this.list.getFirstVisiblePosition());
                            item.findViewById(R.id.sticker_progress).setVisibility(0);
                            item.findViewById(R.id.sticker_button).setVisibility(8);
                            ((ProgressBar) item.findViewById(R.id.sticker_progress)).setProgress(Math.round(100.0f * progress));
                        }
                        i++;
                    }
                }
                if (Stickers.ACTION_STICKERS_RELOAD_STORE.equals(intent.getAction()) && StickersStoreListFragment.this.loaded) {
                    StickersStoreListFragment.this.loadData();
                }
            }
        };
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        setRefreshEnabled(false);
        if (getArguments().getBoolean("_autoload")) {
            loadData();
        }
        IntentFilter filter = new IntentFilter();
        filter.addAction(Stickers.ACTION_STICKERS_UPDATED);
        filter.addAction(Stickers.ACTION_STICKERS_DOWNLOAD_PROGRESS);
        filter.addAction(Stickers.ACTION_STICKERS_RELOAD_STORE);
        VKApplication.context.registerReceiver(this.receiver, filter, "com.vkontakte.android.permission.ACCESS_DATA", null);
        int scrSize = getResources().getConfiguration().screenLayout & 15;
        this.isTablet = scrSize >= 3;
    }

    @Override // com.vkontakte.android.fragments.ContainerFragment, android.app.DialogFragment, android.app.Fragment
    public void onDetach() {
        try {
            VKApplication.context.unregisterReceiver(this.receiver);
        } catch (Exception e) {
        }
        super.onDetach();
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int offset, int count) {
        this.currentRequest = new StoreGetInventory(getArguments().getString("section")).setCallback(new SimpleCallback<List<StickerPack>>() { // from class: com.vkontakte.android.fragments.StickersStoreListFragment.3
            @Override // com.vkontakte.android.api.Callback
            public void success(List<StickerPack> result) {
                boolean changedState = false;
                for (StickerPack pck : result) {
                    int state = Stickers.getPackState(pck.id);
                    Log.i("vk", "local " + state + ", api " + pck.state);
                    if (state != 4 && state != pck.state) {
                        if (pck.state == 3) {
                            StickersStoreListFragment.this.getActivity().getSharedPreferences("stickers", 0).edit().putBoolean("owned" + pck.id, true).putBoolean("confirmed" + pck.id, true).putString("content" + pck.id, pck.downloadLink).putString("base_url" + pck.id, pck.baseURL).putString("s_base_url" + pck.id, pck.stickersBaseURL).putString("ordering" + pck.id, TextUtils.join(",", pck.ids)).commit();
                            changedState = true;
                        } else {
                            pck.state = state;
                        }
                    } else {
                        pck.state = state;
                    }
                }
                if (changedState) {
                    Stickers.broadcastUpdate();
                }
                StickersStoreListFragment.this.getPrices(result);
                if (Stickers.getNumNewStockItems() > 0) {
                    StickersStoreListFragment.this.getActivity().getSharedPreferences("stickers", 0).edit().putInt("num_new", 0).commit();
                    Stickers.broadcastUpdate();
                }
            }
        }).exec(getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getPrices(List<StickerPack> packs) {
        HashSet<String> items = new HashSet<>();
        for (StickerPack pack : packs) {
            if (pack.storeID != null && pack.storeID.length() > 0 && !pack.payFromBalance) {
                items.add(pack.storeID);
            }
        }
        Log.i("vk", "Get prices for " + items);
        if (items.size() == 0) {
            onDataLoaded(packs, false);
            return;
        }
        ServiceConnection serviceConn = new AnonymousClass4(items, packs);
        Intent intent = new Intent("com.android.vending.billing.InAppBillingService.BIND");
        List<ResolveInfo> info = getActivity().getPackageManager().queryIntentServices(intent, 0);
        if (info.size() > 0) {
            intent.setComponent(new ComponentName(info.get(0).serviceInfo.packageName, info.get(0).serviceInfo.name));
            getActivity().bindService(intent, serviceConn, 1);
        }
    }

    /* JADX INFO: renamed from: com.vkontakte.android.fragments.StickersStoreListFragment$4, reason: invalid class name */
    class AnonymousClass4 implements ServiceConnection {
        final /* synthetic */ HashSet val$items;
        final /* synthetic */ List val$packs;

        AnonymousClass4(HashSet hashSet, List list) {
            this.val$items = hashSet;
            this.val$packs = list;
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName name) {
        }

        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName name, IBinder binder) {
            final IInAppBillingService service = IInAppBillingService.Stub.asInterface(binder);
            final ServiceConnection currentConnection = this;
            APIController.runInBg(new Runnable() { // from class: com.vkontakte.android.fragments.StickersStoreListFragment.4.1
                @Override // java.lang.Runnable
                public void run() {
                    Bundle bundle = new Bundle();
                    ArrayList<ArrayList<String>> skuList = new ArrayList<>();
                    skuList.add(new ArrayList<>());
                    for (Object itemObj : AnonymousClass4.this.val$items) {
                        String item = (String) itemObj;
                        if (skuList.get(skuList.size() - 1).size() >= 20) {
                            skuList.add(new ArrayList<>());
                        }
                        skuList.get(skuList.size() - 1).add(item);
                    }
                    Log.d("vk", "Getting prices for " + skuList);
                    try {
                        HashMap<String, String> prices = new HashMap<>();
                        for (ArrayList<String> batch : skuList) {
                            bundle.putStringArrayList("ITEM_ID_LIST", batch);
                            Bundle details = service.getSkuDetails(3, StickersStoreListFragment.this.getActivity().getPackageName(), "inapp", bundle);
                            int response = details.getInt("RESPONSE_CODE");
                            if (response != 6) {
                                ArrayList<String> responseList = details.containsKey("DETAILS_LIST") ? details.getStringArrayList("DETAILS_LIST") : new ArrayList<>();
                                for (String thisResponse : responseList) {
                                    JSONObject object = new JSONObject(thisResponse);
                                    String sku = object.getString("productId");
                                    String price = object.getString("price");
                                    prices.put(sku, price);
                                }
                            } else {
                                throw new Exception("error getting prices, response=" + response);
                            }
                        }
                        for (Object packObj : AnonymousClass4.this.val$packs) {
                            StickerPack pack = (StickerPack) packObj;
                            if (!pack.payFromBalance && pack.storeID != null && pack.storeID.length() > 0) {
                                pack.price = prices.get(pack.storeID);
                            }
                        }
                        for (Object pack2Obj : AnonymousClass4.this.val$packs) {
                            StickerPack pack2 = (StickerPack) pack2Obj;
                            if (!pack2.payFromBalance && pack2.storeID != null && pack2.storeID.length() > 0 && pack2.price == null && (Stickers.getPackState(pack2.id) == 0 || Stickers.getPackState(pack2.id) == 6)) {
                                Log.w("vk", "Didn't get price for " + pack2.title + ", id=" + pack2.id + ", store_id=" + pack2.storeID);
                                pack2.state = 7;
                                pack2.storeID = null;
                            }
                        }
                        StickersStoreListFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.StickersStoreListFragment.4.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                StickersStoreListFragment.this.onDataLoaded(AnonymousClass4.this.val$packs, false);
                            }
                        });
                    } catch (Exception x) {
                        Log.w("vk", x);
                        if (StickersStoreListFragment.this.getActivity() != null) {
                            StickersStoreListFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.StickersStoreListFragment.4.1.2
                                @Override // java.lang.Runnable
                                public void run() {
                                    StickersStoreListFragment.this.onError(-2, x.getMessage());
                                }
                            });
                        } else {
                            return;
                        }
                    }
                    try {
                        StickersStoreListFragment.this.getActivity().unbindService(currentConnection);
                    } catch (Exception e) {
                    }
                }
            });
        }
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListAdapter getAdapter() {
        if (this.adapter == null) {
            this.adapter = new StoreAdapter();
        }
        return this.adapter;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListImageLoaderAdapter getImageLoaderAdapter() {
        return new StickerThumbsAdapter();
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        if (!this.isTablet) {
            position -= this.list.getHeaderViewsCount();
        }
        StickerPack pack = (StickerPack) this.data.get(position);
        Stickers.openPackDetails(pack, getActivity(), pack.storeID != null && pack.price == null);
    }

    public void setOnHeaderScrollListener(ScrollListener l) {
        this.scrollListener = l;
    }

    public int getHeaderScrollOffset() {
        if (this.headerView == null) {
            return 0;
        }
        if (this.list.getFirstVisiblePosition() > 0) {
            return -9999;
        }
        return this.headerView.getTop();
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment, android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = super.onCreateView(inflater, container, savedInstanceState);
        this.list.setDividerHeight(0);
        this.list.setSelector(new ColorDrawable(0));
        this.headerView = new View(getActivity());
        this.headerView.setLayoutParams(new AbsListView.LayoutParams(-1, this.topPadding));
        this.list.addHeaderView(this.headerView, null, false);
        if (this.isTablet) {
            this.list.setSelector(R.drawable.highlight_post);
        }
        this.imgLoader.setOnScrollListener(new AbsListView.OnScrollListener() { // from class: com.vkontakte.android.fragments.StickersStoreListFragment.5
            @Override // android.widget.AbsListView.OnScrollListener
            public void onScrollStateChanged(AbsListView absListView, int i) {
            }

            @Override // android.widget.AbsListView.OnScrollListener
            public void onScroll(AbsListView absListView, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
                int top;
                Log.i("vk", "scroll " + firstVisibleItem);
                if (StickersStoreListFragment.this.scrollListener != null) {
                    ScrollListener scrollListener = StickersStoreListFragment.this.scrollListener;
                    StickersStoreListFragment stickersStoreListFragment = StickersStoreListFragment.this;
                    if (firstVisibleItem == 0) {
                        top = StickersStoreListFragment.this.headerView.getTop();
                    } else {
                        top = -9999;
                    }
                    scrollListener.onHeaderScroll(stickersStoreListFragment, top);
                }
            }
        });
        view.setBackgroundColor(0);
        return view;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void downloadPack(StickerPack pck) {
        Intent intent = new Intent(getActivity(), (Class<?>) StickerDownloaderService.class);
        intent.putExtra("id", pck.id);
        intent.putExtra("url", getActivity().getSharedPreferences("stickers", 0).getString("content" + pck.id, ""));
        intent.putExtra("title", pck.title);
        getActivity().startService(intent);
    }

    public void setTopPadding(int pad) {
        this.topPadding = pad;
        if (this.headerView != null) {
            this.headerView.setLayoutParams(new AbsListView.LayoutParams(-1, pad));
        }
    }

    @Override // android.app.Fragment
    public void onActivityResult(int reqCode, int resCode, Intent data) {
        super.onActivityResult(reqCode, resCode, data);
        if (reqCode == 101 && resCode == -1) {
            if (data != null) {
                int id = data.getIntExtra("product", 0);
                Iterator it2 = this.data.iterator();
                while (true) {
                    if (!it2.hasNext()) {
                        break;
                    }
                    StickerPack pck = (StickerPack) it2.next();
                    if (pck.id == id) {
                        pck.state = Stickers.getPackState(id);
                        if (pck.state == 3) {
                            downloadPack(pck);
                        }
                        updateList();
                    }
                }
                Stickers.broadcastUpdate();
                if (data.hasExtra(LongPollService.EXTRA_MESSAGE) && data.getStringExtra(LongPollService.EXTRA_MESSAGE) != null && data.getStringExtra(LongPollService.EXTRA_MESSAGE).length() > 0) {
                    new VKAlertDialog.Builder(getActivity()).setTitle(R.string.error).setMessage(data.getStringExtra(LongPollService.EXTRA_MESSAGE)).setPositiveButton(R.string.ok, (DialogInterface.OnClickListener) null).show();
                }
            } else {
                return;
            }
        }
        if (reqCode == 102) {
            for (StickerPack pck2 : this.data) {
                pck2.state = Stickers.getPackState(pck2.id);
            }
            updateList();
        }
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListView createListView() {
        if (!this.isTablet) {
            return super.createListView();
        }
        MultiColumnListView l = new MultiColumnListView(getActivity());
        l.setColumnCount(2);
        return l;
    }

    private class StoreAdapter extends BaseAdapter {
        private StoreAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return StickersStoreListFragment.this.data.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int position) {
            return null;
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return 0L;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View view, ViewGroup parent) {
            String thumb;
            if (view == null || view.findViewById(R.id.sticker_title) == null) {
                view = View.inflate(StickersStoreListFragment.this.getActivity(), R.layout.store_item, null);
                view.findViewById(R.id.sticker_button).setOnClickListener(StickersStoreListFragment.this.btnClickListener);
                view.findViewById(R.id.sticker_error).setOnClickListener(StickersStoreListFragment.this.btnClickListener);
                CircularProgressDrawable pd = new CircularProgressDrawable(false);
                pd.setColors(-986896, -4210753);
                pd.setThickness(2);
                pd.setPad(false);
                pd.setDimBackground(false);
                ((ProgressBar) view.findViewById(R.id.sticker_progress)).setProgressDrawable(pd);
            }
            StickerPack pack = (StickerPack) StickersStoreListFragment.this.data.get(position);
            ((TextView) view.findViewById(R.id.sticker_title)).setText(pack.title);
            if (pack.isNew) {
                Drawable d = StickersStoreListFragment.this.getResources().getDrawable(R.drawable.ic_stickers_list_new);
                d.setBounds(0, 0, Global.scale(7.0f), Global.scale(7.0f));
                ((TextView) view.findViewById(R.id.sticker_title)).setCompoundDrawables(d, null, null, null);
                ((TextView) view.findViewById(R.id.sticker_title)).setCompoundDrawablePadding(Global.scale(8.0f));
            } else {
                ((TextView) view.findViewById(R.id.sticker_title)).setCompoundDrawables(null, null, null, null);
            }
            ((TextView) view.findViewById(R.id.sticker_subtitle)).setText(pack.author);
            if (StickerDownloaderService.currentInstance != null && (StickerDownloaderService.currentInstance.getCurrentPackId() == pack.id || StickerDownloaderService.currentInstance.isInQueue(pack.id))) {
                view.findViewById(R.id.sticker_button).setVisibility(8);
                view.findViewById(R.id.sticker_ok).setVisibility(8);
                view.findViewById(R.id.sticker_progress).setVisibility(0);
                view.findViewById(R.id.sticker_error).setVisibility(8);
                if (StickerDownloaderService.currentInstance.isInQueue(pack.id)) {
                    ((ProgressBar) view.findViewById(R.id.sticker_progress)).setProgress(0);
                } else {
                    ((ProgressBar) view.findViewById(R.id.sticker_progress)).setProgress(Math.round(StickerDownloaderService.currentInstance.getCurrentProgress() * 100.0f));
                }
            } else if (pack.state == 4) {
                view.findViewById(R.id.sticker_button).setVisibility(8);
                view.findViewById(R.id.sticker_progress).setVisibility(8);
                view.findViewById(R.id.sticker_ok).setVisibility(0);
                view.findViewById(R.id.sticker_error).setVisibility(8);
            } else if (pack.state == 3 || pack.state == 5) {
                ((TextView) view.findViewById(R.id.sticker_button)).setText(R.string.download);
                view.findViewById(R.id.sticker_ok).setVisibility(8);
                view.findViewById(R.id.sticker_progress).setVisibility(8);
                view.findViewById(R.id.sticker_button).setVisibility(0);
                view.findViewById(R.id.sticker_error).setVisibility(8);
            } else if (pack.state != 0 && pack.state != 7) {
                view.findViewById(R.id.sticker_ok).setVisibility(8);
                view.findViewById(R.id.sticker_progress).setVisibility(8);
                view.findViewById(R.id.sticker_button).setVisibility(8);
                view.findViewById(R.id.sticker_error).setVisibility(0);
            } else {
                ((TextView) view.findViewById(R.id.sticker_button)).setText(pack.price != null ? pack.price : StickersStoreListFragment.this.getString(R.string.price_free));
                view.findViewById(R.id.sticker_ok).setVisibility(8);
                view.findViewById(R.id.sticker_progress).setVisibility(8);
                view.findViewById(R.id.sticker_button).setVisibility(0);
                view.findViewById(R.id.sticker_error).setVisibility(8);
                if (pack.state == 7) {
                    ((TextView) view.findViewById(R.id.sticker_button)).setText(R.string.unavailable);
                    view.findViewById(R.id.sticker_button).setEnabled(false);
                    view.findViewById(R.id.sticker_button).getBackground().setAlpha(128);
                } else {
                    view.findViewById(R.id.sticker_button).setEnabled(true);
                    view.findViewById(R.id.sticker_button).getBackground().setAlpha(MotionEventCompat.ACTION_MASK);
                }
            }
            view.findViewById(R.id.sticker_button).setTag(Integer.valueOf(position));
            view.findViewById(R.id.sticker_error).setTag(Integer.valueOf(position));
            if (StickersStoreListFragment.this.isTablet) {
                thumb = pack.tabletPreviews[Global.displayDensity > 1.0f ? (char) 1 : (char) 0];
            } else {
                thumb = pack.thumb;
            }
            if (StickersStoreListFragment.this.imgLoader.isAlreadyLoaded(thumb)) {
                ((ImageView) view.findViewById(R.id.sticker_thumb)).setImageBitmap(StickersStoreListFragment.this.imgLoader.get(thumb));
            } else {
                ((ImageView) view.findViewById(R.id.sticker_thumb)).setImageDrawable(new ColorDrawable(0));
            }
            if (StickersStoreListFragment.this.isTablet || getCount() == 1) {
                view.setBackgroundResource(R.drawable.bg_post);
            } else if (position == 0) {
                view.setBackgroundResource(R.drawable.bg_post_comments_top);
            } else if (position == StickersStoreListFragment.this.data.size() - 1) {
                view.setBackgroundResource(R.drawable.bg_post_comments_btm);
            } else {
                view.setBackgroundResource(R.drawable.bg_post_comments_mid);
            }
            return view;
        }
    }

    private class StickerThumbsAdapter implements ListImageLoaderAdapter {
        private StickerThumbsAdapter() {
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return StickersStoreListFragment.this.adapter.getCount() + StickersStoreListFragment.this.list.getHeaderViewsCount();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            return item < StickersStoreListFragment.this.list.getHeaderViewsCount() ? 0 : 1;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            int item2 = item - StickersStoreListFragment.this.list.getHeaderViewsCount();
            if (item2 < 0) {
                return null;
            }
            if (StickersStoreListFragment.this.isTablet) {
                return ((StickerPack) StickersStoreListFragment.this.data.get(item2)).tabletPreviews[Global.displayDensity > 1.0f ? (char) 1 : (char) 0];
            }
            return ((StickerPack) StickersStoreListFragment.this.data.get(item2)).thumb;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            View vv;
            if (StickersStoreListFragment.this.getActivity() != null && item >= StickersStoreListFragment.this.list.getFirstVisiblePosition() && item <= StickersStoreListFragment.this.list.getLastVisiblePosition()) {
                View v = StickersStoreListFragment.this.isTablet ? ((MultiColumnListView) StickersStoreListFragment.this.list).getItemView(item - StickersStoreListFragment.this.list.getHeaderViewsCount()) : StickersStoreListFragment.this.list.getChildAt(item - StickersStoreListFragment.this.list.getFirstVisiblePosition());
                if (v != null && (vv = v.findViewById(R.id.sticker_thumb)) != null) {
                    ((ImageView) vv).setImageBitmap(bitmap);
                }
            }
        }
    }
}

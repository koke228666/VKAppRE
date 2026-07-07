package com.vkontakte.android;

import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.store.StoreGetPurchases;
import com.vkontakte.android.api.store.StoreReorderProducts;
import com.vkontakte.android.api.store.StoreSetActive;
import com.vkontakte.android.data.StickerPack;
import com.vkontakte.android.data.Stickers;
import com.vkontakte.android.ui.EmptyView;
import com.vkontakte.android.ui.ErrorView;
import com.vkontakte.android.ui.MultiSectionAdapter;
import com.vkontakte.android.ui.ReorderableListView;
import com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class StickerManagerActivity extends VKActivity {
    private StickerAdapter adapter;
    private FrameLayout content;
    private APIRequest currentReq;
    private ErrorView error;
    private ListImageLoaderWrapper imgLoader;
    private ListView list;
    private FrameLayout listWrap;
    private ProgressBar progress;
    private APIRequest reorderReq;
    private ArrayList<StickerPack> active = new ArrayList<>();
    private ArrayList<StickerPack> inactive = new ArrayList<>();
    private int draggingItem = -1;
    private int dragPrevPos = -1;
    private View.OnClickListener activationClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.StickerManagerActivity.1
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            final StickerPack pack = (StickerPack) v.getTag();
            boolean activate = !StickerManagerActivity.this.active.contains(pack);
            if (activate) {
                StickerManagerActivity.this.setActiveState(pack, true);
            } else {
                new VKAlertDialog.Builder(StickerManagerActivity.this).setTitle(R.string.confirm).setMessage(R.string.stickers_deactivate_confirm).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.StickerManagerActivity.1.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int which) {
                        StickerManagerActivity.this.setActiveState(pack, false);
                    }
                }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
            }
        }
    };

    @Override // com.vkontakte.android.VKActivity, android.app.Activity
    public void onCreate(Bundle b) {
        if (Global.isTablet) {
            requestWindowFeature(8);
            getWindow().setFlags(2, 2);
            WindowManager.LayoutParams params = getWindow().getAttributes();
            params.width = Global.scale(600.0f);
            params.height = Global.scale(600.0f);
            params.alpha = 1.0f;
            params.dimAmount = 0.5f;
            params.softInputMode = 32;
            params.gravity = 17;
            getWindow().setAttributes(params);
            getWindow().setSoftInputMode(32);
        } else {
            getWindow().setBackgroundDrawableResource(R.drawable.transparent);
        }
        super.onCreate(b);
        this.content = new FrameLayout(this);
        this.content.setBackgroundColor(-1);
        this.listWrap = new FrameLayout(this);
        this.content.addView(this.listWrap);
        this.list = new ReorderableListView(this);
        ((ReorderableListView) this.list).setDragListener(new ReorderableListView.DragListener() { // from class: com.vkontakte.android.StickerManagerActivity.2
            @Override // com.vkontakte.android.ui.ReorderableListView.DragListener
            public void onDragStart(long id) {
                for (int i = 0; i < StickerManagerActivity.this.active.size(); i++) {
                    if (((StickerPack) StickerManagerActivity.this.active.get(i)).id == id) {
                        StickerManagerActivity.this.dragPrevPos = i;
                        return;
                    }
                }
            }

            @Override // com.vkontakte.android.ui.ReorderableListView.DragListener
            public void onDragDrop(long id) {
                int pos = -1;
                int i = 0;
                while (true) {
                    if (i >= StickerManagerActivity.this.active.size()) {
                        break;
                    }
                    if (((StickerPack) StickerManagerActivity.this.active.get(i)).id != id) {
                        i++;
                    } else {
                        pos = i;
                        break;
                    }
                }
                if (pos != -1) {
                    if (pos == 0) {
                        StickerManagerActivity.this.sendReorder((int) id, ((StickerPack) StickerManagerActivity.this.active.get(1)).id, -1);
                    } else {
                        StickerManagerActivity.this.sendReorder((int) id, -1, ((StickerPack) StickerManagerActivity.this.active.get(pos - 1)).id);
                    }
                }
            }
        });
        ListView listView = this.list;
        StickerAdapter stickerAdapter = new StickerAdapter();
        this.adapter = stickerAdapter;
        listView.setAdapter((ListAdapter) stickerAdapter);
        this.list.setPadding(getResources().getDimensionPixelOffset(R.dimen.list_side_padding), 0, getResources().getDimensionPixelOffset(R.dimen.list_side_padding), 0);
        this.list.setScrollBarStyle(33554432);
        this.list.setSelector(getResources().getDrawable(R.drawable.highlight));
        this.listWrap.addView(this.list);
        EmptyView empty = EmptyView.create(this);
        this.list.setEmptyView(empty);
        this.listWrap.addView(empty);
        this.listWrap.setVisibility(8);
        this.progress = new ProgressBar(this);
        this.content.addView(this.progress, new FrameLayout.LayoutParams(Global.scale(40.0f), Global.scale(40.0f), 17));
        this.error = (ErrorView) View.inflate(this, R.layout.error, null);
        this.error.setVisibility(8);
        this.content.addView(this.error);
        this.error.setOnRetryListener(new View.OnClickListener() { // from class: com.vkontakte.android.StickerManagerActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                ViewUtils.setVisibilityAnimated(StickerManagerActivity.this.error, 8);
                ViewUtils.setVisibilityAnimated(StickerManagerActivity.this.progress, 0);
                StickerManagerActivity.this.loadData();
            }
        });
        this.imgLoader = new ListImageLoaderWrapper(new StickerThumbAdapter(), this.list, (ListImageLoaderWrapper.Listener) null);
        setContentView(this.content);
        loadData();
    }

    @Override // android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        if (this.currentReq != null) {
            this.currentReq.cancel();
            this.currentReq = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setActiveState(final StickerPack pack, final boolean activate) {
        new StoreSetActive(pack.id, activate).setCallback(new ResultlessCallback(this) { // from class: com.vkontakte.android.StickerManagerActivity.4
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                if (activate) {
                    StickerManagerActivity.this.inactive.remove(pack);
                    StickerManagerActivity.this.active.add(pack);
                    ArrayList<Integer> builtIn = new ArrayList<>();
                    try {
                        String[] assets = VKApplication.context.getAssets().list("stickers");
                        for (String file : assets) {
                            try {
                                builtIn.add(Integer.valueOf(Integer.parseInt(file.split("\\.")[0])));
                            } catch (NumberFormatException e) {
                            }
                        }
                    } catch (Exception x) {
                        Log.w("vk", x);
                    }
                    if (builtIn.contains(Integer.valueOf(pack.id))) {
                        Intent intent = new Intent(StickerManagerActivity.this, (Class<?>) StickerDownloaderService.class);
                        intent.putExtra("id", pack.id);
                        intent.putExtra("url", StickerManagerActivity.this.getSharedPreferences("stickers", 0).getString("content" + pack.id, ""));
                        intent.putExtra("title", pack.title);
                        intent.putExtra("silent", true);
                        StickerManagerActivity.this.startService(intent);
                    }
                } else {
                    Stickers.deleteDownloadedPack(pack.id);
                    StickerManagerActivity.this.active.remove(pack);
                    StickerManagerActivity.this.inactive.add(0, pack);
                }
                StickerManagerActivity.this.updateList();
                StickerManagerActivity.this.applyChanges();
            }
        }).wrapProgress(this).exec(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateList() {
        this.adapter.notifyDataSetChanged();
        this.imgLoader.updateImages();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadData() {
        this.currentReq = new StoreGetPurchases().setCallback(new Callback<List<StickerPack>>() { // from class: com.vkontakte.android.StickerManagerActivity.5
            @Override // com.vkontakte.android.api.Callback
            public void success(List<StickerPack> packs) {
                StickerManagerActivity.this.currentReq = null;
                Stickers.doUpdateInfo(packs);
                for (StickerPack pack : packs) {
                    if (pack.state == 4 || pack.state == 3) {
                        StickerManagerActivity.this.active.add(pack);
                    } else if (pack.state == 5) {
                        StickerManagerActivity.this.inactive.add(pack);
                    }
                }
                StickerManagerActivity.this.updateList();
                ViewUtils.setVisibilityAnimated(StickerManagerActivity.this.listWrap, 0);
                ViewUtils.setVisibilityAnimated(StickerManagerActivity.this.progress, 8);
            }

            @Override // com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse err) {
                StickerManagerActivity.this.currentReq = null;
                StickerManagerActivity.this.error.setErrorInfo(err);
                ViewUtils.setVisibilityAnimated(StickerManagerActivity.this.error, 0);
                ViewUtils.setVisibilityAnimated(StickerManagerActivity.this.progress, 8);
            }
        }).exec(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendReorder(final int item, int before, int after) {
        this.reorderReq = new StoreReorderProducts(item, before, after).setCallback(new ResultlessCallback(this) { // from class: com.vkontakte.android.StickerManagerActivity.6
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                StickerManagerActivity.this.reorderReq = null;
                StickerManagerActivity.this.applyChanges();
            }

            @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse err) {
                StickerManagerActivity.this.reorderReq = null;
                super.fail(err);
                StickerManagerActivity.this.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.StickerManagerActivity.6.1
                    @Override // java.lang.Runnable
                    public void run() {
                        int pos = -1;
                        int i = 0;
                        while (true) {
                            if (i >= StickerManagerActivity.this.active.size()) {
                                break;
                            }
                            if (((StickerPack) StickerManagerActivity.this.active.get(i)).id != item) {
                                i++;
                            } else {
                                pos = i;
                                break;
                            }
                        }
                        if (pos != -1) {
                            StickerPack pack = (StickerPack) StickerManagerActivity.this.active.remove(pos);
                            StickerManagerActivity.this.active.add(StickerManagerActivity.this.dragPrevPos, pack);
                            StickerManagerActivity.this.updateList();
                        }
                    }
                });
            }
        }).exec();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyChanges() {
        ArrayList<Integer> order = new ArrayList<>();
        for (StickerPack pack : this.active) {
            order.add(Integer.valueOf(pack.id));
        }
        getSharedPreferences("stickers", 0).edit().putString("order", TextUtils.join(",", order)).commit();
        Stickers.broadcastUpdate();
    }

    private class StickerAdapter extends MultiSectionAdapter implements ReorderableListView.Swappable, ReorderableListView.DraggableChecker {
        private StickerAdapter() {
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public View getView(int section, int item, View convertView) {
            View view = convertView;
            if (view == null) {
                view = View.inflate(StickerManagerActivity.this, R.layout.news_banlist_item, null);
                view.findViewById(R.id.flist_item_btn).setOnClickListener(StickerManagerActivity.this.activationClickListener);
            }
            ((ImageView) view.findViewById(R.id.flist_item_btn)).setImageResource(section == 0 ? R.drawable.ic_list_remove : R.drawable.ic_list_add);
            StickerPack pack = (StickerPack) (section == 0 ? StickerManagerActivity.this.active : StickerManagerActivity.this.inactive).get(item);
            view.findViewById(R.id.flist_item_btn).setTag(pack);
            ((TextView) view.findViewById(R.id.flist_item_text)).setText(pack.title);
            if (StickerManagerActivity.this.imgLoader.isAlreadyLoaded(pack.thumb)) {
                ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageBitmap(StickerManagerActivity.this.imgLoader.get(pack.thumb));
            } else {
                ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageResource(R.drawable.sticker_placeholder);
            }
            return view;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public String getSectionTitle(int section) {
            switch (section) {
                case 0:
                    return StickerManagerActivity.this.getString(R.string.stickers_active);
                case 1:
                    return StickerManagerActivity.this.getString(R.string.stickers_inactive);
                default:
                    return null;
            }
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getSectionCount() {
            return 2;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getItemCount(int section) {
            switch (section) {
                case 0:
                    return StickerManagerActivity.this.active.size();
                case 1:
                    return StickerManagerActivity.this.inactive.size();
                default:
                    return 0;
            }
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public long getItemId(int section, int item) {
            StickerPack pack = (StickerPack) (section == 0 ? StickerManagerActivity.this.active : StickerManagerActivity.this.inactive).get(item);
            return pack.id;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public boolean isSectionHeaderVisible(int section) {
            switch (section) {
                case 0:
                    if (StickerManagerActivity.this.active.size() <= 0) {
                    }
                    break;
                case 1:
                    if (StickerManagerActivity.this.inactive.size() <= 0) {
                    }
                    break;
            }
            return true;
        }

        @Override // com.vkontakte.android.ui.ReorderableListView.Swappable
        public void swapItems(int first, int second) {
            int first2 = resolveIndex(first)[1];
            int second2 = resolveIndex(second)[1];
            StickerPack tmp = (StickerPack) StickerManagerActivity.this.active.get(first2);
            StickerManagerActivity.this.active.set(first2, StickerManagerActivity.this.active.get(second2));
            StickerManagerActivity.this.active.set(second2, tmp);
        }

        @Override // com.vkontakte.android.ui.ReorderableListView.DraggableChecker
        public boolean canDragItem(int position) {
            int[] p = resolveIndex(position);
            return p[1] != -1 && p[0] == 0;
        }

        @Override // com.vkontakte.android.ui.ReorderableListView.DraggableChecker
        public boolean canDragToPosition(int position) {
            if (position == 0) {
                return false;
            }
            int[] p = resolveIndex(position);
            return p[0] == 0;
        }
    }

    private class StickerThumbAdapter extends MultiSectionImageLoaderAdapter {
        private StickerThumbAdapter() {
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getSectionCount() {
            return StickerManagerActivity.this.adapter.getSectionCount();
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getItemCount(int section) {
            return StickerManagerActivity.this.adapter.getItemCount(section);
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public boolean isSectionHeaderVisible(int section) {
            return StickerManagerActivity.this.adapter.isSectionHeaderVisible(section);
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getImageCountForItem(int section, int item) {
            return 1;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public String getImageURL(int section, int item, int image) {
            return ((StickerPack) (section == 0 ? StickerManagerActivity.this.active : StickerManagerActivity.this.inactive).get(item)).thumb;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter, com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            View v;
            View vv;
            int item2 = item + StickerManagerActivity.this.list.getHeaderViewsCount();
            if (item2 >= StickerManagerActivity.this.list.getFirstVisiblePosition() && item2 <= StickerManagerActivity.this.list.getLastVisiblePosition() && (v = StickerManagerActivity.this.list.getChildAt(item2 - StickerManagerActivity.this.list.getFirstVisiblePosition())) != null && (vv = v.findViewById(R.id.flist_item_photo)) != null) {
                ((ImageView) vv).setImageBitmap(bitmap);
            }
        }
    }
}

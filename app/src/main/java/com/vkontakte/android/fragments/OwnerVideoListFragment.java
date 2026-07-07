package com.vkontakte.android.fragments;

import android.app.Activity;
import android.content.Intent;
import android.os.Parcelable;
import android.view.View;
import android.widget.AdapterView;
import com.vkontakte.android.Global;
import com.vkontakte.android.SendActivity;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.VideoFile;
import com.vkontakte.android.api.video.VideoGet;
import com.vkontakte.android.fragments.GiftCategoryFragment;

/* JADX INFO: loaded from: classes.dex */
public class OwnerVideoListFragment extends AbsVideoListFragment {
    private static final int COMMENTS_RESULT = 236;
    private int currentAlbum = 0;
    private int offset = 0;
    private TabsInfoListener tabsListener;
    private int uid;

    public interface TabsInfoListener {
        void onTabsInfoLoaded(boolean z, boolean z2, boolean z3);
    }

    @Override // com.vkontakte.android.fragments.AbsVideoListFragment, com.vkontakte.android.fragments.BaseListFragment, android.app.Fragment
    public void onAttach(Activity act) {
        this.uid = Global.uid;
        if (getArguments() != null && getArguments().containsKey(GiftCategoryFragment.Extra.User)) {
            this.uid = getArguments().getInt(GiftCategoryFragment.Extra.User);
        }
        this.selectMode = getArguments() != null && getArguments().getBoolean("select");
        if (getArguments() != null) {
            this.currentAlbum = getArguments().getInt("album_id", 0);
        }
        super.onAttach(act);
        if (getArguments() != null && getArguments().containsKey("title")) {
            setTitle(getArguments().getString("title"));
        }
        if (getArguments() == null || !getArguments().getBoolean("_no_autoload")) {
            loadData();
        }
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(final int offset, final int count) {
        boolean needTabs = false;
        if (offset == 0) {
            this.offset = 0;
        }
        if (this.currentAlbum == -2 && offset == 0) {
            needTabs = true;
        }
        final boolean z = needTabs;
        this.currentRequest = new VideoGet(this.uid, this.offset, count, this.currentAlbum, needTabs).setCallback(new SimpleCallback<VideoGet.Result>(this) { // from class: com.vkontakte.android.fragments.OwnerVideoListFragment.1
            @Override // com.vkontakte.android.api.Callback
            public void success(VideoGet.Result result) {
                OwnerVideoListFragment.this.onDataLoaded(result.list, result.list.size() > 0 && (OwnerVideoListFragment.this.data.size() + result.list.size()) + OwnerVideoListFragment.this.preloadedData.size() < result.list.total());
                OwnerVideoListFragment.this.offset += count;
                if (offset == 0) {
                    OwnerVideoListFragment.this.list.setSelectionFromTop(0, 0);
                }
                if (z && OwnerVideoListFragment.this.tabsListener != null) {
                    OwnerVideoListFragment.this.tabsListener.onTabsInfoLoaded(result.userVideosCount > 0, result.albumsCount > 0, result.uploadedCount > 0);
                }
            }
        }).exec(getActivity());
    }

    @Override // android.app.Fragment
    public void onActivityResult(int reqCode, int resCode, Intent data) {
        if (reqCode == COMMENTS_RESULT) {
            if (resCode == 2) {
                int oid = data.getIntExtra("oid", 0);
                int vid = data.getIntExtra("pid", 0);
                removeItem(oid, vid);
                return;
            }
            return;
        }
        if (resCode == -1) {
            Intent intent = new Intent(getActivity(), (Class<?>) SendActivity.class);
            intent.putExtra("android.intent.extra.STREAM", data.getData());
            intent.setType("video/mp4");
            intent.putExtra("owner_id", this.uid);
            startActivity(intent);
        }
    }

    @Override // com.vkontakte.android.fragments.AbsVideoListFragment
    public void removeItem(int oid, int vid) {
        super.removeItem(oid, vid);
        this.offset--;
    }

    @Override // com.vkontakte.android.fragments.AbsVideoListFragment
    protected String getReferer() {
        return this.uid >= 0 ? "videos_user" : "videos_group";
    }

    @Override // com.vkontakte.android.fragments.AbsVideoListFragment
    protected int getOwnerID() {
        return this.uid;
    }

    @Override // com.vkontakte.android.fragments.AbsVideoListFragment
    protected int getAlbumID() {
        return this.currentAlbum;
    }

    public void setTabsInfoListener(TabsInfoListener l) {
        this.tabsListener = l;
    }

    private void setCurrentAlbum(int album) {
        if (this.currentAlbum != album) {
            cancelLoading();
            this.currentAlbum = album;
            reload();
        }
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> aview, View view, int pos, long id) {
        if (this.selectMode) {
            Intent intent = new Intent();
            intent.putExtra("video", (Parcelable) this.data.get(pos));
            getActivity().setResult(-1, intent);
            getActivity().finish();
            return;
        }
        openVideoComments((VideoFile) this.data.get(pos));
    }
}

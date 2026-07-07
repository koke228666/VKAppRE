package com.vkontakte.android.photopicker.fragment;

import android.app.Activity;
import android.app.Fragment;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.ListAdapter;
import android.widget.TextView;
import com.vkontakte.android.photopicker.R;
import com.vkontakte.android.photopicker.adapter.AlbumPickAdapter;
import com.vkontakte.android.photopicker.controller.MainController;
import com.vkontakte.android.photopicker.events.NotificationCenter;
import com.vkontakte.android.photopicker.events.NotificationListener;
import com.vkontakte.android.photopicker.model.AlbumEntry;
import com.vkontakte.android.photopicker.utils.MediaStoreUtils;
import com.vkontakte.android.photopicker.utils.PhotoPickerUtils;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class AlbumPickerFragment extends Fragment {
    private static final Handler handler = new Handler(Looper.getMainLooper());
    private ClickCallback clickCallback;
    private GridView gridView;
    private TextView noAlbums;

    public interface ClickCallback {
        void onClick(AlbumEntry albumEntry);
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        getActivity();
        View rootView = inflater.inflate(R.layout.fragment_album_pick, container, false);
        this.gridView = (GridView) rootView.findViewById(R.id.gv_albums);
        this.gridView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.vkontakte.android.photopicker.fragment.AlbumPickerFragment.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                AlbumEntry albumEntry = MainController.getInstance().getMediaStoreController().getAlbumEntries().get(position);
                if (AlbumPickerFragment.this.clickCallback != null) {
                    AlbumPickerFragment.this.clickCallback.onClick(albumEntry);
                }
            }
        });
        this.noAlbums = (TextView) rootView.findViewById(R.id.tv_no_albums_message);
        NotificationCenter.getInstance().addListener(7, new NotificationListener() { // from class: com.vkontakte.android.photopicker.fragment.AlbumPickerFragment.2
            @Override // com.vkontakte.android.photopicker.events.NotificationListener
            public void onNotification(int eventType, int eventId, Object[] eventArgs) {
                NotificationCenter.getInstance().removeListener(this);
                AlbumPickerFragment.this.onAlbumsLoaded();
            }
        });
        MediaStoreUtils.loadAlbums();
        return rootView;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onAlbumsLoaded() {
        if (PhotoPickerUtils.isUiThread()) {
            onAlbumsLoadedInternal();
        } else {
            handler.post(new Runnable() { // from class: com.vkontakte.android.photopicker.fragment.AlbumPickerFragment.3
                @Override // java.lang.Runnable
                public void run() {
                    AlbumPickerFragment.this.onAlbumsLoadedInternal();
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onAlbumsLoadedInternal() {
        Activity a = getActivity();
        if (a != null) {
            ArrayList<AlbumEntry> albumEntries = MainController.getInstance().getMediaStoreController().getAlbumEntries();
            if (albumEntries == null || albumEntries.size() == 0) {
                this.gridView.setVisibility(8);
                this.noAlbums.setVisibility(0);
            } else {
                this.gridView.setVisibility(0);
                this.noAlbums.setVisibility(8);
                this.gridView.setAdapter((ListAdapter) new AlbumPickAdapter(a, MainController.getInstance().getMediaStoreController().getAlbumEntries()));
            }
        }
    }

    public void setClickCallback(ClickCallback clickCallback) {
        this.clickCallback = clickCallback;
    }
}

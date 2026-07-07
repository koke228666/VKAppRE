package com.vkontakte.android.photopicker.controller;

import com.vkontakte.android.photopicker.model.AlbumEntry;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class MediaStoreController {
    private ArrayList<AlbumEntry> albumEntries;

    public ArrayList<AlbumEntry> getAlbumEntries() {
        return this.albumEntries;
    }

    public void setAlbumEntries(ArrayList<AlbumEntry> albumEntries) {
        this.albumEntries = albumEntries;
    }

    public AlbumEntry getBucketById(int id) {
        if (this.albumEntries != null) {
            for (AlbumEntry albumEntry : this.albumEntries) {
                if (albumEntry.getId() == id) {
                    return albumEntry;
                }
            }
        }
        return null;
    }

    public AlbumEntry getCameraBucket() {
        if (this.albumEntries != null) {
            for (AlbumEntry albumEntry : this.albumEntries) {
                if (albumEntry.isCameraBucket()) {
                    return albumEntry;
                }
            }
        }
        return null;
    }
}

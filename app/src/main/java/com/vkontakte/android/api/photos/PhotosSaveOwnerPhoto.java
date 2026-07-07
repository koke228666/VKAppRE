package com.vkontakte.android.api.photos;

import com.vkontakte.android.api.APIRequest;

/* JADX INFO: loaded from: classes.dex */
public class PhotosSaveOwnerPhoto extends APIRequest<Void> {
    public PhotosSaveOwnerPhoto(int ownerID, String server, String photosList, String hash) {
        super("photos.saveOwnerPhoto");
        if (ownerID < 0) {
            param("owner_id", ownerID);
        }
        param("server", server).param("photo", photosList).param("hash", hash);
        param("photo_sizes", 1);
    }
}

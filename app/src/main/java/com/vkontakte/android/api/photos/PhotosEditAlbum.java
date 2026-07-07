package com.vkontakte.android.api.photos;

import com.facebook.AppEventsConstants;
import com.google.android.gms.plus.PlusShare;
import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class PhotosEditAlbum extends ResultlessAPIRequest {
    private PhotosEditAlbum(int aid, String title, String descr, int owner_id) {
        super("photos.editAlbum");
        param("album_id", aid);
        param("owner_id", owner_id);
        param("title", title);
        param(PlusShare.KEY_CONTENT_DEEP_LINK_METADATA_DESCRIPTION, descr);
    }

    public PhotosEditAlbum(int aid, String title, String descr, int privacy, int privacyComment, int owner_id) {
        this(aid, title, descr, owner_id);
        if (privacy != 4) {
            param("privacy", String.valueOf(privacy));
        }
        if (privacyComment != 4) {
            param("comment_privacy", String.valueOf(privacyComment));
        }
    }

    public PhotosEditAlbum(int aid, String title, String descr, boolean upload_by_admins_only, boolean comments_disabled, int owner_id) {
        this(aid, title, descr, owner_id);
        param("upload_by_admins_only", upload_by_admins_only ? AppEventsConstants.EVENT_PARAM_VALUE_YES : AppEventsConstants.EVENT_PARAM_VALUE_NO);
        param("comments_disabled", comments_disabled ? AppEventsConstants.EVENT_PARAM_VALUE_YES : AppEventsConstants.EVENT_PARAM_VALUE_NO);
    }
}

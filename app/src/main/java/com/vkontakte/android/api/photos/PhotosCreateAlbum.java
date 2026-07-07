package com.vkontakte.android.api.photos;

import com.facebook.AppEventsConstants;
import com.google.android.gms.plus.PlusShare;
import com.vkontakte.android.Log;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.PhotoAlbum;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class PhotosCreateAlbum extends APIRequest<PhotoAlbum> {
    private PhotosCreateAlbum(String title, String descr, int owner_id) {
        super("photos.createAlbum");
        param("title", title);
        param(PlusShare.KEY_CONTENT_DEEP_LINK_METADATA_DESCRIPTION, descr);
        if (owner_id < 0) {
            param("group_id", Math.abs(owner_id));
        }
    }

    public PhotosCreateAlbum(String title, String descr, int privacy, int privacyComment, int owner_id) {
        this(title, descr, owner_id);
        param("privacy", String.valueOf(privacy));
        param("comment_privacy", String.valueOf(privacyComment));
    }

    public PhotosCreateAlbum(String title, String descr, boolean upload_by_admins_only, boolean comments_disabled, int owner_id) {
        this(title, descr, owner_id);
        param("upload_by_admins_only", upload_by_admins_only ? AppEventsConstants.EVENT_PARAM_VALUE_YES : AppEventsConstants.EVENT_PARAM_VALUE_NO);
        param("comments_disabled", comments_disabled ? AppEventsConstants.EVENT_PARAM_VALUE_YES : AppEventsConstants.EVENT_PARAM_VALUE_NO);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public PhotoAlbum parse(JSONObject o) {
        try {
            return new PhotoAlbum(o.getJSONObject("response"));
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}

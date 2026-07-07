package com.vkontakte.android.api.video;

import com.google.android.gms.plus.PlusShare;
import com.vkontakte.android.Log;
import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class VideoSave extends APIRequest<VideoSave.Result> {

    public static class Result {
        public String access_key;
        public int id;
        public String uploadUrl;
    }

    public VideoSave(int ownerID, String name, String descr, boolean isPrivate) {
        super("video.save");
        if (ownerID < 0) {
            param("group_id", -ownerID);
        }
        if (name != null) {
            param("name", name);
        }
        if (descr != null) {
            param(PlusShare.KEY_CONTENT_DEEP_LINK_METADATA_DESCRIPTION, descr);
        }
        if (isPrivate) {
            param("is_private", 1);
        }
    }

    public VideoSave(int ownerID, int album_id, String name, String descr, boolean isPrivate, String link) {
        this(ownerID, name, descr, isPrivate);
        param("link", link);
        param("album_id", album_id);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject o) {
        try {
            JSONObject r = o.getJSONObject("response");
            Result res = new Result();
            res.uploadUrl = r.getString("upload_url");
            res.id = r.getInt("video_id");
            res.access_key = r.optString("access_key");
            return res;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}

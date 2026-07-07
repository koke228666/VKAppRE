package com.vkontakte.android.api.photos;

import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class PhotosGetInfo extends APIRequest<PhotosGetInfo.Result> {

    public static class Result {
        public boolean canComment;
        public int comments;
        public boolean liked;
        public int likes;
        public int tags;
    }

    public PhotosGetInfo(int oid, int pid, String akey) {
        super("photos.getById");
        param("photos", oid + "_" + pid + ((akey == null || akey.length() <= 0) ? "" : "_" + akey));
        param("extended", 1);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject o) {
        try {
            JSONObject p = o.getJSONArray("response").getJSONObject(0);
            Result r = new Result();
            r.likes = p.getJSONObject("likes").getInt("count");
            r.comments = p.getJSONObject("comments").getInt("count");
            r.tags = p.getJSONObject("tags").getInt("count");
            r.liked = p.getJSONObject("likes").getInt("user_likes") == 1;
            r.canComment = p.optInt("can_comment", 1) == 1;
            return r;
        } catch (Exception e) {
            return null;
        }
    }
}

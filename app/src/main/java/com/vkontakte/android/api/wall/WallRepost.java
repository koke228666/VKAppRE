package com.vkontakte.android.api.wall;

import com.vkontakte.android.LongPollService;
import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class WallRepost extends APIRequest<WallRepost.Result> {

    public static class Result {
        public int likes;
        public int postID;
        public int retweets;
    }

    public WallRepost(String object, int gid, String msg, String accessKey) {
        super("wall.repost");
        param("object", object);
        param(LongPollService.EXTRA_MESSAGE, msg);
        if (gid > 0) {
            param("group_id", gid);
        }
        if (accessKey != null && accessKey.length() > 0) {
            param("access_key", accessKey);
        }
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject o) {
        try {
            JSONObject r = o.getJSONObject("response");
            Result res = new Result();
            res.likes = r.getInt("likes_count");
            res.retweets = r.getInt("reposts_count");
            res.postID = r.optInt("post_id");
            return res;
        } catch (Exception e) {
            return null;
        }
    }
}

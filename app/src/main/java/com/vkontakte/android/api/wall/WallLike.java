package com.vkontakte.android.api.wall;

import com.vkontakte.android.api.APIRequest;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class WallLike extends APIRequest<WallLike.Result> {

    public static class Result {
        public int likes;
        public int postID;
        public int retweets;
    }

    /* JADX WARN: Illegal instructions before constructor call */
    public WallLike(boolean add, int oid, int pid, boolean pub, int type, int parentType, String akey) {
        super(add ? "likes.add" : "likes.delete");
        String str;
        if (type == 0) {
            str = add ? "wall.addLike" : "wall.deleteLike";
        } else {
            str = add ? "likes.add" : "likes.delete";
        }
        if (type == 0) {
            // param("owner_id", oid).param("post_id", pid);
            // openvk requirement
            param("owner_id", oid).param("item_id", pid).param("type", "post");
            if (add && pub) {
                param("need_publish", 1);
            }
        }
        if (type == 1) {
            param("type", "photo").param("owner_id", oid).param("item_id", pid);
            if (akey != null && akey.length() > 0) {
                param("access_key", akey);
            }
        }
        if (type == 2) {
            param("type", "video").param("owner_id", oid).param("item_id", pid);
            if (akey != null && akey.length() > 0) {
                param("access_key", akey);
            }
        }
        if (type == 5) {
            String t = "";
            switch (parentType) {
                case 1:
                    t = "photo_";
                    break;
                case 2:
                    t = "video_";
                    break;
                case 4:
                    t = "topic_";
                    break;
            }
            param("type", t + "comment").param("owner_id", oid).param("item_id", pid);
        }
        if (type == 4) {
            param("type", "topic").param("owner_id", oid).param("item_id", pid);
        }
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject o) {
        try {
            int likes = o.getJSONObject("response").getInt("likes");
            Result res = new Result();
            res.likes = likes;
            res.retweets = o.getJSONObject("response").optInt("reposts", -1);
            res.postID = o.getJSONObject("response").optInt("reposted_post_id", -1);
            return res;
        } catch (Exception e) {
            return null;
        }
    }
}

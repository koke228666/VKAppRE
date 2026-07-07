package com.vkontakte.android.api.video;

import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.APIRequest;
import java.util.ArrayList;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class VideoGetInfo extends APIRequest<VideoGetInfo.Result> {
    private static final String CODE = "return {t:API.video.getTags({video_id:%1$d,owner_id:%2$d}),l:API.likes.getList({type:\"video\",item_id:%1$d,owner_id:%2$d,count:1}).count,il:API.likes.isLiked({type:\"video\",item_id:%1$d,owner_id:%2$d})};";

    public static class Result {
        public boolean isLiked;
        public int myTagID;
        public int numLikes;
        public ArrayList<UserProfile> tags;
    }

    public VideoGetInfo(int oid, int vid) {
        super("execute");
        param("code", String.format(Locale.US, CODE, Integer.valueOf(vid), Integer.valueOf(oid)));
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject o) {
        try {
            JSONArray tags = o.getJSONObject("response").getJSONArray("t");
            int myTagID = -1;
            ArrayList<UserProfile> t = new ArrayList<>();
            for (int i = 0; i < tags.length(); i++) {
                UserProfile p = new UserProfile();
                JSONObject tag = tags.getJSONObject(i);
                p.uid = tag.optInt("user_id");
                p.fullName = tag.getString("tagged_name");
                t.add(p);
                if (p.uid == Global.uid) {
                    myTagID = tag.getInt("tag_id");
                }
            }
            Result r = new Result();
            r.tags = t;
            r.numLikes = o.getJSONObject("response").getInt("l");
            r.isLiked = o.getJSONObject("response").getJSONObject("il").getInt("liked") == 1;
            r.myTagID = myTagID;
            return r;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}

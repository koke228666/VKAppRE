package com.vkontakte.android.api.wall;

import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.NewsComment;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.data.Parser;
import com.vkontakte.android.data.VKList;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class WallGetComments extends APIRequest<WallGetComments.Result> {
    int type;

    public static class Result {
        public boolean canComment;
        public VKList<NewsComment> comments;
        public ArrayList<String> likes;
        public int totalLikes;
    }

    public WallGetComments(int ownerID, int postID, int offset, int count, int type) {
        this(ownerID, postID, offset, count, type, false, null);
    }

    public WallGetComments(int ownerID, int postID, int offset, int count, int type, boolean needLikes, String accessKey) {
        super("execute.getCommentsNew");
        param("owner_id", ownerID);
        param("item_id", postID);
        param("offset", offset);
        param("count", count);
        switch (type) {
            case 1:
                param("type", "photo");
                break;
            case 2:
                param("type", "video");
                break;
            default:
                param("type", "post");
                break;
        }
        if (needLikes) {
            param("need_likes", 1);
        }
        if (accessKey != null) {
            param("access_key", accessKey);
        }
        this.type = type;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject o) {
        try {
            final HashMap<Integer, String> names = new HashMap<>();
            final HashMap<Integer, String> names_dat = new HashMap<>();
            final HashMap<Integer, String> photos = new HashMap<>();
            JSONObject jcc = o.getJSONObject("response").optJSONObject("c");
            JSONArray jprofiles = o.getJSONObject("response").optJSONArray("p1");
            JSONArray uids_dat = o.getJSONObject("response").optJSONArray("p2u");
            JSONArray ndat = o.getJSONObject("response").optJSONArray("p2n");
            ArrayList<String> likes = new ArrayList<>();
            if (o.getJSONObject("response").has("likes")) {
                JSONArray lp = o.getJSONObject("response").getJSONArray("likes");
                String myPhoto = o.getJSONObject("response").getString("my_photo");
                for (int i = 0; i < lp.length(); i++) {
                    String p = lp.getString(i);
                    if (!myPhoto.equals(p)) {
                        likes.add(p);
                    }
                }
                if (likes.size() == 11) {
                    likes.remove(10);
                }
            }
            if (jcc == null) {
                Result r = new Result();
                r.comments = new VKList<>();
                r.likes = likes;
                r.totalLikes = o.getJSONObject("response").optInt("likes_count", -1);
                r.canComment = false;
                return r;
            }
            if (jprofiles != null) {
                for (int i2 = 0; i2 < jprofiles.length(); i2++) {
                    names.put(Integer.valueOf(jprofiles.getJSONObject(i2).getInt("id")), jprofiles.getJSONObject(i2).getString("first_name") + " " + jprofiles.getJSONObject(i2).getString("last_name"));
                    photos.put(Integer.valueOf(jprofiles.getJSONObject(i2).getInt("id")), jprofiles.getJSONObject(i2).getString(Global.displayDensity > 1.0f ? "photo_medium_rec" : "photo_rec"));
                }
            }
            if (ndat != null) {
                for (int i3 = 0; i3 < ndat.length(); i3++) {
                    names_dat.put(Integer.valueOf(uids_dat.getInt(i3)), ndat.getString(i3));
                }
            }
            Result r2 = new Result();
            r2.comments = new VKList<>(jcc, new Parser<NewsComment>() { // from class: com.vkontakte.android.api.wall.WallGetComments.1
                /* JADX WARN: Can't rename method to resolve collision */
                @Override // com.vkontakte.android.data.Parser
                public NewsComment parse(JSONObject o2) throws JSONException {
                    return new NewsComment(o2, names, photos, names_dat);
                }
            });
            Collections.reverse(r2.comments);
            r2.likes = likes;
            r2.totalLikes = o.getJSONObject("response").optInt("likes_count", -1);
            r2.canComment = true;
            return r2;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}

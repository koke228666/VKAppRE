package com.vkontakte.android.api.wall;

import com.google.android.gms.common.Scopes;
import com.vkontakte.android.Global;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.ListAPIRequest;
import com.vkontakte.android.data.Parser;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class LikesGetList extends ListAPIRequest<UserProfile> {
    Callback callback;
    private String[] types;

    public LikesGetList(int type, int parentType, int oid, int itemID, int offset, int count, boolean friends, String filter) {
        super("likes.getList", new Parser<UserProfile>() { // from class: com.vkontakte.android.api.wall.LikesGetList.1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // com.vkontakte.android.data.Parser
            public UserProfile parse(JSONObject jp) throws JSONException {
                UserProfile p = new UserProfile();
                if (Scopes.PROFILE.equals(jp.optString("type"))) {
                    p.firstName = jp.getString("first_name");
                    p.lastName = jp.getString("last_name");
                    p.fullName = p.firstName + " " + p.lastName;
                    p.photo = jp.getString(Global.displayDensity > 1.0f ? "photo_medium_rec" : "photo_rec");
                    p.uid = jp.getInt("id");
                    p.online = Global.getUserOnlineStatus(jp);
                } else {
                    p.fullName = jp.getString("name");
                    p.photo = jp.getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
                    p.uid = -jp.getInt("id");
                }
                return p;
            }
        });
        this.types = new String[]{"post", "photo", "video", "note", "topic", "comment"};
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
            param("type", t + "comment");
        } else {
            param("type", this.types[type]);
        }
        param("owner_id", oid).param("item_id", itemID).param("count", count).param("offset", offset).param("extended", 1).param("fields", "photo_rec,photo_medium_rec");
        if (friends) {
            param("friends_only", 1);
        }
        if (filter != null) {
            param("filter", filter);
        }
    }
}

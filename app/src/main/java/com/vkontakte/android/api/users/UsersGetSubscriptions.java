package com.vkontakte.android.api.users;

import com.vkontakte.android.Global;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.ListAPIRequest;
import com.vkontakte.android.data.Parser;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class UsersGetSubscriptions extends ListAPIRequest<UserProfile> {
    public UsersGetSubscriptions(int uid, int offset, int count) {
        super("users.getSubscriptions", new Parser<UserProfile>() { // from class: com.vkontakte.android.api.users.UsersGetSubscriptions.1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // com.vkontakte.android.data.Parser
            public UserProfile parse(JSONObject ju) throws JSONException {
                UserProfile u = new UserProfile();
                if (ju.has("type") && ("page".equals(ju.getString("type")) || "group".equals(ju.getString("type")) || "event".equals(ju.getString("type")))) {
                    u.uid = -ju.getInt("id");
                    u.fullName = ju.getString("name");
                } else {
                    u.uid = ju.getInt("id");
                    u.firstName = ju.getString("first_name");
                    u.lastName = ju.getString("last_name");
                    u.fullName = u.firstName + " " + u.lastName;
                    u.online = Global.getUserOnlineStatus(ju);
                }
                u.photo = ju.getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
                return u;
            }
        });
        param("user_id", uid).param("offset", offset).param("count", count);
        param("extended", 1);
        param("fields", "photo_100,photo_50,online");
    }
}

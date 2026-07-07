package com.vkontakte.android.api.messages;

import android.text.TextUtils;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.APIRequest;
import java.util.ArrayList;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class MessagesCreateChat extends APIRequest<Integer> {
    public MessagesCreateChat(ArrayList<UserProfile> users, String title) {
        super("messages.createChat");
        ArrayList<Integer> uids = new ArrayList<>();
        for (UserProfile p : users) {
            uids.add(Integer.valueOf(p.uid));
        }
        param("user_ids", TextUtils.join(",", uids));
        if (title != null) {
            param("title", title);
        }
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Integer parse(JSONObject o) {
        try {
            return Integer.valueOf(o.getInt("response"));
        } catch (Exception e) {
            return null;
        }
    }
}

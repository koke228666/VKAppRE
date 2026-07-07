package com.vkontakte.android.api.fave;

import android.os.Bundle;
import com.google.android.gms.plus.PlusShare;
import com.vkontakte.android.Global;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.ListAPIRequest;
import com.vkontakte.android.data.Parser;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class FaveGetLinks extends ListAPIRequest<UserProfile> {
    public FaveGetLinks(int offset, int count) {
        super("fave.getLinks", new Parser<UserProfile>() { // from class: com.vkontakte.android.api.fave.FaveGetLinks.1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // com.vkontakte.android.data.Parser
            public UserProfile parse(JSONObject p) throws JSONException {
                UserProfile profile = new UserProfile();
                profile.firstName = p.getString(PlusShare.KEY_CONTENT_DEEP_LINK_METADATA_DESCRIPTION);
                profile.lastName = p.getString("url");
                if (!profile.lastName.startsWith("http")) {
                    profile.lastName = "http://openvk.xyz" + profile.lastName;
                }
                profile.fullName = p.getString("title");
                profile.photo = p.getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
                profile.extra = new Bundle();
                profile.extra.putString("id", p.getString("id"));
                return profile;
            }
        });
        param("offset", offset).param("count", count);
    }
}

package com.vkontakte.android.api.external;

import android.os.Bundle;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

/* JADX INFO: loaded from: classes.dex */
public class GmailGetContacts extends APIRequest<List<UserProfile>> {
    private String account;
    Callback callback;
    private String token;

    public GmailGetContacts(String _token, String _account) {
        super("__gmailGetContacts");
        this.token = _token;
        this.account = _account;
    }

    @Override // com.vkontakte.android.api.APIRequest
    public JSONObject doExec() {
        try {
            byte[] data = Global.getURL("https://www.google.com/m8/feeds/contacts/" + this.account + "/full?v=3.0&alt=json&max-results=1000&access_token=" + this.token);
            String s = new String(data, "UTF-8");
            return (JSONObject) new JSONTokener(s).nextValue();
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }

    @Override // com.vkontakte.android.api.APIRequest
    public List<UserProfile> parse(JSONObject o) {
        try {
            ArrayList<UserProfile> result = new ArrayList<>();
            JSONArray jusers = o.getJSONObject("feed").getJSONArray("entry");
            for (int i = 0; i < jusers.length(); i++) {
                JSONObject ju = jusers.getJSONObject(i);
                if (ju.has("gd$email")) {
                    UserProfile p = new UserProfile();
                    p.extra = new Bundle();
                    p.extra.putString("external_id", ju.getJSONArray("gd$email").getJSONObject(0).getString("address"));
                    if (ju.has("gd$name")) {
                        JSONObject name = ju.getJSONObject("gd$name");
                        p.firstName = name.has("gd$givenName") ? name.getJSONObject("gd$givenName").getString("$t") : "";
                        p.lastName = name.has("gd$familyName") ? name.getJSONObject("gd$familyName").getString("$t") : "";
                        p.fullName = name.getJSONObject("gd$fullName").getString("$t");
                    } else {
                        p.fullName = p.extra.getString("external_id");
                    }
                    String photo = null;
                    JSONArray links = ju.getJSONArray("link");
                    int j = 0;
                    while (true) {
                        if (j >= links.length()) {
                            break;
                        }
                        JSONObject link = links.getJSONObject(j);
                        if (!link.getString("type").equals("image/*") || !link.getString("rel").endsWith("#photo")) {
                            j++;
                        } else {
                            photo = link.getString("href") + "&access_token=" + this.token;
                            break;
                        }
                    }
                    p.photo = photo;
                    p.university = p.extra.getString("external_id");
                    result.add(p);
                }
            }
            return result;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}

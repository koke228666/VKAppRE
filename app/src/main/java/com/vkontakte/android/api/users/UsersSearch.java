package com.vkontakte.android.api.users;

import android.os.Bundle;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.data.VKList;
import java.util.Set;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class UsersSearch extends APIRequest<VKList<UserProfile>> {
    public UsersSearch(String query, int offset, int count) {
        super("execute");
        String fields = (Global.displayDensity > 1.0f ? "photo_100" : "photo_50") + ",online";
        String code = "var s=API.users.search({q:\"" + query.replace("\"", "\\\"") + "\",offset:" + offset + ",count:" + count + ",fields:\"" + fields + "\"});";
        boolean pID = false;
        boolean pDomain = false;
        if (offset == 0) {
            int iv = intval(query);
            if (iv > 0) {
                pID = true;
                code = code + "var p_id=API.users.get({user_ids:" + iv + ",fields:\"" + fields + "\"});";
            }
            if (!isInt(query) && isDomain(query) && !query.toLowerCase().equals("id" + iv)) {
                pDomain = true;
                code = code + "var p_domain=API.users.get({user_ids:\"" + query + "\",fields:\"" + fields + "\"});";
            }
        }
        String code2 = code + "return s";
        code2 = pID ? code2 + "+{p_id:p_id[0]}" : code2;
        param("code", (pDomain ? code2 + "+{p_domain:p_domain[0]}" : code2) + ";");
    }

    public UsersSearch(String query, Bundle xargs, int offset, int count) {
        super("users.search");
        param("fields", "photo_50,photo_100,education,city,country,verified,is_friend");
        param("q", query);
        param("offset", offset).param("count", count);
        if (xargs != null) {
            Set<String> keys = xargs.keySet();
            for (String key : keys) {
                param(key, xargs.get(key).toString());
            }
        }
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public VKList<UserProfile> parse(JSONObject o) {
        try {
            JSONObject pID = o.getJSONObject("response").optJSONObject("p_id");
            JSONObject pDomain = o.getJSONObject("response").optJSONObject("p_domain");
            VKList<UserProfile> r = new VKList<>(o.getJSONObject("response"), (Class<UserProfile>) UserProfile.class);
            if (pID != null) {
                r.add(0, new UserProfile(pID));
                r.setTotal(r.total() + 1);
            }
            if (pDomain != null) {
                r.add(0, new UserProfile(pDomain));
                r.setTotal(r.total() + 1);
                return r;
            }
            return r;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }

    private int intval(String s) {
        String is = "";
        for (int i = 0; i < s.length(); i++) {
            if (Character.isDigit(s.charAt(i))) {
                is = is + s.charAt(i);
            }
        }
        if (is.length() == 0) {
            return 0;
        }
        try {
            return Integer.parseInt(is);
        } catch (Exception e) {
            return 0;
        }
    }

    private boolean isInt(String s) {
        return (intval(s) + "").equals(s);
    }

    private boolean isDomain(String s) {
        return s.matches("[A-Za-z0-9_\\.]{3,}");
    }
}

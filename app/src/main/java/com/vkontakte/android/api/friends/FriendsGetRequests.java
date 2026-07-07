package com.vkontakte.android.api.friends;

import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.LongPollService;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.FriendRequest;
import com.vkontakte.android.data.Friends;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class FriendsGetRequests extends APIRequest<ArrayList<FriendRequest>> {
    private boolean suggested;

    public FriendsGetRequests(int offset, int count, boolean suggests) {
        super("execute.getFriendRequests");
        param("offset", offset);
        param("count", count);
        this.suggested = suggests;
        if (suggests) {
            param("suggested", 1);
        }
    }

    @Override // com.vkontakte.android.api.APIRequest
    public ArrayList<FriendRequest> parse(JSONObject r) {
        try {
            ArrayList<FriendRequest> result = new ArrayList<>();
            ArrayList<UserProfile> myFriends = new ArrayList<>();
            Friends.getFriends(myFriends);
            JSONArray requests = r.getJSONObject("response").optJSONArray("f");
            JSONArray profiles = r.getJSONObject("response").optJSONArray("p");
            JSONArray fnames = r.getJSONObject("response").optJSONArray("s_from");
            if (r.getJSONObject("response").optJSONObject("mc") != null) {
                r.getJSONObject("response").getJSONObject("mc").getInt("id");
            }
            if (requests != null && requests.length() != 0 && profiles != null) {
                HashMap<Integer, UserProfile> users = new HashMap<>();
                HashMap<Integer, String> fromNames = new HashMap<>();
                if (profiles != null) {
                    for (int i = 0; i < profiles.length(); i++) {
                        JSONObject jp = profiles.getJSONObject(i);
                        UserProfile p = new UserProfile();
                        p.firstName = jp.getString("first_name");
                        p.lastName = jp.getString("last_name");
                        p.fullName = p.firstName + " " + p.lastName;
                        p.photo = jp.getString(Global.displayDensity > 1.0f ? "photo_medium_rec" : "photo_rec");
                        p.uid = jp.getInt("id");
                        p.country = jp.optInt("country", 0);
                        p.city = jp.optInt("city", 0);
                        if (jp.optString("university_name", "").length() > 0) {
                            p.university = jp.getString("university_name").replace("\r\n", "").trim();
                            if (jp.optInt("graduation", 0) > 0) {
                                p.university += String.format(" '%02d", Integer.valueOf(jp.getInt("graduation") % 100));
                            }
                        } else if (jp.has("country")) {
                            p.university = jp.getJSONObject("country").getString("title");
                            if (jp.has("city")) {
                                p.university += ", " + jp.getJSONObject("city").getString("title");
                            }
                        } else {
                            p.university = null;
                        }
                        users.put(Integer.valueOf(jp.getInt("id")), p);
                    }
                }
                if (fnames != null) {
                    for (int i2 = 0; i2 < fnames.length(); i2++) {
                        JSONObject oo = fnames.getJSONObject(i2);
                        fromNames.put(Integer.valueOf(oo.getInt("id")), oo.getString("first_name") + " " + oo.getString("last_name"));
                    }
                }
                for (int i3 = 0; i3 < requests.length(); i3++) {
                    JSONObject jreq = requests.getJSONObject(i3);
                    FriendRequest req = new FriendRequest();
                    req.profile = users.get(Integer.valueOf(jreq.getInt("user_id")));
                    if (this.suggested) {
                        req.message = VKApplication.context.getResources().getString(R.string.friends_recommend_from, fromNames.get(Integer.valueOf(jreq.getInt("from"))));
                    } else {
                        req.message = jreq.optString(LongPollService.EXTRA_MESSAGE);
                    }
                    req.info = req.profile.university;
                    if (jreq.has("mutual")) {
                        int nMFriends = Math.min(5, jreq.getJSONObject("mutual").getJSONArray("users").length());
                        req.mutualFriends = new UserProfile[nMFriends];
                        req.numMutualFriends = jreq.getJSONObject("mutual").getInt("count");
                        for (int j = 0; j < nMFriends; j++) {
                            int uid = jreq.getJSONObject("mutual").getJSONArray("users").getInt(j);
                            UserProfile up = new UserProfile();
                            Iterator<UserProfile> it2 = myFriends.iterator();
                            while (true) {
                                if (it2.hasNext()) {
                                    UserProfile pp = it2.next();
                                    if (pp.uid == uid) {
                                        up = pp;
                                        break;
                                    }
                                }
                            }
                            req.mutualFriends[j] = up;
                        }
                    } else {
                        req.numMutualFriends = 0;
                    }
                    result.add(req);
                }
                return result;
            }
            return result;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}

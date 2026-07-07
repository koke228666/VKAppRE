package com.vkontakte.android.api.friends;

import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.LongPollService;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.APIUtils;
import com.vkontakte.android.api.FriendRequest;
import com.vkontakte.android.data.Friends;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class FriendsGetRequestsPage extends APIRequest<FriendsGetRequestsPage.Result> {

    public static class Result {
        public int numRecoms;
        public int numRequests;
        public ArrayList<FriendRequest> reqs = new ArrayList<>();
        public ArrayList<FriendRequest> recommends = new ArrayList<>();
        public List<UserProfile> suggested = new ArrayList();
    }

    public FriendsGetRequestsPage() {
        super("execute.getFriendRequestsPage");
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject r) {
        try {
            ArrayList<FriendRequest> result = new ArrayList<>();
            ArrayList<FriendRequest> recoms = new ArrayList<>();
            ArrayList<UserProfile> myFriends = new ArrayList<>();
            Friends.getFriends(myFriends);
            JSONArray requests = r.getJSONObject("response").optJSONArray("f");
            JSONArray profiles = r.getJSONObject("response").optJSONArray("p");
            JSONArray recom = r.getJSONObject("response").optJSONArray("s");
            JSONArray fnames = r.getJSONObject("response").optJSONArray("s_from");
            ArrayList<UserProfile> suggested = new ArrayList<>();
            int recomCnt = r.getJSONObject("response").optInt("sc");
            int reqCnt = r.getJSONObject("response").optInt("fc");
            if (r.getJSONObject("response").optJSONObject("mc") != null) {
                r.getJSONObject("response").getJSONObject("mc").getInt("id");
            }
            if (((requests == null || requests.length() == 0) && (recom == null || recom.length() == 0)) || profiles == null) {
                return new Result();
            }
            HashMap<Integer, UserProfile> users = new HashMap<>();
            HashMap<Integer, String> fromNames = new HashMap<>();
            if (profiles != null) {
                for (int i = 0; i < profiles.length(); i++) {
                    JSONObject jp = profiles.getJSONObject(i);
                    UserProfile p = new UserProfile();
                    p.firstName = jp.getString("first_name");
                    p.lastName = jp.getString("last_name");
                    p.fullName = p.firstName + " " + p.lastName;
                    p.photo = jp.getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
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
                req.profile = users.get(jreq.get("user_id"));
                req.message = jreq.optString(LongPollService.EXTRA_MESSAGE);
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
            if (recom != null) {
                for (int i4 = 0; i4 < recom.length(); i4++) {
                    JSONObject jreq2 = recom.getJSONObject(i4);
                    FriendRequest req2 = new FriendRequest();
                    req2.profile = users.get(jreq2.get("user_id"));
                    req2.message = VKApplication.context.getResources().getString(R.string.friends_recommend_from, fromNames.get(Integer.valueOf(jreq2.getInt("from"))));
                    req2.info = req2.profile.university;
                    if (jreq2.has("mutual")) {
                        int nMFriends2 = Math.min(5, jreq2.getJSONObject("mutual").getJSONArray("users").length());
                        req2.mutualFriends = new UserProfile[nMFriends2];
                        req2.numMutualFriends = jreq2.getJSONObject("mutual").getInt("count");
                        for (int j2 = 0; j2 < nMFriends2; j2++) {
                            int uid2 = jreq2.getJSONObject("mutual").getJSONArray("users").getInt(j2);
                            UserProfile up2 = new UserProfile();
                            Iterator<UserProfile> it3 = myFriends.iterator();
                            while (true) {
                                if (it3.hasNext()) {
                                    UserProfile pp2 = it3.next();
                                    if (pp2.uid == uid2) {
                                        up2 = pp2;
                                        break;
                                    }
                                }
                            }
                            req2.mutualFriends[j2] = up2;
                        }
                    } else {
                        req2.numMutualFriends = 0;
                    }
                    recoms.add(req2);
                }
            }
            JSONArray jsuggested = APIUtils.unwrapArray(r.getJSONObject("response"), "s2").array;
            for (int i5 = 0; i5 < jsuggested.length(); i5++) {
                JSONObject jp2 = jsuggested.getJSONObject(i5);
                UserProfile p2 = new UserProfile();
                p2.uid = jp2.getInt("id");
                p2.firstName = jp2.getString("first_name");
                p2.lastName = jp2.getString("last_name");
                p2.fullName = p2.firstName + " " + p2.lastName;
                p2.photo = jp2.getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
                p2.university = VKApplication.context.getResources().getQuantityString(R.plurals.num_mutual_friends_req, jp2.getInt("common_count"), Integer.valueOf(jp2.getInt("common_count")));
                suggested.add(p2);
            }
            Result res = new Result();
            res.reqs = result;
            res.recommends = recoms;
            res.numRecoms = recomCnt;
            res.numRequests = reqCnt;
            res.suggested = suggested;
            return res;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}

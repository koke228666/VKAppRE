package com.vkontakte.android.api.notifications;

import android.text.TextUtils;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.NewsEntry;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.APIUtils;
import com.vkontakte.android.api.NotificationEntry;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

/* JADX INFO: loaded from: classes.dex */
public class NotificationsGet extends APIRequest<NotificationsGet.Result> {
    private boolean fromCache;
    private boolean updateCache;

    public static class Result {
        public List<NotificationEntry> n;
        public String newFrom;
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public NotificationsGet(String from, int count, boolean fromCache) {
        super("execute.getNotifications");
        boolean z = true;
        param("count", count).param("start_from", from);
        String filters = VKApplication.context.getSharedPreferences(null, 0).getString("notifications_filter", "wall,mentions,comments,likes,reposts,followers,friends");
        param("filters", TextUtils.join(",", new String[]{filters.replace('|', ',')}));
        if (filters.length() == 0) {
            param("filters", "_none");
        }
        param("photo_sizes", 1);
        if (fromCache || (from != null && from.length() != 0)) {
            z = false;
        }
        this.updateCache = z;
        this.fromCache = fromCache;
    }

    @Override // com.vkontakte.android.api.APIRequest
    protected JSONObject doExec() {
        if (this.fromCache) {
            try {
                File f = new File(VKApplication.context.getCacheDir(), "replies");
                if (!f.exists()) {
                    return null;
                }
                FileInputStream s = new FileInputStream(f);
                byte[] d = new byte[(int) f.length()];
                s.read(d);
                s.close();
                JSONObject o = (JSONObject) new JSONTokener(new String(d, "UTF-8")).nextValue();
                if (this.params.get("v").equals(o.optString("v"))) {
                    return o;
                }
                return null;
            } catch (Exception x) {
                Log.w("vk", x);
            }
        }
        return null;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject o) {
        try {
            if (this.updateCache) {
                try {
                    o.put("v", this.params.get("v"));
                    File f = new File(VKApplication.context.getCacheDir(), "replies");
                    if (f.exists()) {
                        f.delete();
                    }
                    f.createNewFile();
                    FileOutputStream os = new FileOutputStream(f);
                    os.write(o.toString().getBytes("UTF-8"));
                    os.close();
                } catch (Exception e) {
                }
            }
            JSONArray items = o.getJSONObject("response").optJSONArray("items");
            JSONArray profiles = o.getJSONObject("response").optJSONArray("profiles");
            JSONArray groups = o.getJSONObject("response").optJSONArray("groups");
            int lastView = o.getJSONObject("response").optInt("last_viewed");
            ArrayList<Integer> adminGroups = new ArrayList<>();
            ArrayList<NotificationEntry> result = new ArrayList<>();
            if (items == null) {
                Result r = new Result();
                r.n = result;
                return r;
            }
            HashMap<Integer, UserProfile> users = new HashMap<>();
            HashMap<Integer, String> names = new HashMap<>();
            HashMap<Integer, String> photos = new HashMap<>();
            if (profiles != null) {
                for (int i = 0; i < profiles.length(); i++) {
                    int uid = profiles.getJSONObject(i).getInt("id");
                    names.put(Integer.valueOf(uid), profiles.getJSONObject(i).getString("first_name") + " " + profiles.getJSONObject(i).getString("last_name"));
                    photos.put(Integer.valueOf(uid), profiles.getJSONObject(i).getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50"));
                    UserProfile p = new UserProfile();
                    p.uid = uid;
                    p.firstName = profiles.getJSONObject(i).getString("first_name");
                    p.lastName = profiles.getJSONObject(i).getString("last_name");
                    p.fullName = p.firstName + " " + p.lastName;
                    p.f = profiles.getJSONObject(i).getInt("sex") == 1;
                    p.photo = profiles.getJSONObject(i).getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
                    users.put(Integer.valueOf(uid), p);
                }
            }
            if (groups != null) {
                for (int i2 = 0; i2 < groups.length(); i2++) {
                    int gid = groups.getJSONObject(i2).getInt("id");
                    names.put(Integer.valueOf(-gid), groups.getJSONObject(i2).getString("name"));
                    photos.put(Integer.valueOf(-gid), groups.getJSONObject(i2).getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50"));
                    if (groups.getJSONObject(i2).optInt("is_admin", 0) == 1) {
                        adminGroups.add(Integer.valueOf(gid));
                    }
                    UserProfile p2 = new UserProfile();
                    p2.uid = -gid;
                    p2.fullName = groups.getJSONObject(i2).getString("name");
                    p2.photo = groups.getJSONObject(i2).getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
                    users.put(Integer.valueOf(-gid), p2);
                }
            }
            for (int i3 = 0; i3 < items.length(); i3++) {
                JSONObject it2 = items.getJSONObject(i3);
                String tp = it2.getString("type");
                String[] type = tp.split("_");
                NotificationEntry e2 = new NotificationEntry();
                e2.time = it2.getInt("date");
                if ((type[0].equals("mention") && type.length == 1) || type[0].equals("wall")) {
                    e2.parent = new NewsEntry(it2.getJSONObject("feedback"), names, photos);
                    e2.parent.time = e2.time;
                    if (type[0].equals("mention")) {
                        e2.action = 4;
                    }
                    if (type[0].equals("wall")) {
                        e2.action = 5;
                        if (type.length == 1) {
                            e2.parent.ownerID = Global.uid;
                        }
                    }
                    e2.feedbackType = 2;
                    e2.isLiked = e2.parent.flag(8);
                }
                if (type[0].equals("comment") || type[0].equals("reply") || "mention_comments".equals(tp) || (type.length == 3 && type[0].equals("mention") && type[1].equals("comment"))) {
                    JSONObject fb = it2.getJSONObject("feedback");
                    e2.setText(fb.getString("text"));
                    if (e2.displayableText == null || e2.displayableText.length() == 0) {
                        e2.setText(VKApplication.context.getResources().getString(R.string.attachment));
                    }
                    e2.commentUser = users.get(Integer.valueOf(fb.getInt(fb.has("from_id") ? "from_id" : "from_id")));
                    if (e2.commentUser == null) {
                        Log.e("vk", "no comment user " + fb.getInt("from_id"));
                    }
                    e2.commentID = fb.getInt(fb.has("id") ? "id" : "cid");
                    e2.feedbackType = 3;
                    if ("mention_comments".equals(tp)) {
                        e2.parent = new NewsEntry(it2.getJSONObject("parent"), names, photos);
                        e2.parent.text = e2.parent.text.replaceAll("<a href='[^']+'>([^<]+)</a>", "$1");
                        e2.parentType = 1;
                        e2.action = 4;
                    }
                    if (type[0].equals("mention") && type[1].equals("comment") && type.length == 3) {
                        if (type[2].equals("photo")) {
                            e2.parent = NewsEntry.parsePhoto(it2.getJSONObject("parent"));
                            e2.parentType = 2;
                        } else if (type[2].equals("video")) {
                            e2.parent = NewsEntry.parseVideo(it2.getJSONObject("parent"));
                            e2.parentType = 3;
                        } else if (type[2].equals("topic")) {
                            e2.parent = NewsEntry.parseTopic(it2.getJSONObject("parent"));
                            e2.parentType = 5;
                        } else {
                            Log.w("vk", "Unknown mention type: " + type[2]);
                        }
                        e2.action = 4;
                    }
                }
                if (type[0].equals("like")) {
                    JSONArray fb2 = APIUtils.unwrapArray(it2, "feedback").array;
                    for (int j = 0; j < fb2.length(); j++) {
                        e2.users.add(users.get(Integer.valueOf(fb2.getJSONObject(j).getInt("from_id"))));
                    }
                    e2.feedbackType = 1;
                    e2.action = 1;
                }
                if (type[0].equals("copy")) {
                    JSONArray fb3 = APIUtils.unwrapArray(it2, "feedback").array;
                    for (int j2 = 0; j2 < fb3.length(); j2++) {
                        e2.users.add(users.get(Integer.valueOf(fb3.getJSONObject(j2).getInt("from_id"))));
                    }
                    e2.feedbackType = 4;
                    e2.action = 2;
                }
                if (type[0].equals("follow")) {
                    JSONArray fb4 = APIUtils.unwrapArray(it2, "feedback").array;
                    for (int j3 = 0; j3 < fb4.length(); j3++) {
                        e2.users.add(users.get(Integer.valueOf(fb4.getJSONObject(j3).getInt("from_id"))));
                    }
                    e2.feedbackType = 1;
                    e2.action = 3;
                }
                if (tp.equals("friend_accepted")) {
                    JSONArray fb5 = APIUtils.unwrapArray(it2, "feedback").array;
                    for (int j4 = 0; j4 < fb5.length(); j4++) {
                        e2.users.add(users.get(Integer.valueOf(fb5.getJSONObject(j4).getInt("from_id"))));
                    }
                    e2.feedbackType = 1;
                    e2.action = 6;
                }
                if (it2.optJSONObject("feedback") != null && it2.getJSONObject("feedback").has("likes")) {
                    e2.numLikes = it2.getJSONObject("feedback").getJSONObject("likes").getInt("count");
                    e2.isLiked = it2.getJSONObject("feedback").getJSONObject("likes").getInt("user_likes") == 1;
                }
                if (type.length > 1 && !tp.equals("friend_accepted") && !tp.startsWith("mention_comment")) {
                    if (type[1].equals("post")) {
                        e2.parent = new NewsEntry(it2.getJSONObject("parent"), names, photos);
                        e2.parentType = 1;
                    }
                    if (type[1].equals("photo")) {
                        e2.parent = NewsEntry.parsePhoto(it2.getJSONObject("parent"));
                        e2.parent.userName = names.get(Integer.valueOf(e2.parent.ownerID));
                        e2.parent.userPhotoURL = photos.get(Integer.valueOf(e2.parent.ownerID));
                        e2.parent.flags |= 2;
                        e2.parentType = 2;
                    }
                    if (type[1].equals("video")) {
                        e2.parent = NewsEntry.parseVideo(it2.getJSONObject("parent"));
                        e2.parent.userName = names.get(Integer.valueOf(e2.parent.ownerID));
                        e2.parent.userPhotoURL = photos.get(Integer.valueOf(e2.parent.ownerID));
                        e2.parent.flags |= 2;
                        e2.parentType = 3;
                    }
                    if (type[1].equals("topic")) {
                        e2.parent = NewsEntry.parseTopic(it2.getJSONObject("parent"));
                        e2.parentType = 5;
                        e2.setText(e2.text.replaceAll("\\[id(\\d+):bp-(\\d+)_(\\d+)\\|([^\\]]+)\\]", "$4"));
                    }
                    if (type[1].equals("comment")) {
                        JSONObject c = it2.getJSONObject("parent");
                        NewsEntry n = new NewsEntry();
                        n.type = 5;
                        if (c.has("topic")) {
                            n.text = c.getString("text").replaceAll("\\[(id|club)[0-9]+:bp[-_0-9]+\\|([^\\]]+)\\]", "$2");
                        } else {
                            n.text = c.getString("text").replaceAll("\\[(id|club)(\\d+)\\|([^\\]]+)\\]", "$3");
                        }
                        n.displayablePreviewText = Global.replaceEmoji(n.text);
                        int i4 = c.getInt("owner_id");
                        n.userID = i4;
                        n.ownerID = i4;
                        n.time = c.getInt("date");
                        n.userName = names.get(Integer.valueOf(n.userID));
                        n.userPhotoURL = photos.get(Integer.valueOf(n.userID));
                        n.postID = c.getInt("id");
                        e2.parent = n;
                        e2.parentType = 4;
                        if (type[0].equals("reply") || type[0].equals("like") || type[0].equals("copy")) {
                            if (c.has("post")) {
                                e2.ppost = new NewsEntry(c.getJSONObject("post"), names, photos);
                            } else if (c.has("photo")) {
                                e2.ppost = NewsEntry.parsePhoto(c.getJSONObject("photo"));
                                e2.ppost.userName = names.get(Integer.valueOf(e2.ppost.ownerID));
                                e2.ppost.userPhotoURL = photos.get(Integer.valueOf(e2.ppost.ownerID));
                            } else if (c.has("video")) {
                                e2.ppost = NewsEntry.parseVideo(c.getJSONObject("video"));
                            } else if (c.has("topic")) {
                                e2.ppost = NewsEntry.parseTopic(c.getJSONObject("topic"));
                            }
                        }
                    }
                }
                if (it2.has("reply")) {
                    e2.reply = it2.getJSONObject("reply").getString("text");
                    e2.replyID = it2.getJSONObject("reply").getInt("id");
                    e2.replyTime = it2.getJSONObject("reply").getInt("date");
                }
                if (e2.parentType == 0 && e2.feedbackType == 0) {
                    Log.e("vk", "Unknown notification type " + tp);
                } else {
                    result.add(e2);
                }
            }
            int i5 = 1;
            while (true) {
                if (i5 >= result.size()) {
                    break;
                }
                int prevTime = result.get(i5 - 1).time;
                int time = result.get(i5).time;
                if (prevTime <= lastView || time > lastView) {
                    i5++;
                } else {
                    NotificationEntry e3 = new NotificationEntry();
                    e3.feedbackType = 5;
                    result.add(i5, e3);
                    break;
                }
            }
            ArrayList<NotificationEntry> tmp = new ArrayList<>();
            ArrayList<String> buf = new ArrayList<>();
            NotificationEntry curGroup = null;
            for (int i6 = 0; i6 < result.size(); i6++) {
                NotificationEntry e4 = result.get(i6);
                if (e4.feedbackType != 4 && e4.feedbackType != 1) {
                    if (curGroup != null) {
                        if (((ArrayList) curGroup.extra).size() > 0) {
                            tmp.add(curGroup);
                        }
                        curGroup = null;
                    }
                    tmp.add(e4);
                } else {
                    if (buf.size() == 2) {
                        buf.remove(0);
                    }
                    String ss = e4.feedbackType + "," + e4.action + "," + e4.parentType;
                    Iterator<UserProfile> it3 = e4.users.iterator();
                    while (it3.hasNext()) {
                        ss = ss + "," + it3.next().uid;
                    }
                    buf.add(ss);
                    if (buf.size() == 2 && buf.get(0).equals(buf.get(1))) {
                        if (curGroup == null) {
                            curGroup = new NotificationEntry();
                            curGroup.feedbackType = 6;
                            curGroup.extra = new ArrayList();
                            tmp.add(e4);
                        } else {
                            ((ArrayList) curGroup.extra).add(e4);
                        }
                    } else if (curGroup != null) {
                        if (((ArrayList) curGroup.extra).size() > 0) {
                            tmp.add(curGroup);
                        }
                        curGroup = null;
                        tmp.add(e4);
                    } else {
                        tmp.add(e4);
                    }
                }
            }
            if (curGroup != null && ((ArrayList) curGroup.extra).size() > 0) {
                tmp.add(curGroup);
            }
            Result r2 = new Result();
            r2.n = tmp;
            r2.newFrom = o.getJSONObject("response").optString("next_from");
            return r2;
        } catch (Exception x) {
            Log.w("vk", x);
            if (this.fromCache) {
                this.fromCache = false;
                this.updateCache = true;
                JSONObject j5 = doExec();
                return parse(j5);
            }
            return null;
        }
    }
}

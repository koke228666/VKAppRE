package com.vkontakte.android.api.messages;

import android.os.Bundle;
import android.text.TextUtils;
import com.vkontakte.android.DialogEntry;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.LongPollService;
import com.vkontakte.android.Message;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.APIUtils;
import com.vkontakte.android.api.JSONArrayWithCount;
import com.vkontakte.android.data.Parser;
import com.vkontakte.android.data.VKList;
import java.util.ArrayList;
import java.util.HashMap;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class MessagesGetDialogs extends APIRequest<VKList<DialogEntry>> {
    public MessagesGetDialogs(int offset, int count) {
        super("execute.getDialogsWithProfilesNew");
        param("offset", offset).param("count", count);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public VKList<DialogEntry> parse(JSONObject o) {
        try {
            VKApplication.context.getSharedPreferences(null, 0).getString("userphoto", "");
            new ArrayList();
            final HashMap<Integer, UserProfile> profiles = new HashMap<>();
            JSONArray p = o.optJSONObject("response").optJSONArray("p");
            if (p != null) {
                for (int i = 0; i < p.length(); i++) {
                    UserProfile up = new UserProfile(p.optJSONObject(i));
                    profiles.put(Integer.valueOf(up.uid), up);
                }
            }
            profiles.put(0, new UserProfile());
            JSONArrayWithCount aa = APIUtils.unwrapArray(o.optJSONObject("response"), "a");
            if (aa == null) {
                return new VKList<>();
            }
            JSONArray jSONArray = aa.array;
            int i2 = APIUtils.unwrapArray(o.optJSONObject("response"), "a").count;
            return new VKList<>(o.optJSONObject("response").getJSONObject("a"), new Parser<DialogEntry>() { // from class: com.vkontakte.android.api.messages.MessagesGetDialogs.1
                /* JADX WARN: Can't rename method to resolve collision */
                @Override // com.vkontakte.android.data.Parser
                public DialogEntry parse(JSONObject msgWrap) throws JSONException {
                    DialogEntry entry = new DialogEntry();
                    JSONObject msg = msgWrap.getJSONObject(LongPollService.EXTRA_MESSAGE);
                    entry.unreadCount = msgWrap.optInt("unread");
                    if (profiles.containsKey(Integer.valueOf(msg.getInt("user_id")))) {
                        entry.profile = (UserProfile) profiles.get(Integer.valueOf(msg.getInt("user_id")));
                    }
                    if (entry.profile == null) {
                        entry.profile = new UserProfile();
                        entry.profile.uid = msg.getInt("user_id");
                    }
                    Message m = new Message(msg, new HashMap(), new HashMap());
                    entry.lastMessage = m;
                    if (profiles.containsKey(Integer.valueOf(m.sender))) {
                        entry.lastMessagePhoto = ((UserProfile) profiles.get(Integer.valueOf(m.sender))).photo;
                    } else {
                        Log.e("vk", "Profile for " + m.sender + " not found!!!");
                    }
                    if (m.peer > 2000000000) {
                        entry.profile = new UserProfile();
                        entry.profile.uid = m.peer;
                        entry.profile.fullName = msg.getString("title");
                        entry.profile.online = msg.getInt("admin_id");
                        int dnd = 0;
                        boolean mute = false;
                        if (msg.has("push_settings")) {
                            JSONObject jps = msg.getJSONObject("push_settings");
                            dnd = jps.getInt("disabled_until");
                            if (dnd == -1) {
                                dnd = Integer.MAX_VALUE;
                            }
                            mute = jps.getInt("sound") != 1;
                        }
                        Bundle x = new Bundle();
                        x.putInt("dnd", dnd);
                        x.putBoolean("mute", mute);
                        entry.profile.extra = x;
                        if (msg.has("photo_50")) {
                            entry.profile.photo = msg.getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
                        } else {
                            ArrayList<String> ph = new ArrayList<>();
                            ph.add("M");
                            JSONArray act = msg.getJSONArray("chat_active");
                            Log.i("vk", "chat active " + act);
                            for (int j = 0; j < act.length(); j++) {
                                if (act.getInt(j) != Global.uid) {
                                    if (profiles.containsKey(Integer.valueOf(act.getInt(j)))) {
                                        ph.add(((UserProfile) profiles.get(Integer.valueOf(act.getInt(j)))).photo);
                                    }
                                    if (ph.size() == 5) {
                                        break;
                                    }
                                }
                            }
                            entry.profile.photo = TextUtils.join("|", ph);
                            Log.i("vk", "Set photo " + entry.profile.photo);
                        }
                    }
                    return entry;
                }
            });
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}

package com.vkontakte.android.api.board;

import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.BoardTopic;
import com.vkontakte.android.data.Parser;
import com.vkontakte.android.data.VKList;
import java.util.HashMap;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class BoardGetTopics extends APIRequest<BoardGetTopics.Result> {

    public static class Result {
        public boolean canCreate;
        public int order;
        public VKList<BoardTopic> topics;
    }

    public BoardGetTopics(int gid, int offset, int count) {
        super("board.getTopics");
        param("group_id", gid).param("offset", offset).param("count", count).param("extended", 1);
        param("preview", 2).param("preview_length", 150);
    }

    public BoardGetTopics(int gid, int tid) {
        super("board.getTopics");
        param("group_id", gid).param("topic_ids", tid).param("extended", 1);
        param("preview", 2).param("preview_length", 150);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject o) {
        try {
            final HashMap<Integer, UserProfile> users = new HashMap<>();
            JSONArray u = o.getJSONObject("response").optJSONArray("profiles");
            JSONArray g = o.getJSONObject("response").optJSONArray("groups");
            if (u != null) {
                for (int i = 0; i < u.length(); i++) {
                    UserProfile up = new UserProfile(u.getJSONObject(i));
                    users.put(Integer.valueOf(up.uid), up);
                }
            }
            if (g != null) {
                for (int i2 = 0; i2 < g.length(); i2++) {
                    JSONObject p = g.getJSONObject(i2);
                    UserProfile up2 = new UserProfile();
                    up2.uid = -p.getInt("id");
                    up2.firstName = p.getString("name");
                    up2.lastName = "";
                    up2.fullName = up2.firstName + " " + up2.lastName;
                    up2.photo = p.getString(Global.displayDensity > 1.0f ? "photo_100" : "photo_50");
                    users.put(Integer.valueOf(up2.uid), up2);
                }
            }
            VKList<BoardTopic> topics = new VKList<>(o.getJSONObject("response"), new Parser<BoardTopic>() { // from class: com.vkontakte.android.api.board.BoardGetTopics.1
                /* JADX WARN: Can't rename method to resolve collision */
                @Override // com.vkontakte.android.data.Parser
                public BoardTopic parse(JSONObject jt) throws JSONException {
                    BoardTopic t = new BoardTopic();
                    t.id = jt.getInt("id");
                    t.title = jt.getString("title");
                    t.created = jt.getInt("created");
                    t.creator = jt.getInt("created_by");
                    t.updated = jt.getInt("updated");
                    if (jt.getInt("is_closed") != 0) {
                        t.flags |= 1;
                    }
                    if (jt.getInt("is_fixed") != 0) {
                        t.flags |= 2;
                    }
                    t.numComments = jt.getInt("comments");
                    t.lastComment = Global.replaceEmoji(jt.getString("last_comment").replaceAll("\\[(id|club)[0-9]+(?::bp[-_0-9]+)?\\|([^\\]]+)\\]", "$2"));
                    if (t.lastComment.length() == 0) {
                        t.lastComment = VKApplication.context.getResources().getString(R.string.attachment);
                    }
                    t.updatedBy = (UserProfile) users.get(Integer.valueOf(jt.getInt("updated_by")));
                    return t;
                }
            });
            Result result = new Result();
            result.topics = topics;
            result.canCreate = o.getJSONObject("response").getInt("can_add_topics") == 1;
            result.order = o.getJSONObject("response").getInt("default_order");
            return result;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}

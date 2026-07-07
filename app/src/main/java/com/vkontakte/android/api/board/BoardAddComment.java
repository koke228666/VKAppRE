package com.vkontakte.android.api.board;

import android.text.TextUtils;
import com.vkontakte.android.Attachment;
import com.vkontakte.android.api.APIRequest;
import java.util.ArrayList;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class BoardAddComment extends APIRequest<Integer> {
    public BoardAddComment(int gid, int tid, String text, ArrayList<Attachment> atts, String title) {
        super(tid == -1 ? "board.addTopic" : "board.addComment");
        param("group_id", gid).param("topic_id", tid).param("text", text);
        if (atts != null && atts.size() > 0) {
            param("attachments", TextUtils.join(",", atts));
        }
        if (tid == -1) {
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

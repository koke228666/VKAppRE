package com.vkontakte.android.api.wall;

import android.text.TextUtils;
import com.vkontakte.android.Attachment;
import com.vkontakte.android.LongPollService;
import com.vkontakte.android.StickerAttachment;
import com.vkontakte.android.api.APIRequest;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class WallAddComment extends APIRequest<Integer> {
    private static final String[] methods = {"wall.addComment", "photos.createComment", "video.createComment", null, "board.addComment"};
    int type;

    public WallAddComment(int ownerID, int postID, String text, int replyTo, int type) {
        this(ownerID, postID, text, replyTo, type, new ArrayList(), null, false);
    }

    public WallAddComment(int ownerID, int postID, String text, int replyTo, int type, List<Attachment> attachments, String accessKey, boolean fromGroup) {
        super(methods[type]);
        this.type = type;
        replyTo = replyTo == -1 ? 0 : replyTo;
        if (attachments.size() > 0 && (attachments.get(0) instanceof StickerAttachment)) {
            StickerAttachment att = (StickerAttachment) attachments.get(0);
            attachments = new ArrayList<>();
            param("sticker_id", att.id);
        }
        if (type == 0) {
            param("owner_id", ownerID).param("post_id", postID).param("text", text).param("reply_to_comment", replyTo).param("attachments", TextUtils.join(",", attachments));
        }
        if (type == 1) {
            param("owner_id", ownerID).param("photo_id", postID).param(LongPollService.EXTRA_MESSAGE, text).param("reply_to_comment", replyTo).param("attachments", TextUtils.join(",", attachments));
        }
        if (type == 2) {
            param("owner_id", ownerID).param("video_id", postID).param(LongPollService.EXTRA_MESSAGE, text).param("reply_to_comment", replyTo).param("attachments", TextUtils.join(",", attachments));
        }
        if (type == 4) {
            param("group_id", -ownerID).param("topic_id", postID).param("text", text.replaceAll("\\[id(\\d+)\\|([^\\]]+)\\]", "[post" + replyTo + "|$2]")).param("attachments", TextUtils.join(",", attachments));
        }
        if (accessKey != null) {
            param("access_key", accessKey);
        }
        if (fromGroup) {
            param("from_group", 1);
        }
    }

    /* JADX WARN: Can't rename method to resolve collision */
    /* JADX WARN: Removed duplicated region for block: B:20:0x004f  */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:20:0x004f -> B:21:0x0018). Please report as a decompilation issue!!! */
    @Override // com.vkontakte.android.api.APIRequest
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public java.lang.Integer parse(org.json.JSONObject r4) {
        /*
            r3 = this;
            com.vkontakte.android.api.Callback<T> r1 = r3.callback     // Catch: java.lang.Exception -> L49
            if (r1 == 0) goto L4f
            int r1 = r3.type     // Catch: java.lang.Exception -> L49
            if (r1 != 0) goto L19
            java.lang.String r1 = "response"
            org.json.JSONObject r1 = r4.getJSONObject(r1)     // Catch: java.lang.Exception -> L49
            java.lang.String r2 = "comment_id"
            int r1 = r1.getInt(r2)     // Catch: java.lang.Exception -> L49
            java.lang.Integer r1 = java.lang.Integer.valueOf(r1)     // Catch: java.lang.Exception -> L49
        L18:
            return r1
        L19:
            int r1 = r3.type     // Catch: java.lang.Exception -> L49
            r2 = 1
            if (r1 != r2) goto L29
            java.lang.String r1 = "response"
            int r1 = r4.getInt(r1)     // Catch: java.lang.Exception -> L49
            java.lang.Integer r1 = java.lang.Integer.valueOf(r1)     // Catch: java.lang.Exception -> L49
            goto L18
        L29:
            int r1 = r3.type     // Catch: java.lang.Exception -> L49
            r2 = 2
            if (r1 != r2) goto L39
            java.lang.String r1 = "response"
            int r1 = r4.getInt(r1)     // Catch: java.lang.Exception -> L49
            java.lang.Integer r1 = java.lang.Integer.valueOf(r1)     // Catch: java.lang.Exception -> L49
            goto L18
        L39:
            int r1 = r3.type     // Catch: java.lang.Exception -> L49
            r2 = 4
            if (r1 != r2) goto L4f
            java.lang.String r1 = "response"
            int r1 = r4.getInt(r1)     // Catch: java.lang.Exception -> L49
            java.lang.Integer r1 = java.lang.Integer.valueOf(r1)     // Catch: java.lang.Exception -> L49
            goto L18
        L49:
            r0 = move-exception
            java.lang.String r1 = "vk"
            com.vkontakte.android.Log.w(r1, r0)
        L4f:
            r1 = 0
            goto L18
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vkontakte.android.api.wall.WallAddComment.parse(org.json.JSONObject):java.lang.Integer");
    }
}

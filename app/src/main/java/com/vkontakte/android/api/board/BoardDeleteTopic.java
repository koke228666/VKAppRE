package com.vkontakte.android.api.board;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class BoardDeleteTopic extends ResultlessAPIRequest {
    public BoardDeleteTopic(int gid, int tid) {
        super("board.deleteTopic");
        param("group_id", gid).param("topic_id", tid);
    }
}

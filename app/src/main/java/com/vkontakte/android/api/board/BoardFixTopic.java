package com.vkontakte.android.api.board;

import com.vkontakte.android.api.ResultlessAPIRequest;

/* JADX INFO: loaded from: classes.dex */
public class BoardFixTopic extends ResultlessAPIRequest {
    public BoardFixTopic(int gid, int tid, boolean fixed) {
        super(fixed ? "board.fixTopic" : "board.unfixTopic");
        param("group_id", gid).param("topic_id", tid);
    }
}

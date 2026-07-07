package com.vkontakte.android.api.video;

import com.vkontakte.android.api.ResultlessAPIRequest;
import com.vkontakte.android.api.VideoFile;

/* JADX INFO: loaded from: classes.dex */
public class VideoEdit extends ResultlessAPIRequest {
    public VideoEdit(VideoFile video, String newName, String newDescription, int privacy, int commentsPrivacy) {
        super("video.edit");
        param("owner_id", video.oid);
        param("video_id", video.vid);
        param("name", newName);
        param("desc", newDescription);
        param("privacy_view", String.valueOf(privacy));
        param("privacy_comment", String.valueOf(commentsPrivacy));
    }
}

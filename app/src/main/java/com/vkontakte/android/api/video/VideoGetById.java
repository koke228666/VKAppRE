package com.vkontakte.android.api.video;

import com.vkontakte.android.Log;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.APIUtils;
import com.vkontakte.android.api.VideoFile;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class VideoGetById extends APIRequest<VideoFile> {
    public VideoGetById(int oid, int vid, String accessKey) {
        super("video.get");
        param("videos", oid + "_" + vid);
        param("extended", 1);
        if (accessKey != null) {
            param("access_key", accessKey);
        }
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public VideoFile parse(JSONObject o) {
        try {
            JSONArray a = APIUtils.unwrapArray(o, "response").array;
            VideoFile videoFile = new VideoFile();
            if (a.length() > 0) {
                JSONObject jv = a.getJSONObject(0);
                VideoFile v = new VideoFile(jv);
                return v;
            }
            return videoFile;
        } catch (Exception x) {
            Log.w("vk", x);
            return null;
        }
    }
}

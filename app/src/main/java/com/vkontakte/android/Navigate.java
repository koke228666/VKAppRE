package com.vkontakte.android;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

/* JADX INFO: loaded from: classes.dex */
public class Navigate {
    private static long lastPhotoTime = 0;

    public static void to(String fragmentClassName, Bundle args, Activity act) {
        act.startActivity(intent(fragmentClassName, args, act));
    }

    public static void to(String fragmentClassName, Bundle args, Activity act, boolean overlay, int inAnim, int outAnim) {
        Intent intent;
        if (!"PhotoViewerFragment".equals(fragmentClassName)) {
            intent = "AudioPlayerFragment".equals(fragmentClassName) ? new Intent(act, (Class<?>) AudioPlayerActivity.class) : new Intent(act, (Class<?>) FragmentWrapperActivity.class);
        } else if (System.currentTimeMillis() - lastPhotoTime >= 300) {
            lastPhotoTime = System.currentTimeMillis();
            intent = new Intent(act, (Class<?>) PhotoViewerActivity.class);
            if (act instanceof Activity) {
                args.putInt("anim_clip_top", act.getActionBar() != null ? act.getActionBar().getHeight() : 0);
            }
            if (act instanceof MainActivity) {
                args.putInt("anim_clip_top", act.getActionBar() != null ? act.getActionBar().getHeight() : 0);
            } else if (act instanceof Activity) {
                args.putInt("anim_clip_top", act.getActionBar() != null ? act.getActionBar().getHeight() : 0);
            }
        } else {
            return;
        }
        intent.putExtra("class", fragmentClassName);
        intent.putExtra("args", args);
        intent.putExtra("overlaybar", overlay);
        if (inAnim != -1 && outAnim != -1) {
            intent.putExtra("in_anim", inAnim);
            intent.putExtra("out_anim", outAnim);
        }
        act.startActivity(intent);
    }

    public static Intent intent(String fragmentClassName, Bundle args, Activity act) {
        Intent intent = new Intent(act, (Class<?>) FragmentWrapperActivity.class);
        intent.putExtra("class", fragmentClassName);
        intent.putExtra("args", args);
        return intent;
    }
}

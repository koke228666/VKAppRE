package com.vkontakte.android.api;

import com.vkontakte.android.UserProfile;

/* JADX INFO: loaded from: classes.dex */
public class GroupInvitation {
    public static final int STATE_ACCEPTED = 2;
    public static final int STATE_DECLINED = 3;
    public static final int STATE_LOADING = 1;
    public static final int STATE_NEW = 0;
    public static final int STATE_UNSURE = 4;
    public Group group;
    public UserProfile inviter;
    public int size;
    public int state;
}

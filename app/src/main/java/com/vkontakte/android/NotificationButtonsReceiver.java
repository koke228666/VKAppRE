package com.vkontakte.android;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.friends.FriendsAdd;
import com.vkontakte.android.api.friends.FriendsDelete;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.fragments.GiftCategoryFragment;

/* JADX INFO: loaded from: classes.dex */
public class NotificationButtonsReceiver extends BroadcastReceiver {
    public static final String ACTION_ACCEPT_FRIEND = "com.vkontakte.android.ACCEPT_FRIEND";
    public static final String ACTION_DECLINE_FRIEND = "com.vkontakte.android.DECLINE_FRIEND";

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        if (ACTION_ACCEPT_FRIEND.equals(intent.getAction())) {
            NotificationManager nm = (NotificationManager) context.getSystemService("notification");
            nm.cancel(intent.getIntExtra("notifyId", GCMBroadcastReceiver.ID_FRIEND_NOTIFICATION));
            int uid = intent.getIntExtra(GiftCategoryFragment.Extra.User, 0);
            new FriendsAdd(uid, "").setCallback(new SimpleCallback<Integer>((Context) null) { // from class: com.vkontakte.android.NotificationButtonsReceiver.1
                @Override // com.vkontakte.android.api.Callback
                public void success(Integer result) {
                    Friends.reload(true);
                }
            }).persist(null, null).exec();
        }
        if (ACTION_DECLINE_FRIEND.equals(intent.getAction())) {
            NotificationManager nm2 = (NotificationManager) context.getSystemService("notification");
            nm2.cancel(intent.getIntExtra("notifyId", GCMBroadcastReceiver.ID_FRIEND_NOTIFICATION));
            int uid2 = intent.getIntExtra(GiftCategoryFragment.Extra.User, 0);
            new FriendsDelete(uid2).setCallback(new SimpleCallback<Integer>((Context) null) { // from class: com.vkontakte.android.NotificationButtonsReceiver.2
                @Override // com.vkontakte.android.api.Callback
                public void success(Integer result) {
                    Friends.reload(true);
                }
            }).persist(null, null).exec();
        }
    }
}

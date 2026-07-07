package com.vkontakte.android.sdk;

import android.R;
import android.os.Bundle;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKActivity;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.fragments.FriendsFragment;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class SDKFriendPickerActivity extends VKActivity {
    @Override // com.vkontakte.android.VKActivity, android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        if (getFragmentManager().findFragmentById(R.id.content) == null) {
            getFragmentManager().beginTransaction().add(R.id.content, PickerFragment.newInstance(getIntent().getBundleExtra("args"))).commit();
        }
    }

    public static class PickerFragment extends FriendsFragment {
        static PickerFragment newInstance(Bundle args) {
            PickerFragment result = new PickerFragment();
            result.setArguments(args);
            return result;
        }

        @Override // com.vkontakte.android.fragments.FriendsFragment
        protected void loadData() {
            Friends.getUsers(getArguments().getIntegerArrayList("com.vkontakte.android.sdk.extra_ids"), new Friends.GetUsersCallback() { // from class: com.vkontakte.android.sdk.SDKFriendPickerActivity.PickerFragment.1
                @Override // com.vkontakte.android.data.Friends.GetUsersCallback
                public void onUsersLoaded(final ArrayList<UserProfile> users) {
                    PickerFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.sdk.SDKFriendPickerActivity.PickerFragment.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            PickerFragment.this.onDataLoaded(users);
                        }
                    });
                }
            });
        }
    }
}

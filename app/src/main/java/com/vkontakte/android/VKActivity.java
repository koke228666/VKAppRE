package com.vkontakte.android;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.data.Groups;

/* JADX INFO: loaded from: classes.dex */
public class VKActivity extends Activity {
    static {
        if (Global.uid > 0) {
            VKApplication.context.startService(new Intent(VKApplication.context, (Class<?>) LongPollService.class));
            Friends.reload(false);
            Groups.reload(false);
        }
    }

    @Override // android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setBackgroundDrawableResource(R.drawable.transparent);
        C2DM.checkForUpdate();
        if (!isTaskRoot() && getActionBar() != null) {
            getActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() != 16908332) {
            return super.onOptionsItemSelected(item);
        }
        onBackPressed();
        return true;
    }

    @Override // android.app.Activity
    public void onPause() {
        super.onPause();
        AppStateTracker.onActivityPaused();
    }

    @Override // android.app.Activity
    public void onResume() {
        super.onResume();
        AppStateTracker.onActivityResumed(this);
    }
}

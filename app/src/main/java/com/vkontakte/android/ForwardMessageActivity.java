package com.vkontakte.android;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.FrameLayout;
import com.google.android.gms.common.Scopes;
import com.vkontakte.android.data.Messages;
import com.vkontakte.android.fragments.DialogsFragment;

/* JADX INFO: loaded from: classes.dex */
public class ForwardMessageActivity extends Activity {
    private DialogsFragment dialogs;
    private FrameLayout dialogsWrap;

    @Override // android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        this.dialogsWrap = new FrameLayout(this);
        this.dialogsWrap.setId(R.id.fragment_wrapper);
        setContentView(this.dialogsWrap);
        if ("android.intent.action.CREATE_SHORTCUT".equals(getIntent().getAction())) {
            setTitle(R.string.add_shortcut_title);
        } else if (getIntent().hasExtra("title")) {
            setTitle(getIntent().getStringExtra("title"));
        }
        this.dialogs = new DialogsFragment();
        Bundle args = new Bundle();
        args.putBoolean("select", true);
        this.dialogs.setArguments(args);
        this.dialogs.setListener(new DialogsFragment.SelectionListener() { // from class: com.vkontakte.android.ForwardMessageActivity.1
            @Override // com.vkontakte.android.fragments.DialogsFragment.SelectionListener
            public void onItemSelected(DialogEntry e) {
                if ("android.intent.action.CREATE_SHORTCUT".equals(ForwardMessageActivity.this.getIntent().getAction())) {
                    ForwardMessageActivity.this.setResult(-1, Messages.getShortcutIntent(e.profile));
                    ForwardMessageActivity.this.finish();
                } else {
                    Intent intent = new Intent();
                    intent.putExtra(Scopes.PROFILE, e.profile);
                    ForwardMessageActivity.this.setResult(-1, intent);
                    ForwardMessageActivity.this.finish();
                }
            }
        });
        getFragmentManager().beginTransaction().add(R.id.fragment_wrapper, this.dialogs).commit();
        getActionBar().setDisplayHomeAsUpEnabled(isTaskRoot() ? false : true);
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() != 16908332) {
            return super.onOptionsItemSelected(item);
        }
        onBackPressed();
        return true;
    }
}

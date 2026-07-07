package com.vkontakte.android.fragments;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;
import com.vkontakte.android.LongPollService;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.fragments.FriendListFragment;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import com.vkontakte.android.ui.SearchViewWrapper;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class CreateChatFragment extends FriendListFragment {
    private BroadcastReceiver receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.fragments.CreateChatFragment.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (Friends.ACTION_FRIEND_LIST_CHANGED.equals(intent.getAction())) {
                ArrayList<UserProfile> fl = new ArrayList<>();
                Friends.getFriends(fl);
                CreateChatFragment.this.setData(fl, true, false);
            }
            if (LongPollService.ACTION_USER_PRESENCE.equals(intent.getAction())) {
                CreateChatFragment.this.setUserOnline(intent.getIntExtra(GiftCategoryFragment.Extra.User, 0), intent.getIntExtra("online", 0));
            }
        }
    };
    private SearchViewWrapper searchView;
    private View sendBtn;

    @Override // com.vkontakte.android.fragments.FriendListFragment, android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        setTitle(!getArguments().getBoolean("chat") ? R.string.open_chat : R.string.create_conversation);
        ArrayList<UserProfile> fl = new ArrayList<>();
        Friends.getFriends(fl);
        setData(fl, true, false);
        setSelectionListener(new FriendListFragment.SelectionListener() { // from class: com.vkontakte.android.fragments.CreateChatFragment.2
            @Override // com.vkontakte.android.fragments.FriendListFragment.SelectionListener
            public void onItemSelected(UserProfile p) {
                if (CreateChatFragment.this.getArguments().getBoolean("chat")) {
                    int cnt = CreateChatFragment.this.getSelectedUsers().size();
                    ((TextView) CreateChatFragment.this.sendBtn.findViewById(R.id.ab_done_text)).setText(CreateChatFragment.this.getResources().getString(R.string.welcome_next) + (cnt > 0 ? " (" + cnt + ")" : ""));
                    if (cnt < 2) {
                        CreateChatFragment.this.sendBtn.setEnabled(false);
                        ((TextView) CreateChatFragment.this.sendBtn.findViewById(R.id.ab_done_text)).setTextColor(-2130706433);
                        return;
                    } else {
                        CreateChatFragment.this.sendBtn.setEnabled(true);
                        ((TextView) CreateChatFragment.this.sendBtn.findViewById(R.id.ab_done_text)).setTextColor(-1);
                        return;
                    }
                }
                Intent intent = new Intent();
                intent.putExtra("user", p);
                CreateChatFragment.this.getActivity().setResult(-1, intent);
                CreateChatFragment.this.getActivity().finish();
            }
        });
        if (getArguments().getBoolean("chat")) {
            setMultiSelection();
            this.sendBtn = View.inflate(act, R.layout.ab_done_right, null);
            ((TextView) this.sendBtn.findViewById(R.id.ab_done_text)).setText(R.string.welcome_next);
            this.sendBtn.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.CreateChatFragment.3
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    if (CreateChatFragment.this.getSelectedUsers().size() >= 2) {
                        Intent intent = new Intent();
                        intent.putExtra("users", CreateChatFragment.this.getSelectedUsers());
                        CreateChatFragment.this.getActivity().setResult(-1, intent);
                        CreateChatFragment.this.getActivity().finish();
                    }
                }
            });
            this.sendBtn.setEnabled(false);
            ((TextView) this.sendBtn.findViewById(R.id.ab_done_text)).setTextColor(-2130706433);
            ArrayList<UserProfile> sel = getArguments().getParcelableArrayList("selected");
            if (sel != null) {
                setSelectedUsers(sel);
                int cnt = getSelectedUsers().size();
                ((TextView) this.sendBtn.findViewById(R.id.ab_done_text)).setText(getResources().getString(R.string.welcome_next) + (cnt > 0 ? " (" + cnt + ")" : ""));
                if (cnt < 2) {
                    this.sendBtn.setEnabled(false);
                    ((TextView) this.sendBtn.findViewById(R.id.ab_done_text)).setTextColor(-2130706433);
                } else {
                    this.sendBtn.setEnabled(true);
                    ((TextView) this.sendBtn.findViewById(R.id.ab_done_text)).setTextColor(-1);
                }
            }
        }
        this.searchView = new SearchViewWrapper(getActivity(), new SearchViewWrapper.SearchListener() { // from class: com.vkontakte.android.fragments.CreateChatFragment.4
            @Override // com.vkontakte.android.ui.SearchViewWrapper.SearchListener
            public void onQueryConfirmed(String query) {
            }

            @Override // com.vkontakte.android.ui.SearchViewWrapper.SearchListener
            public void onQuerySubmitted(String query) {
            }

            @Override // com.vkontakte.android.ui.SearchViewWrapper.SearchListener
            public void onQueryChanged(String query) {
                CreateChatFragment.this.updateFilter(query);
            }
        });
        setHasOptionsMenu(true);
    }

    @Override // com.vkontakte.android.fragments.FriendListFragment
    public void beforeSetListAdapter(ListView list) {
        if (!getArguments().getBoolean("chat")) {
            View hdr = View.inflate(getActivity(), R.layout.create_chat, null);
            hdr.setBackgroundResource(R.drawable.highlight);
            list.addHeaderView(hdr, null, false);
            hdr.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.CreateChatFragment.5
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    CreateChatFragment.this.getActivity().setResult(1);
                    CreateChatFragment.this.getActivity().finish();
                }
            });
        }
    }

    @Override // com.vkontakte.android.fragments.FriendListFragment, android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle b) {
        super.onCreate(b);
        IntentFilter filter = new IntentFilter();
        filter.addAction(LongPollService.ACTION_USER_PRESENCE);
        filter.addAction(Friends.ACTION_FRIEND_LIST_CHANGED);
        VKApplication.context.registerReceiver(this.receiver, filter, "com.vkontakte.android.permission.ACCESS_DATA", null);
    }

    @Override // android.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        VKApplication.context.unregisterReceiver(this.receiver);
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        this.searchView.onCreateOptionsMenu(menu);
        if (this.sendBtn != null) {
            MenuItem item = menu.add(R.string.send);
            item.setActionView(this.sendBtn);
            item.setShowAsAction(2);
        }
        super.onCreateOptionsMenu(menu, inflater);
    }
}

package com.vkontakte.android.fragments;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ArgbEvaluator;
import android.animation.ObjectAnimator;
import android.app.Activity;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.vkontakte.android.ChatUser;
import com.vkontakte.android.DialogEntry;
import com.vkontakte.android.FragmentWrapperActivity;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.LongPollService;
import com.vkontakte.android.Message;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.NetworkStateReceiver;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.ViewUtils;
import com.vkontakte.android.api.APIUtils;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.messages.MessagesDeleteDialog;
import com.vkontakte.android.api.users.GetOnlines;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.data.Messages;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import com.vkontakte.android.ui.DialogEntryView;
import com.vkontakte.android.ui.EmptyView;
import com.vkontakte.android.ui.ErrorView;
import com.vkontakte.android.ui.FABHelper;
import com.vkontakte.android.ui.LoadMoreFooterView;
import com.vkontakte.android.ui.MessagesSearchSuggestionsPopup;
import com.vkontakte.android.ui.ScrollListenerComposer;
import com.vkontakte.android.ui.SearchViewWrapper;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;
import com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class DialogsFragment extends VKFragment implements AdapterView.OnItemClickListener, AdapterView.OnItemLongClickListener {
    private static final int CREATE_CHAT_RESULT = 323;
    private static final int SELECT_MEMBERS_RESULT = 322;
    private static final int STATE_PANEL_HEIGHT = 38;
    private static final int WRITE_RESULT = 321;
    private DialogsAdapter adapter;
    private FrameLayout contentView;
    private FrameLayout contentWrap;
    private Runnable delayedHideState;
    private EmptyView emptyView;
    private ErrorView error;
    private LoadMoreFooterView footerView;
    private ListImageLoaderWrapper imgLoader;
    private ListView list;
    private ProgressBar progress;
    private String searchQuery;
    private SearchViewWrapper searchView;
    private SelectionListener selListener;
    private View statePanel;
    private MessagesSearchSuggestionsPopup suggester;
    private static final int[] STATE_COLORS_BG = {-218117958, -218305625, -223418189};
    private static final int[] STATE_COLORS_SHADOW = {-218776402, -219424367, -224012631};
    private static final int[] STATE_COLORS_TEXT = {-7052969, -8227759, -11567789};
    private static final int[] STATE_COLORS_PROGRESS = {-4750725, -5530773, 0};
    private ArrayList<DialogEntry> dlgs = new ArrayList<>();
    private ArrayList<DialogEntry> searchResults = new ArrayList<>();
    private ArrayList<UserProfile> selectedTempUsers = new ArrayList<>();
    private ArrayList<DialogEntry> displayItems = this.dlgs;
    private boolean dataLoading = false;
    private BroadcastReceiver receiver = new AnonymousClass1();
    private boolean moreAvailable = true;
    private ScrollListenerComposer mOnScrollListeners = new ScrollListenerComposer();
    private FABHelper mFabHelper = FABHelper.newInstance();

    public interface SelectionListener {
        void onItemSelected(DialogEntry dialogEntry);
    }

    /* JADX INFO: renamed from: com.vkontakte.android.fragments.DialogsFragment$1, reason: invalid class name */
    class AnonymousClass1 extends BroadcastReceiver {
        private Map<Integer, Thread> typingGetters = new HashMap();

        AnonymousClass1() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (LongPollService.ACTION_NEW_MESSAGE.equals(intent.getAction())) {
                if (DialogsFragment.this.dlgs != null) {
                    Message msg = (Message) intent.getParcelableExtra(LongPollService.EXTRA_MESSAGE);
                    int peer = intent.getIntExtra(LongPollService.EXTRA_PEER_ID, 0);
                    DialogEntry[] entry = {null};
                    boolean found = false;
                    Iterator it2 = DialogsFragment.this.dlgs.iterator();
                    while (true) {
                        if (!it2.hasNext()) {
                            break;
                        }
                        DialogEntry e = (DialogEntry) it2.next();
                        if (e.profile != null && e.lastMessage != null && e.profile.uid == peer) {
                            if (!msg.out && !msg.readState) {
                                e.unreadCount++;
                            }
                            if (e.lastMessage.id > msg.id && e.lastMessage.id > 0 && msg.id > 0) {
                                DialogsFragment.this.updateList();
                                return;
                            }
                            e.lastMessage = msg;
                            e.lastMessagePhoto = intent.getStringExtra("sender_photo");
                            DialogsFragment.this.dlgs.remove(e);
                            int prevTime = Integer.MAX_VALUE;
                            int i = 0;
                            while (true) {
                                if (i >= DialogsFragment.this.dlgs.size()) {
                                    break;
                                }
                                if (e.lastMessage.time < prevTime || ((DialogEntry) DialogsFragment.this.dlgs.get(i)).lastMessage.time > e.lastMessage.time) {
                                    prevTime = ((DialogEntry) DialogsFragment.this.dlgs.get(i)).lastMessage.time;
                                    i++;
                                } else {
                                    DialogsFragment.this.dlgs.add(Math.max(i - 1, 0), e);
                                    break;
                                }
                            }
                            entry[0] = e;
                            DialogsFragment.this.updateList();
                            found = true;
                        }
                    }
                    if (!found) {
                        Messages.getUnreadCount(peer, new C01581(msg, intent));
                    }
                } else {
                    return;
                }
            }
            if (LongPollService.ACTION_MESSAGE_RSTATE_CHANGED.equals(intent.getAction())) {
                int msg2 = intent.getIntExtra(LongPollService.EXTRA_MSG_ID, 0);
                boolean state = intent.getBooleanExtra(LongPollService.EXTRA_READ_STATE, false);
                if (!intent.hasExtra("le")) {
                    Iterator it3 = DialogsFragment.this.dlgs.iterator();
                    while (true) {
                        if (!it3.hasNext()) {
                            break;
                        }
                        DialogEntry e2 = (DialogEntry) it3.next();
                        if (e2.lastMessage.id == msg2) {
                            e2.lastMessage.readState = state;
                            DialogsFragment.this.updateList();
                            break;
                        }
                    }
                } else {
                    int peer2 = intent.getIntExtra(LongPollService.EXTRA_PEER_ID, 0);
                    boolean in = intent.getBooleanExtra("in", false);
                    boolean needUpdate = false;
                    for (DialogEntry e3 : DialogsFragment.this.dlgs) {
                        if (e3.lastMessage.peer == peer2 && e3.lastMessage.id <= msg2 && e3.lastMessage.out != in) {
                            e3.lastMessage.readState = state;
                            e3.unreadCount = 0;
                            needUpdate = true;
                        }
                    }
                    if (needUpdate) {
                        DialogsFragment.this.updateList();
                    }
                }
            }
            if (LongPollService.ACTION_REFRESH_DIALOGS_LIST.equals(intent.getAction())) {
                DialogsFragment.this.loadData(true);
            }
            if (LongPollService.ACTION_USER_PRESENCE.equals(intent.getAction())) {
                int uid = intent.getIntExtra(GiftCategoryFragment.Extra.User, 0);
                int online = intent.getIntExtra("online", 0);
                for (DialogEntry e4 : DialogsFragment.this.dlgs) {
                    if (e4.profile.uid == uid) {
                        e4.profile.online = online;
                        DialogsFragment.this.updateList();
                    }
                }
            }
            if (LongPollService.ACTION_CHAT_CHANGED.equals(intent.getAction())) {
                int cid = intent.getIntExtra("id", 0);
                Iterator it4 = DialogsFragment.this.dlgs.iterator();
                while (true) {
                    if (!it4.hasNext()) {
                        break;
                    }
                    final DialogEntry e5 = (DialogEntry) it4.next();
                    if (e5.lastMessage.peer == 2000000000 + cid) {
                        Messages.getChatUsers(cid, new Messages.GetChatUsersCallback() { // from class: com.vkontakte.android.fragments.DialogsFragment.1.2
                            @Override // com.vkontakte.android.data.Messages.GetChatUsersCallback
                            public void onUsersLoaded(ArrayList<ChatUser> users, String title, String photo) {
                                e5.profile.fullName = title;
                                if (photo != null) {
                                    e5.profile.photo = photo;
                                }
                                DialogsFragment.this.updateList();
                            }
                        });
                        break;
                    }
                }
            }
            if (LongPollService.ACTION_TYPING.equals(intent.getAction())) {
                int peerId = intent.getIntExtra(GiftCategoryFragment.Extra.User, 0);
                for (final DialogEntry e6 : DialogsFragment.this.dlgs) {
                    if (e6.lastMessage != null && e6.lastMessage.peer == peerId && LongPollService.longPollRunning && Global.longPoll != null) {
                        try {
                            Friends.getUsers(Global.longPoll.getTypings(peerId), new Friends.GetUsersCallback() { // from class: com.vkontakte.android.fragments.DialogsFragment.1.3
                                @Override // com.vkontakte.android.data.Friends.GetUsersCallback
                                public void onUsersLoaded(final ArrayList<UserProfile> users) {
                                    if (DialogsFragment.this.getActivity() != null) {
                                        DialogsFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.DialogsFragment.1.3.1
                                            @Override // java.lang.Runnable
                                            public void run() {
                                                if (DialogsFragment.this.getActivity() != null) {
                                                    e6.setWritesMessage(users);
                                                    DialogsFragment.this.updateList();
                                                }
                                            }
                                        });
                                    }
                                }
                            });
                        } catch (Exception e7) {
                        }
                    }
                }
            }
            if (LongPollService.ACTION_STATE_CHANGED.equals(intent.getAction())) {
                DialogsFragment.this.updateState(intent.getIntExtra("state", 0), false);
            }
        }

        /* JADX INFO: renamed from: com.vkontakte.android.fragments.DialogsFragment$1$1, reason: invalid class name and collision with other inner class name */
        class C01581 implements Messages.GetUnreadCountCallback {
            final /* synthetic */ Intent val$intent;
            final /* synthetic */ Message val$msg;

            C01581(Message message, Intent intent) {
                this.val$msg = message;
                this.val$intent = intent;
            }

            @Override // com.vkontakte.android.data.Messages.GetUnreadCountCallback
            public void onUnreadCountLoaded(final int peer, final int unread) {
                if (peer < 2000000000) {
                    if (DialogsFragment.this.getActivity() != null) {
                        DialogsFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.DialogsFragment.1.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                DialogEntry e = new DialogEntry();
                                e.lastMessage = C01581.this.val$msg;
                                e.lastMessagePhoto = C01581.this.val$intent.getStringExtra("sender_photo");
                                e.profile = (UserProfile) C01581.this.val$intent.getParcelableExtra("peer_profile");
                                e.unreadCount = unread;
                                DialogsFragment.this.dlgs.add(0, e);
                                DialogsFragment.this.updateList();
                            }
                        });
                    }
                } else {
                    final DialogEntry e = new DialogEntry();
                    e.lastMessage = this.val$msg;
                    e.lastMessagePhoto = this.val$intent.getStringExtra("sender_photo");
                    Messages.getChatUsers(peer - 2000000000, new Messages.GetChatUsersCallback() { // from class: com.vkontakte.android.fragments.DialogsFragment.1.1.2
                        @Override // com.vkontakte.android.data.Messages.GetChatUsersCallback
                        public void onUsersLoaded(ArrayList<ChatUser> users, String title, String photo) {
                            UserProfile p = new UserProfile();
                            p.uid = peer;
                            p.photo = photo;
                            p.fullName = title;
                            e.profile = p;
                            e.unreadCount = unread;
                            if (DialogsFragment.this.getActivity() != null) {
                                DialogsFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.DialogsFragment.1.1.2.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        DialogsFragment.this.dlgs.add(0, e);
                                        DialogsFragment.this.updateList();
                                    }
                                });
                            }
                        }
                    });
                }
            }
        }
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle b) {
        super.onCreate(b);
        IntentFilter filter = new IntentFilter();
        filter.addAction(LongPollService.ACTION_NEW_MESSAGE);
        filter.addAction(LongPollService.ACTION_USER_PRESENCE);
        filter.addAction(LongPollService.ACTION_MESSAGE_RSTATE_CHANGED);
        filter.addAction(LongPollService.ACTION_REFRESH_DIALOGS_LIST);
        filter.addAction(LongPollService.ACTION_CHAT_CHANGED);
        filter.addAction(LongPollService.ACTION_STATE_CHANGED);
        filter.addAction(LongPollService.ACTION_TYPING);
        VKApplication.context.registerReceiver(this.receiver, filter, "com.vkontakte.android.permission.ACCESS_DATA", null);
    }

    @Override // android.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        try {
            VKApplication.context.unregisterReceiver(this.receiver);
        } catch (Exception e) {
        }
    }

    @Override // android.app.Fragment
    public void onResume() {
        super.onResume();
        NotificationManager nm = (NotificationManager) getActivity().getSystemService("notification");
        nm.cancel(10);
        this.imgLoader.activate();
        if (this.suggester != null) {
            this.suggester.onResume();
        }
    }

    @Override // android.app.Fragment
    public void onPause() {
        super.onPause();
        this.imgLoader.deactivate();
        if (this.suggester != null) {
            this.suggester.onPause();
        }
    }

    @Override // android.app.Fragment
    public void onAttach(Activity act) {
        AnonymousClass1 anonymousClass1 = null;
        super.onAttach(act);
        this.list = new ListView(act);
        this.footerView = new LoadMoreFooterView(act);
        this.list.addFooterView(this.footerView, null, false);
        ListView listView = this.list;
        DialogsAdapter dialogsAdapter = new DialogsAdapter(this, anonymousClass1);
        this.adapter = dialogsAdapter;
        listView.setAdapter((ListAdapter) dialogsAdapter);
        this.list.setDivider(new ColorDrawable(-2104603));
        this.list.setDividerHeight(Global.scale(1.0f));
        this.list.setOnItemClickListener(this);
        this.list.setOnItemLongClickListener(this);
        this.list.setSelector(R.drawable.highlight);
        this.list.setClipToPadding(false);
        this.list.setFooterDividersEnabled(false);
        this.contentWrap = new FrameLayout(act);
        this.contentWrap.addView(this.list);
        this.emptyView = EmptyView.create(act);
        this.emptyView.setText(R.string.no_messages);
        this.emptyView.setButtonText(R.string.write_a_message);
        this.emptyView.setButtonVisible(true);
        this.emptyView.setOnBtnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.DialogsFragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Bundle args = new Bundle();
                args.putBoolean("select", true);
                Intent intent = new Intent(DialogsFragment.this.getActivity(), (Class<?>) FragmentWrapperActivity.class);
                intent.putExtra("class", "CreateChatFragment");
                intent.putExtra("args", args);
                DialogsFragment.this.startActivityForResult(intent, DialogsFragment.WRITE_RESULT);
            }
        });
        this.contentWrap.addView(this.emptyView);
        this.list.setEmptyView(this.emptyView);
        this.progress = new ProgressBar(act);
        this.contentView = new FrameLayout(act);
        this.contentView.setBackgroundColor(-1);
        this.contentView.addView(this.contentWrap);
        this.contentView.addView(this.progress, new FrameLayout.LayoutParams(Global.scale(40.0f), Global.scale(40.0f), 17));
        this.contentWrap.setVisibility(8);
        this.imgLoader = new ListImageLoaderWrapper(new DialogsPhotosAdapter(this, anonymousClass1), new ListImageLoaderWrapper.DefaultListViewDelegate(this.list, this.mOnScrollListeners), new ListImageLoaderWrapper.Listener() { // from class: com.vkontakte.android.fragments.DialogsFragment.3
            @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
            public void onScrolledToLastItem() {
                DialogsFragment.this.loadData(false);
            }

            @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
            public void onScrollStopped() {
            }

            @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper.Listener
            public void onScrollStarted() {
                if (DialogsFragment.this.getActivity().getCurrentFocus() != null) {
                    InputMethodManager imm = (InputMethodManager) DialogsFragment.this.getActivity().getSystemService("input_method");
                    imm.hideSoftInputFromWindow(DialogsFragment.this.getActivity().getCurrentFocus().getWindowToken(), 0);
                    DialogsFragment.this.getActivity().getCurrentFocus().clearFocus();
                }
            }
        });
        Activity sa = getActivity();
        if (!getArguments().getBoolean("select", false)) {
            sa.getActionBar().setDisplayShowTitleEnabled(true);
            sa.getActionBar().setNavigationMode(0);
            sa.setTitle(R.string.messages);
        }
        this.searchView = new SearchViewWrapper(getActivity(), new SearchViewWrapper.SearchListener() { // from class: com.vkontakte.android.fragments.DialogsFragment.4
            @Override // com.vkontakte.android.ui.SearchViewWrapper.SearchListener
            public void onQueryConfirmed(String query) {
            }

            @Override // com.vkontakte.android.ui.SearchViewWrapper.SearchListener
            public void onQuerySubmitted(String query) {
                if (!DialogsFragment.this.getArguments().getBoolean("select", false)) {
                    DialogsFragment.this.suggester.updateQuery("");
                    DialogsFragment.this.search(query);
                }
            }

            @Override // com.vkontakte.android.ui.SearchViewWrapper.SearchListener
            public void onQueryChanged(String query) {
                DialogsFragment.this.suggester.updateQuery(query);
            }
        });
        this.searchView.setStateListener(new SearchViewWrapper.ViewStateListener() { // from class: com.vkontakte.android.fragments.DialogsFragment.5
            @Override // com.vkontakte.android.ui.SearchViewWrapper.ViewStateListener
            public void onViewExpansionStateChanged(boolean expanded) {
                if (!expanded) {
                    DialogsFragment.this.search(null);
                }
                if (DialogsFragment.this.mFabHelper != null && DialogsFragment.this.mFabHelper.isAttached()) {
                    DialogsFragment.this.mFabHelper.setVisible(!expanded);
                }
            }
        });
        this.error = (ErrorView) View.inflate(getActivity(), R.layout.error, null);
        this.error.setOnRetryListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.DialogsFragment.6
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                DialogsFragment.this.error.setVisibility(8);
                DialogsFragment.this.progress.setVisibility(0);
                DialogsFragment.this.loadData(true);
            }
        });
        this.error.setVisibility(8);
        this.contentView.addView(this.error);
        this.suggester = new MessagesSearchSuggestionsPopup(this.searchView, getActivity(), !getArguments().getBoolean("select", false));
        this.contentView.addView(this.suggester.getView());
        if (this.selListener != null) {
            this.suggester.setSelectionListener(this.selListener);
        }
        setHasOptionsMenu(true);
        this.statePanel = View.inflate(getActivity(), R.layout.msgs_state_panel, null);
        this.statePanel.setVisibility(8);
        this.contentWrap.addView(this.statePanel, new FrameLayout.LayoutParams(-1, Global.scale(38.0f), 48));
        updateState(LongPollService.getState(), true);
        loadData(false);
        if (Global.longPoll == null && NetworkStateReceiver.isConnected()) {
            Intent intent = new Intent(getActivity(), (Class<?>) LongPollService.class);
            getActivity().startService(intent);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateState(int state, boolean initial) {
        switch (state) {
            case 0:
                ((TextView) this.statePanel.findViewById(R.id.state_text)).setText(R.string.state_no_connection);
                ((ImageView) this.statePanel.findViewById(R.id.state_progress)).setImageResource(R.drawable.progress_white);
                this.statePanel.findViewById(R.id.state_progress).postInvalidate();
                ((ImageView) this.statePanel.findViewById(R.id.state_progress)).setScaleType(ImageView.ScaleType.FIT_XY);
                if (Build.VERSION.SDK_INT < 14) {
                    this.statePanel.findViewById(R.id.state_content).setBackgroundColor(STATE_COLORS_BG[0]);
                    this.statePanel.findViewById(R.id.state_shadow).setBackgroundColor(STATE_COLORS_SHADOW[0]);
                } else {
                    animateColor(this.statePanel.findViewById(R.id.state_content).getBackground(), "color", Integer.valueOf(STATE_COLORS_BG[0]));
                    animateColor(this.statePanel.findViewById(R.id.state_shadow).getBackground(), "color", Integer.valueOf(STATE_COLORS_SHADOW[0]));
                }
                animateColor(this.statePanel.findViewById(R.id.state_text), "textColor", Integer.valueOf(((TextView) this.statePanel.findViewById(R.id.state_text)).getCurrentTextColor()), Integer.valueOf(STATE_COLORS_TEXT[0]));
                ((ImageView) this.statePanel.findViewById(R.id.state_progress)).setColorFilter(STATE_COLORS_PROGRESS[0]);
                showStatePanel(!initial);
                break;
            case 1:
                ((TextView) this.statePanel.findViewById(R.id.state_text)).setText(R.string.state_updating);
                ((ImageView) this.statePanel.findViewById(R.id.state_progress)).setImageResource(R.drawable.progress_white);
                this.statePanel.findViewById(R.id.state_progress).postInvalidate();
                ((ImageView) this.statePanel.findViewById(R.id.state_progress)).setScaleType(ImageView.ScaleType.FIT_XY);
                if (Build.VERSION.SDK_INT < 14) {
                    this.statePanel.findViewById(R.id.state_content).setBackgroundColor(STATE_COLORS_BG[1]);
                    this.statePanel.findViewById(R.id.state_shadow).setBackgroundColor(STATE_COLORS_SHADOW[1]);
                } else {
                    animateColor(this.statePanel.findViewById(R.id.state_content).getBackground(), "color", Integer.valueOf(STATE_COLORS_BG[1]));
                    animateColor(this.statePanel.findViewById(R.id.state_shadow).getBackground(), "color", Integer.valueOf(STATE_COLORS_SHADOW[1]));
                }
                animateColor(this.statePanel.findViewById(R.id.state_text), "textColor", Integer.valueOf(((TextView) this.statePanel.findViewById(R.id.state_text)).getCurrentTextColor()), Integer.valueOf(STATE_COLORS_TEXT[1]));
                ((ImageView) this.statePanel.findViewById(R.id.state_progress)).setColorFilter(STATE_COLORS_PROGRESS[1]);
                showStatePanel(initial ? false : true);
                break;
            case 2:
                ((TextView) this.statePanel.findViewById(R.id.state_text)).setText(R.string.state_connecting);
                ((ImageView) this.statePanel.findViewById(R.id.state_progress)).setImageResource(R.drawable.progress_white);
                this.statePanel.findViewById(R.id.state_progress).postInvalidate();
                ((ImageView) this.statePanel.findViewById(R.id.state_progress)).setScaleType(ImageView.ScaleType.FIT_XY);
                if (Build.VERSION.SDK_INT < 14) {
                    this.statePanel.findViewById(R.id.state_content).setBackgroundColor(STATE_COLORS_BG[1]);
                    this.statePanel.findViewById(R.id.state_shadow).setBackgroundColor(STATE_COLORS_SHADOW[1]);
                } else {
                    animateColor(this.statePanel.findViewById(R.id.state_content).getBackground(), "color", Integer.valueOf(STATE_COLORS_BG[1]));
                    animateColor(this.statePanel.findViewById(R.id.state_shadow).getBackground(), "color", Integer.valueOf(STATE_COLORS_SHADOW[1]));
                }
                animateColor(this.statePanel.findViewById(R.id.state_text), "textColor", Integer.valueOf(((TextView) this.statePanel.findViewById(R.id.state_text)).getCurrentTextColor()), Integer.valueOf(STATE_COLORS_TEXT[1]));
                ((ImageView) this.statePanel.findViewById(R.id.state_progress)).setColorFilter(STATE_COLORS_PROGRESS[1]);
                showStatePanel(initial ? false : true);
                break;
            case 3:
                ((TextView) this.statePanel.findViewById(R.id.state_text)).setText(R.string.state_connected);
                ((ImageView) this.statePanel.findViewById(R.id.state_progress)).setImageResource(R.drawable.ic_messages_loaded);
                ((ImageView) this.statePanel.findViewById(R.id.state_progress)).setScaleType(ImageView.ScaleType.CENTER);
                if (Build.VERSION.SDK_INT < 14) {
                    this.statePanel.findViewById(R.id.state_content).setBackgroundColor(STATE_COLORS_BG[2]);
                    this.statePanel.findViewById(R.id.state_shadow).setBackgroundColor(STATE_COLORS_SHADOW[2]);
                } else {
                    animateColor(this.statePanel.findViewById(R.id.state_content).getBackground(), "color", Integer.valueOf(STATE_COLORS_BG[2]));
                    animateColor(this.statePanel.findViewById(R.id.state_shadow).getBackground(), "color", Integer.valueOf(STATE_COLORS_SHADOW[2]));
                }
                animateColor(this.statePanel.findViewById(R.id.state_text), "textColor", Integer.valueOf(((TextView) this.statePanel.findViewById(R.id.state_text)).getCurrentTextColor()), Integer.valueOf(STATE_COLORS_TEXT[2]));
                ((ImageView) this.statePanel.findViewById(R.id.state_progress)).setColorFilter(STATE_COLORS_PROGRESS[2]);
                hideStatePanel();
                break;
        }
    }

    private void showStatePanel(boolean animated) {
        if (this.delayedHideState != null) {
            this.statePanel.removeCallbacks(this.delayedHideState);
            this.delayedHideState = null;
        }
        if (this.statePanel.getVisibility() != 0) {
            this.statePanel.setVisibility(0);
            if (animated && Build.VERSION.SDK_INT >= 14) {
                AnimatorSet set = new AnimatorSet();
                set.playTogether(ObjectAnimator.ofFloat(this.statePanel, "alpha", 0.0f, 1.0f), ObjectAnimator.ofFloat(this.statePanel, "translationY", -Global.scale(38.0f), 0.0f));
                set.setDuration(300L);
                set.setInterpolator(new AccelerateDecelerateInterpolator());
                set.addListener(new AnimatorListenerAdapter() { // from class: com.vkontakte.android.fragments.DialogsFragment.7
                    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                    public void onAnimationEnd(Animator anim) {
                        DialogsFragment.this.list.setPadding(0, Global.scale(38.0f), 0, 0);
                        DialogsFragment.this.list.setTranslationY(0.0f);
                    }
                });
                set.start();
                return;
            }
            this.list.setPadding(0, Global.scale(38.0f), 0, 0);
        }
    }

    private void hideStatePanel() {
        this.delayedHideState = new Runnable() { // from class: com.vkontakte.android.fragments.DialogsFragment.8
            @Override // java.lang.Runnable
            public void run() {
                DialogsFragment.this.list.setPadding(0, 0, 0, 0);
                if (Build.VERSION.SDK_INT < 14) {
                    DialogsFragment.this.statePanel.setVisibility(8);
                    DialogsFragment.this.list.setPadding(0, 0, 0, 0);
                } else {
                    AnimatorSet set = new AnimatorSet();
                    Animator[] animatorArr = new Animator[3];
                    animatorArr[0] = ObjectAnimator.ofFloat(DialogsFragment.this.statePanel, "alpha", 1.0f, 0.0f);
                    animatorArr[1] = ObjectAnimator.ofFloat(DialogsFragment.this.statePanel, "translationY", 0.0f, -Global.scale(38.0f));
                    ListView listView = DialogsFragment.this.list;
                    float[] fArr = new float[2];
                    fArr[0] = Math.max(0, DialogsFragment.this.list.getChildCount() > 0 ? DialogsFragment.this.list.getChildAt(0).getTop() : 0);
                    fArr[1] = 0.0f;
                    animatorArr[2] = ObjectAnimator.ofFloat(listView, "translationY", fArr);
                    set.playTogether(animatorArr);
                    set.setDuration(300L);
                    set.setInterpolator(new AccelerateDecelerateInterpolator());
                    set.addListener(new AnimatorListenerAdapter() { // from class: com.vkontakte.android.fragments.DialogsFragment.8.1
                        @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
                        public void onAnimationEnd(Animator anim) {
                            DialogsFragment.this.statePanel.setVisibility(8);
                        }
                    });
                    set.start();
                    DialogsFragment.this.list.setPadding(0, 0, 0, 0);
                    DialogsFragment.this.list.scrollBy(0, 5);
                    DialogsFragment.this.list.scrollBy(0, -5);
                }
                DialogsFragment.this.delayedHideState = null;
            }
        };
        this.statePanel.postDelayed(this.delayedHideState, 1500L);
    }

    private void animateColor(Object target, String method, Object... values) {
        if (Build.VERSION.SDK_INT < 14) {
            try {
                target.getClass().getMethod("set" + Character.toUpperCase(method.charAt(0)) + method.substring(1), Integer.TYPE).invoke(target, values[values.length - 1]);
                return;
            } catch (Exception x) {
                Log.w("vk", x);
                return;
            }
        }
        Animator anim = ObjectAnimator.ofObject(target, method, new ArgbEvaluator(), values);
        anim.setDuration(150L);
        anim.setInterpolator(new AccelerateDecelerateInterpolator());
        anim.start();
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        this.searchView.onCreateOptionsMenu(menu);
        if (!getArguments().getBoolean("select", false)) {
            MenuItem write = menu.add(0, R.id.newpost, 0, R.string.open_chat);
            write.setShowAsAction(2);
            write.setIcon(R.drawable.ic_ab_write);
            if (this.mFabHelper != null) {
                this.mFabHelper.attach(this.contentWrap);
                this.mFabHelper.setData(write, this);
                this.mOnScrollListeners.addOnScrollListener(this.mFabHelper.attachToScroll());
            }
        }
        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override // android.app.Fragment, com.vkontakte.android.ui.FABHelper.OnOptionItemSelectedListener
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.newpost) {
            Bundle args = new Bundle();
            args.putBoolean("select", true);
            Intent intent = new Intent(getActivity(), (Class<?>) FragmentWrapperActivity.class);
            intent.putExtra("class", "CreateChatFragment");
            intent.putExtra("args", args);
            startActivityForResult(intent, WRITE_RESULT);
        }
        return true;
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return this.contentView;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void search(String q) {
        this.searchQuery = q;
        this.error.setVisibility(8);
        if (q == null) {
            this.displayItems = this.dlgs;
            this.moreAvailable = true;
            updateList();
            this.error.setVisibility(8);
            this.contentWrap.setVisibility(0);
            this.emptyView.setText(R.string.no_messages);
            this.emptyView.setButtonVisible(true);
            if (this.dlgs.size() == 0) {
                this.contentWrap.setVisibility(8);
                loadData(true);
                return;
            }
            return;
        }
        this.emptyView.setText(R.string.nothing_found);
        this.emptyView.setButtonVisible(false);
        this.searchResults = new ArrayList<>();
        this.displayItems = this.searchResults;
        updateList();
        loadData(true);
        this.contentWrap.setVisibility(8);
        this.progress.setVisibility(0);
    }

    public void loadData(final boolean refresh) {
        if (!this.dataLoading) {
            if (this.moreAvailable || refresh) {
                this.dataLoading = true;
                if (this.searchQuery == null) {
                    Messages.getDialogs(refresh ? 0 : this.dlgs.size(), 20, new Messages.GetDialogsCallback() { // from class: com.vkontakte.android.fragments.DialogsFragment.9
                        @Override // com.vkontakte.android.data.Messages.GetDialogsCallback
                        public void onDialogsLoaded(final ArrayList<DialogEntry> rdlgs) {
                            DialogsFragment.this.dataLoading = false;
                            if (rdlgs != null && DialogsFragment.this.getActivity() != null) {
                                DialogsFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.DialogsFragment.9.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        if (DialogsFragment.this.searchQuery == null) {
                                            if (refresh) {
                                                DialogsFragment.this.dlgs.clear();
                                            }
                                            int prevSize = DialogsFragment.this.dlgs.size();
                                            DialogsFragment.this.dlgs.addAll(rdlgs);
                                            DialogsFragment.this.updateList();
                                            if (rdlgs.size() == 0) {
                                                DialogsFragment.this.moreAvailable = false;
                                            } else {
                                                DialogsFragment.this.moreAvailable = true;
                                            }
                                            DialogsFragment.this.footerView.setVisible(DialogsFragment.this.moreAvailable);
                                            if (DialogsFragment.this.contentWrap.getVisibility() != 0) {
                                                ViewUtils.setVisibilityAnimated(DialogsFragment.this.contentWrap, 0);
                                                ViewUtils.setVisibilityAnimated(DialogsFragment.this.progress, 8);
                                            }
                                            if (prevSize == 0) {
                                                DialogsFragment.this.updateNonFriendsOnlines();
                                            }
                                        }
                                    }
                                });
                            }
                        }

                        @Override // com.vkontakte.android.data.Messages.GetDialogsCallback
                        public void onError(final int ecode, final String emsg) {
                            DialogsFragment.this.dataLoading = false;
                            if (DialogsFragment.this.getActivity() != null) {
                                DialogsFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.DialogsFragment.9.2
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        if (DialogsFragment.this.searchQuery == null) {
                                            if (DialogsFragment.this.dlgs.size() == 0) {
                                                DialogsFragment.this.error.setErrorInfo(ecode, emsg);
                                                ViewUtils.setVisibilityAnimated(DialogsFragment.this.error, 0);
                                                ViewUtils.setVisibilityAnimated(DialogsFragment.this.progress, 8);
                                                return;
                                            }
                                            APIUtils.showErrorToast(DialogsFragment.this.getActivity(), ecode, emsg);
                                        }
                                    }
                                });
                            }
                        }
                    });
                } else {
                    Messages.search(this.searchQuery, refresh ? 0 : this.searchResults.size(), 20, new Messages.SearchCallback() { // from class: com.vkontakte.android.fragments.DialogsFragment.10
                        @Override // com.vkontakte.android.data.Messages.SearchCallback
                        public void onError(final int ecode, final String emsg) {
                            DialogsFragment.this.dataLoading = false;
                            if (DialogsFragment.this.getActivity() != null) {
                                DialogsFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.DialogsFragment.10.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        if (DialogsFragment.this.searchQuery != null) {
                                            if (DialogsFragment.this.searchResults.size() == 0) {
                                                DialogsFragment.this.error.setErrorInfo(ecode, emsg);
                                                ViewUtils.setVisibilityAnimated(DialogsFragment.this.error, 0);
                                                ViewUtils.setVisibilityAnimated(DialogsFragment.this.progress, 8);
                                                return;
                                            }
                                            APIUtils.showErrorToast(DialogsFragment.this.getActivity(), ecode, emsg);
                                        }
                                    }
                                });
                            }
                        }

                        @Override // com.vkontakte.android.data.Messages.SearchCallback
                        public void onDialogsLoaded(final ArrayList<DialogEntry> dlgs, final int total) {
                            DialogsFragment.this.dataLoading = false;
                            if (dlgs != null && DialogsFragment.this.getActivity() != null) {
                                DialogsFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.DialogsFragment.10.2
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        if (DialogsFragment.this.searchQuery != null) {
                                            if (refresh) {
                                                DialogsFragment.this.searchResults.clear();
                                            }
                                            DialogsFragment.this.searchResults.addAll(dlgs);
                                            DialogsFragment.this.updateList();
                                            if (dlgs.size() == 0 || DialogsFragment.this.searchResults.size() >= total) {
                                                DialogsFragment.this.moreAvailable = false;
                                            } else {
                                                DialogsFragment.this.moreAvailable = true;
                                            }
                                            DialogsFragment.this.footerView.setVisible(DialogsFragment.this.moreAvailable);
                                            if (DialogsFragment.this.contentWrap.getVisibility() != 0) {
                                                ViewUtils.setVisibilityAnimated(DialogsFragment.this.contentWrap, 0);
                                                ViewUtils.setVisibilityAnimated(DialogsFragment.this.progress, 8);
                                            }
                                        }
                                    }
                                });
                            }
                        }
                    });
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateNonFriendsOnlines() {
        ArrayList<Integer> ids = new ArrayList<>();
        for (DialogEntry dlg : this.dlgs) {
            if (dlg.profile.uid > 0 && dlg.profile.uid < 2000000000 && !Friends.isFriend(dlg.profile.uid)) {
                ids.add(Integer.valueOf(dlg.profile.uid));
            }
        }
        if (ids.size() > 0) {
            new GetOnlines(ids).setCallback(new SimpleCallback<HashMap<Integer, Integer>>() { // from class: com.vkontakte.android.fragments.DialogsFragment.11
                @Override // com.vkontakte.android.api.Callback
                public void success(HashMap<Integer, Integer> onlines) {
                    for (DialogEntry dlg2 : DialogsFragment.this.dlgs) {
                        if (onlines.containsKey(Integer.valueOf(dlg2.profile.uid))) {
                            dlg2.profile.online = onlines.get(Integer.valueOf(dlg2.profile.uid)).intValue();
                        }
                    }
                    DialogsFragment.this.updateList();
                }
            }).setBackground(true).exec(getActivity());
        }
    }

    public void setListener(SelectionListener l) {
        this.selListener = l;
        if (this.suggester != null) {
            this.suggester.setSelectionListener(l);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateList() {
        if (getActivity() != null) {
            getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.DialogsFragment.12
                @Override // java.lang.Runnable
                public void run() {
                    DialogsFragment.this.preventDuplicates();
                    if (DialogsFragment.this.dlgs.size() > 0) {
                        DialogsFragment.this.error.setVisibility(8);
                    }
                    DialogsFragment.this.adapter.notifyDataSetChanged();
                    DialogsFragment.this.imgLoader.updateImages();
                }
            });
        }
    }

    @Override // android.app.Fragment
    public void onActivityResult(int reqCode, int resCode, Intent data) {
        if (reqCode == WRITE_RESULT) {
            if (resCode == -1) {
                UserProfile profile = (UserProfile) data.getParcelableExtra("user");
                Bundle args = new Bundle();
                args.putInt("id", profile.uid);
                args.putCharSequence("title", profile.fullName);
                if (profile.uid < 2000000000) {
                    args.putCharSequence("photo", profile.photo);
                }
                Navigate.to("ChatFragment", args, getActivity());
            } else if (resCode == 1) {
                Intent intent = new Intent(getActivity(), (Class<?>) FragmentWrapperActivity.class);
                intent.putExtra("class", "CreateChatFragment");
                Bundle args2 = new Bundle();
                args2.putBoolean("chat", true);
                intent.putExtra("args", args2);
                startActivityForResult(intent, SELECT_MEMBERS_RESULT);
            }
        }
        if (reqCode == SELECT_MEMBERS_RESULT) {
            if (resCode == -1) {
                ArrayList<UserProfile> users = data.getParcelableArrayListExtra("users");
                this.selectedTempUsers = users;
                Bundle args3 = new Bundle();
                args3.putParcelableArrayList("users", users);
                args3.putBoolean("create", true);
                Intent intent2 = new Intent(getActivity(), (Class<?>) FragmentWrapperActivity.class);
                intent2.putExtra("class", "ChatMembersFragment");
                intent2.putExtra("args", args3);
                startActivityForResult(intent2, CREATE_CHAT_RESULT);
            } else {
                Bundle args4 = new Bundle();
                args4.putBoolean("select", true);
                Intent intent3 = new Intent(getActivity(), (Class<?>) FragmentWrapperActivity.class);
                intent3.putExtra("class", "CreateChatFragment");
                intent3.putExtra("args", args4);
                startActivityForResult(intent3, WRITE_RESULT);
                getActivity().overridePendingTransition(R.anim.activity_close_enter, R.anim.activity_close_exit);
            }
        }
        if (reqCode == CREATE_CHAT_RESULT && resCode != -1) {
            Intent intent4 = new Intent(getActivity(), (Class<?>) FragmentWrapperActivity.class);
            intent4.putExtra("class", "CreateChatFragment");
            Bundle args5 = new Bundle();
            if (this.selectedTempUsers != null) {
                args5.putParcelableArrayList("selected", this.selectedTempUsers);
            }
            args5.putBoolean("chat", true);
            intent4.putExtra("args", args5);
            startActivityForResult(intent4, SELECT_MEMBERS_RESULT);
            this.selectedTempUsers = null;
            getActivity().overridePendingTransition(R.anim.activity_close_enter, R.anim.activity_close_exit);
        }
    }

    private class DialogsAdapter extends BaseAdapter {
        private DialogsAdapter() {
        }

        /* synthetic */ DialogsAdapter(DialogsFragment x0, AnonymousClass1 x1) {
            this();
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return DialogsFragment.this.displayItems.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int arg0) {
            return null;
        }

        @Override // android.widget.Adapter
        public long getItemId(int arg0) {
            return 0L;
        }

        @Override // android.widget.Adapter
        public View getView(int pos, View convertView, ViewGroup arg2) {
            DialogEntryView v;
            if (convertView == null) {
                v = new DialogEntryView(DialogsFragment.this.getActivity());
            } else {
                v = (DialogEntryView) convertView;
            }
            DialogEntry e = (DialogEntry) DialogsFragment.this.displayItems.get(pos);
            v.setData(e);
            if (e.profile != null && DialogsFragment.this.imgLoader.isAlreadyLoaded(e.profile.photo)) {
                v.setImages(DialogsFragment.this.imgLoader.get(e.profile.photo), 0);
            } else {
                v.setImages(null, 0);
            }
            if (e.lastMessage.out) {
                if (DialogsFragment.this.imgLoader.isAlreadyLoaded(DialogsFragment.this.getActivity().getSharedPreferences(null, 0).getString("userphoto", ""))) {
                    v.setImages(DialogsFragment.this.imgLoader.get(DialogsFragment.this.getActivity().getSharedPreferences(null, 0).getString("userphoto", "")), 1);
                } else {
                    v.setImages(null, 1);
                }
            } else if (e.profile.uid > 2000000000) {
                if (DialogsFragment.this.imgLoader.isAlreadyLoaded(e.lastMessagePhoto)) {
                    v.setImages(DialogsFragment.this.imgLoader.get(e.lastMessagePhoto), 1);
                } else {
                    v.setImages(null, 1);
                }
            }
            return v;
        }
    }

    private class DialogsPhotosAdapter implements ListImageLoaderAdapter {
        private DialogsPhotosAdapter() {
        }

        /* synthetic */ DialogsPhotosAdapter(DialogsFragment x0, AnonymousClass1 x1) {
            this();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return DialogsFragment.this.displayItems.size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            return (((DialogEntry) DialogsFragment.this.displayItems.get(item)).lastMessage.out || ((DialogEntry) DialogsFragment.this.displayItems.get(item)).profile.uid > 2000000000) ? 2 : 1;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            DialogEntry e = (DialogEntry) DialogsFragment.this.displayItems.get(item);
            if (image == 0) {
                return e.profile.photo;
            }
            if (image != 1) {
                return null;
            }
            if (e.lastMessage.out) {
                return DialogsFragment.this.getActivity().getSharedPreferences(null, 0).getString("userphoto", "");
            }
            if (e.profile.uid > 2000000000) {
                return e.lastMessagePhoto;
            }
            return null;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            int item2 = item + DialogsFragment.this.list.getHeaderViewsCount();
            if (item2 >= DialogsFragment.this.list.getFirstVisiblePosition() && item2 <= DialogsFragment.this.list.getLastVisiblePosition()) {
                View v = DialogsFragment.this.list.getChildAt(item2 - DialogsFragment.this.list.getFirstVisiblePosition());
                if (DialogsFragment.this.getActivity() != null && v != null && (v instanceof DialogEntryView)) {
                    ((DialogEntryView) v).setImages(bitmap, image);
                }
            }
        }
    }

    @Override // android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> arg0, View arg1, int pos, long arg3) {
        int pos2 = pos - this.list.getHeaderViewsCount();
        if (pos2 >= 0) {
            DialogEntry e = this.displayItems.get(pos2);
            if (this.selListener != null) {
                this.selListener.onItemSelected(e);
                return;
            }
            if (this.searchQuery == null) {
                Bundle args = new Bundle();
                args.putInt("id", e.profile.uid);
                args.putCharSequence("title", e.profile.fullName);
                if (e.profile.uid < 2000000000) {
                    args.putCharSequence("photo", e.profile.photo);
                }
                Navigate.to("ChatFragment", args, getActivity());
                return;
            }
            Bundle args2 = new Bundle();
            args2.putInt("id", e.profile.uid);
            args2.putCharSequence("title", e.profile.fullName);
            if (e.profile.uid < 2000000000) {
                args2.putCharSequence("photo", e.profile.photo);
            }
            args2.putParcelable("from_search", e.lastMessage);
            Navigate.to("ChatFragment", args2, getActivity());
        }
    }

    @Override // android.widget.AdapterView.OnItemLongClickListener
    public boolean onItemLongClick(AdapterView<?> arg0, View arg1, int pos, long arg3) {
        int pos2;
        if (this.selListener != null || this.searchQuery != null || (pos2 = pos - this.list.getHeaderViewsCount()) < 0) {
            return false;
        }
        final DialogEntry e = this.displayItems.get(pos2);
        new VKAlertDialog.Builder(getActivity()).setItems(new String[]{getString(R.string.clear_messages_history), getString(R.string.chat_add_shortcut)}, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.DialogsFragment.13
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                if (which == 0) {
                    DialogsFragment.this.confirmAndClearHistory(e);
                }
                if (which == 1) {
                    DialogsFragment.this.createShortcut(e);
                }
            }
        }).show();
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void confirmAndClearHistory(final DialogEntry e) {
        new VKAlertDialog.Builder(getActivity()).setTitle(R.string.confirm).setMessage(R.string.clear_messages_history_confirm).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.DialogsFragment.14
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                DialogsFragment.this.doClearHistory(e);
            }
        }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doClearHistory(final DialogEntry e) {
        new MessagesDeleteDialog(e.profile.uid).setCallback(new ResultlessCallback(getActivity()) { // from class: com.vkontakte.android.fragments.DialogsFragment.15
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                DialogsFragment.this.dlgs.remove(e);
                Messages.removeDialog(e.profile.uid);
                DialogsFragment.this.updateList();
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void createShortcut(final DialogEntry e) {
        new Thread(new Runnable() { // from class: com.vkontakte.android.fragments.DialogsFragment.16
            @Override // java.lang.Runnable
            public void run() {
                Intent intent = Messages.getShortcutIntent(e.profile);
                VKApplication.context.sendBroadcast(intent);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void preventDuplicates() {
        ArrayList<Integer> ids = new ArrayList<>();
        Iterator<DialogEntry> itr = this.dlgs.iterator();
        while (itr.hasNext()) {
            DialogEntry de = itr.next();
            if (ids.contains(Integer.valueOf(de.lastMessage.peer))) {
                itr.remove();
            } else {
                ids.add(Integer.valueOf(de.lastMessage.peer));
            }
        }
    }
}

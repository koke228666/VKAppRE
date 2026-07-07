package com.vkontakte.android.fragments;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.support.v4.view.ViewCompat;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import com.vkontakte.android.ChatUser;
import com.vkontakte.android.FragmentWrapperActivity;
import com.vkontakte.android.Global;
import com.vkontakte.android.ImagePickerActivity;
import com.vkontakte.android.Log;
import com.vkontakte.android.LongPollService;
import com.vkontakte.android.MultiSectionImageLoaderAdapter;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.TimeUtils;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.account.AccountSetSilenceMode;
import com.vkontakte.android.api.messages.MessagesAddChatUser;
import com.vkontakte.android.api.messages.MessagesCreateChat;
import com.vkontakte.android.api.messages.MessagesDeleteChatPhoto;
import com.vkontakte.android.api.messages.MessagesEditChat;
import com.vkontakte.android.api.messages.MessagesRemoveChatUser;
import com.vkontakte.android.api.users.GetOnlines;
import com.vkontakte.android.cache.Cache;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.data.Messages;
import com.vkontakte.android.ui.MultiSectionAdapter;
import com.vkontakte.android.ui.OverlayTextView;
import com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper;
import com.vkontakte.android.upload.ChatPhotoUploadTask;
import com.vkontakte.android.upload.Upload;
import java.util.ArrayList;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
public class ChatMembersFragment extends VKFragment {
    private static final int INVITE_RESULT = 38920;
    private static final int PHOTO_RESULT = 38919;
    private ChatMembersAdapter adapter;
    private int admin;
    private String chatPhoto;
    private boolean create;
    private TextView dndText;
    private FrameLayout dndView;
    private int id;
    private ListImageLoaderWrapper imgLoader;
    private OverlayTextView inviteBtn;
    private OverlayTextView leaveBtn;
    private ListView list;
    private Switch notifySwitch;
    private FrameLayout notifyView;
    private TextView returnText;
    private View sendBtn;
    private EditText titleEdit;
    private View titleView;
    private ProgressDialog uploadProgress;
    private ArrayList<ChatUser> chatUsers = new ArrayList<>();
    private boolean left = false;
    private int uploadID = -1;
    private BroadcastReceiver receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.fragments.ChatMembersFragment.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (LongPollService.ACTION_CHAT_CHANGED.equals(intent.getAction())) {
                int cid = intent.getIntExtra("id", 0);
                Log.i("vk", "Received chat changed: " + cid);
                if (cid == ChatMembersFragment.this.id) {
                    ChatMembersFragment.this.updateChatUsers();
                    ChatMembersFragment.this.updateSettings();
                }
            }
            if (Upload.ACTION_UPLOAD_PROGRESS.equals(intent.getAction())) {
                int id = intent.getIntExtra("id", 0);
                if (id == ChatMembersFragment.this.uploadID) {
                    int done = intent.getIntExtra("done", 0);
                    int total = intent.getIntExtra("total", 0);
                    if (ChatMembersFragment.this.uploadProgress != null) {
                        ChatMembersFragment.this.uploadProgress.setIndeterminate(false);
                        ChatMembersFragment.this.uploadProgress.setMax(total);
                        ChatMembersFragment.this.uploadProgress.setProgress(done);
                    }
                }
            }
            if (Upload.ACTION_UPLOAD_DONE.equals(intent.getAction())) {
                int id2 = intent.getIntExtra("id", 0);
                if (id2 == ChatMembersFragment.this.uploadID && ChatMembersFragment.this.uploadProgress != null) {
                    ChatMembersFragment.this.uploadProgress.dismiss();
                    ChatMembersFragment.this.uploadProgress = null;
                }
            }
            if (Upload.ACTION_UPLOAD_FAILED.equals(intent.getAction())) {
                int id3 = intent.getIntExtra("id", 0);
                if (id3 == ChatMembersFragment.this.uploadID) {
                    if (ChatMembersFragment.this.uploadProgress != null) {
                        ChatMembersFragment.this.uploadProgress.dismiss();
                        ChatMembersFragment.this.uploadProgress = null;
                    }
                    new AlertDialog.Builder(ChatMembersFragment.this.getActivity()).setTitle(R.string.error).setMessage(R.string.uploading_photo_err_notify).setPositiveButton(R.string.ok, (DialogInterface.OnClickListener) null).show();
                }
            }
        }
    };

    @Override // android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        this.create = getArguments().getBoolean("create");
        this.list = new ListView(act);
        if (!this.create) {
            View fv = new View(act) { // from class: com.vkontakte.android.fragments.ChatMembersFragment.2
                @Override // android.view.View
                public void onMeasure(int wms, int hms) {
                    setMeasuredDimension(5, Global.scale(10.0f));
                }
            };
            this.list.addFooterView(fv, null, false);
        }
        ListView listView = this.list;
        ChatMembersAdapter chatMembersAdapter = new ChatMembersAdapter();
        this.adapter = chatMembersAdapter;
        listView.setAdapter((ListAdapter) chatMembersAdapter);
        this.list.setDividerHeight(0);
        this.list.setSelector(new ColorDrawable(0));
        this.list.setBackgroundColor(-2039584);
        this.list.setCacheColorHint(-2039584);
        this.id = getArguments().getInt("id");
        this.admin = getArguments().getInt("admin");
        getActivity().getWindow().setSoftInputMode(32);
        this.list.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.vkontakte.android.fragments.ChatMembersFragment.3
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> arg0, View arg1, int pos, long arg3) {
                int[] p = ChatMembersFragment.this.adapter.resolveIndex(pos);
                int section = p[0];
                int item = p[1];
                if (section == 1) {
                    if (item == 0) {
                        ChatMembersFragment.this.notifySwitch.setChecked(ChatMembersFragment.this.notifySwitch.isChecked() ? false : true);
                    }
                    if (item == 1) {
                        ChatMembersFragment.this.showDndDialog();
                    }
                }
                if (section == 2) {
                    if (item >= ChatMembersFragment.this.chatUsers.size()) {
                        ChatMembersFragment.this.showFriendPicker();
                    } else {
                        Bundle args = new Bundle();
                        args.putInt("id", ((ChatUser) ChatMembersFragment.this.chatUsers.get(item)).user.uid);
                        Navigate.to("ProfileFragment", args, ChatMembersFragment.this.getActivity());
                    }
                }
                if (section == 3) {
                    ChatMembersFragment.this.leaveChat();
                }
            }
        });
        this.imgLoader = new ListImageLoaderWrapper(new ChatMembersPhotosAdapter(), this.list, (ListImageLoaderWrapper.Listener) null);
        this.titleView = View.inflate(getActivity(), R.layout.chat_title_edit, null);
        this.titleEdit = (EditText) this.titleView.findViewById(R.id.chat_edit_title);
        this.titleEdit.setText(getArguments().getCharSequence("title"));
        this.titleEdit.setImeOptions(6);
        this.titleEdit.setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: com.vkontakte.android.fragments.ChatMembersFragment.4
            @Override // android.widget.TextView.OnEditorActionListener
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (ChatMembersFragment.this.create) {
                    ChatMembersFragment.this.createChat();
                } else {
                    ChatMembersFragment.this.setChatTitle(ChatMembersFragment.this.titleEdit.getText().toString());
                    InputMethodManager imm = (InputMethodManager) ChatMembersFragment.this.getActivity().getSystemService("input_method");
                    imm.hideSoftInputFromWindow(ChatMembersFragment.this.getActivity().getCurrentFocus().getWindowToken(), 0);
                    ChatMembersFragment.this.getActivity().getCurrentFocus().clearFocus();
                }
                return true;
            }
        });
        this.titleEdit.setPadding(this.titleEdit.getPaddingLeft() + Global.scale(16.0f), this.titleEdit.getPaddingTop() + Global.scale(8.0f), this.titleEdit.getPaddingRight() + Global.scale(16.0f), this.titleEdit.getPaddingBottom() + Global.scale(8.0f));
        this.inviteBtn = new OverlayTextView(act);
        this.inviteBtn.setText(R.string.chat_add_member);
        this.inviteBtn.setTextSize(1, 18.0f);
        this.inviteBtn.setGravity(17);
        this.inviteBtn.setBackgroundResource(R.drawable.bg_post_comments_btm);
        this.inviteBtn.setOverlayPadding(this.inviteBtn.getPaddingLeft(), this.inviteBtn.getPaddingTop(), this.inviteBtn.getPaddingRight(), this.inviteBtn.getPaddingBottom());
        this.inviteBtn.setPadding(this.inviteBtn.getPaddingLeft() + Global.scale(16.0f), this.inviteBtn.getPaddingTop() + Global.scale(10.0f), this.inviteBtn.getPaddingRight() + Global.scale(16.0f), this.inviteBtn.getPaddingBottom() + Global.scale(10.0f));
        this.inviteBtn.setTextColor(-13070905);
        this.inviteBtn.setOverlay(R.drawable.highlight);
        this.leaveBtn = new OverlayTextView(act);
        this.leaveBtn.setText(R.string.chat_leave);
        this.leaveBtn.setTextSize(1, 18.0f);
        this.leaveBtn.setGravity(17);
        this.leaveBtn.setBackgroundResource(R.drawable.bg_post);
        this.leaveBtn.setOverlayPadding(this.leaveBtn.getPaddingLeft(), this.leaveBtn.getPaddingTop(), this.leaveBtn.getPaddingRight(), this.leaveBtn.getPaddingBottom());
        this.leaveBtn.setPadding(this.leaveBtn.getPaddingLeft() + Global.scale(16.0f), this.leaveBtn.getPaddingTop() + Global.scale(10.0f), this.leaveBtn.getPaddingRight() + Global.scale(16.0f), this.leaveBtn.getPaddingBottom() + Global.scale(10.0f));
        this.leaveBtn.setTextColor(-2082246);
        this.leaveBtn.setOverlay(R.drawable.highlight);
        this.returnText = new TextView(act);
        this.returnText.setTextColor(-8026747);
        this.returnText.setTextSize(1, 18.0f);
        this.returnText.setGravity(17);
        this.returnText.setPadding(Global.scale(20.0f), Global.scale(20.0f), Global.scale(20.0f), Global.scale(20.0f));
        this.returnText.setText(R.string.return_to_chat_explain);
        LinearLayout nview = new LinearLayout(act);
        nview.setOrientation(0);
        TextView nv = new TextView(act);
        nv.setTextSize(1, 18.0f);
        nv.setTextColor(ViewCompat.MEASURED_STATE_MASK);
        nv.setText(R.string.chat_sound);
        nview.addView(nv, new LinearLayout.LayoutParams(-1, Global.scale(28.0f), 1.0f));
        Switch sw = (Switch) View.inflate(getActivity(), R.layout.sliding_switch, null);
        sw.setTextOn(getString(R.string.on).toUpperCase());
        sw.setTextOff(getString(R.string.off).toUpperCase());
        sw.setTextColor(-1);
        sw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.vkontakte.android.fragments.ChatMembersFragment.5
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                ChatMembersFragment.this.setMute(!isChecked);
            }
        });
        new ColorStateList(new int[][]{new int[0]}, new int[]{-1});
        this.notifySwitch = sw;
        nview.addView(sw, new LinearLayout.LayoutParams(-2, Global.scale(24.0f)));
        nview.setPadding(nview.getPaddingLeft() + Global.scale(16.0f), nview.getPaddingTop() + Global.scale(10.0f), nview.getPaddingRight() + Global.scale(16.0f), nview.getPaddingBottom() + Global.scale(10.0f));
        this.notifyView = new FrameLayout(act);
        this.notifyView.setBackgroundResource(R.drawable.bg_post_comments_top);
        this.notifyView.addView(nview);
        View hl1 = new View(act);
        hl1.setBackgroundResource(R.drawable.highlight);
        this.notifyView.addView(hl1);
        LinearLayout dview = new LinearLayout(act);
        dview.setOrientation(0);
        TextView dv = new TextView(act);
        dv.setTextSize(1, 18.0f);
        dv.setTextColor(ViewCompat.MEASURED_STATE_MASK);
        dv.setText(R.string.chat_dnd);
        this.dndText = new TextView(act);
        this.dndText.setTextSize(1, 18.0f);
        this.dndText.setTextColor(-13070905);
        this.dndText.setText("qwe");
        dview.addView(dv, new LinearLayout.LayoutParams(-1, Global.scale(28.0f), 1.0f));
        dview.addView(this.dndText, new LinearLayout.LayoutParams(-2, Global.scale(28.0f)));
        dview.setPadding(dview.getPaddingLeft() + Global.scale(16.0f), dview.getPaddingTop() + Global.scale(10.0f), dview.getPaddingRight() + Global.scale(16.0f), dview.getPaddingBottom() + Global.scale(10.0f));
        this.dndView = new FrameLayout(act);
        this.dndView.setBackgroundResource(R.drawable.bg_post_comments_btm);
        this.dndView.addView(dview);
        View hl2 = new View(act);
        hl2.setBackgroundResource(R.drawable.highlight);
        this.dndView.addView(hl2);
        setTitle(this.create ? R.string.create_conversation : R.string.chat_members);
        if (this.create) {
            ArrayList<UserProfile> users = getArguments().getParcelableArrayList("users");
            UserProfile cur = new UserProfile();
            cur.uid = Global.uid;
            cur.fullName = act.getSharedPreferences(null, 0).getString("username", "");
            cur.photo = act.getSharedPreferences(null, 0).getString("userphoto", "");
            for (UserProfile p : users) {
                ChatUser cu = new ChatUser();
                cu.user = p;
                cu.inviter = cur;
                this.chatUsers.add(cu);
                updateList();
            }
            this.sendBtn = View.inflate(act, R.layout.ab_done_right, null);
            ((TextView) this.sendBtn.findViewById(R.id.ab_done_text)).setText(R.string.create);
            this.sendBtn.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.ChatMembersFragment.6
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    ChatMembersFragment.this.createChat();
                }
            });
            setHasOptionsMenu(true);
        } else {
            updateChatUsers();
        }
        updateSettings();
        this.titleView.findViewById(R.id.chat_edit_photo).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.ChatMembersFragment.7
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Intent intent = new Intent(ChatMembersFragment.this.getActivity(), (Class<?>) ImagePickerActivity.class);
                intent.putExtra("allow_album", false);
                intent.putExtra("limit", 1);
                if (ChatMembersFragment.this.chatPhoto != null && ChatMembersFragment.this.chatPhoto.length() > 0 && !ChatMembersFragment.this.chatPhoto.startsWith("M")) {
                    ArrayList<String> al = new ArrayList<>();
                    al.add(ChatMembersFragment.this.getString(R.string.delete));
                    intent.putExtra("custom", al);
                }
                intent.putExtra("no_thumbs", true);
                ChatMembersFragment.this.startActivityForResult(intent, ChatMembersFragment.PHOTO_RESULT);
            }
        });
        if (!this.create) {
            IntentFilter filter = new IntentFilter();
            filter.addAction(LongPollService.ACTION_CHAT_CHANGED);
            filter.addAction(Upload.ACTION_UPLOAD_DONE);
            filter.addAction(Upload.ACTION_UPLOAD_PROGRESS);
            filter.addAction(Upload.ACTION_UPLOAD_FAILED);
            VKApplication.context.registerReceiver(this.receiver, filter, "com.vkontakte.android.permission.ACCESS_DATA", null);
            return;
        }
        this.titleView.findViewById(R.id.chat_edit_photo).setVisibility(8);
        this.titleView.findViewById(R.id.chat_edit_stitle).setVisibility(8);
    }

    @Override // android.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        if (!this.create) {
            try {
                VKApplication.context.unregisterReceiver(this.receiver);
            } catch (Exception e) {
            }
        }
    }

    @Override // android.app.Fragment
    public void onPause() {
        super.onPause();
        this.imgLoader.deactivate();
    }

    @Override // android.app.Fragment
    public void onResume() {
        super.onResume();
        this.imgLoader.activate();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateChatUsers() {
        Messages.getChatUsers(this.id, new Messages.GetChatUsersCallback() { // from class: com.vkontakte.android.fragments.ChatMembersFragment.8
            @Override // com.vkontakte.android.data.Messages.GetChatUsersCallback
            public void onUsersLoaded(final ArrayList<ChatUser> users, String title, String photo) {
                ChatMembersFragment.this.chatPhoto = photo;
                if (ChatMembersFragment.this.chatPhoto != null && ChatMembersFragment.this.chatPhoto.startsWith("M")) {
                    ChatMembersFragment.this.chatPhoto = "";
                }
                if (ChatMembersFragment.this.getActivity() != null) {
                    ChatMembersFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.ChatMembersFragment.8.1
                        @Override // java.lang.Runnable
                        public void run() {
                            ChatMembersFragment.this.left = users.size() == 0;
                            ChatMembersFragment.this.titleEdit.setEnabled(!ChatMembersFragment.this.left);
                            ChatMembersFragment.this.titleView.findViewById(R.id.chat_edit_photo).setEnabled(ChatMembersFragment.this.left ? false : true);
                            ChatMembersFragment.this.chatUsers.clear();
                            ChatMembersFragment.this.chatUsers.addAll(users);
                            ChatMembersFragment.this.updateList();
                            ChatMembersFragment.this.loadOnlines();
                        }
                    });
                }
            }
        });
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return this.list;
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        if (this.sendBtn != null) {
            MenuItem item = menu.add(R.string.send);
            item.setActionView(this.sendBtn);
            item.setShowAsAction(2);
        }
        super.onCreateOptionsMenu(menu, inflater);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadOnlines() {
        ArrayList<Integer> needOnlines = new ArrayList<>();
        for (ChatUser user : this.chatUsers) {
            if (!Friends.isFriend(user.user.uid)) {
                needOnlines.add(Integer.valueOf(user.user.uid));
            } else {
                user.user.online = Friends.getOnlineStatus(user.user.uid);
            }
        }
        updateList();
        if (needOnlines.size() != 0) {
            new GetOnlines(needOnlines).setCallback(new SimpleCallback<HashMap<Integer, Integer>>() { // from class: com.vkontakte.android.fragments.ChatMembersFragment.9
                @Override // com.vkontakte.android.api.Callback
                public void success(HashMap<Integer, Integer> onlines) {
                    for (ChatUser user2 : ChatMembersFragment.this.chatUsers) {
                        if (onlines.containsKey(Integer.valueOf(user2.user.uid))) {
                            user2.user.online = onlines.get(Integer.valueOf(user2.user.uid)).intValue();
                        }
                    }
                    ChatMembersFragment.this.updateList();
                }
            }).exec(getActivity());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateList() {
        this.adapter.notifyDataSetChanged();
        this.imgLoader.updateImages();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void createChat() {
        String title = this.titleEdit.getText().toString();
        if (title.length() == 0) {
            ArrayList<String> ttl = new ArrayList<>();
            for (int i = 0; i < Math.min(3, this.chatUsers.size()); i++) {
                ttl.add(this.chatUsers.get(i).user.firstName);
            }
            title = TextUtils.join(", ", ttl);
        }
        ArrayList<UserProfile> users = new ArrayList<>();
        for (ChatUser cu : this.chatUsers) {
            users.add(cu.user);
        }
        new MessagesCreateChat(users, title).setCallback(new SimpleCallback<Integer>(this) { // from class: com.vkontakte.android.fragments.ChatMembersFragment.10
            @Override // com.vkontakte.android.api.Callback
            public void success(Integer chatID) {
                UserProfile profile = new UserProfile();
                profile.uid = 2000000000 + chatID.intValue();
                profile.fullName = ChatMembersFragment.this.titleEdit.getText().toString();
                profile.online = Global.uid;
                profile.photo = Messages.createChatPhoto(ChatMembersFragment.this.chatUsers);
                ArrayList<UserProfile> al = new ArrayList<>();
                al.add(profile);
                Cache.updatePeers(al, false);
                Bundle args = new Bundle();
                args.putInt("id", profile.uid);
                args.putCharSequence("title", profile.fullName);
                Navigate.to("ChatFragment", args, ChatMembersFragment.this.getActivity());
                ChatMembersFragment.this.getActivity().setResult(-1);
                ChatMembersFragment.this.getActivity().finish();
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSettings() {
        SharedPreferences prefs = getActivity().getSharedPreferences("notify", 0);
        this.notifySwitch.setChecked(!prefs.getBoolean(new StringBuilder().append("mute").append(this.id + 2000000000).toString(), false));
        int dnd = prefs.getInt("dnd" + (this.id + 2000000000), 0);
        int now = TimeUtils.getCurrentTime();
        if (dnd > now) {
            this.dndText.setVisibility(0);
            this.dndText.setText(dnd == Integer.MAX_VALUE ? getResources().getStringArray(R.array.dnd_options)[3] : TimeUtils.langDate(dnd));
        } else {
            this.dndText.setVisibility(8);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setMute(boolean mute) {
        SharedPreferences prefs = getActivity().getSharedPreferences("notify", 0);
        if (mute) {
            prefs.edit().putBoolean("mute" + (this.id + 2000000000), true).commit();
        } else {
            prefs.edit().remove("mute" + (this.id + 2000000000)).commit();
        }
        updateServerSettings();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setDnd(int time) {
        SharedPreferences prefs = getActivity().getSharedPreferences("notify", 0);
        prefs.edit().putInt("dnd" + (2000000000 + this.id), time).commit();
        updateServerSettings();
    }

    private void updateServerSettings() {
        SharedPreferences prefs = getActivity().getSharedPreferences("notify", 0);
        boolean mute = prefs.getBoolean("mute" + (this.id + 2000000000), false);
        int dnd = prefs.getInt("dnd" + (this.id + 2000000000), 0);
        if (dnd != Integer.MAX_VALUE) {
            dnd -= TimeUtils.getCurrentTime();
        }
        APIRequest req = new AccountSetSilenceMode(this.id + 2000000000, dnd, mute);
        ((AccountSetSilenceMode) req).setBackground(true).persist(null, null).exec();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDndDialog() {
        SharedPreferences prefs = getActivity().getSharedPreferences("notify", 0);
        int dnd = prefs.getInt("dnd" + (2000000000 + this.id), 0);
        int now = TimeUtils.getCurrentTime();
        if (dnd > now) {
            new VKAlertDialog.Builder(getActivity()).setTitle(R.string.chat_dnd).setMessage(R.string.dnd_cancel).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.ChatMembersFragment.11
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    ChatMembersFragment.this.setDnd(0);
                    ChatMembersFragment.this.updateSettings();
                }
            }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
        } else {
            new VKAlertDialog.Builder(getActivity()).setItems(R.array.dnd_options, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.ChatMembersFragment.12
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialog, int which) {
                    int t = 0;
                    int now2 = TimeUtils.getCurrentTime();
                    switch (which) {
                        case 0:
                            t = now2 + 3600;
                            break;
                        case 1:
                            t = now2 + 86400;
                            break;
                        case 2:
                            t = now2 + 604800;
                            break;
                        case 3:
                            t = Integer.MAX_VALUE;
                            break;
                    }
                    ChatMembersFragment.this.setDnd(t);
                    ChatMembersFragment.this.updateSettings();
                }
            }).setTitle(R.string.chat_dnd).show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showFriendPicker() {
        Bundle args = new Bundle();
        args.putBoolean("select", true);
        Intent intent = new Intent(getActivity(), (Class<?>) FragmentWrapperActivity.class);
        intent.putExtra("class", "FriendsFragment");
        intent.putExtra("args", args);
        startActivityForResult(intent, INVITE_RESULT);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setChatTitle(String newTitle) {
        if (!getArguments().getCharSequence("title").toString().equals(newTitle) && newTitle.trim().length() != 0) {
            new MessagesEditChat(this.id, newTitle).setCallback(new ResultlessCallback(getActivity()) { // from class: com.vkontakte.android.fragments.ChatMembersFragment.13
                @Override // com.vkontakte.android.api.ResultlessCallback
                public void success() {
                    Toast.makeText(ChatMembersFragment.this.getActivity(), R.string.chat_title_change_ok, 0).show();
                }
            }).wrapProgress(getActivity()).exec(getActivity());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeUser(final int idx) {
        new VKAlertDialog.Builder(getActivity()).setTitle(R.string.confirm).setMessage(R.string.delete_chat_user_confirm).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.ChatMembersFragment.14
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                ChatMembersFragment.this.doRemoveUser(idx);
            }
        }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doRemoveUser(final int idx) {
        new MessagesRemoveChatUser(this.id, this.chatUsers.get(idx).user.uid).setCallback(new ResultlessCallback(getActivity()) { // from class: com.vkontakte.android.fragments.ChatMembersFragment.15
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                ChatMembersFragment.this.chatUsers.remove(idx);
                ChatMembersFragment.this.updateList();
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void leaveChat() {
        new VKAlertDialog.Builder(getActivity()).setTitle(R.string.confirm).setMessage(R.string.chat_leave_confirm).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.ChatMembersFragment.16
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                int idx = -1;
                int i = 0;
                while (true) {
                    if (i >= ChatMembersFragment.this.chatUsers.size()) {
                        break;
                    }
                    if (((ChatUser) ChatMembersFragment.this.chatUsers.get(i)).user.uid != Global.uid) {
                        i++;
                    } else {
                        idx = i;
                        break;
                    }
                }
                if (idx != -1) {
                    ChatMembersFragment.this.doRemoveUser(idx);
                }
            }
        }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
    }

    @Override // android.app.Fragment
    public void onActivityResult(int reqCode, int resCode, Intent data) {
        if (resCode == -1) {
            if (reqCode == INVITE_RESULT) {
                final UserProfile p = (UserProfile) data.getParcelableExtra("user");
                new MessagesAddChatUser(this.id, p.uid).setCallback(new ResultlessCallback(getActivity()) { // from class: com.vkontakte.android.fragments.ChatMembersFragment.17
                    @Override // com.vkontakte.android.api.ResultlessCallback
                    public void success() {
                        ChatUser cu = new ChatUser();
                        cu.inviter = new UserProfile();
                        cu.inviter.uid = Global.uid;
                        cu.inviter.fullName = ChatMembersFragment.this.getActivity().getSharedPreferences(null, 0).getString("username", "");
                        cu.user = p;
                        ChatMembersFragment.this.chatUsers.add(cu);
                        ChatMembersFragment.this.updateList();
                    }

                    @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
                    public void fail(APIRequest.ErrorResponse error) {
                        if (error.code == 15) {
                            String err = null;
                            if (error.message.contains("already left")) {
                                err = ChatMembersFragment.this.getString(R.string.chat_invite_error_left);
                            } else if (error.message.contains("already in")) {
                                err = ChatMembersFragment.this.getString(R.string.chat_invite_error_already_in);
                            }
                            if (err != null) {
                                new AlertDialog.Builder(ChatMembersFragment.this.getActivity()).setTitle(R.string.error).setMessage(err).setPositiveButton(R.string.ok, (DialogInterface.OnClickListener) null).show();
                                return;
                            }
                        }
                        super.fail(error);
                    }
                }).wrapProgress(getActivity()).exec(getActivity());
            }
            if (reqCode == PHOTO_RESULT) {
                this.uploadProgress = new ProgressDialog(getActivity());
                this.uploadProgress.setProgressStyle(1);
                this.uploadProgress.setTitle(getString(R.string.uploading_photo));
                this.uploadProgress.setIndeterminate(true);
                this.uploadProgress.setButton(-3, getString(R.string.cancel), new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.ChatMembersFragment.18
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.cancel();
                    }
                });
                this.uploadProgress.setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vkontakte.android.fragments.ChatMembersFragment.19
                    @Override // android.content.DialogInterface.OnCancelListener
                    public void onCancel(DialogInterface dialog) {
                        Upload.cancel(ChatMembersFragment.this.uploadID);
                    }
                });
                this.uploadProgress.show();
                ChatPhotoUploadTask task = new ChatPhotoUploadTask(getActivity(), data.getStringExtra("file"), this.id);
                this.uploadID = task.getID();
                Upload.start(getActivity(), task);
            }
        }
        if (resCode == 1 && reqCode == PHOTO_RESULT) {
            new MessagesDeleteChatPhoto(this.id).setCallback(new SimpleCallback<Integer>(getActivity()) { // from class: com.vkontakte.android.fragments.ChatMembersFragment.20
                @Override // com.vkontakte.android.api.Callback
                public void success(Integer mid) {
                    ((ImageView) ChatMembersFragment.this.titleView.findViewById(R.id.chat_edit_photo)).setImageResource(R.drawable.ic_chat_multi);
                }
            }).wrapProgress(getActivity()).exec(getActivity());
        }
    }

    private class ChatMembersAdapter extends MultiSectionAdapter {
        private ChatMembersAdapter() {
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public View getView(int section, int item, View convertView) {
            int i;
            if (section == 0) {
                return ChatMembersFragment.this.titleView;
            }
            if (section == 1) {
                if (item == 0) {
                    return ChatMembersFragment.this.notifyView;
                }
                if (item == 1) {
                    return ChatMembersFragment.this.dndView;
                }
            }
            if (section == 2) {
                if (item >= ChatMembersFragment.this.chatUsers.size()) {
                    return ChatMembersFragment.this.inviteBtn;
                }
                View v = convertView;
                if (v == null) {
                    v = View.inflate(ChatMembersFragment.this.getActivity(), R.layout.chat_members_item, null);
                    v.findViewById(R.id.chat_member_remove).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.ChatMembersFragment.ChatMembersAdapter.1
                        @Override // android.view.View.OnClickListener
                        public void onClick(View v2) {
                            ChatMembersFragment.this.removeUser(((Integer) v2.getTag()).intValue());
                        }
                    });
                }
                ChatUser user = (ChatUser) ChatMembersFragment.this.chatUsers.get(item);
                ((TextView) v.findViewById(R.id.chat_member_name)).setText(user.user.fullName);
                if (user.inviter.uid == user.user.uid || ChatMembersFragment.this.admin == user.user.uid) {
                    ((TextView) v.findViewById(R.id.chat_member_inv)).setText(R.string.chat_admin);
                } else {
                    ((TextView) v.findViewById(R.id.chat_member_inv)).setText(ChatMembersFragment.this.getString(user.inviter.f ? R.string.invited_by_f : R.string.invited_by_m, new Object[]{user.inviter.fullName}));
                }
                if (ChatMembersFragment.this.imgLoader.isAlreadyLoaded(user.user.photo)) {
                    ((ImageView) v.findViewById(R.id.chat_member_photo)).setImageBitmap(ChatMembersFragment.this.imgLoader.get(user.user.photo));
                } else {
                    ((ImageView) v.findViewById(R.id.chat_member_photo)).setImageResource(R.drawable.user_placeholder);
                }
                v.findViewById(R.id.chat_member_remove).setVisibility((user.user.uid == Global.uid || !(user.inviter.uid == Global.uid || ChatMembersFragment.this.admin == Global.uid) || ChatMembersFragment.this.create) ? 4 : 0);
                v.findViewById(R.id.chat_member_remove).setTag(Integer.valueOf(item));
                v.findViewById(R.id.chat_member_online).setVisibility(user.user.online <= 0 ? 8 : 0);
                ((ImageView) v.findViewById(R.id.chat_member_online)).setImageResource(user.user.online == 1 ? R.drawable.ic_online : R.drawable.ic_online_mobile);
                if (item == 0) {
                    i = R.drawable.bg_post_comments_top;
                } else {
                    i = (ChatMembersFragment.this.create && item == ChatMembersFragment.this.chatUsers.size() + (-1)) ? R.drawable.bg_post_comments_btm : R.drawable.bg_post_comments_mid;
                }
                v.setBackgroundResource(i);
                return v;
            }
            if (section == 3) {
                return ChatMembersFragment.this.leaveBtn;
            }
            if (section == 4) {
                return ChatMembersFragment.this.returnText;
            }
            return null;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public String getSectionTitle(int section) {
            switch (section) {
                case 0:
                    return ChatMembersFragment.this.getString(R.string.chat_title);
                case 1:
                    return ChatMembersFragment.this.getString(R.string.sett_notifications);
                case 2:
                    return ChatMembersFragment.this.getString(R.string.chat_members);
                default:
                    return "";
            }
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public boolean isEnabled(int section, int item) {
            return true;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getSectionCount() {
            return ChatMembersFragment.this.left ? 5 : 4;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getItemCount(int section) {
            if (ChatMembersFragment.this.left) {
                return (section == 0 || section == 4) ? 1 : 0;
            }
            switch (section) {
                case 0:
                    return 1;
                case 1:
                    return !ChatMembersFragment.this.create ? 2 : 0;
                case 2:
                    return (ChatMembersFragment.this.create ? 0 : 1) + ChatMembersFragment.this.chatUsers.size();
                case 3:
                    return !ChatMembersFragment.this.create ? 1 : 0;
                case 4:
                default:
                    return 0;
            }
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public long getItemId(int section, int item) {
            return 0L;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public boolean isSectionHeaderVisible(int section) {
            return (ChatMembersFragment.this.create || ChatMembersFragment.this.left || section == 3 || section == 0 || section == 4) ? false : true;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getItemViewType(int section, int item) {
            if (section == 0 && item == 0) {
                return 2;
            }
            if (section == 1) {
                return item == 0 ? 3 : 4;
            }
            if (section == 2) {
                return item == ChatMembersFragment.this.chatUsers.size() ? 5 : 0;
            }
            if (section == 3) {
                return 6;
            }
            return section == 4 ? 7 : 0;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getExtraViewTypeCount() {
            return 8;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getHeaderLayoutResource() {
            return R.layout.list_cards_section_header;
        }
    }

    private class ChatMembersPhotosAdapter extends MultiSectionImageLoaderAdapter {
        private ChatMembersPhotosAdapter() {
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getSectionCount() {
            return ChatMembersFragment.this.adapter.getSectionCount();
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getItemCount(int section) {
            return ChatMembersFragment.this.adapter.getItemCount(section);
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public boolean isSectionHeaderVisible(int section) {
            return ChatMembersFragment.this.adapter.isSectionHeaderVisible(section);
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getImageCountForItem(int section, int item) {
            if (section == 0) {
                return 1;
            }
            return (section != 2 || item >= ChatMembersFragment.this.chatUsers.size()) ? 0 : 1;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public String getImageURL(int section, int item, int image) {
            if (section == 0) {
                return ChatMembersFragment.this.chatPhoto;
            }
            if (section == 2 && item < ChatMembersFragment.this.chatUsers.size()) {
                return ((ChatUser) ChatMembersFragment.this.chatUsers.get(item)).user.photo;
            }
            return null;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter, com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, final Bitmap bitmap) {
            View v;
            View vv;
            if (ChatMembersFragment.this.getActivity() != null && ChatMembersFragment.this.list != null) {
                int item2 = item + ChatMembersFragment.this.list.getHeaderViewsCount();
                if (item2 != 0) {
                    if (item2 >= ChatMembersFragment.this.list.getFirstVisiblePosition() && item2 <= ChatMembersFragment.this.list.getLastVisiblePosition() && (v = ChatMembersFragment.this.list.getChildAt(item2 - ChatMembersFragment.this.list.getFirstVisiblePosition())) != null && (vv = v.findViewById(R.id.chat_member_photo)) != null) {
                        ((ImageView) vv).setImageBitmap(bitmap);
                        return;
                    }
                    return;
                }
                ChatMembersFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.ChatMembersFragment.ChatMembersPhotosAdapter.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (ChatMembersFragment.this.titleView != null) {
                            ((ImageView) ChatMembersFragment.this.titleView.findViewById(R.id.chat_edit_photo)).setImageBitmap(bitmap);
                        }
                    }
                });
            }
        }
    }
}

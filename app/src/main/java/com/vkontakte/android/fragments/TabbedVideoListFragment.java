package com.vkontakte.android.fragments;

import android.app.Activity;
import android.app.Fragment;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcelable;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.Toast;
import com.vkontakte.android.Global;
import com.vkontakte.android.R;
import com.vkontakte.android.SendActivity;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.ViewUtils;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.VideoFile;
import com.vkontakte.android.api.video.VideoGetById;
import com.vkontakte.android.api.video.VideoSave;
import com.vkontakte.android.background.AsyncTask;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.data.Groups;
import com.vkontakte.android.dialogs.PromptDialog;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import com.vkontakte.android.fragments.OwnerVideoListFragment;
import com.vkontakte.android.ui.FABHelper;
import com.vkontakte.android.ui.SearchViewWrapper;
import com.vkontakte.android.upload.Upload;
import java.net.MalformedURLException;
import java.util.ArrayList;
import java.util.Arrays;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class TabbedVideoListFragment extends TabbedFragment implements OwnerVideoListFragment.TabsInfoListener, BackListener {
    private static final int ALBUM_ID_SYS_ADDED = -2;
    private static final int ALBUM_ID_SYS_UPLOADED = -1;
    private static final int ALBUM_ID_TAGGED = -1001;
    private static final int VIDEO_EXISTING_RESULT = 235;
    private static final int VIDEO_NEW_RESULT = 234;
    private MenuItem addItem;
    private OwnerVideoListFragment addedVideosFragment;
    private VideoAlbumsFragment albumsFragment;
    private View contentWrap;
    private boolean isAdmin;
    private SearchVideoListFragment searchFragment;
    private SearchViewWrapper searchView;
    private View searchWrap;
    private boolean showAlbums;
    private boolean showUploaded;
    private boolean showUserVideos;
    private OwnerVideoListFragment taggedVideosFragment;
    private int uid;
    private OwnerVideoListFragment uploadedVideosFragment;
    private Handler mTimerHandler = new Handler(Looper.getMainLooper());
    private FABHelper mFabHelper = FABHelper.newInstance();
    private BroadcastReceiver receiver = new AnonymousClass1();

    /* JADX INFO: renamed from: com.vkontakte.android.fragments.TabbedVideoListFragment$1, reason: invalid class name */
    class AnonymousClass1 extends BroadcastReceiver {
        AnonymousClass1() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (Upload.ACTION_UPLOAD_DONE.equals(intent.getAction())) {
                Parcelable o = intent.getParcelableExtra("result");
                if (o instanceof VideoFile) {
                    final VideoFile vf = (VideoFile) o;
                    if (vf.oid == TabbedVideoListFragment.this.uid) {
                        Friends.getUsers(Arrays.asList(Integer.valueOf(vf.oid)), new Friends.GetUsersCallback() { // from class: com.vkontakte.android.fragments.TabbedVideoListFragment.1.1
                            @Override // com.vkontakte.android.data.Friends.GetUsersCallback
                            public void onUsersLoaded(final ArrayList<UserProfile> users) {
                                if (TabbedVideoListFragment.this.getActivity() != null) {
                                    TabbedVideoListFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.TabbedVideoListFragment.1.1.1
                                        @Override // java.lang.Runnable
                                        public void run() {
                                            if (users.size() > 0) {
                                                vf.ownerName = ((UserProfile) users.get(0)).fullName;
                                                vf.ownerPhoto = ((UserProfile) users.get(0)).photo;
                                            }
                                            TabbedVideoListFragment.this.addedVideosFragment.prepend(vf);
                                            TabbedVideoListFragment.this.uploadedVideosFragment.prepend(vf);
                                        }
                                    });
                                }
                            }
                        });
                    }
                }
            }
        }
    }

    @Override // android.app.Fragment
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        this.uid = Global.uid;
        if (getArguments() != null && getArguments().containsKey(GiftCategoryFragment.Extra.User)) {
            this.uid = getArguments().getInt(GiftCategoryFragment.Extra.User);
        }
        this.isAdmin = this.uid == Global.uid || this.uid == 0 || (this.uid < 0 && Groups.isGroupAdmin(-this.uid));
        if (getArguments() == null || !getArguments().containsKey("title")) {
            setTitle(R.string.videos);
        }
        ArrayList<Fragment> tabs = new ArrayList<>();
        ArrayList<String> titles = new ArrayList<>();
        this.addedVideosFragment = new OwnerVideoListFragment();
        Bundle args = (Bundle) getArguments().clone();
        args.putInt("album_id", -2);
        this.addedVideosFragment.setArguments(args);
        this.addedVideosFragment.setTabsInfoListener(this);
        tabs.add(this.addedVideosFragment);
        titles.add(getString(R.string.video_album_added));
        this.uploadedVideosFragment = new OwnerVideoListFragment();
        Bundle args2 = (Bundle) getArguments().clone();
        args2.putInt("album_id", -1);
        args2.putBoolean("_no_autoload", true);
        this.uploadedVideosFragment.setArguments(args2);
        if (this.uid > 0) {
            this.taggedVideosFragment = new OwnerVideoListFragment();
            Bundle args3 = (Bundle) getArguments().clone();
            args3.putInt("album_id", ALBUM_ID_TAGGED);
            args3.putBoolean("_no_autoload", true);
            this.taggedVideosFragment.setArguments(args3);
        }
        this.albumsFragment = new VideoAlbumsFragment();
        Bundle aargs = new Bundle();
        aargs.putInt("owner_id", this.uid);
        if (getArguments().getBoolean("select")) {
            aargs.putBoolean("select", true);
        }
        this.albumsFragment.setArguments(aargs);
        setTabs(tabs, titles);
        this.searchView = new SearchViewWrapper(activity, new SearchViewWrapper.SearchListener() { // from class: com.vkontakte.android.fragments.TabbedVideoListFragment.2
            @Override // com.vkontakte.android.ui.SearchViewWrapper.SearchListener
            public void onQueryConfirmed(String query) {
                if (query != null && query.length() > 0) {
                    TabbedVideoListFragment.this.searchFragment.setQuery(query);
                }
            }

            @Override // com.vkontakte.android.ui.SearchViewWrapper.SearchListener
            public void onQuerySubmitted(String query) {
            }

            @Override // com.vkontakte.android.ui.SearchViewWrapper.SearchListener
            public void onQueryChanged(String query) {
            }
        });
        this.searchView.setStateListener(new SearchViewWrapper.ViewStateListener() { // from class: com.vkontakte.android.fragments.TabbedVideoListFragment.3
            @Override // com.vkontakte.android.ui.SearchViewWrapper.ViewStateListener
            public void onViewExpansionStateChanged(boolean expanded) {
                if (TabbedVideoListFragment.this.addItem != null) {
                    TabbedVideoListFragment.this.addItem.setVisible(!expanded);
                }
                ViewUtils.setVisibilityAnimated(TabbedVideoListFragment.this.searchWrap, expanded ? 0 : 8);
                ViewUtils.setVisibilityAnimated(TabbedVideoListFragment.this.contentWrap, expanded ? 8 : 0);
                if (!expanded) {
                    TabbedVideoListFragment.this.searchFragment.reset();
                }
            }
        });
        setHasOptionsMenu(true);
        this.searchFragment = new SearchVideoListFragment();
        Bundle args4 = new Bundle();
        if (getArguments().getBoolean("select")) {
            args4.putBoolean("select", true);
        }
        this.searchFragment.setArguments(args4);
        this.searchFragment.searchView = this.searchView;
        getInnerFragmentManager().beginTransaction().add(R.id.id, this.searchFragment).commit();
        VKApplication.context.registerReceiver(this.receiver, new IntentFilter(Upload.ACTION_UPLOAD_DONE), "com.vkontakte.android.permission.ACCESS_DATA", null);
    }

    private void updateTabs() {
        ArrayList<Fragment> tabs = new ArrayList<>();
        ArrayList<String> titles = new ArrayList<>();
        tabs.add(this.addedVideosFragment);
        titles.add(getString(R.string.video_album_added));
        if (this.showUploaded) {
            tabs.add(this.uploadedVideosFragment);
            titles.add(getString(R.string.video_album_uploaded));
        }
        if (this.showUserVideos) {
            tabs.add(this.taggedVideosFragment);
            titles.add(this.uid == Global.uid ? getString(R.string.videos_of_me) : getString(R.string.videos_of_user, new Object[]{getArguments().getCharSequence("username_ins")}));
        }
        if (this.showAlbums) {
            tabs.add(this.albumsFragment);
            titles.add(getString(R.string.video_albums));
        }
        this.tabbar.setVisibility(tabs.size() > 1 ? 0 : 8);
        setTabs(tabs, titles);
        onPageSelected(this.pager.getCurrentItem());
    }

    @Override // com.vkontakte.android.fragments.ContainerFragment, android.app.DialogFragment, android.app.Fragment
    public void onDetach() {
        super.onDetach();
        this.mTimerHandler.removeCallbacksAndMessages(null);
        try {
            VKApplication.context.unregisterReceiver(this.receiver);
        } catch (Exception e) {
        }
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        this.searchView.onCreateOptionsMenu(menu);
        if (this.isAdmin && !getArguments().getBoolean("select")) {
            MenuItem add = menu.add(0, R.id.create, 0, R.string.add);
            add.setIcon(R.drawable.ic_ab_add);
            add.setShowAsAction(2);
            if (this.mFabHelper != null) {
                this.mFabHelper.attach(this.view);
                this.mFabHelper.setData(add, this);
            } else {
                this.addItem = add;
            }
        }
    }

    @Override // com.vkontakte.android.fragments.TabbedFragment
    protected void onPageSelected(int pos) {
        if (this.mFabHelper != null && this.mFabHelper.isAttached()) {
            BaseListFragment fragment = (BaseListFragment) getFragment(pos);
            fragment.addOnScrollListener(this.mFabHelper.attachToScroll());
        }
    }

    @Override // android.app.Fragment, com.vkontakte.android.ui.FABHelper.OnOptionItemSelectedListener
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.create) {
            showAddVideoBox();
            return true;
        }
        return true;
    }

    @Override // android.app.Fragment
    public void onActivityResult(int reqCode, int resCode, Intent data) {
        if ((reqCode == VIDEO_EXISTING_RESULT || reqCode == VIDEO_NEW_RESULT) && resCode == -1) {
            Intent intent = new Intent(getActivity(), (Class<?>) SendActivity.class);
            intent.putExtra("android.intent.extra.STREAM", data.getData());
            intent.setType("video/mp4");
            intent.putExtra("owner_id", this.uid);
            startActivity(intent);
        }
    }

    @Override // com.vkontakte.android.fragments.TabbedFragment, android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = super.onCreateView(inflater, container, savedInstanceState);
        FrameLayout fl = new FrameLayout(getActivity());
        fl.addView(v);
        FrameLayout searchWrap = new FrameLayout(getActivity());
        searchWrap.setId(R.id.id);
        fl.addView(searchWrap);
        searchWrap.setVisibility(8);
        this.searchWrap = searchWrap;
        this.contentWrap = v;
        if (!this.addedVideosFragment.loaded) {
            this.tabbar.setVisibility(8);
        }
        return fl;
    }

    private void showAddVideoBox() {
        new VKAlertDialog.Builder(getActivity()).setTitle(R.string.share_video_title).setItems(new CharSequence[]{getString(R.string.add_video_new), getString(R.string.add_video_existing), getString(R.string.video_add_link)}, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.TabbedVideoListFragment.4
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                switch (which) {
                    case 0:
                        Intent intent = new Intent("android.media.action.VIDEO_CAPTURE");
                        intent.putExtra("android.intent.extra.sizeLimit", 2147483648L);
                        TabbedVideoListFragment.this.startActivityForResult(intent, TabbedVideoListFragment.VIDEO_NEW_RESULT);
                        break;
                    case 1:
                        Intent intent2 = new Intent("android.intent.action.PICK");
                        intent2.setType("video/*");
                        TabbedVideoListFragment.this.startActivityForResult(intent2, TabbedVideoListFragment.VIDEO_EXISTING_RESULT);
                        break;
                    case 2:
                        TabbedVideoListFragment.this.showAddLinkDialog();
                        break;
                }
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showAddLinkDialog() {
        new PromptDialog(getActivity()).setTitle(R.string.add_video).setHint(R.string.attach_link).requireText().setInputListener(new PromptDialog.Listener() { // from class: com.vkontakte.android.fragments.TabbedVideoListFragment.5
            @Override // com.vkontakte.android.dialogs.PromptDialog.Listener
            public void onFinish(CharSequence result) {
                TabbedVideoListFragment.this.addVideoByLink(result.toString());
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addVideoByLink(String link) {
        new AddVideoByLinkTask(link).execPool(new Void[0]);
    }

    @Override // com.vkontakte.android.fragments.OwnerVideoListFragment.TabsInfoListener
    public void onTabsInfoLoaded(boolean showUserVideos, boolean showAlbums, boolean showUploaded) {
        this.showUserVideos = showUserVideos;
        this.showAlbums = showAlbums;
        this.showUploaded = showUploaded;
        updateTabs();
    }

    @Override // com.vkontakte.android.fragments.BackListener
    public boolean onBackPressed() {
        return this.searchFragment.onBackPressed();
    }

    class AddVideoByLinkTask extends AsyncTask<Void, Void, VideoSave.Result> {
        private final String mLink;
        private final ProgressDialog mProgressDialog;

        public AddVideoByLinkTask(String link) {
            this.mLink = link;
            this.mProgressDialog = new ProgressDialog(TabbedVideoListFragment.this.getActivity());
            this.mProgressDialog.setMessage(TabbedVideoListFragment.this.getString(R.string.loading));
        }

        @Override // com.vkontakte.android.background.AsyncTask
        protected void onPreExecute() {
            this.mProgressDialog.show();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.vkontakte.android.background.AsyncTask
        public VideoSave.Result doInBackground(Void... params) throws Exception {
            VideoSave.Result results = (VideoSave.Result) new VideoSave(TabbedVideoListFragment.this.uid, 0, null, null, false, this.mLink).execSyncWithResult();
            byte[] bytes = Global.getURL(results.uploadUrl);
            JSONObject jo = new JSONObject(new String(bytes));
            if (jo.optInt("response", 0) != 1) {
                if (jo.optInt("error_code", 0) == 7) {
                    throw new MalformedURLException(jo.optString("error_message"));
                }
                throw new Exception(jo.optString("error_message"));
            }
            return results;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.vkontakte.android.background.AsyncTask
        public void onPostExecute(VideoSave.Result results) {
            syncVideoEmbedWithServer(results.id, results.access_key);
        }

        @Override // com.vkontakte.android.background.AsyncTask
        protected void onError(Throwable t) {
            if (TabbedVideoListFragment.this.getActivity() != null) {
                Toast.makeText(TabbedVideoListFragment.this.getActivity(), t instanceof MalformedURLException ? R.string.video_wrong_link : R.string.error, 0).show();
            }
            this.mProgressDialog.cancel();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void syncVideoEmbedWithServer(final int id, final String access_key) {
            new VideoGetById(TabbedVideoListFragment.this.uid, id, access_key).setCallback(new SimpleCallback<VideoFile>(TabbedVideoListFragment.this.getActivity()) { // from class: com.vkontakte.android.fragments.TabbedVideoListFragment.AddVideoByLinkTask.1
                @Override // com.vkontakte.android.api.Callback
                public void success(VideoFile video) {
                    if (!TextUtils.isEmpty(video.urlExternal)) {
                        video.ownerName = VKApplication.context.getSharedPreferences(null, 0).getString("username", "DELETED");
                        TabbedVideoListFragment.this.addedVideosFragment.prepend(video);
                        TabbedVideoListFragment.this.uploadedVideosFragment.prepend(video);
                        AddVideoByLinkTask.this.mProgressDialog.cancel();
                        return;
                    }
                    if (TabbedVideoListFragment.this.getActivity() != null) {
                        TabbedVideoListFragment.this.mTimerHandler.postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.TabbedVideoListFragment.AddVideoByLinkTask.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                AddVideoByLinkTask.this.syncVideoEmbedWithServer(id, access_key);
                            }
                        }, 1000L);
                    }
                }

                @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse error) {
                    super.fail(error);
                    AddVideoByLinkTask.this.mProgressDialog.cancel();
                }
            }).exec(TabbedVideoListFragment.this.getActivity());
        }
    }
}

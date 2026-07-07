package com.vkontakte.android.fragments;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcelable;
import android.support.v4.widget.ExploreByTouchHelper;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.TranslateAnimation;
import android.view.inputmethod.InputMethodManager;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ViewFlipper;
import com.facebook.android.Facebook;
import com.vkontakte.android.ActivityUtils;
import com.vkontakte.android.AudioFile;
import com.vkontakte.android.AudioPlayerActivity;
import com.vkontakte.android.AudioPlayerService;
import com.vkontakte.android.AudioPlaylist;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.NetworkStateReceiver;
import com.vkontakte.android.R;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.audio.AudioDelete;
import com.vkontakte.android.api.audio.AudioEdit;
import com.vkontakte.android.api.audio.AudioGet;
import com.vkontakte.android.api.audio.AudioGetAlbums;
import com.vkontakte.android.api.audio.AudioGetRecommendations;
import com.vkontakte.android.api.audio.AudioSearch;
import com.vkontakte.android.cache.AlbumArtRetriever;
import com.vkontakte.android.cache.AudioCache;
import com.vkontakte.android.data.Groups;
import com.vkontakte.android.data.VKList;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import com.vkontakte.android.ui.EmptyView;
import com.vkontakte.android.ui.MultiSectionAdapter;
import com.vkontakte.android.ui.SearchViewWrapper;
import com.vkontakte.android.ui.StubListAdapter;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class AudioListFragment extends BaseListFragment<AudioFile> {
    private AudioListAdapter adapter;
    private APIRequest errorRequest;
    private ArrayAdapter<String> navAdapter;
    private View playerBar;
    private Runnable searchLoader;
    private APIRequest searchRequest;
    private SearchViewWrapper searchView;
    private int uid;
    private int currentPlaylist = 0;
    private ArrayList<AudioFile> displayList = new ArrayList<>();
    private ArrayList<AudioFile> searchResults = new ArrayList<>();
    private ArrayList<AudioFile> localSearchResults = new ArrayList<>();
    private AudioFile nowPlaying = null;
    private boolean animatingTransitionOut = false;
    private ArrayList<AudioPlaylist> playlists = new ArrayList<>();
    private boolean searching = false;
    private BroadcastReceiver receiver = new AnonymousClass1();
    private boolean select = false;
    private Handler handler = new Handler(Looper.getMainLooper());

    /* JADX INFO: renamed from: com.vkontakte.android.fragments.AudioListFragment$1, reason: invalid class name */
    class AnonymousClass1 extends BroadcastReceiver {
        AnonymousClass1() {
        }

        /* JADX WARN: Type inference incomplete: some casts might be missing */
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            AudioFile currentFile;
            if (AudioPlayerService.ACTION_UPDATE_AUDIO_LISTS.equals(intent.getAction())) {
                if (AudioPlayerService.sharedInstance != null && (currentFile = AudioPlayerService.sharedInstance.getCurrentFile()) != null) {
                    if (currentFile.equals(AudioListFragment.this.nowPlaying)) {
                        AudioListFragment.this.adapter.notifyDataSetChanged();
                        ((ViewFlipper) AudioListFragment.this.playerBar.findViewById(R.id.audio_panel_switcher)).getCurrentView().findViewById(R.id.audio_panel_progress).setVisibility(AudioPlayerService.sharedInstance.initing ? 0 : 8);
                    } else {
                        int i = -1;
                        int i2 = -1;
                        int i3 = 0;
                        int i4 = 0;
                        while (true) {
                            if (i4 < AudioListFragment.this.adapter.getCount()) {
                                AudioFile audioFile = (AudioFile) AudioListFragment.this.adapter.getItem(i4);
                                if (audioFile != null && audioFile.equals(AudioListFragment.this.nowPlaying)) {
                                    i = i3;
                                    break;
                                } else {
                                    i3++;
                                    i4++;
                                }
                            } else {
                                break;
                            }
                        }
                        int i5 = 0;
                        int i6 = 0;
                        while (true) {
                            if (i6 < AudioListFragment.this.adapter.getCount()) {
                                AudioFile audioFile2 = (AudioFile) AudioListFragment.this.adapter.getItem(i6);
                                if (audioFile2 != null && audioFile2.equals(currentFile)) {
                                    i2 = i5;
                                    break;
                                } else {
                                    i5++;
                                    i6++;
                                }
                            } else {
                                break;
                            }
                        }
                        boolean z = i2 == -1 || i == -1 || i < i2;
                        if (AudioListFragment.this.playerBar.getVisibility() == 0) {
                            AudioListFragment.this.animateBottomBar(currentFile, z);
                        } else {
                            AudioListFragment.this.showBottomBar(currentFile);
                        }
                        AudioListFragment.this.nowPlaying = currentFile;
                        AudioListFragment.this.animateStateTransition(i2, true);
                        AudioListFragment.this.animateStateTransition(i, false);
                    }
                    ((ImageView) AudioListFragment.this.playerBar.findViewById(R.id.audio_panel_play)).setImageResource(AudioPlayerService.sharedInstance.isPlaying() ? R.drawable.ic_audio_panel_pause : R.drawable.ic_audio_panel_play);
                }
                if (intent.getBooleanExtra("reload_cached_list", false)) {
                    AudioListFragment.this.updateList();
                    return;
                }
                return;
            }
            if (AudioCache.ACTION_ALBUM_ART_AVAILABLE.equals(intent.getAction())) {
                int intExtra = intent.getIntExtra(Facebook.ATTRIBUTION_ID_COLUMN_NAME, 0);
                int intExtra2 = intent.getIntExtra("oid", 0);
                Log.d("vk", "Album art available " + intExtra + "_" + intExtra2);
                if (AudioPlayerService.sharedInstance != null && AudioPlayerService.sharedInstance.getCurrentFile() != null) {
                    AudioFile currentFile2 = AudioPlayerService.sharedInstance.getCurrentFile();
                    if (currentFile2.aid == intExtra && currentFile2.oid == intExtra2) {
                        AlbumArtRetriever.getCoverImage(intExtra, intExtra2, 1, new AlbumArtRetriever.ImageLoadCallback() { // from class: com.vkontakte.android.fragments.AudioListFragment.1.1
                            @Override // com.vkontakte.android.cache.AlbumArtRetriever.ImageLoadCallback
                            public void onImageLoaded(final Bitmap bmp, int oid, int aid) {
                                AudioListFragment.this.playerBar.post(new Runnable() { // from class: com.vkontakte.android.fragments.AudioListFragment.1.1.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        final ViewFlipper sw = (ViewFlipper) AudioListFragment.this.playerBar.findViewById(R.id.audio_panel_switcher);
                                        sw.postDelayed(new Runnable() { // from class: com.vkontakte.android.fragments.AudioListFragment.1.1.1.1
                                            @Override // java.lang.Runnable
                                            public void run() {
                                                ((ImageView) sw.getCurrentView().findViewById(R.id.audio_panel_cover)).setImageBitmap(bmp);
                                            }
                                        }, 500L);
                                    }
                                });
                            }

                            @Override // com.vkontakte.android.cache.AlbumArtRetriever.ImageLoadCallback
                            public void notAvailable(int oid, int aid) {
                            }
                        });
                        return;
                    }
                    return;
                }
                return;
            }
            if (AudioCache.ACTION_FILE_ADDED.equals(intent.getAction())) {
                if (AudioListFragment.this.uid == Global.uid) {
                    AudioFile parcelable = intent.getParcelableExtra("file");
                    if (AudioListFragment.this.data.size() > 0) {
                        AudioListFragment.this.data.add(0, parcelable);
                    }
                    if (AudioListFragment.this.currentPlaylist == 0 && AudioListFragment.this.displayList.size() > 0) {
                        AudioListFragment.this.displayList.add(0, parcelable);
                        AudioListFragment.this.adapter.notifyDataSetChanged();
                        return;
                    }
                    return;
                }
                return;
            }
            if (AudioCache.ACTION_FILE_DELETED.equals(intent.getAction())) {
                if (AudioListFragment.this.uid == Global.uid) {
                    AudioListFragment.this.deleteAudio(intent.getIntExtra(Facebook.ATTRIBUTION_ID_COLUMN_NAME, 0));
                }
            } else if (AudioPlayerService.ACTION_SERVICE_STOPPING.equals(intent.getAction())) {
                AudioListFragment.this.playerBar.setVisibility(8);
                AudioListFragment.this.adapter.notifyDataSetChanged();
                AudioListFragment.this.nowPlaying = null;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteAudio(int aid) {
        for (AudioFile file : this.data) {
            if (file.aid == aid) {
                this.data.remove(file);
                this.displayList.remove(file);
                this.adapter.notifyDataSetChanged();
                return;
            }
        }
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        this.select = getArguments().getBoolean("select");
        this.uid = getArguments().getInt(GiftCategoryFragment.Extra.User, Global.uid);
        ActivityUtils.setBeamLink(getActivity(), "audio" + this.uid);
        setTitle("");
        AudioCache.fillIDs(act);
        this.searchView = new SearchViewWrapper(act, new SearchViewWrapper.SearchListener() { // from class: com.vkontakte.android.fragments.AudioListFragment.2
            @Override // com.vkontakte.android.ui.SearchViewWrapper.SearchListener
            public void onQueryConfirmed(String query) {
                AudioListFragment.this.loadSearch(query);
            }

            @Override // com.vkontakte.android.ui.SearchViewWrapper.SearchListener
            public void onQuerySubmitted(String query) {
                AudioListFragment.this.loadSearch(query);
            }

            @Override // com.vkontakte.android.ui.SearchViewWrapper.SearchListener
            public void onQueryChanged(String query) {
                if (AudioListFragment.this.searchRequest != null) {
                    AudioListFragment.this.searchRequest.cancel();
                    AudioListFragment.this.searchRequest = null;
                }
                AudioListFragment.this.searching = query != null && query.length() > 0;
                AudioListFragment.this.doLocalSearch(query);
            }
        });
        if (getArguments().containsKey("search")) {
            String q = getArguments().getCharSequence("search").toString();
            this.searchView.setExpanded(true);
            this.searchView.setText(q);
            this.searchView.clearFocus();
            loadSearch(q);
        } else if (NetworkStateReceiver.isConnected() || this.uid != Global.uid) {
            loadData();
        }
        setHasOptionsMenu(true);
    }

    @Override // com.vkontakte.android.fragments.VKFragment, android.app.Fragment
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Activity sa = getActivity();
        sa.getActionBar().setNavigationMode(1);
        this.navAdapter = new ArrayAdapter<String>(sa.getActionBar().getThemedContext(), R.layout.nav_spinner_item, new ArrayList()) { // from class: com.vkontakte.android.fragments.AudioListFragment.3
            @Override // android.widget.ArrayAdapter, android.widget.Adapter
            public View getView(int pos, View view2, ViewGroup group) {
                return super.getView(AudioListFragment.this.getActivity().getActionBar().getSelectedNavigationIndex(), view2, group);
            }
        };
        this.navAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        ActionBar.OnNavigationListener navListener = new ActionBar.OnNavigationListener() { // from class: com.vkontakte.android.fragments.AudioListFragment.4
            @Override // android.app.ActionBar.OnNavigationListener
            public boolean onNavigationItemSelected(int pos, long itemId) {
                if (pos == 0) {
                    AudioListFragment.this.setCurrentPlaylist(0);
                } else if (AudioListFragment.this.uid <= 0 || pos != 1) {
                    if (AudioListFragment.this.uid < 0 && pos > 1) {
                        pos++;
                    }
                    int pos2 = pos - 3;
                    if (pos2 <= -1) {
                        AudioListFragment.this.currentPlaylist = -2;
                        AudioListFragment.this.loadSaved();
                    } else {
                        AudioListFragment.this.setCurrentPlaylist(((AudioPlaylist) AudioListFragment.this.playlists.get(pos2)).id);
                    }
                } else {
                    AudioListFragment.this.currentPlaylist = -1;
                    AudioListFragment.this.loadRecommendations();
                }
                return true;
            }
        };
        sa.getActionBar().setListNavigationCallbacks(this.navAdapter, navListener);
        sa.getActionBar().setDisplayShowTitleEnabled(false);
        updateNavItems();
        if (!getArguments().containsKey("search") && this.uid == Global.uid && !NetworkStateReceiver.isConnected()) {
            getActivity().getActionBar().setSelectedNavigationItem(this.uid > 0 ? 2 : 1);
        }
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment, android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle state) {
        View view = super.onCreateView(inflater, container, state);
        this.list.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.vkontakte.android.fragments.AudioListFragment.5
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> arg0, View arg1, int pos, long arg3) {
                ArrayList<AudioFile> al;
                String str;
                int[] p = AudioListFragment.this.adapter.resolveIndex(pos);
                int section = p[0];
                int position = p[1];
                AudioFile file = null;
                if (!AudioListFragment.this.searching) {
                    file = (AudioFile) AudioListFragment.this.displayList.get(position);
                } else {
                    if (section == 0) {
                        file = (AudioFile) AudioListFragment.this.localSearchResults.get(position);
                    }
                    if (section == 1) {
                        file = (AudioFile) AudioListFragment.this.searchResults.get(position);
                    }
                }
                if (AudioListFragment.this.select) {
                    Intent result = new Intent();
                    result.putExtra("audio", file);
                    AudioListFragment.this.getActivity().setResult(-1, result);
                    AudioListFragment.this.getActivity().finish();
                    return;
                }
                if (AudioPlayerService.sharedInstance != null) {
                    AudioFile cur = AudioPlayerService.sharedInstance.getCurrentFile();
                    if (file.equals(cur)) {
                        Intent intent = new Intent(AudioListFragment.this.getActivity(), (Class<?>) AudioPlayerService.class);
                        intent.putExtra("action", 3);
                        AudioListFragment.this.getActivity().startService(intent);
                        return;
                    }
                }
                Intent intent2 = new Intent(AudioListFragment.this.getActivity(), (Class<?>) AudioPlayerService.class);
                intent2.putExtra("action", 2);
                ArrayList<AudioFile> list = AudioListFragment.this.searching ? section == 0 ? AudioListFragment.this.localSearchResults : AudioListFragment.this.searchResults : AudioListFragment.this.displayList;
                if (list.size() > 500) {
                    al = new ArrayList<>();
                    AudioPlayerService.listToPlay = list;
                } else {
                    al = list;
                }
                intent2.putExtra("list_al", al);
                intent2.putExtra("position", position);
                if (section == 0) {
                    str = AudioListFragment.this.uid >= 0 ? "audios_user" : "audios_group";
                } else {
                    str = "search";
                }
                intent2.putExtra("referer", str);
                AudioListFragment.this.getActivity().startService(intent2);
            }
        });
        this.list.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() { // from class: com.vkontakte.android.fragments.AudioListFragment.6
            @Override // android.widget.AdapterView.OnItemLongClickListener
            public boolean onItemLongClick(AdapterView<?> arg0, View arg1, int pos, long arg3) {
                int[] p = AudioListFragment.this.adapter.resolveIndex(pos);
                int section = p[0];
                int position = p[1];
                AudioFile file = null;
                if (!AudioListFragment.this.searching) {
                    file = (AudioFile) AudioListFragment.this.displayList.get(position);
                } else {
                    if (section == 0) {
                        file = (AudioFile) AudioListFragment.this.localSearchResults.get(position);
                    }
                    if (section == 1) {
                        file = (AudioFile) AudioListFragment.this.searchResults.get(position);
                    }
                }
                if (AudioListFragment.this.select || file == null) {
                    return false;
                }
                return AudioListFragment.this.showContextMenuFor(file);
            }
        });
        this.list.setPadding(getResources().getDimensionPixelOffset(R.dimen.list_side_padding), 0, getResources().getDimensionPixelOffset(R.dimen.list_side_padding), 0);
        this.list.setScrollBarStyle(33554432);
        this.list.setClipToPadding(false);
        addOnScrollListener(new AbsListView.OnScrollListener() { // from class: com.vkontakte.android.fragments.AudioListFragment.7
            @Override // android.widget.AbsListView.OnScrollListener
            public void onScrollStateChanged(AbsListView view2, int scrollState) {
                if (scrollState == 1 && AudioListFragment.this.getActivity().getCurrentFocus() != null) {
                    InputMethodManager imm = (InputMethodManager) AudioListFragment.this.getActivity().getSystemService("input_method");
                    imm.hideSoftInputFromWindow(AudioListFragment.this.getActivity().getCurrentFocus().getWindowToken(), 0);
                    AudioListFragment.this.getActivity().getCurrentFocus().clearFocus();
                }
            }

            @Override // android.widget.AbsListView.OnScrollListener
            public void onScroll(AbsListView view2, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
            }
        });
        this.playerBar = inflater.inflate(R.layout.audio_bottom_panel, (ViewGroup) null);
        this.playerBar.setVisibility(8);
        this.contentView.addView(this.playerBar, new FrameLayout.LayoutParams(-1, Global.scale(58.0f), 80));
        this.playerBar.findViewById(R.id.audio_panel_play).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.AudioListFragment.8
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Intent intent = new Intent(AudioListFragment.this.getActivity(), (Class<?>) AudioPlayerService.class);
                intent.putExtra("action", 3);
                AudioListFragment.this.getActivity().startService(intent);
            }
        });
        this.playerBar.findViewById(R.id.audio_panel_prev).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.AudioListFragment.9
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Intent intent = new Intent(AudioListFragment.this.getActivity(), (Class<?>) AudioPlayerService.class);
                intent.putExtra("action", 6);
                AudioListFragment.this.getActivity().startService(intent);
            }
        });
        this.playerBar.findViewById(R.id.audio_panel_next).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.AudioListFragment.10
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Intent intent = new Intent(AudioListFragment.this.getActivity(), (Class<?>) AudioPlayerService.class);
                intent.putExtra("action", 5);
                AudioListFragment.this.getActivity().startService(intent);
            }
        });
        this.playerBar.findViewById(R.id.audio_panel_switcher).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.AudioListFragment.11
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                AudioListFragment.this.startActivity(new Intent(AudioListFragment.this.getActivity(), (Class<?>) AudioPlayerActivity.class));
                AudioListFragment.this.getActivity().overridePendingTransition(R.anim.slide_in, R.anim.noop);
            }
        });
        if (AudioPlayerService.sharedInstance != null) {
            this.nowPlaying = AudioPlayerService.sharedInstance.getCurrentFile();
            if (this.nowPlaying != null) {
                this.playerBar.setVisibility(0);
                ViewFlipper vs = (ViewFlipper) this.playerBar.findViewById(R.id.audio_panel_switcher);
                View v = vs.getChildAt(vs.getDisplayedChild());
                ((TextView) v.findViewById(R.id.audio_panel_artist)).setText(this.nowPlaying.artist);
                ((TextView) v.findViewById(R.id.audio_panel_title)).setText(this.nowPlaying.title);
                v.findViewById(R.id.audio_panel_artist).setSelected(true);
                v.findViewById(R.id.audio_panel_title).setSelected(true);
                getAndShowCover(this.nowPlaying.oid, this.nowPlaying.aid, (ImageView) v.findViewById(R.id.audio_panel_cover));
                ((ImageView) this.playerBar.findViewById(R.id.audio_panel_play)).setImageResource(AudioPlayerService.sharedInstance.isPlaying() ? R.drawable.ic_audio_panel_pause : R.drawable.ic_audio_panel_play);
                v.findViewById(R.id.audio_panel_progress).setVisibility(AudioPlayerService.sharedInstance.initing ? 0 : 8);
                this.list.setPadding(this.list.getPaddingLeft(), 0, this.list.getPaddingRight(), Global.scale(58.0f));
            }
        }
        updateBottomBarButtons();
        return view;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean showContextMenuFor(final AudioFile file) {
        List<CharSequence> items = new ArrayList<>();
        final List<String> values = new ArrayList<>();
        if (file.oid == Global.uid || (file.oid < 0 && Groups.isGroupAdmin(-file.oid))) {
            items.add(getString(R.string.edit));
            values.add("edit");
            items.add(getString(R.string.delete));
            values.add("delete");
        }
        if (!this.select && AudioPlayerService.sharedInstance != null && AudioPlayerService.sharedInstance.canEnqueue(file)) {
            items.add(getString(R.string.audio_add_to_queue));
            values.add("enqueue");
        }
        if (items.isEmpty()) {
            return false;
        }
        new VKAlertDialog.Builder(getActivity()).setTitle(R.string.audio).setItems((CharSequence[]) items.toArray(new CharSequence[items.size()]), new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.AudioListFragment.12
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                String action = (String) values.get(which);
                if ("edit".equals(action)) {
                    AudioListFragment.this.showEditDialog(file);
                } else if ("delete".equals(action)) {
                    AudioListFragment.this.showDeleteDialog(file);
                } else if ("enqueue".equals(action)) {
                    AudioListFragment.this.enqueue(file);
                }
            }
        }).show();
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showEditDialog(final AudioFile file) {
        View root = getActivity().getLayoutInflater().inflate(R.layout.audio_edit_dialog, (ViewGroup) null);
        final EditText title = (EditText) root.findViewById(R.id.title);
        final EditText subtitle = (EditText) root.findViewById(R.id.subtitle);
        if (file != null) {
            title.setText(file.title);
            title.setSelection(title.length());
            subtitle.setText(file.artist);
        }
        final AlertDialog dialog = new VKAlertDialog.Builder(getActivity()).setTitle(R.string.edit_audio).setView(root).setPositiveButton(R.string.ok, (DialogInterface.OnClickListener) null).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).create();
        dialog.setOnShowListener(new DialogInterface.OnShowListener() { // from class: com.vkontakte.android.fragments.AudioListFragment.13
            @Override // android.content.DialogInterface.OnShowListener
            public void onShow(DialogInterface d) {
                Button button = dialog.getButton(-1);
                if (button != null) {
                    button.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.AudioListFragment.13.1
                        @Override // android.view.View.OnClickListener
                        public void onClick(View v) {
                            AudioListFragment.this.editAudio(file, title.getText().toString(), subtitle.getText().toString(), dialog);
                        }
                    });
                }
            }
        });
        dialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void editAudio(final AudioFile file, final String newTitle, final String newArtist, final Dialog dialog) {
        new AudioEdit(file, newTitle, newArtist).setCallback(new SimpleCallback<Integer>(this) { // from class: com.vkontakte.android.fragments.AudioListFragment.14
            @Override // com.vkontakte.android.api.Callback
            public void success(Integer result) {
                if (result.intValue() > -1) {
                    dialog.cancel();
                    file.title = newTitle;
                    file.artist = newArtist;
                    AudioListFragment.this.updateList();
                }
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDeleteDialog(final AudioFile file) {
        final Context context = getActivity();
        new AlertDialog.Builder(getActivity()).setTitle(R.string.confirm).setMessage(R.string.delete_audio_confirm).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.AudioListFragment.15
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                new AudioDelete(file.oid, file.aid).setCallback(new ResultlessCallback(AudioListFragment.this) { // from class: com.vkontakte.android.fragments.AudioListFragment.15.1
                    @Override // com.vkontakte.android.api.ResultlessCallback
                    public void success() {
                        AudioListFragment.this.deleteAudio(file.aid);
                        Toast.makeText(context, R.string.audio_deleted, 0).show();
                    }
                }).exec(AudioListFragment.this.getActivity());
            }
        }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean enqueue(AudioFile file) {
        if (this.select || AudioPlayerService.sharedInstance == null) {
            return false;
        }
        boolean res = AudioPlayerService.sharedInstance.enqueue(file);
        if (!res) {
            return false;
        }
        Toast.makeText(getActivity(), R.string.audio_added_to_queue, 0).show();
        return true;
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment
    protected void onErrorRetryClick() {
        if (this.errorRequest != null) {
            super.onErrorRetryClick();
            this.currentRequest = this.errorRequest;
            this.errorRequest.exec(getActivity());
        }
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListAdapter getAdapter() {
        if (this.adapter == null) {
            this.adapter = new AudioListAdapter(this, null);
        }
        return this.adapter;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.app.DialogFragment, android.app.Fragment
    public void onDestroyView() {
        super.onDestroyView();
        this.playerBar = null;
    }

    @Override // com.vkontakte.android.fragments.ContainerFragment, android.app.DialogFragment, android.app.Fragment
    public void onDetach() {
        getActivity().getActionBar().setListNavigationCallbacks(new StubListAdapter(), null);
        getActivity().getActionBar().setNavigationMode(0);
        super.onDetach();
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListView createListView() {
        ListView l = new ListView(getActivity());
        return l;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected void setListViewAppearance(ListView l) {
        l.setSelector(R.drawable.highlight);
        l.setDivider(new ColorDrawable(-2104603));
        l.setDividerHeight(1);
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected String getEmptyText() {
        return getString(R.string.no_audios);
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        Log.d("vk", "invalidate menu, removing=" + isRemoving());
        if (!isRemoving()) {
            this.searchView.onCreateOptionsMenu(menu);
            super.onCreateOptionsMenu(menu, inflater);
        }
    }

    private void updateNavItems() {
        this.navAdapter.clear();
        if (this.uid == Global.uid) {
            this.navAdapter.add(getString(R.string.my_music));
            this.navAdapter.add(getString(R.string.recommendations));
        } else {
            this.navAdapter.add(getString(R.string.users_audio, new Object[]{getArguments().getCharSequence("username")}));
            if (this.uid > 0) {
                this.navAdapter.add(getString(R.string.recommendations));
            }
        }
        this.navAdapter.add(getString(R.string.audio_saved));
        new AudioGetAlbums(this.uid).setCallback(new Callback<VKList<AudioPlaylist>>() { // from class: com.vkontakte.android.fragments.AudioListFragment.16
            @Override // com.vkontakte.android.api.Callback
            public void success(VKList<AudioPlaylist> lists) {
                AudioListFragment.this.playlists.clear();
                AudioListFragment.this.playlists.addAll(lists);
                for (AudioPlaylist pl : lists) {
                    AudioListFragment.this.navAdapter.add(pl.title);
                }
                AudioListFragment.this.navAdapter.notifyDataSetChanged();
            }

            @Override // com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
            }
        }).exec(getActivity());
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle b) {
        super.onCreate(b);
        IntentFilter filter = new IntentFilter();
        filter.addAction(AudioPlayerService.ACTION_UPDATE_AUDIO_LISTS);
        filter.addAction(AudioPlayerService.ACTION_SERVICE_STOPPING);
        filter.addAction(AudioCache.ACTION_ALBUM_ART_AVAILABLE);
        filter.addAction(AudioCache.ACTION_FILE_ADDED);
        filter.addAction(AudioCache.ACTION_FILE_DELETED);
        VKApplication.context.registerReceiver(this.receiver, filter);
    }

    @Override // android.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        try {
            VKApplication.context.unregisterReceiver(this.receiver);
        } catch (Exception e) {
        }
        if (this.currentRequest != null) {
            this.currentRequest.cancel();
        }
    }

    @Override // android.app.Fragment
    public void onResume() {
        super.onResume();
        getActivity().setVolumeControlStream(3);
        getActivity().getWindow().setSoftInputMode(32);
        if (AudioPlayerService.sharedInstance == null && this.playerBar.getVisibility() != 8) {
            this.playerBar.setVisibility(8);
            this.adapter.notifyDataSetChanged();
        }
    }

    @Override // android.app.Fragment
    public void onPause() {
        super.onPause();
        getActivity().setVolumeControlStream(ExploreByTouchHelper.INVALID_ID);
        getActivity().getWindow().setSoftInputMode(16);
    }

    @Override // android.app.Fragment, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration cfg) {
        super.onConfigurationChanged(cfg);
        updateBottomBarButtons();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void animateStateTransition(int item, boolean in) {
        Log.i("vk", "Animate " + item + " " + in);
        if (Build.VERSION.SDK_INT < 11) {
            this.adapter.notifyDataSetChanged();
            return;
        }
        if (this.list.getHeaderViewsCount() + item >= this.list.getFirstVisiblePosition() && this.list.getHeaderViewsCount() + item <= this.list.getLastVisiblePosition()) {
            int childIdx = (this.list.getHeaderViewsCount() + item) - this.list.getFirstVisiblePosition();
            final View v = this.list.getChildAt(childIdx);
            int iconSize = Global.scale(35.0f);
            if (in) {
                v.findViewById(R.id.audio_play_icon).setVisibility(0);
                ((ImageView) v.findViewById(R.id.audio_play_icon)).setImageResource(R.drawable.ic_audio_play);
                if (Build.VERSION.SDK_INT >= 11) {
                    ArrayList<Animator> anims = new ArrayList<>();
                    anims.add(ObjectAnimator.ofFloat(v.findViewById(R.id.audio_play_icon), "translationX", -iconSize, 0.0f).setDuration(200L));
                    anims.add(ObjectAnimator.ofFloat(v.findViewById(R.id.audio_artist), "translationX", -iconSize, 0.0f).setDuration(200L));
                    anims.add(ObjectAnimator.ofFloat(v.findViewById(R.id.audio_title), "translationX", -iconSize, 0.0f).setDuration(200L));
                    if (this.list.getPaddingLeft() > 0) {
                        anims.add(ObjectAnimator.ofFloat(v.findViewById(R.id.audio_play_icon), "alpha", 0.0f, 1.0f).setDuration(200L));
                    }
                    AnimatorSet set = new AnimatorSet();
                    set.playTogether(anims);
                    set.start();
                    return;
                }
                return;
            }
            this.animatingTransitionOut = true;
            if (Build.VERSION.SDK_INT >= 11) {
                ArrayList<Animator> anims2 = new ArrayList<>();
                anims2.add(ObjectAnimator.ofFloat(v.findViewById(R.id.audio_play_icon), "translationX", -iconSize).setDuration(200L));
                anims2.add(ObjectAnimator.ofFloat(v.findViewById(R.id.audio_artist), "translationX", -iconSize).setDuration(200L));
                anims2.add(ObjectAnimator.ofFloat(v.findViewById(R.id.audio_title), "translationX", -iconSize).setDuration(200L));
                if (this.list.getPaddingLeft() > 0) {
                    anims2.add(ObjectAnimator.ofFloat(v.findViewById(R.id.audio_play_icon), "alpha", 0.0f).setDuration(200L));
                }
                AnimatorSet set2 = new AnimatorSet();
                set2.playTogether(anims2);
                set2.addListener(new Animator.AnimatorListener() { // from class: com.vkontakte.android.fragments.AudioListFragment.17
                    @Override // android.animation.Animator.AnimatorListener
                    public void onAnimationStart(Animator animation) {
                    }

                    @Override // android.animation.Animator.AnimatorListener
                    public void onAnimationRepeat(Animator animation) {
                    }

                    @Override // android.animation.Animator.AnimatorListener
                    public void onAnimationEnd(Animator animation) {
                        v.findViewById(R.id.audio_play_icon).setTranslationX(0.0f);
                        v.findViewById(R.id.audio_artist).setTranslationX(0.0f);
                        v.findViewById(R.id.audio_title).setTranslationX(0.0f);
                        v.findViewById(R.id.audio_play_icon).setVisibility(8);
                        AudioListFragment.this.animatingTransitionOut = false;
                    }

                    @Override // android.animation.Animator.AnimatorListener
                    public void onAnimationCancel(Animator animation) {
                    }
                });
                set2.start();
            }
        }
    }

    private void updateBottomBarButtons() {
        float dw = getResources().getDisplayMetrics().widthPixels / getResources().getDisplayMetrics().density;
        boolean showBtns = dw >= 500.0f;
        this.playerBar.findViewById(R.id.audio_panel_prev).setVisibility(showBtns ? 0 : 8);
        this.playerBar.findViewById(R.id.audio_panel_next).setVisibility(showBtns ? 0 : 8);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showBottomBar(AudioFile f) {
        ViewFlipper vs = (ViewFlipper) this.playerBar.findViewById(R.id.audio_panel_switcher);
        View v = vs.getChildAt(vs.getDisplayedChild());
        ((TextView) v.findViewById(R.id.audio_panel_artist)).setText(f.artist);
        ((TextView) v.findViewById(R.id.audio_panel_title)).setText(f.title);
        v.findViewById(R.id.audio_panel_artist).setSelected(true);
        v.findViewById(R.id.audio_panel_title).setSelected(true);
        getAndShowCover(f.oid, f.aid, (ImageView) v.findViewById(R.id.audio_panel_cover));
        Animation in = new TranslateAnimation(0, 0.0f, 0, 0.0f, 1, 1.0f, 1, 0.0f);
        in.setDuration(300L);
        in.setInterpolator(new DecelerateInterpolator());
        this.playerBar.setVisibility(0);
        this.playerBar.startAnimation(in);
        this.list.setPadding(this.list.getPaddingLeft(), 0, this.list.getPaddingRight(), Global.scale(58.0f));
        v.findViewById(R.id.audio_panel_progress).setVisibility(AudioPlayerService.sharedInstance.initing ? 0 : 8);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void animateBottomBar(AudioFile f, boolean forward) {
        ViewFlipper vs = (ViewFlipper) this.playerBar.findViewById(R.id.audio_panel_switcher);
        View v = vs.getChildAt(vs.getDisplayedChild() == 0 ? 1 : 0);
        ((TextView) v.findViewById(R.id.audio_panel_artist)).setText(f.artist);
        ((TextView) v.findViewById(R.id.audio_panel_title)).setText(f.title);
        v.findViewById(R.id.audio_panel_artist).setSelected(true);
        v.findViewById(R.id.audio_panel_title).setSelected(true);
        ImageView iv = (ImageView) v.findViewById(R.id.audio_panel_cover);
        getAndShowCover(f.oid, f.aid, iv);
        Animation in = new TranslateAnimation(0, 0.0f, 0, 0.0f, 2, forward ? 1.0f : -1.0f, 2, 0.0f);
        in.setDuration(300L);
        in.setInterpolator(new DecelerateInterpolator());
        Animation out = new TranslateAnimation(0, 0.0f, 0, 0.0f, 2, 0.0f, 2, forward ? -1.0f : 1.0f);
        v.findViewById(R.id.audio_panel_progress).setVisibility(AudioPlayerService.sharedInstance.initing ? 0 : 8);
        out.setDuration(300L);
        out.setInterpolator(new DecelerateInterpolator());
        vs.setInAnimation(in);
        vs.setOutAnimation(out);
        vs.showNext();
    }

    private void getAndShowCover(final int oid, final int aid, final ImageView iv) {
        iv.setImageResource(R.drawable.audio_panel_placeholder);
        Log.i("vk", "GET COVER " + oid + ", " + aid);
        AlbumArtRetriever.getCoverImage(aid, oid, 1, new AlbumArtRetriever.ImageLoadCallback() { // from class: com.vkontakte.android.fragments.AudioListFragment.18
            @Override // com.vkontakte.android.cache.AlbumArtRetriever.ImageLoadCallback
            public void onImageLoaded(final Bitmap bmp, int _oid, int _aid) {
                Log.i("vk", "GET COVER OK " + oid + ", " + aid);
                iv.post(new Runnable() { // from class: com.vkontakte.android.fragments.AudioListFragment.18.1
                    @Override // java.lang.Runnable
                    public void run() {
                        iv.setImageBitmap(bmp);
                    }
                });
            }

            @Override // com.vkontakte.android.cache.AlbumArtRetriever.ImageLoadCallback
            public void notAvailable(int oid2, int aid2) {
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setCurrentPlaylist(int id) {
        if (this.data.size() == 0) {
            loadData();
            return;
        }
        this.currentPlaylist = id;
        this.displayList.clear();
        for (AudioFile f : this.data) {
            if (id == 0 || f.playlistID == id) {
                this.displayList.add(f);
            }
        }
        if (this.adapter != null) {
            this.adapter.notifyDataSetChanged();
        }
        if (this.list != null) {
            this.list.setSelectionFromTop(0, 0);
        }
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment
    protected void doLoadData() {
        if (this.currentRequest != null) {
            this.currentRequest.cancel();
        }
        if (this.currentPlaylist == -1) {
            loadRecommendations();
        } else if (this.currentPlaylist == -2) {
            loadSaved();
        } else {
            this.currentRequest = new AudioGet(this.uid).setCallback(new SimpleCallback<VKList<AudioFile>>(this) { // from class: com.vkontakte.android.fragments.AudioListFragment.19
                @Override // com.vkontakte.android.api.Callback
                public void success(VKList<AudioFile> files) {
                    AudioListFragment.this.currentRequest = null;
                    AudioListFragment.this.onDataLoaded(files);
                    if (AudioPlayerService.sharedInstance != null) {
                        AudioListFragment.this.nowPlaying = AudioPlayerService.sharedInstance.getCurrentFile();
                    }
                    if (AudioListFragment.this.currentPlaylist < 0) {
                        AudioListFragment.this.currentPlaylist = 0;
                    }
                    if (files.size() > 0) {
                        AudioListFragment.this.setCurrentPlaylist(AudioListFragment.this.currentPlaylist);
                    }
                }

                @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse error) {
                    AudioListFragment.this.errorRequest = AudioListFragment.this.currentRequest;
                    AudioListFragment.this.currentRequest = null;
                    super.fail(error);
                }
            }).exec(this.list);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadRecommendations() {
        if (this.currentRequest != null) {
            this.currentRequest.cancel();
        }
        if (!this.refreshing) {
            showProgress();
        }
        this.currentRequest = new AudioGetRecommendations(this.uid).setCallback(new SimpleCallback<VKList<AudioFile>>(this) { // from class: com.vkontakte.android.fragments.AudioListFragment.20
            @Override // com.vkontakte.android.api.Callback
            public void success(VKList<AudioFile> files) {
                AudioListFragment.this.displayList.clear();
                AudioListFragment.this.displayList.addAll(files);
                AudioListFragment.this.adapter.notifyDataSetChanged();
                AudioListFragment.this.showContent();
                AudioListFragment.this.currentRequest = null;
                AudioListFragment.this.list.setSelectionFromTop(0, 0);
                AudioListFragment.this.currentPlaylist = -1;
                if (AudioListFragment.this.refreshing) {
                    AudioListFragment.this.refreshDone();
                }
            }

            @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                AudioListFragment.this.errorRequest = AudioListFragment.this.currentRequest;
                AudioListFragment.this.currentRequest = null;
                super.fail(error);
            }
        }).exec(this.list);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadSearch(String q) {
        if (this.searchRequest != null) {
            this.searchRequest.cancel();
            this.searchRequest = null;
        }
        if (this.errorView != null) {
            this.errorView.setVisibility(8);
        }
        this.searchRequest = new AudioSearch(q).setCallback(new SimpleCallback<VKList<AudioFile>>(this) { // from class: com.vkontakte.android.fragments.AudioListFragment.21
            @Override // com.vkontakte.android.api.Callback
            public void success(VKList<AudioFile> files) {
                AudioListFragment.this.searchRequest = null;
                AudioListFragment.this.searchResults.clear();
                AudioListFragment.this.searchResults.addAll(files);
                if (AudioListFragment.this.list != null && AudioListFragment.this.getActivity() != null) {
                    AudioListFragment.this.adapter.notifyDataSetChanged();
                    if (AudioListFragment.this.contentWrap.getVisibility() != 0) {
                        AudioListFragment.this.showContent();
                    }
                    if (AudioListFragment.this.refreshing) {
                        AudioListFragment.this.refreshDone();
                    }
                }
            }

            @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                AudioListFragment.this.errorRequest = AudioListFragment.this.currentRequest;
                AudioListFragment.this.searchRequest = null;
                if (AudioListFragment.this.list != null && AudioListFragment.this.getActivity() != null) {
                    super.fail(error);
                }
            }
        }).exec(this.list);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doLocalSearch(String q) {
        int i = R.string.no_audios_me;
        this.localSearchResults.clear();
        if (q == null) {
            this.searching = false;
            EmptyView emptyView = this.emptyView;
            if (this.uid != 0) {
                i = R.string.no_audios;
            }
            emptyView.setText(i);
            this.contentWrap.setVisibility(0);
            this.progress.setVisibility(8);
            return;
        }
        String q2 = q.toLowerCase();
        for (AudioFile f : this.displayList) {
            if (f.artist.toLowerCase().indexOf(q2) > -1 || f.title.toLowerCase().indexOf(q2) > -1) {
                this.localSearchResults.add(f);
            }
        }
        if (this.adapter != null) {
            this.adapter.notifyDataSetChanged();
            if (this.searching) {
                this.emptyView.setText(R.string.nothing_found);
                if (this.localSearchResults.size() == 0) {
                    this.contentWrap.setVisibility(8);
                    this.progress.setVisibility(0);
                    return;
                }
                return;
            }
            EmptyView emptyView2 = this.emptyView;
            if (this.uid != 0) {
                i = R.string.no_audios;
            }
            emptyView2.setText(i);
            this.contentWrap.setVisibility(0);
            this.progress.setVisibility(8);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadSaved() {
        if (this.currentRequest != null) {
            this.currentRequest.cancel();
        }
        if (!this.refreshing) {
            showProgress();
        }
        new Thread(new Runnable() { // from class: com.vkontakte.android.fragments.AudioListFragment.22
            @Override // java.lang.Runnable
            public void run() {
                AudioCache.refillIDs(AudioListFragment.this.getActivity());
                ArrayList<AudioFile> cached = AudioCache.getCachedList(AudioListFragment.this.getActivity());
                AudioListFragment.this.displayList.clear();
                AudioListFragment.this.displayList.addAll(cached);
                AudioListFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.AudioListFragment.22.1
                    @Override // java.lang.Runnable
                    public void run() {
                        AudioListFragment.this.updateList();
                        AudioListFragment.this.showContent();
                        if (AudioListFragment.this.refreshing) {
                            AudioListFragment.this.refreshDone();
                        }
                    }
                });
            }
        }).start();
    }

    private class AudioListAdapter extends MultiSectionAdapter {
        private AudioListAdapter() {
        }

        /* synthetic */ AudioListAdapter(AudioListFragment x0, AnonymousClass1 x1) {
            this();
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getItemCount(int section) {
            if (AudioListFragment.this.searching) {
                return section == 0 ? AudioListFragment.this.localSearchResults.size() : AudioListFragment.this.searchResults.size();
            }
            return AudioListFragment.this.displayList.size();
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public Object getItem(int section, int position) {
            AudioFile file = null;
            if (!AudioListFragment.this.searching) {
                AudioFile file2 = (AudioFile) AudioListFragment.this.displayList.get(position);
                return file2;
            }
            if (section == 0) {
                file = (AudioFile) AudioListFragment.this.localSearchResults.get(position);
            }
            if (section == 1) {
                AudioFile file3 = (AudioFile) AudioListFragment.this.searchResults.get(position);
                return file3;
            }
            return file;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter, android.widget.Adapter
        public long getItemId(int position) {
            return 0L;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public View getView(int section, int position, View convertView) {
            View v;
            if (convertView == null) {
                v = View.inflate(AudioListFragment.this.getActivity(), R.layout.audio_list_item, null);
            } else {
                v = convertView;
            }
            AudioFile file = null;
            if (!AudioListFragment.this.searching) {
                file = (AudioFile) AudioListFragment.this.displayList.get(position);
            } else {
                if (section == 0) {
                    file = (AudioFile) AudioListFragment.this.localSearchResults.get(position);
                }
                if (section == 1) {
                    file = (AudioFile) AudioListFragment.this.searchResults.get(position);
                }
            }
            ((TextView) v.findViewById(R.id.audio_artist)).setText(file.artist);
            ((TextView) v.findViewById(R.id.audio_title)).setText(file.title);
            boolean isCurrent = AudioPlayerService.sharedInstance != null && (file.equals(AudioPlayerService.sharedInstance.getCurrentFile()) || file.equalsAdded(AudioPlayerService.sharedInstance.getCurrentFile()));
            boolean isCached = AudioCache.cachedIDs.contains(file.oid + "_" + file.aid);
            boolean pt = isCurrent && AudioPlayerService.sharedInstance.isPlaying();
            if (!AudioListFragment.this.animatingTransitionOut) {
                v.findViewById(R.id.audio_play_icon).setVisibility(isCurrent ? 0 : 8);
            }
            ((ImageView) v.findViewById(R.id.audio_play_icon)).setImageResource(pt ? R.drawable.ic_audio_play : R.drawable.ic_audio_pause);
            v.findViewById(R.id.audio_saved_icon).setVisibility(isCached ? 0 : 8);
            v.findViewById(R.id.audio_duration).setVisibility((AudioListFragment.this.searching && section == 1) ? 0 : 8);
            if (AudioListFragment.this.searching && section == 1) {
                ((TextView) v.findViewById(R.id.audio_duration)).setText(String.format("%d:%02d", Integer.valueOf(file.duration / 60), Integer.valueOf(file.duration % 60)));
            }
            return v;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public String getSectionTitle(int section) {
            return AudioListFragment.this.getString(R.string.search_results);
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getSectionCount() {
            return AudioListFragment.this.searching ? 2 : 1;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public long getItemId(int section, int item) {
            return 0L;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public boolean isSectionHeaderVisible(int section) {
            return section > 0 && AudioListFragment.this.searchResults.size() > 0;
        }
    }
}

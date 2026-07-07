package com.vkontakte.android.fragments;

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
import android.os.Bundle;
import android.support.v4.content.LocalBroadcastManager;
import android.text.ClipboardManager;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.gms.analytics.ecommerce.ProductAction;
import com.vkontakte.android.Auth;
import com.vkontakte.android.Global;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.NewsEntry;
import com.vkontakte.android.R;
import com.vkontakte.android.RepostActivity;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.VideoAttachment;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.VideoFile;
import com.vkontakte.android.api.video.VideoAdd;
import com.vkontakte.android.api.video.VideoEdit;
import com.vkontakte.android.api.video.VideoRemoveFromAlbum;
import com.vkontakte.android.api.wall.WallDelete;
import com.vkontakte.android.data.Groups;
import com.vkontakte.android.data.Posts;
import com.vkontakte.android.ui.MultiColumnListView;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public abstract class AbsVideoListFragment extends PreloadingListFragment<VideoFile> {
    private static final String ACTION_VIDEO_ADDED = "com.vkontakte.android.VIDEO_ADDED";
    private View.OnClickListener actionsClickListener;
    private VideoAdapter adapter;
    private int itemHeight;
    private int numColumns;
    private BroadcastReceiver receiver;
    protected boolean selectMode;

    protected abstract String getReferer();

    public AbsVideoListFragment() {
        super(20);
        this.actionsClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.AbsVideoListFragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (v.getTag() != null) {
                    int pos = ((Integer) v.getTag()).intValue();
                    ArrayList<String> opts = new ArrayList<>();
                    final ArrayList<String> acts = new ArrayList<>();
                    final VideoFile vf = (VideoFile) AbsVideoListFragment.this.data.get(pos);
                    if (vf.canEdit) {
                        opts.add(AbsVideoListFragment.this.getResources().getString(R.string.edit));
                        acts.add("edit");
                    }
                    if (AbsVideoListFragment.this.getOwnerID() == Global.uid || (vf.oid < 0 && Groups.getAdminLevel(-vf.oid) >= 2)) {
                        opts.add(AbsVideoListFragment.this.getResources().getString(R.string.delete));
                        acts.add("delete");
                    }
                    if (vf.oid != Global.uid && AbsVideoListFragment.this.getOwnerID() != Global.uid && Global.uid > 0) {
                        opts.add(AbsVideoListFragment.this.getResources().getString(R.string.add));
                        acts.add(ProductAction.ACTION_ADD);
                    }
                    opts.add(AbsVideoListFragment.this.getResources().getString(R.string.copy_link));
                    acts.add("link");
                    opts.add(AbsVideoListFragment.this.getResources().getString(R.string.repost));
                    acts.add("repost");
                    if (pos >= 0 && pos < AbsVideoListFragment.this.data.size()) {
                        PopupMenu pm = new PopupMenu(AbsVideoListFragment.this.getActivity(), v);
                        for (int i = 0; i < opts.size(); i++) {
                            pm.getMenu().add(0, i, 0, opts.get(i));
                        }
                        pm.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() { // from class: com.vkontakte.android.fragments.AbsVideoListFragment.1.1
                            @Override // android.widget.PopupMenu.OnMenuItemClickListener
                            public boolean onMenuItemClick(MenuItem item) {
                                String act = (String) acts.get(item.getItemId());
                                if ("comments".equals(act)) {
                                    AbsVideoListFragment.this.openVideoComments(vf);
                                    return true;
                                }
                                if (ProductAction.ACTION_ADD.equals(act)) {
                                    AbsVideoListFragment.this.addVideo(vf);
                                    return true;
                                }
                                if ("edit".equals(act)) {
                                    AbsVideoListFragment.this.showEditDialog(vf);
                                    return true;
                                }
                                if ("delete".equals(act)) {
                                    AbsVideoListFragment.this.deleteVideo(vf);
                                    return true;
                                }
                                if ("link".equals(act)) {
                                    AbsVideoListFragment.this.copyLink(vf);
                                    return true;
                                }
                                if ("repost".equals(act)) {
                                    AbsVideoListFragment.this.repost(vf);
                                    return true;
                                }
                                return true;
                            }
                        });
                        pm.show();
                    }
                }
            }
        };
        this.receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.fragments.AbsVideoListFragment.2
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                if (AbsVideoListFragment.ACTION_VIDEO_ADDED.equals(intent.getAction()) && AbsVideoListFragment.this.getOwnerID() == Global.uid && AbsVideoListFragment.this.getAlbumID() == -2) {
                    VideoFile vf = (VideoFile) intent.getParcelableExtra("video");
                    AbsVideoListFragment.this.prepend(vf);
                }
                if (Posts.ACTION_POST_DELETED_BROADCAST.equals(intent.getAction()) && intent.getIntExtra("type", 0) == 2) {
                    AbsVideoListFragment.this.removeItem(intent.getIntExtra("owner_id", 0), intent.getIntExtra("post_id", 0));
                }
            }
        };
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        LocalBroadcastManager.getInstance(act).registerReceiver(this.receiver, new IntentFilter(ACTION_VIDEO_ADDED));
        VKApplication.context.registerReceiver(this.receiver, new IntentFilter(Posts.ACTION_POST_DELETED_BROADCAST));
    }

    @Override // com.vkontakte.android.fragments.ContainerFragment, android.app.DialogFragment, android.app.Fragment
    public void onDetach() {
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(this.receiver);
        try {
            VKApplication.context.unregisterReceiver(this.receiver);
        } catch (Exception e) {
        }
        super.onDetach();
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListAdapter getAdapter() {
        if (this.adapter == null) {
            this.adapter = new VideoAdapter();
        }
        return this.adapter;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListImageLoaderAdapter getImageLoaderAdapter() {
        return new VideoImagesAdapter();
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    public ListView createListView() {
        return new MultiColumnListView(getActivity());
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected void setListViewAppearance(ListView list) {
        list.setDividerHeight(0);
        list.setSelector(R.drawable.highlight_post);
        list.setDrawSelectorOnTop(true);
    }

    @Override // android.app.Fragment, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration cfg) {
        super.onConfigurationChanged(cfg);
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment, android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup parent, Bundle state) {
        View v = super.onCreateView(inflater, parent, state);
        v.setBackgroundColor(getResources().getColor(R.color.cards_bg));
        ((MultiColumnListView) this.list).setOnResizeListener(new MultiColumnListView.OnResizeListener() { // from class: com.vkontakte.android.fragments.AbsVideoListFragment.3
            @Override // com.vkontakte.android.ui.MultiColumnListView.OnResizeListener
            public void onResize(int w, int h) {
                AbsVideoListFragment.this.updateSizes(w);
            }
        });
        return v;
    }

    protected int getOwnerID() {
        return 0;
    }

    protected int getAlbumID() {
        return 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSizes(int sw) {
        float maxW = Global.scale(350.0f);
        int colCount = Math.max(Math.round(sw / maxW), 1);
        ((MultiColumnListView) this.list).setColumnCount(colCount);
        this.itemHeight = Math.round((((sw / colCount) - Global.scale(4.0f)) / 1.77777f) + Global.scale(82.0f));
        this.numColumns = colCount;
    }

    protected void openVideoComments(VideoFile vf) {
        Bundle args = new Bundle();
        args.putParcelable("entry", convertToPost(vf));
        args.putString("referer", getReferer());
        Navigate.to("PostViewFragment", args, getActivity());
    }

    protected void repost(VideoFile vf) {
        if (Auth.ensureLoggedIn(getActivity())) {
            Intent intent = new Intent(getActivity(), (Class<?>) RepostActivity.class);
            intent.putExtra("post", convertToPost(vf));
            startActivity(intent);
        }
    }

    protected NewsEntry convertToPost(VideoFile vf) {
        NewsEntry post = new NewsEntry();
        post.attachments.add(new VideoAttachment(vf));
        int i = vf.oid;
        post.ownerID = i;
        post.userID = i;
        post.postID = vf.vid;
        post.type = 2;
        post.text = vf.descr;
        post.time = vf.date;
        post.userName = vf.ownerName;
        post.userPhotoURL = vf.ownerPhoto;
        if (vf.canComment || vf.oid == Global.uid) {
            post.flags |= 2;
        }
        if (vf.liked) {
            post.flags |= 8;
        }
        if (vf.canRepost) {
            post.flags |= 1;
        }
        post.numLikes = vf.likes;
        return post;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteVideo(final VideoFile vf) {
        final boolean deleteFile = ((getAlbumID() == 0 || getAlbumID() == -2) && vf.canEdit) || ((vf.oid == Global.uid || vf.canEdit) && getAlbumID() == -1 && getOwnerID() == vf.oid);
        new VKAlertDialog.Builder(getActivity()).setMessage(deleteFile ? R.string.delete_video_confirm : R.string.delete_video_confirm_album).setTitle(R.string.delete_video).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.AbsVideoListFragment.4
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                AbsVideoListFragment.this.doDeleteVideo(vf, deleteFile);
            }
        }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doDeleteVideo(final VideoFile vf, boolean deleteFile) {
        if (deleteFile) {
            new WallDelete(vf.oid, vf.vid, 2).setCallback(new ResultlessCallback(getActivity()) { // from class: com.vkontakte.android.fragments.AbsVideoListFragment.5
                @Override // com.vkontakte.android.api.ResultlessCallback
                public void success() {
                    AbsVideoListFragment.this.removeItem(vf.oid, vf.vid);
                }
            }).wrapProgress(getActivity()).exec(getActivity());
        } else {
            new VideoRemoveFromAlbum(vf.oid, vf.vid, getOwnerID(), getAlbumID()).setCallback(new ResultlessCallback(this) { // from class: com.vkontakte.android.fragments.AbsVideoListFragment.6
                @Override // com.vkontakte.android.api.ResultlessCallback
                public void success() {
                    AbsVideoListFragment.this.removeItem(vf.oid, vf.vid);
                }
            }).wrapProgress(getActivity()).exec(getActivity());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void copyLink(VideoFile vf) {
        ClipboardManager cm = (ClipboardManager) getActivity().getSystemService("clipboard");
        cm.setText("http://openvk.xyz/video" + vf.oid + "_" + vf.vid);
        Toast.makeText(getActivity(), R.string.link_copied, 0).show();
    }

    public void removeItem(int oid, int vid) {
        for (VideoFile f : this.data) {
            if (f.oid == oid && f.vid == vid) {
                this.data.remove(f);
                updateList();
                return;
            }
        }
    }

    /* JADX WARN: Type inference incomplete: some casts might be missing */
    public void prepend(VideoFile videoFile) {
        this.data.add(0, videoFile);
        updateList();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addVideo(final VideoFile vf) {
        new VideoAdd(vf.oid, vf.vid).setCallback(new SimpleCallback<Integer>(getActivity()) { // from class: com.vkontakte.android.fragments.AbsVideoListFragment.7
            @Override // com.vkontakte.android.api.Callback
            public void success(Integer vid) {
                Toast.makeText(AbsVideoListFragment.this.getActivity(), AbsVideoListFragment.this.getResources().getString(R.string.video_added, vf.title), 0).show();
                Intent intent = new Intent(AbsVideoListFragment.ACTION_VIDEO_ADDED);
                intent.putExtra("video", vf);
                LocalBroadcastManager.getInstance(AbsVideoListFragment.this.getActivity()).sendBroadcast(intent);
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showEditDialog(final VideoFile vf) {
        int i = android.R.layout.simple_spinner_item;
        View root = getActivity().getLayoutInflater().inflate(R.layout.video_edit_dialog, (ViewGroup) null);
        final EditText title = (EditText) root.findViewById(R.id.title);
        final EditText subtitle = (EditText) root.findViewById(R.id.subtitle);
        final Spinner albumPrivacySpinner = (Spinner) root.findViewById(R.id.edit_video_privacy);
        ArrayAdapter<CharSequence> albumPrivacyAdapter = new ArrayAdapter<CharSequence>(getActivity(), i, getResources().getStringArray(R.array.album_privacy_options)) { // from class: com.vkontakte.android.fragments.AbsVideoListFragment.8
            @Override // android.widget.ArrayAdapter, android.widget.Adapter
            public int getCount() {
                return super.getCount() - 1;
            }
        };
        albumPrivacyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        albumPrivacySpinner.setAdapter((SpinnerAdapter) albumPrivacyAdapter);
        final Spinner commentPrivacySpinner = (Spinner) root.findViewById(R.id.edi_video_privacy_comments);
        ArrayAdapter<CharSequence> commentsPrivacyAdapter = new ArrayAdapter<CharSequence>(getActivity(), i, getResources().getStringArray(R.array.album_privacy_options)) { // from class: com.vkontakte.android.fragments.AbsVideoListFragment.9
            @Override // android.widget.ArrayAdapter, android.widget.Adapter
            public int getCount() {
                return super.getCount() - 1;
            }
        };
        commentsPrivacyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        commentPrivacySpinner.setAdapter((SpinnerAdapter) commentsPrivacyAdapter);
        if (vf != null) {
            if (vf.oid < 0) {
                root.findViewById(R.id.edit_video_privacy_wrap).setVisibility(8);
            }
            title.setText(vf.title);
            title.setSelection(title.length());
            subtitle.setText(vf.descr);
            albumPrivacySpinner.setSelection(vf.privacy);
            commentPrivacySpinner.setSelection(vf.privacyComment);
        }
        final AlertDialog dialog = new VKAlertDialog.Builder(getActivity()).setTitle(R.string.edit_video).setView(root).setPositiveButton(R.string.ok, (DialogInterface.OnClickListener) null).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).create();
        dialog.setOnShowListener(new DialogInterface.OnShowListener() { // from class: com.vkontakte.android.fragments.AbsVideoListFragment.10
            @Override // android.content.DialogInterface.OnShowListener
            public void onShow(DialogInterface d) {
                Button button = dialog.getButton(-1);
                if (button != null) {
                    button.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.AbsVideoListFragment.10.1
                        @Override // android.view.View.OnClickListener
                        public void onClick(View v) {
                            AbsVideoListFragment.this.editVideo(vf, title.getText().toString(), subtitle.getText().toString(), albumPrivacySpinner.getSelectedItemPosition(), commentPrivacySpinner.getSelectedItemPosition(), dialog);
                        }
                    });
                }
            }
        });
        dialog.show();
        title.addTextChangedListener(new TextWatcher() { // from class: com.vkontakte.android.fragments.AbsVideoListFragment.11
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i2, int i22, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i2, int i22, int i3) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                dialog.getButton(-1).setEnabled(editable.length() > 0);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void editVideo(final VideoFile video, final String newTitle, final String newDescription, final int privacy, final int commentsPrivacy, final Dialog dialog) {
        new VideoEdit(video, newTitle, newDescription, privacy, commentsPrivacy).setCallback(new ResultlessCallback(getActivity()) { // from class: com.vkontakte.android.fragments.AbsVideoListFragment.12
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                dialog.cancel();
                video.title = newTitle;
                video.descr = newDescription;
                video.privacy = privacy;
                video.privacyComment = commentsPrivacy;
                AbsVideoListFragment.this.updateList();
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    private class VideoAdapter extends BaseAdapter {
        private VideoAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return AbsVideoListFragment.this.data.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int arg0) {
            return null;
        }

        @Override // android.widget.Adapter
        public long getItemId(int pos) {
            VideoFile vf = (VideoFile) AbsVideoListFragment.this.data.get(pos);
            return (((long) vf.oid) << 32) | ((long) vf.vid);
        }

        @Override // android.widget.Adapter
        public View getView(int pos, View conv, ViewGroup group) {
            String d;
            if (conv == null) {
                conv = View.inflate(AbsVideoListFragment.this.getActivity(), R.layout.video_list_item, null);
            }
            conv.setLayoutParams(new AbsListView.LayoutParams(-1, AbsVideoListFragment.this.itemHeight));
            VideoFile v = (VideoFile) AbsVideoListFragment.this.data.get(pos);
            if (v.duration > 3600) {
                d = String.format("%d:%02d:%02d", Integer.valueOf(v.duration / 3600), Integer.valueOf((v.duration % 3600) / 60), Integer.valueOf(v.duration % 60));
            } else {
                d = String.format("%d:%02d", Integer.valueOf(v.duration / 60), Integer.valueOf(v.duration % 60));
            }
            ((TextView) conv.findViewById(R.id.album_title)).setText(v.title);
            ((TextView) conv.findViewById(R.id.album_qty)).setText(v.ownerName + "\n" + (v.views > 0 ? AbsVideoListFragment.this.getResources().getQuantityString(R.plurals.video_views, v.views, Integer.valueOf(v.views)) : AbsVideoListFragment.this.getResources().getString(R.string.no_views)));
            ((TextView) conv.findViewById(R.id.video_duration)).setText(d);
            conv.findViewById(R.id.video_duration).setVisibility(v.duration > 0 ? 0 : 8);
            if (AbsVideoListFragment.this.imgLoader.isAlreadyLoaded(v.urlBigThumb)) {
                ((ImageView) conv.findViewById(R.id.album_thumb)).setImageBitmap(AbsVideoListFragment.this.imgLoader.get(v.urlBigThumb));
            } else {
                ((ImageView) conv.findViewById(R.id.album_thumb)).setImageDrawable(new ColorDrawable(-855310));
            }
            conv.findViewById(R.id.album_actions).setTag(Integer.valueOf(pos));
            conv.findViewById(R.id.album_actions).setVisibility(AbsVideoListFragment.this.selectMode ? 8 : 0);
            conv.findViewById(R.id.album_actions).setOnClickListener(AbsVideoListFragment.this.actionsClickListener);
            return conv;
        }
    }

    private class VideoImagesAdapter implements ListImageLoaderAdapter {
        private VideoImagesAdapter() {
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return AbsVideoListFragment.this.data.size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            return 1;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            return ((VideoFile) AbsVideoListFragment.this.data.get(item)).urlBigThumb;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            View v;
            if (AbsVideoListFragment.this.getActivity() != null && AbsVideoListFragment.this.list != null && item >= AbsVideoListFragment.this.list.getFirstVisiblePosition() && item <= AbsVideoListFragment.this.list.getLastVisiblePosition() && AbsVideoListFragment.this.list != null && (v = ((MultiColumnListView) AbsVideoListFragment.this.list).getItemView(item)) != null && v.findViewById(R.id.album_thumb) != null) {
                ((ImageView) v.findViewById(R.id.album_thumb)).setImageBitmap(bitmap);
            }
        }
    }
}

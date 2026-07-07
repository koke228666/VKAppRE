package com.vkontakte.android.fragments;

import android.app.Activity;
import android.app.AlertDialog;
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
import android.text.ClipboardManager;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Checkable;
import android.widget.CheckedTextView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import android.widget.Toast;
import com.facebook.android.Facebook;
import com.vkontakte.android.FragmentWrapperActivity;
import com.vkontakte.android.Global;
import com.vkontakte.android.MultiSectionImageLoaderAdapter;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.MultiThumbPhotoAlbum;
import com.vkontakte.android.api.PhotoAlbum;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.photos.PhotosCreateAlbum;
import com.vkontakte.android.api.photos.PhotosDeleteAlbum;
import com.vkontakte.android.api.photos.PhotosEditAlbum;
import com.vkontakte.android.api.photos.PhotosGetAlbums;
import com.vkontakte.android.data.Groups;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import com.vkontakte.android.ui.MultiColumnListView;
import com.vkontakte.android.ui.MultiSectionAdapter;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;
import com.vkontakte.android.upload.Upload;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: loaded from: classes.dex */
public class PhotoAlbumsFragment extends BaseListFragment<PhotoAlbum> {
    private static final int SELECT_RESULT = 8294;
    private PhotoAlbumsAdapter adapter;
    private AlbumCoversAdapter imageAdapter;
    private boolean isAdmin;
    private int itemHeight;
    private boolean needSystem;
    private int numColumns;
    private boolean select;
    private int uid;
    private String userName;
    private ArrayList<PhotoAlbum> albums = new ArrayList<>();
    private ArrayList<PhotoAlbum> system = new ArrayList<>();
    private BroadcastReceiver receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.fragments.PhotoAlbumsFragment.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context arg0, Intent intent) {
            if (Upload.ACTION_PHOTO_ADDED.equals(intent.getAction())) {
                int aid = intent.getIntExtra(Facebook.ATTRIBUTION_ID_COLUMN_NAME, 0);
                for (PhotoAlbum album : PhotoAlbumsFragment.this.albums) {
                    if (aid == album.id) {
                        album.numPhotos++;
                        PhotoAlbumsFragment.this.updateList();
                    }
                }
            }
            if (Upload.ACTION_PHOTO_REMOVED.equals(intent.getAction())) {
                int aid2 = intent.getIntExtra(Facebook.ATTRIBUTION_ID_COLUMN_NAME, 0);
                for (PhotoAlbum album2 : PhotoAlbumsFragment.this.albums) {
                    if (aid2 == album2.id) {
                        album2.numPhotos--;
                        PhotoAlbumsFragment.this.updateList();
                    }
                }
            }
            if (PhotoViewerFragment.ACTION_UPDATE_ALBUM_COVER.equals(intent.getAction())) {
                PhotoAlbumsFragment.this.setCover(intent.getIntExtra(Facebook.ATTRIBUTION_ID_COLUMN_NAME, 0), intent.getStringExtra("new_cover_url"));
            }
        }
    };
    private View.OnClickListener menuClickListener = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.PhotoAlbumsFragment.2
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            final int pos = ((Integer) v.getTag()).intValue();
            if (((PhotoAlbum) PhotoAlbumsFragment.this.albums.get(pos)).id >= 0) {
                PopupMenu pm = new PopupMenu(PhotoAlbumsFragment.this.getActivity(), v);
                pm.getMenu().add(0, 0, 0, PhotoAlbumsFragment.this.getResources().getString(R.string.edit));
                pm.getMenu().add(0, 1, 0, PhotoAlbumsFragment.this.getResources().getString(R.string.delete));
                pm.getMenu().add(0, 2, 0, PhotoAlbumsFragment.this.getResources().getString(R.string.copy_link));
                pm.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() { // from class: com.vkontakte.android.fragments.PhotoAlbumsFragment.2.1
                    @Override // android.widget.PopupMenu.OnMenuItemClickListener
                    public boolean onMenuItemClick(MenuItem item) {
                        switch (item.getItemId()) {
                            case 0:
                                PhotoAlbumsFragment.this.editAlbum((PhotoAlbum) PhotoAlbumsFragment.this.albums.get(pos));
                                break;
                            case 1:
                                PhotoAlbumsFragment.this.deleteAlbum(((PhotoAlbum) PhotoAlbumsFragment.this.albums.get(pos)).id);
                                break;
                            case 2:
                                PhotoAlbumsFragment.this.copyLink(pos);
                                break;
                        }
                        return true;
                    }
                });
                pm.show();
            }
        }
    };

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle b) {
        super.onCreate(b);
        IntentFilter filter = new IntentFilter();
        filter.addAction(Upload.ACTION_PHOTO_ADDED);
        filter.addAction(Upload.ACTION_PHOTO_REMOVED);
        filter.addAction(PhotoViewerFragment.ACTION_UPDATE_ALBUM_COVER);
        VKApplication.context.registerReceiver(this.receiver, filter, "com.vkontakte.android.permission.ACCESS_DATA", null);
    }

    @Override // android.app.Fragment
    public void onDestroy() {
        try {
            VKApplication.context.unregisterReceiver(this.receiver);
        } catch (Exception e) {
        }
        super.onDestroy();
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        menu.clear();
        inflater.inflate(R.menu.photoalbums, menu);
        MenuItem item = menu.findItem(R.id.create);
        boolean showCreate = this.isAdmin && (!getArguments().getBoolean("select") || getArguments().getBoolean("select_album"));
        item.setVisible(showCreate);
        if (showCreate) {
            setFloatingMenuItem(item);
        }
    }

    @Override // android.app.Fragment, com.vkontakte.android.ui.FABHelper.OnOptionItemSelectedListener
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.create) {
            showCreateBox(null);
            return true;
        }
        return true;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    public ListView createListView() {
        return new MultiColumnListView(getActivity());
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.app.Fragment
    public void onAttach(Activity act) {
        this.uid = getArguments().getInt(GiftCategoryFragment.Extra.User);
        this.isAdmin = this.uid == 0 || this.uid == Global.uid || (this.uid < 0 && Groups.isGroupAdmin(-this.uid));
        this.needSystem = getArguments().getBoolean("need_system");
        this.select = getArguments().getBoolean("select") || getArguments().getBoolean("select_album");
        this.userName = getArguments().getString("user_name");
        super.onAttach(act);
        if (getArguments() != null && getArguments().containsKey("title")) {
            setTitle(getArguments().getString("title"));
        } else if (!getArguments().getBoolean("no_title")) {
            setTitle(R.string.albums);
        }
        setHasOptionsMenu(true);
        setRefreshEnabled(false);
        loadData();
    }

    @Override // android.app.Fragment, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration cfg) {
        super.onConfigurationChanged(cfg);
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment, android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup parent, Bundle state) {
        View v = super.onCreateView(inflater, parent, state);
        ((MultiColumnListView) this.list).setOnResizeListener(new MultiColumnListView.OnResizeListener() { // from class: com.vkontakte.android.fragments.PhotoAlbumsFragment.3
            @Override // com.vkontakte.android.ui.MultiColumnListView.OnResizeListener
            public void onResize(int w, int h) {
                PhotoAlbumsFragment.this.updateSizes(w);
            }
        });
        this.contentView.setBackgroundColor(getResources().getColor(R.color.cards_bg));
        return v;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListAdapter getAdapter() {
        if (this.adapter == null) {
            this.adapter = new PhotoAlbumsAdapter();
        }
        return this.adapter;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListImageLoaderAdapter getImageLoaderAdapter() {
        if (this.imageAdapter == null) {
            this.imageAdapter = new AlbumCoversAdapter();
        }
        return this.imageAdapter;
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment
    protected void doLoadData() {
        this.currentRequest = new PhotosGetAlbums(getArguments().getInt(GiftCategoryFragment.Extra.User), getArguments().getBoolean("need_system")).setCallback(new SimpleCallback<PhotosGetAlbums.Result>(this) { // from class: com.vkontakte.android.fragments.PhotoAlbumsFragment.4
            @Override // com.vkontakte.android.api.Callback
            public void success(PhotosGetAlbums.Result r) {
                PhotoAlbumsFragment.this.albums.addAll(r.albums);
                PhotoAlbumsFragment.this.system.addAll(r.system);
                if (PhotoAlbumsFragment.this.getArguments().getInt(GiftCategoryFragment.Extra.User) < 0) {
                    Iterator<PhotoAlbum> itrtr = PhotoAlbumsFragment.this.system.iterator();
                    while (itrtr.hasNext()) {
                        PhotoAlbum a = itrtr.next();
                        if (a.numPhotos == 0 && !a.canUpload) {
                            itrtr.remove();
                        }
                    }
                }
                PhotoAlbumsFragment.this.loaded = true;
                PhotoAlbumsFragment.this.dataLoading = false;
                PhotoAlbumsFragment.this.showContent();
                PhotoAlbumsFragment.this.updateList();
            }
        }).exec(getActivity());
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> aview, View view, int pos, long id) {
        PhotoAlbum album;
        int[] idx = this.adapter.resolveIndex(pos);
        if (idx[0] == 0) {
            album = this.system.get(idx[1]);
        } else {
            album = this.albums.get(idx[1]);
        }
        if (getArguments().getBoolean("select_album")) {
            Intent intent = new Intent();
            intent.putExtra("album", album);
            getActivity().setResult(-1, intent);
            getActivity().finish();
            return;
        }
        Bundle args = new Bundle();
        args.putParcelable("album", album);
        if (!getArguments().getBoolean("select")) {
            Navigate.to("PhotoListFragment", args, getActivity(), Build.VERSION.SDK_INT >= 14 && !Build.BRAND.toLowerCase().contains("zte"), -1, -1);
            return;
        }
        args.putBoolean("select", true);
        Intent intent2 = new Intent(getActivity(), (Class<?>) FragmentWrapperActivity.class);
        intent2.putExtra("class", "PhotoListFragment");
        intent2.putExtra("args", args);
        if (Build.VERSION.SDK_INT >= 14 && !Build.BRAND.toLowerCase().contains("zte")) {
            intent2.putExtra("overlaybar", true);
        }
        startActivityForResult(intent2, SELECT_RESULT);
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected void setListViewAppearance(ListView list) {
        list.setDividerHeight(0);
        list.setSelector(R.drawable.highlight_post);
        list.setDrawSelectorOnTop(true);
    }

    public void deleteAlbum(final int aid) {
        new VKAlertDialog.Builder(getActivity()).setTitle(R.string.delete_album).setMessage(R.string.delete_album_confirm).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.PhotoAlbumsFragment.5
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                PhotoAlbumsFragment.this.doDelete(aid);
            }
        }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doDelete(final int aid) {
        new PhotosDeleteAlbum(aid, this.uid < 0 ? -this.uid : 0).setCallback(new ResultlessCallback(getActivity()) { // from class: com.vkontakte.android.fragments.PhotoAlbumsFragment.6
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                PhotoAlbumsFragment.this.remove(aid);
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    public void editAlbum(PhotoAlbum album) {
        showCreateBox(album);
    }

    private void showCreateBox(final PhotoAlbum a) {
        final View view = View.inflate(getActivity(), R.layout.create_photo_album, null);
        final EditText titleText = (EditText) view.findViewById(R.id.create_album_title);
        final TextView descrText = (TextView) view.findViewById(R.id.create_album_descr);
        final CheckedTextView uploadByAdminsOnly = (CheckedTextView) view.findViewById(R.id.photo_album_community_privacy);
        final CheckedTextView commentsDisabledCheckbox = (CheckedTextView) view.findViewById(R.id.photo_album_community_privacy_comment);
        final Spinner privacySpinner = (Spinner) view.findViewById(R.id.create_album_privacy);
        final Spinner privacyCommentsSpinner = (Spinner) view.findViewById(R.id.create_album_privacy_comments);
        View.OnClickListener toggler = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.PhotoAlbumsFragment.7
            /* JADX WARN: Multi-variable type inference failed */
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                ((Checkable) view2).toggle();
            }
        };
        uploadByAdminsOnly.setOnClickListener(toggler);
        commentsDisabledCheckbox.setOnClickListener(toggler);
        if (this.uid >= 0) {
            view.findViewById(R.id.page_privacy_wrap).setVisibility(0);
            view.findViewById(R.id.community_privacy_wrap).setVisibility(8);
            ArrayAdapter<CharSequence> albumPrivacyAdapter = new ArrayAdapter<CharSequence>(getActivity(), android.R.layout.simple_spinner_item, getResources().getStringArray(R.array.album_privacy_options)) { // from class: com.vkontakte.android.fragments.PhotoAlbumsFragment.8
                @Override // android.widget.ArrayAdapter, android.widget.Adapter
                public int getCount() {
                    return super.getCount() - 1;
                }
            };
            albumPrivacyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            privacySpinner.setAdapter((SpinnerAdapter) albumPrivacyAdapter);
            ArrayAdapter<CharSequence> commentsPrivacyAdapter = new ArrayAdapter<CharSequence>(getActivity(), android.R.layout.simple_spinner_item, getResources().getStringArray(R.array.album_privacy_options)) { // from class: com.vkontakte.android.fragments.PhotoAlbumsFragment.9
                @Override // android.widget.ArrayAdapter, android.widget.Adapter
                public int getCount() {
                    return super.getCount() - 1;
                }
            };
            commentsPrivacyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            privacyCommentsSpinner.setAdapter((SpinnerAdapter) commentsPrivacyAdapter);
            if (a != null) {
                privacySpinner.setSelection(a.privacy);
                privacyCommentsSpinner.setSelection(a.privacyComment);
            }
        } else {
            view.findViewById(R.id.page_privacy_wrap).setVisibility(8);
            view.findViewById(R.id.community_privacy_wrap).setVisibility(0);
            if (a != null) {
                uploadByAdminsOnly.setChecked(a.upload_by_admins_only);
                commentsDisabledCheckbox.setChecked(a.comments_disabled);
            }
        }
        if (a != null) {
            titleText.setText(a.title);
            titleText.setSelection(titleText.length());
            descrText.setText(a.descr);
        }
        AlertDialog dlg = new VKAlertDialog.Builder(getActivity()).setTitle(a == null ? R.string.create_album : R.string.edit_album).setView(view).setPositiveButton(a == null ? R.string.create : R.string.save, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.PhotoAlbumsFragment.10
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                String title = titleText.getText().toString();
                String descr = descrText.getText().toString();
                if (PhotoAlbumsFragment.this.uid > 0) {
                    if (a == null) {
                        PhotoAlbumsFragment.this.doCreateAlbum(PhotoAlbumsFragment.this.uid, title, descr, privacySpinner.getSelectedItemPosition(), privacyCommentsSpinner.getSelectedItemPosition());
                        return;
                    } else {
                        PhotoAlbumsFragment.this.doEditAlbum(a, title, descr, privacySpinner.getSelectedItemPosition(), privacyCommentsSpinner.getSelectedItemPosition());
                        return;
                    }
                }
                if (a == null) {
                    PhotoAlbumsFragment.this.doCreateAlbum(PhotoAlbumsFragment.this.uid, title, descr, uploadByAdminsOnly.isChecked(), commentsDisabledCheckbox.isChecked());
                } else {
                    PhotoAlbumsFragment.this.doEditAlbum(a, title, descr, uploadByAdminsOnly.isChecked(), commentsDisabledCheckbox.isChecked());
                }
            }
        }).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).create();
        dlg.setOnShowListener(new DialogInterface.OnShowListener() { // from class: com.vkontakte.android.fragments.PhotoAlbumsFragment.11
            @Override // android.content.DialogInterface.OnShowListener
            public void onShow(DialogInterface dialog) {
                InputMethodManager imm = (InputMethodManager) PhotoAlbumsFragment.this.getActivity().getSystemService("input_method");
                imm.showSoftInput(view.findViewById(R.id.create_album_title), 1);
            }
        });
        dlg.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doCreateAlbum(int uid, String title, String descr, int privacy, int privacyComment) {
        PhotosCreateAlbum photosCreateAlbum;
        if (uid > 0) {
            photosCreateAlbum = new PhotosCreateAlbum(title, descr, privacy, privacyComment, uid);
        } else {
            photosCreateAlbum = new PhotosCreateAlbum(title, descr, privacy == 1, privacyComment == 1, uid);
        }
        photosCreateAlbum.setCallback(new SimpleCallback<PhotoAlbum>(getActivity()) { // from class: com.vkontakte.android.fragments.PhotoAlbumsFragment.12
            @Override // com.vkontakte.android.api.Callback
            public void success(PhotoAlbum album) {
                PhotoAlbumsFragment.this.addOrReplace(album);
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doCreateAlbum(int uid, String title, String descr, boolean upload_by_admins_only, boolean comments_disabled) {
        new PhotosCreateAlbum(title, descr, upload_by_admins_only, comments_disabled, uid).setCallback(new SimpleCallback<PhotoAlbum>(getActivity()) { // from class: com.vkontakte.android.fragments.PhotoAlbumsFragment.13
            @Override // com.vkontakte.android.api.Callback
            public void success(PhotoAlbum album) {
                album.canUpload = true;
                PhotoAlbumsFragment.this.addOrReplace(album);
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doEditAlbum(final PhotoAlbum album, final String title, final String descr, final int privacy, final int privacyComment) {
        new PhotosEditAlbum(album.id, title, descr, privacy, privacyComment, album.oid).setCallback(new ResultlessCallback(getActivity()) { // from class: com.vkontakte.android.fragments.PhotoAlbumsFragment.14
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                album.title = title;
                album.descr = descr;
                album.privacy = privacy;
                album.privacyComment = privacyComment;
                PhotoAlbumsFragment.this.addOrReplace(album);
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doEditAlbum(final PhotoAlbum album, final String title, final String descr, final boolean upload_by_admins_only, final boolean comments_disabled) {
        new PhotosEditAlbum(album.id, title, descr, upload_by_admins_only, comments_disabled, album.oid).setCallback(new ResultlessCallback(getActivity()) { // from class: com.vkontakte.android.fragments.PhotoAlbumsFragment.15
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                album.title = title;
                album.descr = descr;
                album.upload_by_admins_only = upload_by_admins_only;
                album.comments_disabled = comments_disabled;
                PhotoAlbumsFragment.this.addOrReplace(album);
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    public void addOrReplace(PhotoAlbum album) {
        for (int i = 0; i < this.albums.size(); i++) {
            if (this.albums.get(i).id == album.id) {
                this.albums.set(i, album);
                updateList();
                return;
            }
        }
        this.albums.add(album);
        updateList();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void copyLink(int pos) {
        PhotoAlbum a = this.albums.get(pos);
        ClipboardManager cm = (ClipboardManager) getActivity().getSystemService("clipboard");
        cm.setText("http://openvk.xyz/album" + a.oid + "_" + a.id);
        Toast.makeText(getActivity(), R.string.link_copied, 0).show();
    }

    public void remove(int id) {
        for (int i = 0; i < this.albums.size(); i++) {
            if (this.albums.get(i).id == id) {
                this.albums.remove(i);
                updateList();
                return;
            }
        }
    }

    public void setCover(int id, String cover) {
        for (PhotoAlbum a : this.albums) {
            if (a.id == id) {
                a.thumbURL = cover;
                this.imgLoader.updateImages();
                return;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSizes(int sw) {
        float maxW = Global.scale(350.0f);
        int colCount = Math.max(Math.round(sw / maxW), 1);
        ((MultiColumnListView) this.list).setColumnCount(colCount);
        this.itemHeight = Math.round(((sw / colCount) - Global.scale(4.0f)) / 1.5f);
        this.numColumns = colCount;
    }

    @Override // android.app.Fragment
    public void onActivityResult(int reqCode, int resCode, Intent data) {
        if (reqCode == SELECT_RESULT && resCode == -1) {
            getActivity().setResult(-1, data);
            getActivity().finish();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getMultiThumbViewId(int index) {
        switch (index) {
            case 0:
                return R.id.album_thumb1;
            case 1:
                return R.id.album_thumb2;
            case 2:
                return R.id.album_thumb3;
            default:
                return -1;
        }
    }

    private class PhotoAlbumsAdapter extends MultiSectionAdapter {
        private PhotoAlbumsAdapter() {
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getItemCount(int section) {
            switch (section) {
                case 0:
                    return PhotoAlbumsFragment.this.system.size();
                case 1:
                    return PhotoAlbumsFragment.this.albums.size();
                default:
                    return 0;
            }
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public long getItemId(int section, int pos) {
            return pos;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter, android.widget.BaseAdapter, android.widget.Adapter
        public int getViewTypeCount() {
            return 3;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getItemViewType(int section, int pos) {
            return section == 0 ? 2 : 0;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public View getView(int section, int pos, View view) {
            PhotoAlbum a = null;
            if (section == 0) {
                a = (PhotoAlbum) PhotoAlbumsFragment.this.system.get(pos);
            } else if (section == 1) {
                a = (PhotoAlbum) PhotoAlbumsFragment.this.albums.get(pos);
            }
            if (view == null) {
                view = View.inflate(PhotoAlbumsFragment.this.getActivity(), a instanceof MultiThumbPhotoAlbum ? R.layout.photoalbums_item_multithumb : R.layout.photoalbums_item, null);
                view.findViewById(R.id.album_actions).setOnClickListener(PhotoAlbumsFragment.this.menuClickListener);
            }
            if (!(a instanceof MultiThumbPhotoAlbum)) {
                view.setLayoutParams(new AbsListView.LayoutParams(-1, PhotoAlbumsFragment.this.itemHeight));
            }
            view.setTag(Integer.valueOf(pos));
            ((TextView) view.findViewById(R.id.album_title)).setText(a.title);
            ((TextView) view.findViewById(R.id.album_qty)).setText(a.numPhotos > 0 ? PhotoAlbumsFragment.this.getResources().getQuantityString(R.plurals.album_numphotos, a.numPhotos, Integer.valueOf(a.numPhotos)) : PhotoAlbumsFragment.this.getResources().getString(R.string.no_photos));
            view.findViewById(R.id.album_actions).setVisibility((!PhotoAlbumsFragment.this.isAdmin || a.id <= 0 || PhotoAlbumsFragment.this.select) ? 8 : 0);
            view.findViewById(R.id.album_actions).setTag(Integer.valueOf(pos));
            if (a instanceof MultiThumbPhotoAlbum) {
                MultiThumbPhotoAlbum mt = (MultiThumbPhotoAlbum) a;
                int i = 0;
                while (i < 3) {
                    ((ImageView) view.findViewById(PhotoAlbumsFragment.this.getMultiThumbViewId(i))).setVisibility(i < mt.thumbs.size() ? 0 : 8);
                    i++;
                }
                for (int i2 = 0; i2 < mt.thumbs.size(); i2++) {
                    if (PhotoAlbumsFragment.this.imgLoader.isAlreadyLoaded(mt.thumbs.get(i2))) {
                        ((ImageView) view.findViewById(PhotoAlbumsFragment.this.getMultiThumbViewId(i2))).setImageBitmap(PhotoAlbumsFragment.this.imgLoader.get(mt.thumbs.get(i2)));
                    } else {
                        ((ImageView) view.findViewById(PhotoAlbumsFragment.this.getMultiThumbViewId(i2))).setImageDrawable(new ColorDrawable(-855310));
                    }
                }
            } else if (a.thumbURL != null && a.thumbURL.length() > 0 && !a.thumbURL.endsWith("gif") && PhotoAlbumsFragment.this.imgLoader.isAlreadyLoaded(a.thumbURL)) {
                ((ImageView) view.findViewById(R.id.album_thumb)).setImageBitmap(PhotoAlbumsFragment.this.imgLoader.get(a.thumbURL));
            } else {
                ((ImageView) view.findViewById(R.id.album_thumb)).setImageDrawable(new ColorDrawable(-855310));
            }
            return view;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getSectionCount() {
            if (PhotoAlbumsFragment.this.albums.size() > 0 || PhotoAlbumsFragment.this.system.size() > 0) {
                return PhotoAlbumsFragment.this.albums.size() == 0 ? 1 : 2;
            }
            return 0;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public String getSectionTitle(int section) {
            return PhotoAlbumsFragment.this.getResources().getQuantityString(R.plurals.albums, PhotoAlbumsFragment.this.albums.size(), Integer.valueOf(PhotoAlbumsFragment.this.albums.size()));
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public boolean isSectionHeaderVisible(int section) {
            return section == 1;
        }

        @Override // com.vkontakte.android.ui.MultiSectionAdapter
        public int getHeaderLayoutResource() {
            return R.layout.list_cards_section_header;
        }
    }

    private class AlbumCoversAdapter extends MultiSectionImageLoaderAdapter {
        private AlbumCoversAdapter() {
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getItemCount(int section) {
            switch (section) {
                case 0:
                    return PhotoAlbumsFragment.this.system.size();
                case 1:
                    return PhotoAlbumsFragment.this.albums.size();
                default:
                    return 0;
            }
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getImageCountForItem(int section, int item) {
            PhotoAlbum a = section == 0 ? (PhotoAlbum) PhotoAlbumsFragment.this.system.get(item) : (PhotoAlbum) PhotoAlbumsFragment.this.albums.get(item);
            if (a instanceof MultiThumbPhotoAlbum) {
                return ((MultiThumbPhotoAlbum) a).thumbs.size();
            }
            return (a.thumbURL == null || a.thumbURL.length() <= 0 || a.thumbURL.endsWith("gif")) ? 0 : 1;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public String getImageURL(int section, int item, int image) {
            PhotoAlbum a = section == 0 ? (PhotoAlbum) PhotoAlbumsFragment.this.system.get(item) : (PhotoAlbum) PhotoAlbumsFragment.this.albums.get(item);
            if (a instanceof MultiThumbPhotoAlbum) {
                return ((MultiThumbPhotoAlbum) a).thumbs.get(image);
            }
            return a.thumbURL;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter, com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int _item, int image, Bitmap bitmap) {
            View it2;
            if (PhotoAlbumsFragment.this.list != null && PhotoAlbumsFragment.this.getActivity() != null) {
                int[] idx = PhotoAlbumsFragment.this.adapter.resolveIndex(_item);
                PhotoAlbum a = idx[0] == 0 ? (PhotoAlbum) PhotoAlbumsFragment.this.system.get(idx[1]) : (PhotoAlbum) PhotoAlbumsFragment.this.albums.get(idx[1]);
                if (_item >= PhotoAlbumsFragment.this.list.getFirstVisiblePosition() && _item <= PhotoAlbumsFragment.this.list.getLastVisiblePosition() && PhotoAlbumsFragment.this.getActivity() != null && PhotoAlbumsFragment.this.list != null && (it2 = ((MultiColumnListView) PhotoAlbumsFragment.this.list).getItemView(_item)) != null) {
                    if (a instanceof MultiThumbPhotoAlbum) {
                        int id = PhotoAlbumsFragment.this.getMultiThumbViewId(image);
                        if (id != 0 && it2 != null && it2.findViewById(id) != null) {
                            ((ImageView) it2.findViewById(id)).setImageBitmap(bitmap);
                            return;
                        }
                        return;
                    }
                    if (it2 != null && it2.findViewById(R.id.album_thumb) != null) {
                        ((ImageView) it2.findViewById(R.id.album_thumb)).setImageBitmap(bitmap);
                    }
                }
            }
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public int getSectionCount() {
            return 2;
        }

        @Override // com.vkontakte.android.MultiSectionImageLoaderAdapter
        public boolean isSectionHeaderVisible(int section) {
            return section == 1;
        }
    }
}

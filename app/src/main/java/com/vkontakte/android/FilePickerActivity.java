package com.vkontakte.android;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Parcelable;
import android.os.StatFs;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.ui.EmptyView;
import com.vkontakte.android.ui.PaddingColorDrawable;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;
import com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper;
import com.vkontakte.android.upload.Upload;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
public class FilePickerActivity extends VKActivity {
    private FileListAdapter adapter;
    private FrameLayout contentView;
    private File currentDir;
    private EmptyView empty;
    private ListImageLoaderWrapper imgLoader;
    private ListView list;
    private ArrayList<ListItem> items = new ArrayList<>();
    private ArrayList<HistoryEntry> history = new ArrayList<>();
    private BroadcastReceiver receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.FilePickerActivity.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context arg0, Intent intent) {
            Log.i("vk", "Receive " + intent);
            Runnable r = new Runnable() { // from class: com.vkontakte.android.FilePickerActivity.1.1
                @Override // java.lang.Runnable
                public void run() {
                    if (FilePickerActivity.this.currentDir == null) {
                        FilePickerActivity.this.listRoots();
                    } else {
                        FilePickerActivity.this.listFiles(FilePickerActivity.this.currentDir);
                    }
                }
            };
            if ("android.intent.action.MEDIA_UNMOUNTED".equals(intent.getAction())) {
                FilePickerActivity.this.list.postDelayed(r, 1000L);
            } else {
                r.run();
            }
        }
    };

    @Override // com.vkontakte.android.VKActivity, android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        this.contentView = new FrameLayout(this);
        this.contentView.setBackgroundColor(-1);
        this.list = new ListView(this);
        ListView listView = this.list;
        FileListAdapter fileListAdapter = new FileListAdapter();
        this.adapter = fileListAdapter;
        listView.setAdapter((ListAdapter) fileListAdapter);
        if (Build.VERSION.SDK_INT < 14) {
            this.list.setBackgroundColor(-1);
            this.list.setCacheColorHint(-1);
        }
        this.list.setSelector(R.drawable.highlight);
        this.list.setDivider(new PaddingColorDrawable(-1710619, Global.scale(6.0f)));
        this.list.setDividerHeight(Global.scale(1.0f));
        this.contentView.addView(this.list);
        this.empty = EmptyView.create(this);
        this.empty.setButtonVisible(false);
        this.empty.setText(R.string.no_files);
        this.contentView.addView(this.empty);
        this.list.setEmptyView(this.empty);
        setContentView(this.contentView);
        this.list.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.vkontakte.android.FilePickerActivity.2
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> arg0, View arg1, int pos, long arg3) {
                ListItem item = (ListItem) FilePickerActivity.this.items.get(pos);
                File file = item.file;
                if (file.isDirectory()) {
                    HistoryEntry he = new HistoryEntry();
                    he.scrollItem = FilePickerActivity.this.list.getFirstVisiblePosition();
                    he.scrollOffset = FilePickerActivity.this.list.getChildAt(0).getTop();
                    he.dir = FilePickerActivity.this.currentDir;
                    he.title = FilePickerActivity.this.getTitle().toString();
                    if (FilePickerActivity.this.listFiles(file)) {
                        FilePickerActivity.this.history.add(he);
                        FilePickerActivity.this.setTitle(item.title);
                        FilePickerActivity.this.list.setSelection(0);
                        return;
                    }
                    return;
                }
                if (!file.canRead()) {
                    FilePickerActivity.this.showErrorBox(FilePickerActivity.this.getString(R.string.access_error));
                    return;
                }
                if (FilePickerActivity.this.getIntent().hasExtra("size_limit")) {
                    long lim = FilePickerActivity.this.getIntent().getLongExtra("size_limit", 0L);
                    if (file.length() > lim) {
                        FilePickerActivity.this.showErrorBox(FilePickerActivity.this.getString(R.string.file_upload_limit, new Object[]{Global.langFileSize(lim, FilePickerActivity.this.getResources())}));
                        return;
                    }
                }
                String path = new Uri.Builder().scheme("file").path(file.getAbsolutePath()).build().toString();
                Parcelable att = new PendingDocumentAttachment(file.getName(), file.getAbsolutePath(), (int) file.length(), item.thumb != null ? path : null, 0, Upload.getNewID());
                ArrayList<Parcelable> a = new ArrayList<>();
                a.add(att);
                Intent result = new Intent();
                result.putParcelableArrayListExtra("files", a);
                FilePickerActivity.this.setResult(-1, result);
                FilePickerActivity.this.finish();
            }
        });
        this.imgLoader = new ListImageLoaderWrapper(new DocsThumbsAdapter(), this.list, (ListImageLoaderWrapper.Listener) null);
        listRoots();
        IntentFilter filter = new IntentFilter();
        filter.addAction("android.intent.action.MEDIA_BAD_REMOVAL");
        filter.addAction("android.intent.action.MEDIA_CHECKING");
        filter.addAction("android.intent.action.MEDIA_EJECT");
        filter.addAction("android.intent.action.MEDIA_MOUNTED");
        filter.addAction("android.intent.action.MEDIA_NOFS");
        filter.addAction("android.intent.action.MEDIA_REMOVED");
        filter.addAction("android.intent.action.MEDIA_SHARED");
        filter.addAction("android.intent.action.MEDIA_UNMOUNTABLE");
        filter.addAction("android.intent.action.MEDIA_UNMOUNTED");
        filter.addDataScheme("file");
        registerReceiver(this.receiver, filter);
    }

    @Override // android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        unregisterReceiver(this.receiver);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showErrorBox(String error) {
        new VKAlertDialog.Builder(this).setTitle(R.string.error).setMessage(error).setPositiveButton(R.string.ok, (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean listFiles(File dir) {
        if (!dir.canRead()) {
            if ((dir.getAbsolutePath().startsWith(Environment.getExternalStorageDirectory().toString()) || dir.getAbsolutePath().startsWith("/sdcard") || dir.getAbsolutePath().startsWith("/mnt/sdcard")) && !Environment.getExternalStorageState().equals("mounted") && !Environment.getExternalStorageState().equals("mounted_ro")) {
                this.currentDir = dir;
                this.items.clear();
                String state = Environment.getExternalStorageState();
                if ("shared".equals(state)) {
                    this.empty.setText(R.string.file_usb_active);
                } else {
                    this.empty.setText(R.string.file_not_mounted);
                }
                updateList();
                return true;
            }
            showErrorBox(getString(R.string.access_error));
            return false;
        }
        this.empty.setText(R.string.no_files);
        try {
            File[] files = dir.listFiles();
            if (files == null) {
                showErrorBox(getString(R.string.unknown_error));
                return false;
            }
            this.currentDir = dir;
            this.items.clear();
            Arrays.sort(files, new Comparator<File>() { // from class: com.vkontakte.android.FilePickerActivity.3
                @Override // java.util.Comparator
                public int compare(File lhs, File rhs) {
                    if (lhs.isDirectory() != rhs.isDirectory()) {
                        return lhs.isDirectory() ? -1 : 1;
                    }
                    return lhs.getName().compareToIgnoreCase(rhs.getName());
                }
            });
            for (File file : files) {
                if (!file.getName().startsWith(".")) {
                    ListItem item = new ListItem();
                    item.title = file.getName();
                    item.file = file;
                    if (file.isDirectory()) {
                        item.icon = R.drawable.ic_directory;
                    } else {
                        String fname = file.getName();
                        String[] sp = fname.split("\\.");
                        item.ext = sp.length > 1 ? sp[sp.length - 1] : "?";
                        item.subtitle = Global.langFileSize(file.length(), getResources());
                        if (file.lastModified() > 0) {
                            item.subtitle += ", " + TimeUtils.langDateRelativeNoDiff((int) (file.lastModified() / 1000), getResources());
                        }
                        String fname2 = fname.toLowerCase();
                        if (fname2.endsWith(".jpg") || fname2.endsWith(".png") || fname2.endsWith(".gif") || fname2.endsWith(".jpeg")) {
                            item.thumb = new Uri.Builder().scheme("file").path(file.getAbsolutePath()).appendQueryParameter("w", Global.scale(55.0f) + "").build().toString();
                        }
                    }
                    this.items.add(item);
                }
            }
            updateList();
            return true;
        } catch (Exception x) {
            Log.w("vk", x);
            showErrorBox(x.getLocalizedMessage());
            return false;
        }
    }

    private String getRootSubtitle(String path) {
        StatFs stat = new StatFs(path);
        long total = ((long) stat.getBlockCount()) * ((long) stat.getBlockSize());
        long free = ((long) stat.getAvailableBlocks()) * ((long) stat.getBlockSize());
        Log.i("vk", path + ": " + free + "/" + total);
        return total == 0 ? "" : getString(R.string.file_free_subtitle, new Object[]{Global.langFileSize(free, getResources()), Global.langFileSize(total, getResources())});
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void listRoots() {
        BufferedReader reader = null;
        HashMap<String, ArrayList<String>> aliases = null;
        ArrayList<String> result = null;
        String extDevice = null;
        setTitle(R.string.pick_file);
        this.currentDir = null;
        this.items.clear();
        String extStorage = Environment.getExternalStorageDirectory().getAbsolutePath();
        ListItem ext = new ListItem();
        ext.title = getString((Build.VERSION.SDK_INT < 9 || Environment.isExternalStorageRemovable()) ? R.string.file_sd_card : R.string.file_internal_storage);
        ext.icon = (Build.VERSION.SDK_INT < 9 || Environment.isExternalStorageRemovable()) ? R.drawable.ic_external_storage : R.drawable.ic_storage;
        ext.subtitle = getRootSubtitle(extStorage);
        ext.file = Environment.getExternalStorageDirectory();
        this.items.add(ext);
        try {
            reader = new BufferedReader(new FileReader("/proc/mounts"));
            aliases = new HashMap<>();
            result = new ArrayList<>();
            extDevice = null;
            while (true) {
                String line = reader.readLine();
                if (line == null) {
                    break;
                }
                if (line.contains("/mnt") || line.contains("/storage") || line.contains("/sdcard")) {
                    if (!line.contains("asec") && !line.contains("tmpfs") && !line.contains("none")) {
                        String[] info = line.split(" ");
                        if (!aliases.containsKey(info[0])) {
                            aliases.put(info[0], new ArrayList<>());
                        }
                        aliases.get(info[0]).add(info[1]);
                        if (info[1].equals(extStorage)) {
                            extDevice = info[0];
                        }
                        result.add(info[1]);
                    }
                }
                ListItem fs = new ListItem();
                fs.title = "/";
                fs.subtitle = getString(R.string.file_system_root);
                fs.icon = R.drawable.ic_directory;
                fs.file = new File("/");
                this.items.add(fs);
                updateList();
            }
            reader.close();
            if (extDevice != null) {
                result.removeAll(aliases.get(extDevice));
                for (String path : result) {
                    try {
                        boolean isSd = path.toLowerCase().contains("sd");
                        ListItem item = new ListItem();
                        item.title = getString(isSd ? R.string.file_sd_card : R.string.file_external_storage);
                        item.icon = R.drawable.ic_external_storage;
                        item.subtitle = getRootSubtitle(path);
                        item.file = new File(path);
                        this.items.add(item);
                    } catch (Exception e) {
                    }
                }
            }
            ListItem fs2 = new ListItem();
            fs2.title = "/";
            fs2.subtitle = getString(R.string.file_system_root);
            fs2.icon = R.drawable.ic_directory;
            fs2.file = new File("/");
            this.items.add(fs2);
            updateList();
        } catch (Exception x) {
            Log.w("vk", x);
        }
    }

    @Override // com.vkontakte.android.VKActivity, android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() != 16908332) {
            return super.onOptionsItemSelected(item);
        }
        finish();
        return true;
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        if (this.history.size() > 0) {
            HistoryEntry he = this.history.remove(this.history.size() - 1);
            setTitle(he.title);
            if (he.dir != null) {
                listFiles(he.dir);
            } else {
                listRoots();
            }
            this.list.setSelectionFromTop(he.scrollItem, he.scrollOffset);
            return;
        }
        super.onBackPressed();
    }

    private void updateList() {
        this.adapter.notifyDataSetChanged();
        this.imgLoader.updateImages();
    }

    private class FileListAdapter extends BaseAdapter {
        private FileListAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return FilePickerActivity.this.items.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int position) {
            return FilePickerActivity.this.items.get(position);
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return 0L;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public int getViewTypeCount() {
            return 2;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public int getItemViewType(int pos) {
            return ((ListItem) FilePickerActivity.this.items.get(pos)).subtitle.length() > 0 ? 0 : 1;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            View v = convertView;
            ListItem item = (ListItem) FilePickerActivity.this.items.get(position);
            if (v == null) {
                v = View.inflate(FilePickerActivity.this, R.layout.documents_item, null);
                if (item.subtitle.length() == 0) {
                    v.findViewById(R.id.docs_item_info).setVisibility(8);
                }
            }
            ((TextView) v.findViewById(R.id.docs_item_title)).setText(item.title);
            ((TextView) v.findViewById(R.id.docs_item_type)).setText(item.ext.toUpperCase().substring(0, Math.min(item.ext.length(), 4)));
            ((TextView) v.findViewById(R.id.docs_item_info)).setText(item.subtitle);
            if (item.thumb != null) {
                ((ImageView) v.findViewById(R.id.docs_item_thumb)).setScaleType(ImageView.ScaleType.CENTER_CROP);
                if (FilePickerActivity.this.imgLoader.isAlreadyLoaded(item.thumb)) {
                    ((ImageView) v.findViewById(R.id.docs_item_thumb)).setImageBitmap(FilePickerActivity.this.imgLoader.get(item.thumb));
                } else {
                    ((ImageView) v.findViewById(R.id.docs_item_thumb)).setImageBitmap(null);
                }
            } else if (item.icon != 0) {
                ((ImageView) v.findViewById(R.id.docs_item_thumb)).setImageResource(item.icon);
                ((ImageView) v.findViewById(R.id.docs_item_thumb)).setScaleType(ImageView.ScaleType.CENTER);
            } else {
                ((ImageView) v.findViewById(R.id.docs_item_thumb)).setImageBitmap(null);
            }
            return v;
        }
    }

    private class DocsThumbsAdapter implements ListImageLoaderAdapter {
        private DocsThumbsAdapter() {
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return FilePickerActivity.this.items.size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            return ((ListItem) FilePickerActivity.this.items.get(item)).thumb != null ? 1 : 0;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            return ((ListItem) FilePickerActivity.this.items.get(item)).thumb;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            View v;
            View vv;
            int item2 = item + FilePickerActivity.this.list.getHeaderViewsCount();
            if (item2 >= FilePickerActivity.this.list.getFirstVisiblePosition() && item2 <= FilePickerActivity.this.list.getLastVisiblePosition() && (v = FilePickerActivity.this.list.getChildAt(item2 - FilePickerActivity.this.list.getFirstVisiblePosition())) != null && (vv = v.findViewById(R.id.docs_item_thumb)) != null) {
                ((ImageView) vv).setImageBitmap(bitmap);
            }
        }
    }

    private class ListItem {
        String ext;
        File file;
        int icon;
        String subtitle;
        String thumb;
        String title;

        private ListItem() {
            this.subtitle = "";
            this.ext = "";
        }
    }

    private class HistoryEntry {
        File dir;
        int scrollItem;
        int scrollOffset;
        String title;

        private HistoryEntry() {
        }
    }
}

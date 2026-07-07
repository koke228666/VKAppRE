package com.vkontakte.android.fragments;

import android.app.Activity;
import android.app.DownloadManager;
import android.app.PendingIntent;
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
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.TextView;
import com.vkontakte.android.Attachment;
import com.vkontakte.android.DocumentAttachment;
import com.vkontakte.android.DocumentChooserActivity;
import com.vkontakte.android.Global;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.PendingDocumentAttachment;
import com.vkontakte.android.R;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.Document;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.docs.DocsDelete;
import com.vkontakte.android.api.docs.DocsGet;
import com.vkontakte.android.data.Groups;
import com.vkontakte.android.data.VKList;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;
import com.vkontakte.android.upload.DocumentUploadTask;
import com.vkontakte.android.upload.Upload;
import java.io.File;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class DocumentsFragment extends PreloadingListFragment<Document> {
    private static final int ADD_RESULT = 101;
    private DocsAdapter adapter;
    private boolean canAdd;
    private int ownerID;
    private BroadcastReceiver receiver;
    private boolean selectMode;

    public DocumentsFragment() {
        super(50);
        this.canAdd = false;
        this.receiver = new BroadcastReceiver() { // from class: com.vkontakte.android.fragments.DocumentsFragment.1
            /* JADX WARN: Multi-variable type inference failed */
            /* JADX WARN: Type inference incomplete: some casts might be missing */
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                if (Upload.ACTION_UPLOAD_DONE.equals(intent.getAction())) {
                    Attachment attachment = (Attachment) intent.getParcelableExtra("result");
                    if (attachment instanceof DocumentAttachment) {
                        DocumentAttachment documentAttachment = (DocumentAttachment) attachment;
                        if (documentAttachment.oid == DocumentsFragment.this.ownerID) {
                            Document document = new Document();
                            document.did = documentAttachment.did;
                            document.oid = documentAttachment.oid;
                            document.size = documentAttachment.size;
                            document.thumb = documentAttachment.thumb;
                            document.title = documentAttachment.title;
                            document.url = documentAttachment.url;
                            String[] parts = documentAttachment.title.split("\\.");
                            document.ext = parts.length > 0 ? parts[parts.length - 1] : "";
                            DocumentsFragment.this.data.add(0, document);
                            DocumentsFragment.this.updateList();
                        }
                    }
                }
            }
        };
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListAdapter getAdapter() {
        if (this.adapter == null) {
            this.adapter = new DocsAdapter();
        }
        return this.adapter;
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListImageLoaderAdapter getImageLoaderAdapter() {
        return new DocsThumbsAdapter();
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected String getEmptyText() {
        return getString(R.string.no_docs);
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        setTitle(R.string.docs);
        Activity sa = getActivity();
        sa.getActionBar().setDisplayShowTitleEnabled(true);
        sa.getActionBar().setNavigationMode(0);
        this.ownerID = getArguments().getInt("oid", Global.uid);
        this.selectMode = getArguments().getBoolean("select");
        this.canAdd = this.ownerID == 0 || this.ownerID == Global.uid;
        loadData();
        setHasOptionsMenu(true);
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> adapterView, View view, int pos, long id) {
        int pos2 = pos - this.list.getHeaderViewsCount();
        if (this.selectMode) {
            Intent intent = new Intent();
            intent.putExtra("document", (Parcelable) this.data.get(pos2));
            getActivity().setResult(-1, intent);
            getActivity().finish();
            return;
        }
        String thumb = ((Document) this.data.get(pos2)).thumb;
        String url = ((Document) this.data.get(pos2)).url;
        String fileName = ((Document) this.data.get(pos2)).title;
        if (thumb != null && thumb.length() > 0) {
            Bundle args = new Bundle();
            args.putString("doc_url", url);
            args.putString("doc_title", fileName);
            Navigate.to("PhotoViewerFragment", args, getActivity(), true, -1, -1);
            return;
        }
        Uri uri = Uri.parse(url);
        DownloadManager.Request req = new DownloadManager.Request(uri);
        req.setDestinationUri(Uri.fromFile(new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), uri.getLastPathSegment())));
        if (Build.VERSION.SDK_INT >= 14) {
            req.setNotificationVisibility(1);
            req.allowScanningByMediaScanner();
        }
        DownloadManager mgr = (DownloadManager) getActivity().getSystemService("download");
        mgr.enqueue(req);
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment, android.widget.AdapterView.OnItemLongClickListener
    public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
        if (this.selectMode || !(this.ownerID == Global.uid || this.ownerID == 0 || (this.ownerID < 0 && Groups.isGroupAdmin(-this.ownerID)))) {
            return false;
        }
        final Document doc = (Document) this.data.get(position - this.list.getHeaderViewsCount());
        new VKAlertDialog.Builder(getActivity()).setItems(new String[]{getString(R.string.download), getString(R.string.delete)}, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.DocumentsFragment.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                switch (which) {
                    case 0:
                        DocumentsFragment.this.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(doc.url)));
                        break;
                    case 1:
                        DocumentsFragment.this.confirmAndDelete(doc);
                        break;
                }
            }
        }).show();
        return true;
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle b) {
        super.onCreate(b);
        IntentFilter filter = new IntentFilter();
        filter.addAction(Upload.ACTION_UPLOAD_DONE);
        VKApplication.context.registerReceiver(this.receiver, filter, "com.vkontakte.android.permission.ACCESS_DATA", null);
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        if (this.ownerID == Global.uid || this.ownerID == 0 || this.canAdd) {
            inflater.inflate(R.menu.docs, menu);
        }
    }

    @Override // android.app.Fragment, com.vkontakte.android.ui.FABHelper.OnOptionItemSelectedListener
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.add) {
            Intent intent = new Intent(getActivity(), (Class<?>) DocumentChooserActivity.class);
            intent.putExtra("no_my", true);
            intent.putExtra("limit", 100);
            startActivityForResult(intent, 101);
        }
        return true;
    }

    @Override // android.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        try {
            VKApplication.context.unregisterReceiver(this.receiver);
        } catch (Exception e) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void confirmAndDelete(final Document doc) {
        new VKAlertDialog.Builder(getActivity()).setTitle(R.string.confirm).setMessage(R.string.document_delete_confirm).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.DocumentsFragment.3
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                DocumentsFragment.this.doDelete(doc);
            }
        }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doDelete(final Document doc) {
        new DocsDelete(doc.oid, doc.did).setCallback(new ResultlessCallback(getActivity()) { // from class: com.vkontakte.android.fragments.DocumentsFragment.4
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                DocumentsFragment.this.data.remove(doc);
                DocumentsFragment.this.updateList();
            }
        }).wrapProgress(getActivity()).exec(getActivity());
    }

    @Override // android.app.Fragment
    public void onActivityResult(int reqCode, int resCode, Intent data) {
        if (reqCode == 101 && resCode == -1) {
            ArrayList<Parcelable> docs = data.getParcelableArrayListExtra("documents");
            for (Parcelable p : docs) {
                PendingDocumentAttachment att = (PendingDocumentAttachment) p;
                DocumentUploadTask task = new DocumentUploadTask(getActivity(), att.url, this.ownerID, false);
                task.setDoneNotification(getString(R.string.doc_upload_ok), getString(R.string.doc_upload_ok_long), PendingIntent.getActivity(getActivity(), 0, new Intent("android.intent.action.VIEW", Uri.parse("vkontakte://openvk.xyz/docs" + this.ownerID)), 0));
                Upload.start(getActivity(), task);
            }
        }
    }

    @Override // com.vkontakte.android.fragments.PreloadingListFragment
    protected void doLoadData(int offset, int count) {
        this.currentRequest = new DocsGet(this.ownerID, offset, count).setCallback(new SimpleCallback<DocsGet.Result>(this) { // from class: com.vkontakte.android.fragments.DocumentsFragment.5
            @Override // com.vkontakte.android.api.Callback
            public void success(DocsGet.Result res) {
                DocumentsFragment.this.canAdd = res.canAdd;
                DocumentsFragment.this.getActivity().invalidateOptionsMenu();
                DocumentsFragment.this.onDataLoaded((VKList) res.docs);
            }
        }).exec(getActivity());
    }

    private class DocsAdapter extends BaseAdapter {
        private DocsAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return DocumentsFragment.this.data.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int position) {
            return null;
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return position;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            View v = convertView;
            if (v == null) {
                v = View.inflate(DocumentsFragment.this.getActivity(), R.layout.documents_item, null);
            }
            Document doc = (Document) DocumentsFragment.this.data.get(position);
            ((TextView) v.findViewById(R.id.docs_item_title)).setText(doc.title);
            ((TextView) v.findViewById(R.id.docs_item_type)).setText(doc.ext.toUpperCase().substring(0, Math.min(doc.ext.length(), 4)));
            String info = doc.ext + ", " + Global.langFileSize(doc.size, DocumentsFragment.this.getResources());
            ((TextView) v.findViewById(R.id.docs_item_info)).setText(info);
            if (doc.thumb != null && DocumentsFragment.this.imgLoader.isAlreadyLoaded(doc.thumb)) {
                ((ImageView) v.findViewById(R.id.docs_item_thumb)).setImageBitmap(DocumentsFragment.this.imgLoader.get(doc.thumb));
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
            return DocumentsFragment.this.data.size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            return ((Document) DocumentsFragment.this.data.get(item)).thumb != null ? 1 : 0;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            return ((Document) DocumentsFragment.this.data.get(item)).thumb;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            View v;
            View vv;
            int item2 = item + DocumentsFragment.this.list.getHeaderViewsCount();
            if (item2 >= DocumentsFragment.this.list.getFirstVisiblePosition() && item2 <= DocumentsFragment.this.list.getLastVisiblePosition() && (v = DocumentsFragment.this.list.getChildAt(item2 - DocumentsFragment.this.list.getFirstVisiblePosition())) != null && (vv = v.findViewById(R.id.docs_item_thumb)) != null) {
                ((ImageView) vv).setImageBitmap(bitmap);
            }
        }
    }
}

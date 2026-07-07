package com.vkontakte.android;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Parcelable;
import android.view.View;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.api.Document;
import com.vkontakte.android.photopicker.activity.InternalImagePickerActivity;
import com.vkontakte.android.upload.Upload;
import java.io.File;
import java.io.Serializable;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class DocumentChooserActivity extends Activity {
    private static final int FILE_RESULT = 103;
    private static final int LIST_RESULT = 102;
    private static final int PHOTO_RESULT = 101;

    @Override // android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(new View(this));
        String[] items = getIntent().getBooleanExtra("no_my", false) ? new String[]{getString(R.string.add_doc_photo), getString(R.string.add_doc_file)} : new String[]{getString(R.string.add_doc_photo), getString(R.string.add_doc_file), getString(R.string.add_doc_list)};
        new VKAlertDialog.Builder(this).setTitle(R.string.add_doc_title).setItems(items, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.DocumentChooserActivity.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                switch (which) {
                    case 0:
                        Intent intent = new Intent(DocumentChooserActivity.this, (Class<?>) InternalImagePickerActivity.class);
                        intent.putExtra("selection_limit", DocumentChooserActivity.this.getIntent().getIntExtra("limit", 10));
                        intent.putExtra("prevent_styling", true);
                        DocumentChooserActivity.this.startActivityForResult(intent, 101);
                        break;
                    case 1:
                        Intent intent2 = new Intent(DocumentChooserActivity.this, (Class<?>) FilePickerActivity.class);
                        intent2.putExtra("size_limit", 209715200L);
                        DocumentChooserActivity.this.startActivityForResult(intent2, 103);
                        break;
                    case 2:
                        Bundle args = new Bundle();
                        args.putBoolean("select", true);
                        Intent intent3 = new Intent(DocumentChooserActivity.this, (Class<?>) FragmentWrapperActivity.class);
                        intent3.putExtra("class", "DocumentsFragment");
                        intent3.putExtra("args", args);
                        DocumentChooserActivity.this.startActivityForResult(intent3, 102);
                        break;
                }
            }
        }).setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vkontakte.android.DocumentChooserActivity.1
            @Override // android.content.DialogInterface.OnCancelListener
            public void onCancel(DialogInterface dialog) {
                DocumentChooserActivity.this.finish();
            }
        }).show();
    }

    @Override // android.app.Activity
    public void onActivityResult(int reqCode, int resCode, Intent data) {
        if (resCode == -1) {
            if (reqCode == 102) {
                ArrayList<Parcelable> al = new ArrayList<>();
                Document doc = (Document) data.getParcelableExtra("document");
                al.add(new DocumentAttachment(doc));
                Intent result = new Intent();
                result.putExtra("documents", al);
                setResult(-1, result);
                finish();
            }
            if (reqCode == 101) {
                ArrayList<String> photos = data.getStringArrayListExtra("images");
                ArrayList<Parcelable> al2 = new ArrayList<>();
                for (String file : photos) {
                    Uri uri = Uri.parse(file);
                    if ("file".equals(uri.getScheme()) || "content".equals(uri.getScheme())) {
                        int size = (int) new File(uri.getPath()).length();
                        al2.add(new PendingDocumentAttachment(uri.getLastPathSegment(), file, size, file, 0, Upload.getNewID()));
                    }
                }
                Intent result2 = new Intent();
                result2.putExtra("documents", al2);
                setResult(-1, result2);
                finish();
            }
            if (reqCode == 103) {
                Serializable res = data.getParcelableArrayListExtra("files");
                Intent result3 = new Intent();
                result3.putExtra("documents", res);
                setResult(-1, result3);
                finish();
                return;
            }
            return;
        }
        finish();
    }
}

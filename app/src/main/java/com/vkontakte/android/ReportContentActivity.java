package com.vkontakte.android;

import android.app.Activity;
import android.content.DialogInterface;
import android.os.Bundle;
import android.widget.Toast;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.ResultlessCallback;
import com.vkontakte.android.api.execute.ContentReport;

/* JADX INFO: loaded from: classes.dex */
public class ReportContentActivity extends Activity {
    private static final int[] typeMap = {0, 6, 5, 4, 1, 2, 3};

    @Override // android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        new VKAlertDialog.Builder(this).setTitle(R.string.report_content).setItems(R.array.report_types, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.ReportContentActivity.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                ReportContentActivity.this.sendReport(ReportContentActivity.typeMap[which]);
            }
        }).setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vkontakte.android.ReportContentActivity.1
            @Override // android.content.DialogInterface.OnCancelListener
            public void onCancel(DialogInterface dialog) {
                ReportContentActivity.this.finish();
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendReport(int type) {
        new ContentReport(getIntent().getIntExtra("ownerID", 0), getIntent().getIntExtra("itemID", 0), getIntent().getStringExtra("type"), type).setCallback(new ResultlessCallback(this) { // from class: com.vkontakte.android.ReportContentActivity.3
            @Override // com.vkontakte.android.api.ResultlessCallback
            public void success() {
                Toast.makeText(ReportContentActivity.this, R.string.report_sent, 0).show();
                ReportContentActivity.this.setResult(-1, ReportContentActivity.this.getIntent());
                ReportContentActivity.this.finish();
            }

            @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse err) {
                super.fail(err);
                ReportContentActivity.this.finish();
            }
        }).wrapProgress(this).exec(this);
    }
}

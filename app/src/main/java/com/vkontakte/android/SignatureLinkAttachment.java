package com.vkontakte.android;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import java.io.DataOutputStream;
import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public class SignatureLinkAttachment extends LinkAttachment {
    public SignatureLinkAttachment(String _url, String _title) {
        super(_url, _title, "");
    }

    @Override // com.vkontakte.android.LinkAttachment, com.vkontakte.android.Attachment
    public View getViewForList(final Context context, View reuse) {
        View v = reuse == null ? Attachment.getReusableView(context, "signature") : reuse;
        this.title += "";
        ((TextView) v.findViewById(R.id.attach_title)).setText(this.title.length() > 0 ? this.title : context.getResources().getString(R.string.attach_link));
        ((ImageView) v.findViewById(R.id.attach_icon)).setImageResource(R.drawable.ic_post_signature);
        v.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.SignatureLinkAttachment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v2) {
                context.startActivity(new Intent("android.intent.action.VIEW", Uri.parse("vklink://view/?" + SignatureLinkAttachment.this.url)));
            }
        });
        return v;
    }

    @Override // com.vkontakte.android.LinkAttachment, com.vkontakte.android.Attachment
    public void serialize(DataOutputStream os) throws IOException {
        os.writeInt(15);
        os.writeUTF(this.url);
        os.writeUTF(this.title);
    }
}

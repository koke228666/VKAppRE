package com.vkontakte.android;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import com.vkontakte.android.PhotoAttachment;
import com.vkontakte.android.api.PhotoAlbum;
import com.vkontakte.android.ui.FixedSizeFrameLayout;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public class AlbumAttachment extends PhotoAttachment {
    public int size;

    public AlbumAttachment(HashMap<String, PhotoAttachment.Image> _images, int _oid, int _pid, int _aid, String _descr, int _size) {
        super(_images, _oid, _pid, _aid, _descr);
        this.size = _size;
        fillEmptyImages();
    }

    public AlbumAttachment(PhotoAttachment.Image[] _images, int _oid, int _pid, int _aid, String _descr, int _size) {
        super(_images, _oid, _pid, _aid, _descr, 0, 0, "", 0, -9000.0d, -9000.0d);
        this.size = _size;
        fillEmptyImages();
    }

    private void fillEmptyImages() {
        PhotoAttachment.Image image = this.images.get("x");
        if (image != null && image.width == 0 && image.height == 0 && image.url != null && image.url.endsWith(".gif")) {
            image.width = 432;
            image.height = 249;
            this.displayW = image.width;
            this.displayH = image.height;
            this.ratio = image.width / image.height;
        }
    }

    @Override // com.vkontakte.android.PhotoAttachment, com.vkontakte.android.Attachment
    public View getViewForList(Context context, View reuse) {
        View iv = super.getViewForList(context, reuse);
        iv.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.AlbumAttachment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                boolean z = false;
                if (AlbumAttachment.this.images.get("m") == null) {
                    Toast.makeText(v.getContext(), R.string.access_error, 0).show();
                    return;
                }
                PhotoAlbum album = new PhotoAlbum();
                album.title = AlbumAttachment.this.descr;
                album.oid = AlbumAttachment.this.oid;
                album.id = AlbumAttachment.this.aid;
                album.thumbURL = AlbumAttachment.this.images.get("m").url;
                album.numPhotos = AlbumAttachment.this.size;
                Bundle args = new Bundle();
                args.putParcelable("album", album);
                Activity activity = (Activity) v.getContext();
                if (Build.VERSION.SDK_INT >= 14 && !Build.BRAND.toLowerCase().contains("zte")) {
                    z = true;
                }
                Navigate.to("PhotoListFragment", args, activity, z, -1, -1);
            }
        });
        iv.setId(R.id.attach_album_image);
        View view = Attachment.getReusableView(context, "album");
        ((TextView) view.findViewById(R.id.attach_title)).setText(this.descr);
        ((TextView) view.findViewById(R.id.attach_subtitle)).setText(context.getResources().getQuantityString(R.plurals.num_attach_photo, this.size, Integer.valueOf(this.size)));
        if (((ViewGroup) view).getChildAt(0) instanceof ImageView) {
            ((ViewGroup) view).removeViewAt(0);
        }
        ((ViewGroup) view).addView(iv, 0);
        ((FixedSizeFrameLayout) view).setSize(this.displayW, Global.scale(this.paddingAfter ? 10.0f : 0.0f) + this.displayH);
        view.setPadding(0, 0, 0, Global.scale(this.paddingAfter ? 10.0f : 0.0f));
        ((ImageView) view.findViewById(R.id.attach_album_image)).setImageDrawable(new ColorDrawable(-855310));
        return view;
    }

    @Override // com.vkontakte.android.PhotoAttachment, com.vkontakte.android.Attachment
    public void serialize(DataOutputStream s) throws IOException {
        s.writeInt(13);
        Set<String> keys = this.images.keySet();
        s.writeInt(keys.size());
        for (String k : keys) {
            PhotoAttachment.Image im = this.images.get(k);
            s.writeChar(k.charAt(0));
            s.writeUTF(im.url);
            s.writeInt(im.width);
            s.writeInt(im.height);
        }
        s.writeInt(this.oid);
        s.writeInt(this.pid);
        s.writeInt(this.aid);
        s.writeUTF(this.descr != null ? this.descr : "");
        s.writeInt(this.size);
    }

    @Override // com.vkontakte.android.PhotoAttachment
    public String toString() {
        return "album" + this.oid + "_" + this.aid;
    }

    @Override // com.vkontakte.android.PhotoAttachment, com.vkontakte.android.ImageAttachment
    public void setImage(View view, Bitmap img, boolean fromCache) {
        ((ImageView) view.findViewById(R.id.attach_album_image)).setImageBitmap(img);
        if (!fromCache) {
            ((PhotoAttachment.FixedSizeImageView) view.findViewById(R.id.attach_album_image)).animateAlpha();
        } else {
            ((PhotoAttachment.FixedSizeImageView) view.findViewById(R.id.attach_album_image)).dontAnimate();
        }
    }

    @Override // com.vkontakte.android.PhotoAttachment, com.vkontakte.android.ImageAttachment
    public void clearImage(View view) {
        ((ImageView) view.findViewById(R.id.attach_album_image)).setImageDrawable(new ColorDrawable(-855310));
    }
}

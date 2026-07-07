package com.vkontakte.android;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.location.Address;
import android.location.Geocoder;
import android.net.Uri;
import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.vkontakte.android.ui.FlowLayout;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class GeoAttachment extends Attachment implements ImageAttachment {
    public static final Parcelable.Creator<GeoAttachment> CREATOR = new Parcelable.Creator<GeoAttachment>() { // from class: com.vkontakte.android.GeoAttachment.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public GeoAttachment createFromParcel(Parcel in) {
            return new GeoAttachment(in);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public GeoAttachment[] newArray(int size) {
            return new GeoAttachment[size];
        }
    };
    public static final int STYLE_DEFAULT = 0;
    public static final int STYLE_ONE_LINE = 1;
    public String address;
    public int id;
    public double lat;
    public double lon;
    public String photo;
    public int style;
    public String title;

    public GeoAttachment() {
        this.id = -1;
        this.style = 0;
    }

    public GeoAttachment(double _lat, double _lon, String _title, String _address, int _id, String _photo, int _style) {
        this.id = -1;
        this.style = 0;
        this.lat = _lat;
        this.lon = _lon;
        this.id = _id;
        this.style = _style;
        if (_title != null && _title.length() > 0) {
            this.title = _title;
        }
        if (_address != null && _address.length() > 0) {
            this.address = _address;
        }
        if (_photo == null || _photo.length() <= 0) {
            return;
        }
        this.photo = _photo;
    }

    private GeoAttachment(Parcel p) {
        this.id = -1;
        this.style = 0;
        this.lat = p.readDouble();
        this.lon = p.readDouble();
        this.id = p.readInt();
        this.address = p.readString();
        this.title = p.readString();
        this.photo = p.readString();
        this.style = p.readInt();
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel p, int arg1) {
        p.writeDouble(this.lat);
        p.writeDouble(this.lon);
        p.writeInt(this.id);
        p.writeString(this.address);
        p.writeString(this.title);
        p.writeString(this.photo);
        p.writeInt(this.style);
    }

    @Override // com.vkontakte.android.Attachment
    public View getFullView(Context context) {
        return getViewForList(context, null);
    }

    @Override // com.vkontakte.android.Attachment
    public View getViewForList(final Context context, View reuse) {
        if (this.style == 1) {
            View v = reuse == null ? Attachment.getReusableView(context, "signature") : reuse;
            this.title += "";
            ((TextView) v.findViewById(R.id.attach_title)).setText(this.title.length() > 0 ? this.title : context.getResources().getString(R.string.place));
            ((ImageView) v.findViewById(R.id.attach_icon)).setImageResource(R.drawable.ic_checkin);
            v.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.GeoAttachment.2
                @Override // android.view.View.OnClickListener
                public void onClick(View v2) {
                    GeoAttachment.this.openMap(v2.getContext());
                }
            });
            return v;
        }
        if (this.id == -9000 && Geocoder.isPresent()) {
            final View v2 = reuse != null ? reuse : Attachment.getReusableView(context, "common");
            ((ImageView) v2.findViewById(R.id.attach_icon)).setImageResource(R.drawable.ic_attach_checkin);
            v2.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.GeoAttachment.3
                @Override // android.view.View.OnClickListener
                public void onClick(View v3) {
                    GeoAttachment.this.openMap(context);
                }
            });
            if (this.address == null) {
                ((TextView) v2.findViewById(R.id.attach_title)).setText(R.string.geo_loading_address);
                ((TextView) v2.findViewById(R.id.attach_subtitle)).setText(this.lat + ", " + this.lon);
                new Thread(new Runnable() { // from class: com.vkontakte.android.GeoAttachment.4
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            List<Address> addrs = new Geocoder(context).getFromLocation(GeoAttachment.this.lat, GeoAttachment.this.lon, 1);
                            if (addrs.size() > 0) {
                                Address addr = addrs.get(0);
                                GeoAttachment.this.title = (addr.getAddressLine(0) + "").trim();
                                GeoAttachment.this.address = addr.getAddressLine(1);
                                if (addr.getPostalCode() != null) {
                                    GeoAttachment.this.title = GeoAttachment.this.title.replace(addr.getPostalCode(), "").trim();
                                    GeoAttachment.this.address = GeoAttachment.this.address.replace(addr.getPostalCode(), "").replace(",,", ",").trim();
                                }
                                if (!GeoAttachment.this.title.contains(addr.getCountryName()) && !GeoAttachment.this.address.contains(addr.getCountryName())) {
                                    StringBuilder sb = new StringBuilder();
                                    GeoAttachment geoAttachment = GeoAttachment.this;
                                    geoAttachment.address = sb.append(geoAttachment.address).append(", ").append(addr.getCountryName()).toString();
                                }
                                ((Activity) v2.getContext()).runOnUiThread(new Runnable() { // from class: com.vkontakte.android.GeoAttachment.4.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        if (v2 != null) {
                                            ((TextView) v2.findViewById(R.id.attach_title)).setText(GeoAttachment.this.title);
                                            ((TextView) v2.findViewById(R.id.attach_subtitle)).setText(GeoAttachment.this.address);
                                        }
                                    }
                                });
                            }
                        } catch (Exception x) {
                            Log.w("vk", x);
                        }
                    }
                }).start();
                return v2;
            }
            ((TextView) v2.findViewById(R.id.attach_title)).setText(this.title);
            ((TextView) v2.findViewById(R.id.attach_subtitle)).setText(this.address);
            return v2;
        }
        if (this.id > 0) {
            View v3 = reuse != null ? reuse : Attachment.getReusableView(context, "common");
            ((TextView) v3.findViewById(R.id.attach_title)).setText(this.title);
            ((TextView) v3.findViewById(R.id.attach_subtitle)).setText(this.address);
            ((ImageView) v3.findViewById(R.id.attach_icon)).setImageResource(R.drawable.ic_attach_checkin);
            v3.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.GeoAttachment.5
                @Override // android.view.View.OnClickListener
                public void onClick(View v4) {
                    Bundle args = new Bundle();
                    args.putParcelable("point", GeoAttachment.this);
                    Navigate.to("GeoPlaceFragment", args, (Activity) v4.getContext());
                }
            });
            return v3;
        }
        FrameLayout frameLayout = new FrameLayout(context);
        ImageView iv = new ImageView(context);
        iv.setId(R.id.map);
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        iv.setLayoutParams(new FrameLayout.LayoutParams(Global.scale(300.0f), Global.scale(130.0f)));
        frameLayout.addView(iv);
        ImageView marker = new ImageView(context);
        marker.setImageResource(R.drawable.map_marker);
        FrameLayout.LayoutParams mparams = new FrameLayout.LayoutParams(-2, -1);
        mparams.gravity = 49;
        mparams.topMargin = Global.scale(32.0f);
        marker.setLayoutParams(mparams);
        frameLayout.addView(marker);
        frameLayout.setPadding(0, 0, 0, Global.scale(10.0f));
        frameLayout.setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.GeoAttachment.6
            @Override // android.view.View.OnClickListener
            public void onClick(View v4) {
                GeoAttachment.this.openMap(context);
            }
        });
        return frameLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openMap(Context context) {
        try {
            Intent intent = new Intent("android.intent.action.VIEW", Uri.parse("geo:" + this.lat + "," + this.lon + "?z=18&q=" + this.lat + "," + this.lon));
            context.startActivity(intent);
        } catch (Throwable th) {
            ActivityUtils.requireGoogleMaps((Activity) context, false);
        }
    }

    @Override // com.vkontakte.android.Attachment
    public void serialize(DataOutputStream os) throws IOException {
        os.writeInt(10);
        os.writeDouble(this.lat);
        os.writeDouble(this.lon);
        os.writeUTF(this.title == null ? "" : this.title);
        os.writeUTF(this.address == null ? "" : this.address);
        os.writeInt(this.id);
        os.writeUTF(this.photo == null ? "" : this.photo);
        os.writeInt(this.style);
    }

    @Override // com.vkontakte.android.Attachment
    public FlowLayout.LayoutParams getViewLayoutParams() {
        FlowLayout.LayoutParams lp = new FlowLayout.LayoutParams();
        lp.width = Global.scale(300.0f);
        lp.height = Global.scale(130.0f);
        return lp;
    }

    private class FLinearLayout extends LinearLayout {
        public FLinearLayout(Context context) {
            super(context);
        }

        @Override // android.widget.LinearLayout, android.view.View
        public void onMeasure(int w, int h) {
            super.onMeasure(w, h);
            setMeasuredDimension(View.MeasureSpec.getSize(w), getMeasuredHeight());
        }
    }

    @Override // com.vkontakte.android.ImageAttachment
    public String getImageURL() {
        if (this.style == 1) {
            return null;
        }
        if (this.id == -9000 && Geocoder.isPresent()) {
            return null;
        }
        return this.id > 0 ? this.photo : Global.getStaticMapURL(this.lat, this.lon, 300, KeyEvent.KEYCODE_MEDIA_RECORD);
    }

    @Override // com.vkontakte.android.ImageAttachment
    public void setImage(View view, Bitmap img, boolean fromCache) {
        if (view.findViewById(R.id.attach_icon) == null) {
            ((ImageView) ((ViewGroup) view).findViewById(R.id.map)).setImageBitmap(img);
        } else {
            ((ImageView) view.findViewById(R.id.attach_icon)).setImageBitmap(img);
        }
    }

    @Override // com.vkontakte.android.ImageAttachment
    public void clearImage(View view) {
        if (this.style != 1) {
            if (view.findViewById(R.id.attach_icon) == null) {
                ((ImageView) ((ViewGroup) view).findViewById(R.id.map)).setImageBitmap(null);
            } else {
                ((ImageView) view.findViewById(R.id.attach_icon)).setImageResource(R.drawable.ic_attach_checkin);
            }
        }
    }
}

package com.vkontakte.android;

import android.content.Context;
import android.os.Parcel;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;
import com.vkontakte.android.ui.FlowLayout;
import com.vkontakte.android.ui.RatingView;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class AdAttachment extends Attachment {
    public static final int TARGET_EXTERNAL = 0;
    public static final int TARGET_INTERNAL = 1;
    public static final int TARGET_INTERNAL_VISIBLE = 2;
    public String appPackage;
    public String buttonText;
    public String buttonTextInstalled;
    public String data;
    public String dataImpression;
    public String deepLink;
    public String followers;
    public transient boolean installed;
    public String link;
    public int linkTarget;
    public float rating;
    public ArrayList<String> statLoadURLs = new ArrayList<>();
    public ArrayList<String> statImpressionURLs = new ArrayList<>();
    public ArrayList<String> statClickURLs = new ArrayList<>();

    public AdAttachment() {
    }

    public AdAttachment(String _followers, String _btnText, String _link, float _rating, String _buttonTextInstalled, String _data, String _dataImpression, String _appPackage, String _deepLink, int _linkTarget) {
        this.followers = _followers;
        this.buttonText = _btnText;
        this.link = _link;
        this.rating = _rating;
        this.buttonTextInstalled = _buttonTextInstalled;
        this.data = _data;
        this.dataImpression = _dataImpression;
        this.appPackage = _appPackage;
        this.deepLink = _deepLink;
        this.linkTarget = _linkTarget;
        updateInstallationState();
    }

    @Override // com.vkontakte.android.Attachment
    public View getFullView(Context context) {
        return getViewForList(context, null);
    }

    @Override // com.vkontakte.android.Attachment
    public View getViewForList(Context context, View reuse) {
        final View view = View.inflate(context, R.layout.ad_post_footer, null);
        ((TextView) view.findViewById(R.id.attach_title)).setText(this.followers);
        ((TextView) view.findViewById(R.id.attach_subtitle)).setText(this.installed ? this.buttonTextInstalled : this.buttonText);
        view.findViewById(R.id.attach_rating).setVisibility(this.rating > 0.0f ? 0 : 8);
        ((RatingView) view.findViewById(R.id.attach_rating)).setRating(this.rating);
        view.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() { // from class: com.vkontakte.android.AdAttachment.1
            @Override // android.view.ViewTreeObserver.OnPreDrawListener
            public boolean onPreDraw() {
                view.getViewTreeObserver().removeOnPreDrawListener(this);
                ViewGroup parent = (ViewGroup) view.getParent();
                if (parent != null) {
                    parent.setClipToPadding(false);
                    return true;
                }
                return true;
            }
        });
        return view;
    }

    public void updateInstallationState() {
        if (this.appPackage != null && this.appPackage.length() != 0) {
            try {
                VKApplication.context.getPackageManager().getPackageInfo(this.appPackage, 0);
                this.installed = true;
            } catch (Exception e) {
                this.installed = false;
            }
        }
    }

    @Override // com.vkontakte.android.Attachment
    public void serialize(DataOutputStream os) throws IOException {
        os.writeInt(18);
        os.writeUTF(this.followers == null ? "" : this.followers);
        os.writeUTF(this.buttonText == null ? "" : this.buttonText);
        os.writeUTF(this.link == null ? "" : this.link);
        os.writeFloat(this.rating);
        os.writeUTF(this.buttonTextInstalled == null ? "" : this.buttonTextInstalled);
        os.writeUTF(this.data == null ? "" : this.data);
        os.writeUTF(this.dataImpression == null ? "" : this.dataImpression);
        os.writeUTF(this.appPackage == null ? "" : this.appPackage);
        os.writeUTF(this.deepLink == null ? "" : this.deepLink);
        os.write(this.linkTarget);
        os.writeInt(this.statImpressionURLs.size());
        for (String s : this.statImpressionURLs) {
            os.writeUTF(s);
        }
        os.writeInt(this.statClickURLs.size());
        for (String s2 : this.statClickURLs) {
            os.writeUTF(s2);
        }
    }

    @Override // com.vkontakte.android.Attachment
    public FlowLayout.LayoutParams getViewLayoutParams() {
        return null;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
    }
}

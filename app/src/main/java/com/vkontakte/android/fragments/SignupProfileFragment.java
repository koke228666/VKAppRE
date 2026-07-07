package com.vkontakte.android.fragments;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.text.Spannable;
import android.text.TextPaint;
import android.text.style.URLSpan;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import com.vkontakte.android.Global;
import com.vkontakte.android.ImagePickerActivity;
import com.vkontakte.android.LinkSpan;
import com.vkontakte.android.Log;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.photopicker.model.ImageEntry;
import com.vkontakte.android.ui.Fonts;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class SignupProfileFragment extends VKFragment {
    private static final int AVA_RESULT = 101;
    private View.OnClickListener btnClickListener;
    private int gender = 0;
    private String photo;
    private View view;

    public void setOnNextClickListener(View.OnClickListener l) {
        this.btnClickListener = l;
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        this.view = inflater.inflate(R.layout.signup_profile, container, false);
        ((TextView) this.view.findViewById(R.id.signup_profile_text1)).setTypeface(Fonts.getRobotoLight());
        ((TextView) this.view.findViewById(R.id.signup_profile_text2)).setTypeface(Fonts.getRobotoLight());
        this.view.findViewById(R.id.signup_gender_male).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.SignupProfileFragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SignupProfileFragment.this.view.findViewById(R.id.signup_gender_male).setSelected(true);
                SignupProfileFragment.this.view.findViewById(R.id.signup_gender_female).setSelected(false);
                SignupProfileFragment.this.gender = 2;
            }
        });
        this.view.findViewById(R.id.signup_gender_female).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.SignupProfileFragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SignupProfileFragment.this.view.findViewById(R.id.signup_gender_male).setSelected(false);
                SignupProfileFragment.this.view.findViewById(R.id.signup_gender_female).setSelected(true);
                SignupProfileFragment.this.gender = 1;
            }
        });
        this.view.findViewById(R.id.signup_photo_wrap).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.SignupProfileFragment.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                Intent intent = new Intent(SignupProfileFragment.this.getActivity(), (Class<?>) ImagePickerActivity.class);
                intent.putExtra("allow_album", false);
                intent.putExtra("limit", 1);
                ArrayList<String> acts = new ArrayList<>();
                if (SignupProfileFragment.this.photo != null) {
                    acts.add(SignupProfileFragment.this.getString(R.string.delete));
                }
                intent.putExtra("custom", acts);
                SignupProfileFragment.this.startActivityForResult(intent, 101);
            }
        });
        ((EditText) this.view.findViewById(R.id.signup_last_name)).setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: com.vkontakte.android.fragments.SignupProfileFragment.4
            @Override // android.widget.TextView.OnEditorActionListener
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                SignupProfileFragment.this.onClick(v);
                return false;
            }
        });
        if (this.gender > 0) {
            this.view.findViewById(this.gender == 1 ? R.id.signup_gender_female : R.id.signup_gender_male).setSelected(true);
        }
        this.view.findViewById(R.id.signup_btn_next).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.SignupProfileFragment.5
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SignupProfileFragment.this.onClick(v);
            }
        });
        this.view.post(new Runnable() { // from class: com.vkontakte.android.fragments.SignupProfileFragment.6
            @Override // java.lang.Runnable
            public void run() {
                SignupProfileFragment.this.view.findViewById(R.id.signup_first_name).clearFocus();
            }
        });
        if (this.photo != null) {
            this.view.findViewById(R.id.signup_photo_holder).setVisibility(8);
            updatePhoto();
        }
        applyTermsHack(this.view);
        return this.view;
    }

    private void applyTermsHack(View view) {
        TextView textView = (TextView) view.findViewById(R.id.signup_terms);
        Spannable s = Spannable.Factory.getInstance().newSpannable(getResources().getText(R.string.signup_terms));
        URLSpan[] spans = (URLSpan[]) s.getSpans(0, s.length(), URLSpan.class);
        for (URLSpan span : spans) {
            int start = s.getSpanStart(span);
            int end = s.getSpanEnd(span);
            s.removeSpan(span);
            s.setSpan(new LinkButtonSpan(span.getURL()), start, end, 0);
        }
        textView.setText(s);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startTermsFragment(String url) {
        Bundle args = new Bundle();
        args.putString("url", url);
        Navigate.to("WebViewFragment", args, getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onClick(View v) {
        if (this.btnClickListener != null) {
            this.btnClickListener.onClick(v);
        }
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onDestroyView() {
        if (getActivity().getCurrentFocus() != null) {
            Log.i("vk", "Clear focus");
            getActivity().getCurrentFocus().clearFocus();
        }
        super.onDestroyView();
        this.view = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String getRealPathFromURI(Uri contentUri) {
        if (contentUri.getScheme().equals("file")) {
            return contentUri.getPath();
        }
        String[] proj = {"_data"};
        Cursor cursor = getActivity().getContentResolver().query(contentUri, proj, null, null, null);
        int column_index = cursor.getColumnIndexOrThrow("_data");
        cursor.moveToFirst();
        return cursor.getString(column_index);
    }

    @Override // android.app.Fragment
    public void onActivityResult(int reqCode, int resCode, Intent data) {
        if (reqCode == 101 && resCode == -1) {
            if (this.view != null) {
                this.view.findViewById(R.id.signup_photo_holder).setVisibility(8);
            }
            this.photo = data.getStringExtra("file");
            updatePhoto();
        }
        if (reqCode == 101 && resCode == 1) {
            this.photo = null;
            if (this.view != null) {
                this.view.findViewById(R.id.signup_photo_holder).setVisibility(0);
                ((ImageView) this.view.findViewById(R.id.signup_photo)).setImageBitmap(null);
            }
        }
    }

    private void updatePhoto() {
        new Thread(new Runnable() { // from class: com.vkontakte.android.fragments.SignupProfileFragment.7
            @Override // java.lang.Runnable
            public void run() {
                String realPath;
                final Bitmap bmp;
                try {
                    Uri uri = Uri.parse(SignupProfileFragment.this.photo);
                    if (uri.getScheme().equals("file") || uri.getScheme().equals("content")) {
                        ParcelFileDescriptor fd = SignupProfileFragment.this.getActivity().getContentResolver().openFileDescriptor(uri, "r");
                        int rotation = 0;
                        if (uri.getScheme().equals("content")) {
                            try {
                                String[] projection = {"orientation"};
                                Cursor c = SignupProfileFragment.this.getActivity().getContentResolver().query(uri, projection, null, null, null);
                                if (c.moveToFirst()) {
                                    rotation = c.getInt(0);
                                }
                                Log.i("vk", "img rotation is " + rotation);
                            } catch (Exception e) {
                            }
                        }
                        if ((uri.getScheme().equals("file") || rotation == 0) && (realPath = SignupProfileFragment.this.getRealPathFromURI(uri)) != null) {
                            try {
                                ExifInterface exif = new ExifInterface(realPath);
                                int o = exif.getAttributeInt("Orientation", 0);
                                Log.i("vk", "Exif orientation " + o);
                                switch (o) {
                                    case 1:
                                        rotation = 0;
                                        break;
                                    case 3:
                                        rotation = 180;
                                        break;
                                    case 6:
                                        rotation = 90;
                                        break;
                                    case 8:
                                        rotation = 270;
                                        break;
                                }
                            } catch (Exception e2) {
                            }
                        }
                        BitmapFactory.Options opts = new BitmapFactory.Options();
                        opts.inJustDecodeBounds = true;
                        BitmapFactory.decodeFileDescriptor(fd.getFileDescriptor(), null, opts);
                        int ts = Global.scale(90.0f);
                        int bs = Math.min(opts.outWidth, opts.outHeight);
                        opts.inJustDecodeBounds = false;
                        if (bs > ts) {
                            opts.inSampleSize = (int) Math.floor(bs / ts);
                        }
                        Bitmap _bmp = BitmapFactory.decodeFileDescriptor(fd.getFileDescriptor(), null, opts);
                        if (rotation != 0) {
                            Matrix matrix = new Matrix();
                            matrix.preRotate(rotation);
                            _bmp = Bitmap.createBitmap(_bmp, 0, 0, _bmp.getWidth(), _bmp.getHeight(), matrix, false);
                        }
                        bmp = _bmp;
                        fd.close();
                    } else {
                        String fname = "thumbs/t" + APIRequest.md5(uri.toString()) + ".jpg";
                        Log.i("vk", "Before get styled " + uri + ", fname=" + fname);
                        ImageEntry imageEntry = new ImageEntry(SignupProfileFragment.this.photo);
                        bmp = imageEntry.getThumbnail();
                        Log.i("vk", "After get, result = " + bmp);
                    }
                    if (SignupProfileFragment.this.getActivity() != null) {
                        SignupProfileFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.SignupProfileFragment.7.1
                            @Override // java.lang.Runnable
                            public void run() {
                                Log.i("vk", "Set thumb " + bmp);
                                if (SignupProfileFragment.this.view != null) {
                                    SignupProfileFragment.this.view.findViewById(R.id.signup_photo_holder).setVisibility(8);
                                    ((ImageView) SignupProfileFragment.this.view.findViewById(R.id.signup_photo)).setImageBitmap(bmp);
                                }
                            }
                        });
                    }
                } catch (Exception x) {
                    Log.w("vk", x);
                }
            }
        }).start();
    }

    public String getFirstName() {
        return ((TextView) this.view.findViewById(R.id.signup_first_name)).getText().toString();
    }

    public String getLastName() {
        return ((TextView) this.view.findViewById(R.id.signup_last_name)).getText().toString();
    }

    public int getGender() {
        return this.gender;
    }

    public String getPhoto() {
        return this.photo;
    }

    public int isFilled() {
        if (this.view == null) {
            return -1;
        }
        int res = (((TextView) this.view.findViewById(R.id.signup_first_name)).length() <= 1 || ((TextView) this.view.findViewById(R.id.signup_last_name)).length() <= 1) ? 0 : 1;
        if (res == 1 && getGender() == 0) {
            new AlertDialog.Builder(getActivity()).setTitle(R.string.error).setMessage(R.string.signup_gender_not_selected).setPositiveButton(R.string.ok, (DialogInterface.OnClickListener) null).show();
            return -1;
        }
        return res;
    }

    private class LinkButtonSpan extends LinkSpan {
        public LinkButtonSpan(String url) {
            super(url);
        }

        @Override // com.vkontakte.android.LinkSpan, android.text.style.CharacterStyle
        public void updateDrawState(TextPaint ds) {
            super.updateDrawState(ds);
            ds.setColor(-12551496);
        }

        @Override // com.vkontakte.android.LinkSpan
        public void onClick(Context context) {
            int link = Integer.parseInt(getLink());
            switch (link) {
                case 1:
                    SignupProfileFragment.this.startTermsFragment(String.format("https://openvk.xyz/terms?api_view=1&lang=%s", Global.getDeviceLang()));
                    break;
                case 2:
                    SignupProfileFragment.this.startTermsFragment(String.format("https://openvk.xyz/privacy?api_view=1&lang=%s", Global.getDeviceLang()));
                    break;
            }
        }
    }
}

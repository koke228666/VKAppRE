package com.vkontakte.android.fragments;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.facebook.widget.FacebookDialog;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.data.Friends;
import com.vkontakte.android.ui.Fonts;
import com.vkontakte.android.ui.MergeAdapter;
import com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter;
import com.vkontakte.android.ui.imageloader.MergeImageLoaderAdapter;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class SuggestionsImportedFragment extends SuggestionsFragment {
    private FacebookDialog.MessageDialogBuilder fbDialogBuilder;
    private ArrayList<UserProfile> invitations = new ArrayList<>();
    private int service;

    @Override // com.vkontakte.android.fragments.SuggestionsFragment
    protected void loadData() {
        Friends.getImportedContacts(getArguments().getInt("service", 0), new Friends.GetImportedContactsCallback() { // from class: com.vkontakte.android.fragments.SuggestionsImportedFragment.1
            @Override // com.vkontakte.android.data.Friends.GetImportedContactsCallback
            public void onUsersLoaded(final ArrayList<UserProfile> imported, final ArrayList<UserProfile> notOnVk) {
                if (SuggestionsImportedFragment.this.getActivity() != null) {
                    SuggestionsImportedFragment.this.getActivity().runOnUiThread(new Runnable() { // from class: com.vkontakte.android.fragments.SuggestionsImportedFragment.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            int service = SuggestionsImportedFragment.this.getArguments().getInt("service", 0);
                            for (UserProfile p : imported) {
                                if (!p.isFriend) {
                                    SuggestionsImportedFragment.this.users.add(p);
                                }
                            }
                            for (UserProfile p2 : imported) {
                                if (p2.isFriend) {
                                    SuggestionsImportedFragment.this.users.add(p2);
                                }
                            }
                            if (service == 0 || service == 3) {
                                SuggestionsImportedFragment.this.invitations.addAll(notOnVk);
                                for (UserProfile p3 : SuggestionsImportedFragment.this.invitations) {
                                    p3.university = p3.extra.getString("external_id");
                                }
                            }
                            SuggestionsImportedFragment.this.updateList();
                        }
                    });
                }
            }
        });
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // android.app.Fragment
    public void onAttach(Activity act) {
        super.onAttach(act);
        /*if (getArguments().containsKey("title")) {
            getActivity().setTitle(getArguments().getString("title"));
        }
        this.service = getArguments().getInt("service", 0);
        if (this.service == 2) {
            this.fbDialogBuilder = new FacebookDialog.MessageDialogBuilder(getActivity())
                                   .setLink("http://openvk.xyz/join")
                                   .setPicture("https://pp.vk.me/c424830/v424830492/6800/4W_bSTYHBEY.jpg")
                                   .setName(getString(R.string.app_name))
                                   .setDescription(getString(R.string.invitation))
                                   .setFragment(this);

            setHasOptionsMenu(true);
        }*/
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        if (this.fbDialogBuilder.canPresent()) {
            MenuItem item = menu.add(getString(R.string.invite));
            item.setShowAsAction(2);
        }
    }

    @Override // android.app.Fragment
    public boolean onOptionsItemSelected(MenuItem item) {
        this.fbDialogBuilder.build().present();
        return true;
    }

    @Override // com.vkontakte.android.fragments.SuggestionsFragment
    protected BaseAdapter getAdapter() {
        MergeAdapter m = new MergeAdapter();
        m.addAdapter(super.getAdapter());
        m.addAdapter(new TitleItemAdapter());
        m.addAdapter(new InvitationsAdapter());
        return m;
    }

    @Override // com.vkontakte.android.fragments.SuggestionsFragment
    protected ListImageLoaderAdapter getImageLoaderAdapter() {
        MergeImageLoaderAdapter m = new MergeImageLoaderAdapter();
        m.addAdapter(super.getImageLoaderAdapter());
        m.addAdapter(new TitleItemImageLoaderAdapter());
        m.addAdapter(new InvitationsPhotosAdapter());
        return m;
    }

    @Override // com.vkontakte.android.fragments.SuggestionsFragment
    protected void onItemClick(int pos, long id, Object item) {
        if (id == 0) {
            int service = getArguments().getInt("service", 0);
            if (service == 0) {
            }
        } else {
            Bundle args = new Bundle();
            args.putInt("id", (int) id);
            Navigate.to("ProfileFragment", args, getActivity());
        }
    }

    @Override // com.vkontakte.android.fragments.SuggestionsFragment
    protected String getListTitle() {
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onInviteClick(int pos) {
        int service = getArguments().getInt("service", 0);
        UserProfile user = this.invitations.get(pos);
        if (service == 0) {
            Intent intent = new Intent("android.intent.action.VIEW", Uri.parse("sms:" + user.extra.getString("external_id")));
            intent.putExtra("sms_body", getString(R.string.invitation));
            startActivity(intent);
        }
        if (service == 3) {
            Intent intent2 = new Intent("android.intent.action.VIEW", Uri.parse("mailto:" + user.extra.getString("external_id")));
            intent2.putExtra("android.intent.extra.SUBJECT", getString(R.string.app_name));
            intent2.putExtra("android.intent.extra.TEXT", getString(R.string.invitation));
            startActivity(intent2);
        }
    }

    protected class InvitationsAdapter extends BaseAdapter {
        protected InvitationsAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return SuggestionsImportedFragment.this.invitations.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int position) {
            return SuggestionsImportedFragment.this.invitations.get(position);
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return ((UserProfile) SuggestionsImportedFragment.this.invitations.get(position)).uid;
        }

        @Override // android.widget.BaseAdapter, android.widget.ListAdapter
        public boolean areAllItemsEnabled() {
            return false;
        }

        @Override // android.widget.BaseAdapter, android.widget.ListAdapter
        public boolean isEnabled(int item) {
            return false;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            View view = convertView;
            if (view == null) {
                view = View.inflate(SuggestionsImportedFragment.this.getActivity(), R.layout.suggest_list_item_invite, null);
                ((TextView) view.findViewById(R.id.flist_item_subtext)).setTypeface(Fonts.getRobotoLight());
                view.findViewById(R.id.flist_item_online).setOnClickListener(new View.OnClickListener() { // from class: com.vkontakte.android.fragments.SuggestionsImportedFragment.InvitationsAdapter.1
                    @Override // android.view.View.OnClickListener
                    public void onClick(View v) {
                        int p = ((Integer) v.getTag()).intValue();
                        SuggestionsImportedFragment.this.onInviteClick(p);
                    }
                });
            }
            if (position != 0) {
                if (position == SuggestionsImportedFragment.this.invitations.size() - 1) {
                    view.setBackgroundResource(R.drawable.bg_post_comments_btm);
                } else {
                    view.setBackgroundResource(R.drawable.bg_post_comments_mid);
                }
            } else {
                view.setBackgroundResource(R.drawable.bg_post_comments_top);
            }
            UserProfile u = (UserProfile) SuggestionsImportedFragment.this.invitations.get(position);
            ((TextView) view.findViewById(R.id.flist_item_text)).setText(u.fullName);
            ((TextView) view.findViewById(R.id.flist_item_subtext)).setText(u.university);
            if (SuggestionsImportedFragment.this.imgLoader.isAlreadyLoaded(u.photo)) {
                ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageBitmap(SuggestionsImportedFragment.this.imgLoader.get(u.photo));
            } else {
                ((ImageView) view.findViewById(R.id.flist_item_photo)).setImageResource(u.uid < 0 ? R.drawable.group_placeholder : R.drawable.user_placeholder);
            }
            view.findViewById(R.id.flist_item_online).setTag(Integer.valueOf(position));
            if (u.online == 0) {
                boolean z = u.isFriend;
            } else if (u.online > 0) {
            }
            return view;
        }
    }

    protected class InvitationsPhotosAdapter implements ListImageLoaderAdapter {
        protected InvitationsPhotosAdapter() {
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return SuggestionsImportedFragment.this.invitations.size();
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            return ((UserProfile) SuggestionsImportedFragment.this.invitations.get(item)).photo != null ? 1 : 0;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            return ((UserProfile) SuggestionsImportedFragment.this.invitations.get(item)).photo;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
            int item2;
            View v;
            View vv;
            if (SuggestionsImportedFragment.this.list != null && (item2 = item + SuggestionsImportedFragment.this.list.getHeaderViewsCount()) >= SuggestionsImportedFragment.this.list.getFirstVisiblePosition() && item2 <= SuggestionsImportedFragment.this.list.getLastVisiblePosition() && (v = SuggestionsImportedFragment.this.list.getChildAt(item2 - SuggestionsImportedFragment.this.list.getFirstVisiblePosition())) != null && (vv = v.findViewById(R.id.flist_item_photo)) != null) {
                ((ImageView) vv).setImageBitmap(bitmap);
            }
        }
    }

    private class TitleItemAdapter extends BaseAdapter {
        private TitleItemAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return SuggestionsImportedFragment.this.invitations.size() > 0 ? 1 : 0;
        }

        @Override // android.widget.Adapter
        public Object getItem(int position) {
            return null;
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return 0L;
        }

        @Override // android.widget.BaseAdapter, android.widget.ListAdapter
        public boolean areAllItemsEnabled() {
            return false;
        }

        @Override // android.widget.BaseAdapter, android.widget.ListAdapter
        public boolean isEnabled(int item) {
            return false;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView != null) {
                return convertView;
            }
            TextView txt = (TextView) View.inflate(SuggestionsImportedFragment.this.getActivity(), R.layout.list_cards_section_header, null);
            txt.setText(SuggestionsImportedFragment.this.getString(R.string.invite_section_title).toUpperCase());
            return txt;
        }
    }

    private class TitleItemImageLoaderAdapter implements ListImageLoaderAdapter {
        private TitleItemImageLoaderAdapter() {
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getCount() {
            return SuggestionsImportedFragment.this.invitations.size() > 0 ? 1 : 0;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public int getImageCountForItem(int item) {
            return 0;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public String getImageURL(int item, int image) {
            return null;
        }

        @Override // com.vkontakte.android.ui.imageloader.ListImageLoaderAdapter
        public void imageLoaded(int item, int image, Bitmap bitmap) {
        }
    }
}

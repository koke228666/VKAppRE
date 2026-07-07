package com.vkontakte.android.fragments;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;
import com.vkontakte.android.FragmentWrapperActivity;
import com.vkontakte.android.Global;
import com.vkontakte.android.Navigate;
import com.vkontakte.android.R;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.APIUtils;
import com.vkontakte.android.api.Callback;
import com.vkontakte.android.api.CatalogedGift;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.gifts.GiftsSend;
import com.vkontakte.android.api.store.GetBalance;
import com.vkontakte.android.api.store.StoreGetFriendsList;
import com.vkontakte.android.data.VKList;
import com.vkontakte.android.fragments.GiftCategoryFragment;
import com.vkontakte.android.fragments.VotesFragment;
import com.vkontakte.android.ui.NetworkImageView;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class GiftSendFragment extends LoaderFragment {
    public static final String ACTION_GIFT_SENT = "com.vkontakte.android.ACTION_GIFT_SENT";
    private static final int REQUEST_ADD_RECIPIENT = 42;
    private boolean mActive;
    private View mAddButton;
    private Integer mBalance;
    private boolean mCanSend;
    private TextView mDescription;
    private CatalogedGift mGift;
    private NetworkImageView mGiftImage;
    private TextView mMessage;
    private boolean mPaymentRequired;
    private CheckBox mPrivacyCheckbox;
    private TextView mSendButton;
    private TextView mSubTitle;
    private TextView mTitle;
    private int mTotalPrice;
    private ViewGroup mUsersRoot;
    private List<UserProfile> mRecipients = new ArrayList(1);
    private BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: com.vkontakte.android.fragments.GiftSendFragment.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            GiftSendFragment.this.mBalance = Integer.valueOf(intent.getIntExtra("balance", GiftSendFragment.this.mBalance.intValue()));
            GiftSendFragment.this.mPaymentRequired = intent.getBooleanExtra("payment_required", false);
            if (GiftSendFragment.this.mPaymentRequired && GiftSendFragment.this.mActive) {
                GiftSendFragment.this.mPaymentRequired = false;
                GiftSendFragment.this.sendGift();
            }
            if (GiftSendFragment.this.mSubTitle != null) {
                GiftSendFragment.this.invalidateBalance();
            }
        }
    };
    private View.OnClickListener mClickHandler = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.GiftSendFragment.2
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.add /* 2131231001 */:
                    GiftSendFragment.this.addRecipient();
                    break;
                case R.id.send /* 2131231004 */:
                    GiftSendFragment.this.sendGift();
                    break;
                case R.id.delete /* 2131231267 */:
                    GiftSendFragment.this.deleteRecipient((UserProfile) v.getTag());
                    break;
            }
        }
    };

    public static final class Extra {
        public static final String Gift = "gift";
        public static final String To = "to";
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mGift = (CatalogedGift) getArguments().getParcelable(Extra.Gift);
        this.mRecipients.add((UserProfile) getArguments().getParcelable(Extra.To));
        getActivity().registerReceiver(this.mReceiver, new IntentFilter(VotesFragment.ACTION_BALANCE_CHANGED));
    }

    @Override // com.vkontakte.android.fragments.VKFragment, android.app.Fragment
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setTitle(R.string.send_gift);
    }

    @Override // com.vkontakte.android.fragments.ContainerFragment, android.app.DialogFragment, android.app.Fragment
    public void onActivityCreated(Bundle state) {
        super.onActivityCreated(state);
        if (this.mBalance == null) {
            loadData();
        } else {
            invalidate();
        }
    }

    @Override // android.app.Fragment
    public void onResume() {
        super.onResume();
        if (this.mPaymentRequired) {
            this.mPaymentRequired = false;
            sendGift();
        }
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment
    protected View createContentView() {
        View view = LayoutInflater.from(getActivity()).inflate(R.layout.fragment_gift_send, (ViewGroup) null);
        this.mGiftImage = (NetworkImageView) view.findViewById(R.id.gift_image);
        this.mTitle = (TextView) view.findViewById(R.id.title);
        this.mSubTitle = (TextView) view.findViewById(R.id.subtitle);
        this.mDescription = (TextView) view.findViewById(R.id.description);
        this.mUsersRoot = (ViewGroup) view.findViewById(R.id.users_root);
        this.mMessage = (TextView) view.findViewById(R.id.message);
        this.mPrivacyCheckbox = (CheckBox) view.findViewById(R.id.privacy);
        View viewFindViewById = view.findViewById(R.id.add);
        this.mAddButton = viewFindViewById;
        viewFindViewById.setOnClickListener(this.mClickHandler);
        TextView textView = (TextView) view.findViewById(R.id.send);
        this.mSendButton = textView;
        textView.setOnClickListener(this.mClickHandler);
        return view;
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onStart() {
        super.onStart();
        this.mActive = true;
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onStop() {
        super.onStop();
        this.mActive = false;
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onDestroyView() {
        super.onDestroyView();
        this.mTitle = null;
        this.mSubTitle = null;
        this.mDescription = null;
        this.mGiftImage = null;
        this.mUsersRoot = null;
        this.mMessage = null;
        this.mPrivacyCheckbox = null;
        this.mAddButton = null;
        this.mSendButton = null;
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment
    protected void doLoadData() {
        new GetBalance().setCallback(new SimpleCallback<Integer>(this) { // from class: com.vkontakte.android.fragments.GiftSendFragment.3
            @Override // com.vkontakte.android.api.Callback
            public void success(Integer result) {
                GiftSendFragment.this.mBalance = result;
                GiftSendFragment.this.showContent();
                GiftSendFragment.this.invalidate();
            }
        }).exec(getActivity());
    }

    @Override // android.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        getActivity().unregisterReceiver(this.mReceiver);
    }

    @Override // android.app.Fragment
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 42 && resultCode == -1 && data != null) {
            addRecipient((UserProfile) data.getParcelableExtra("user"));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void invalidate() {
        this.mGiftImage.load(this.mGift.gift.thumb_256);
        if (!TextUtils.isEmpty(this.mGift.description)) {
            this.mDescription.setVisibility(0);
            this.mDescription.setText(this.mGift.description);
        } else {
            this.mDescription.setVisibility(8);
        }
        invalidatePrice();
        invalidateBalance();
        this.mUsersRoot.removeAllViews();
        for (UserProfile profile : this.mRecipients) {
            addRecipientView(profile);
        }
    }

    private void invalidatePrice() {
        int price;
        String cost;
        boolean canAddMore;
        if (this.mGift.gifts_left == null) {
            price = this.mGift.price;
            cost = this.mGift.price_str;
            canAddMore = true;
            this.mCanSend = true;
        } else if (this.mGift.price > 0) {
            price = this.mGift.price;
            cost = this.mGift.price_str;
            this.mCanSend = this.mGift.gifts_left.intValue() - this.mRecipients.size() >= 0;
            canAddMore = Math.max(this.mGift.gifts_left.intValue() - this.mRecipients.size(), 0) > 0;
        } else if (this.mGift.real_price <= 0) {
            price = 0;
            cost = getString(R.string.price_free);
            this.mCanSend = this.mGift.gifts_left.intValue() - this.mRecipients.size() >= 0;
            canAddMore = Math.max(this.mGift.gifts_left.intValue() - this.mRecipients.size(), 0) > 0;
        } else if (this.mGift.gifts_left.intValue() <= 0) {
            price = this.mGift.real_price;
            cost = this.mGift.real_price_str;
            canAddMore = true;
            this.mCanSend = true;
        } else {
            price = 0;
            cost = getString(R.string.price_free);
            canAddMore = Math.max(this.mGift.gifts_left.intValue() - this.mRecipients.size(), 0) > 0;
            this.mCanSend = this.mGift.gifts_left.intValue() - this.mRecipients.size() >= 0;
        }
        this.mTotalPrice = Math.max(this.mRecipients.size(), 1) * price;
        this.mTitle.setText(cost);
        this.mAddButton.setVisibility((canAddMore || this.mRecipients.isEmpty()) ? 0 : 8);
        if (this.mRecipients.isEmpty()) {
            this.mSendButton.setText(R.string.send);
            this.mSendButton.setEnabled(false);
            return;
        }
        if (this.mRecipients.size() == 1) {
            this.mSendButton.setText(R.string.send_gift);
            this.mSendButton.setEnabled(true);
            return;
        }
        SpannableStringBuilder sb = new SpannableStringBuilder();
        sb.append((CharSequence) getString(R.string.send));
        sb.append(' ');
        String bold = getResources().getQuantityString(R.plurals.gifts, this.mRecipients.size(), Integer.valueOf(this.mRecipients.size()));
        sb.append((CharSequence) bold);
        sb.setSpan(new StyleSpan(1), sb.length() - bold.length(), sb.length(), 0);
        this.mSendButton.setText(sb);
        this.mSendButton.setEnabled(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void invalidateBalance() {
        if (this.mGift.gifts_left != null && this.mGift.gifts_left.intValue() > 0) {
            this.mSubTitle.setText(getResources().getQuantityString(R.plurals.gifts_remains, this.mGift.gifts_left.intValue(), this.mGift.gifts_left));
        } else if (this.mBalance.intValue() > 0) {
            this.mSubTitle.setText(getString(R.string.accout_votes_left, new Object[]{getResources().getQuantityString(R.plurals.balance_votes, this.mBalance.intValue(), this.mBalance)}));
        } else {
            this.mSubTitle.setVisibility(8);
        }
    }

    private void addRecipient(UserProfile profile) {
        if (!this.mRecipients.contains(profile)) {
            this.mRecipients.add(profile);
            addRecipientView(profile);
            invalidatePrice();
        }
    }

    private void addRecipientView(UserProfile profile) {
        View view = LayoutInflater.from(getActivity()).inflate(R.layout.send_gift_user_item, this.mUsersRoot, false);
        ((NetworkImageView) view.findViewById(R.id.avatar)).load(profile.photo);
        ((TextView) view.findViewById(R.id.title)).setText(profile.fullName);
        View remove = view.findViewById(R.id.delete);
        remove.setTag(profile);
        remove.setOnClickListener(this.mClickHandler);
        this.mUsersRoot.addView(view);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addRecipient() {
        Bundle args = new Bundle();
        args.putBoolean("select", true);
        args.putString("title", getString(R.string.gifts_add_recipient));
        args.putBoolean("global_search", false);
        args.putInt(GiftCategoryFragment.Extra.User, Global.uid);
        args.putBoolean("disable_spinner", true);
        if (this.mGift.gift.stickers_product_id != null) {
            args.putInt("product_id", this.mGift.gift.stickers_product_id.intValue());
        }
        Intent intent = new Intent(getActivity(), (Class<?>) FragmentWrapperActivity.class);
        intent.putExtra("class", this.mGift.gift.stickers_product_id != null ? "GiftSendFragment$PickerFragment" : "FriendsFragment");
        intent.putExtra("args", args);
        startActivityForResult(intent, 42);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteRecipient(UserProfile profile) {
        int position = -1;
        int i = 0;
        while (true) {
            if (i >= this.mRecipients.size()) {
                break;
            }
            if (profile != this.mRecipients.get(i)) {
                i++;
            } else {
                position = i;
                break;
            }
        }
        if (position >= 0) {
            this.mRecipients.remove(position);
            this.mUsersRoot.removeViewAt(position);
            invalidatePrice();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendGift() {
        if (this.mRecipients.isEmpty()) {
            Toast.makeText(getActivity(), R.string.gifts_error_no_recipients, 0).show();
        } else if (this.mCanSend) {
            new GiftsSend(getActivity(), this.mRecipients, this.mGift, this.mMessage.getText(), this.mPrivacyCheckbox.isChecked()).setCallback(new Callback<GiftsSend.Result>() { // from class: com.vkontakte.android.fragments.GiftSendFragment.4
                @Override // com.vkontakte.android.api.Callback
                public void success(GiftsSend.Result result) {
                    if (GiftSendFragment.this.getActivity() != null) {
                        Toast.makeText(GiftSendFragment.this.getActivity(), GiftSendFragment.this.mRecipients.size() > 1 ? R.string.gifts_send_success : R.string.gift_send_success, 0).show();
                        GiftSendFragment.this.notifyBalanceHasChanged(GiftSendFragment.this.mBalance.intValue() - result.withdrawn_votes);
                        GiftSendFragment.this.notifyGiftHasSent(GiftSendFragment.this.mGift, result.user_ids);
                        GiftSendFragment.this.getActivity().finish();
                    }
                }

                @Override // com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse error) {
                    if (error.code == 504) {
                        Bundle args = new Bundle();
                        args.putInt(VotesFragment.Extra.RequiredBalance, GiftSendFragment.this.mTotalPrice);
                        Navigate.to("VotesFragment", args, GiftSendFragment.this.getActivity());
                        return;
                    }
                    APIUtils.showErrorToast(GiftSendFragment.this.getActivity(), error.code, error.message);
                }
            }).wrapProgress(getActivity()).exec(getActivity());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyBalanceHasChanged(int newBalance) {
        Intent intent = new Intent(VotesFragment.ACTION_BALANCE_CHANGED);
        intent.putExtra("balance", newBalance);
        getActivity().sendBroadcast(intent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyGiftHasSent(CatalogedGift gift, int[] user_ids) {
        Intent intent = new Intent(ACTION_GIFT_SENT);
        intent.putExtra(Extra.Gift, gift);
        intent.putExtra("user_ids", user_ids);
        getActivity().sendBroadcast(intent);
    }

    public static class PickerFragment extends FriendsFragment {
        @Override // com.vkontakte.android.fragments.FriendsFragment
        protected void loadData() {
            this.currentReq = new StoreGetFriendsList(getArguments().getInt("product_id")).setCallback(new SimpleCallback<VKList<UserProfile>>(this) { // from class: com.vkontakte.android.fragments.GiftSendFragment.PickerFragment.1
                @Override // com.vkontakte.android.api.Callback
                public void success(VKList<UserProfile> result) {
                    PickerFragment.this.onDataLoaded(result);
                }
            }).exec(getActivity());
        }
    }
}

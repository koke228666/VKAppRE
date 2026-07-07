package com.vkontakte.android.fragments;

import android.app.AlertDialog;
import android.app.PendingIntent;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.IntentSender;
import android.content.ServiceConnection;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import com.android.vending.billing.IInAppBillingService;
import com.vkontakte.android.FragmentWrapperActivity;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.R;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.APIUtils;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.store.GetGiftsStockBalance;
import com.vkontakte.android.api.store.StorePurchase;
import com.vkontakte.android.background.AsyncTask;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class VotesFragment extends BaseListFragment<GetGiftsStockBalance.VotesProduct> implements FragmentWrapperActivity.ActivityResulter {
    public static final String ACTION_BALANCE_CHANGED = "com.vkontakte.android.actions.BALANCE_CHANGED";
    private static final int PAYMENT_V = 3;
    private static final int REQUEST_PAY = 1001;
    private static final String type = "inapp";
    private boolean mActive;
    private VotesAdapter mAdapter;
    private int mBalance;
    private GetGiftsStockBalance.VotesProduct mLastPurchase;
    private String mPackage;
    private int mRequiredBalance;

    @Nullable
    private IInAppBillingService mService;
    private BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: com.vkontakte.android.fragments.VotesFragment.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            VotesFragment.this.mBalance = intent.getIntExtra("balance", VotesFragment.this.mBalance);
            if (VotesFragment.this.mActive && VotesFragment.this.mAdapter != null) {
                VotesFragment.this.mAdapter.notifyDataSetChanged();
            }
            if (intent.getBooleanExtra("payment_required", false)) {
                VotesFragment.this.getActivity().setResult(-1);
                VotesFragment.this.getActivity().finish();
            }
        }
    };
    private ServiceConnection mServiceConn = new ServiceConnection() { // from class: com.vkontakte.android.fragments.VotesFragment.2
        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName name) {
            VotesFragment.this.mService = null;
        }

        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName name, IBinder service) {
            VotesFragment.this.mService = IInAppBillingService.Stub.asInterface(service);
            if (VotesFragment.this.mActive) {
                if (VotesFragment.this.data == null || VotesFragment.this.data.isEmpty()) {
                    VotesFragment.this.loadData();
                }
                try {
                    Bundle info = VotesFragment.this.mService.getPurchases(3, VotesFragment.this.mPackage, VotesFragment.type, null);
                    ArrayList<String> dataList = info.getStringArrayList("INAPP_PURCHASE_DATA_LIST");
                    if (dataList != null && !dataList.isEmpty()) {
                        VotesFragment.this.processRestore();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    };

    public static final class Extra {
        public static final String RequiredBalance = "requiredBalance";
    }

    @Override // android.app.DialogFragment, android.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.mRequiredBalance = getArguments().getInt(Extra.RequiredBalance, -1);
        setRefreshEnabled(false);
        this.mPackage = getActivity().getPackageName();
        getActivity().registerReceiver(this.mReceiver, new IntentFilter(ACTION_BALANCE_CHANGED));
        ((FragmentWrapperActivity) getActivity()).registerActivityResult(this);
    }

    @Override // com.vkontakte.android.fragments.VKFragment, android.app.Fragment
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setTitle(R.string.votes);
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

    @Override // com.vkontakte.android.fragments.BaseListFragment
    public void setListViewAppearance(ListView l) {
        super.setListViewAppearance(l);
        this.contentView.setBackgroundColor(getResources().getColor(R.color.cards_bg));
        l.setDivider(null);
        l.setDividerHeight(0);
        l.setHeaderDividersEnabled(false);
        l.setSelector(android.R.color.transparent);
        l.setDrawSelectorOnTop(false);
        l.setPadding(Global.scale(3.0f), l.getPaddingTop(), Global.scale(3.0f), l.getPaddingBottom());
    }

    @Override // com.vkontakte.android.fragments.BaseListFragment
    protected ListAdapter getAdapter() {
        if (this.mAdapter == null) {
            this.mAdapter = new VotesAdapter();
        }
        return this.mAdapter;
    }

    @Override // android.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        if (this.mService != null) {
            getActivity().unbindService(this.mServiceConn);
        }
        getActivity().unregisterReceiver(this.mReceiver);
        ((FragmentWrapperActivity) getActivity()).unregisterActivityResult(this);
    }

    @Override // com.vkontakte.android.fragments.LoaderFragment
    protected void doLoadData() {
        new Loader(this).execPool((Void) null);
    }

    @Override // com.vkontakte.android.fragments.ContainerFragment, android.app.DialogFragment, android.app.Fragment
    public void onActivityCreated(Bundle state) {
        super.onActivityCreated(state);
        if (this.mService == null) {
            Intent intent = new Intent("com.android.vending.billing.InAppBillingService.BIND");
            List<ResolveInfo> info = getActivity().getPackageManager().queryIntentServices(intent, 0);
            if (info.size() > 0) {
                intent.setComponent(new ComponentName(info.get(0).serviceInfo.packageName, info.get(0).serviceInfo.name));
                getActivity().bindService(intent, this.mServiceConn, 1);
            } else {
                onGPSError(new PayNotAvailableException());
            }
        }
    }

    @Override // android.app.Fragment, com.vkontakte.android.FragmentWrapperActivity.ActivityResulter
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == 1001 && resultCode == -1) {
            int responseCode = data.getIntExtra("RESPONSE_CODE", 0);
            String purchaseData = data.getStringExtra("INAPP_PURCHASE_DATA");
            if (responseCode == 6) {
                Toast.makeText(getActivity(), R.string.error, 0).show();
                return;
            }
            if (responseCode == 0) {
                try {
                    JSONObject jo = new JSONObject(purchaseData);
                    String orderId = jo.getString("orderId");
                    String productId = jo.getString("productId");
                    String token = jo.getString("purchaseToken");
                    int id = this.mLastPurchase.product.id;
                    finishPurchase(id, orderId, productId, token);
                } catch (Exception e) {
                    Log.w("vk", e);
                }
            }
        }
    }

    public void startPurchase(GetGiftsStockBalance.VotesProduct product) {
        try {
            if (this.mService != null) {
                if (this.mService.isBillingSupported(3, this.mPackage, type) == 0) {
                    Bundle buyIntent = this.mService.getBuyIntent(3, this.mPackage, product.merchant_product_id, type, product.getDeveloperPlayload());
                    int code = buyIntent.getInt("RESPONSE_CODE");
                    if (code == 7) {
                        processRestore();
                        return;
                    }
                    try {
                        this.mLastPurchase = product;
                        getActivity().startIntentSenderForResult(((PendingIntent) buyIntent.getParcelable("BUY_INTENT")).getIntentSender(), 1001, new Intent(), 0, 0, 0);
                        return;
                    } catch (IntentSender.SendIntentException e) {
                        e.printStackTrace();
                        return;
                    }
                }
                throw new PayNotAvailableException();
            }
            throw new PayNotAvailableException();
        } catch (RemoteException | PayNotAvailableException e2) {
            e2.printStackTrace();
            Toast.makeText(getActivity(), R.string.error_purchasing, 0).show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void processRestore() {
        ProgressDialog progress = new ProgressDialog(getActivity());
        progress.setMessage(getString(R.string.loading));
        progress.setCancelable(false);
        progress.show();
        try {
            if (this.mService != null) {
                Bundle info = this.mService.getPurchases(3, this.mPackage, type, null);
                ArrayList<String> dataList = info.getStringArrayList("INAPP_PURCHASE_DATA_LIST");
                String data = dataList.remove(0);
                JSONObject jsonObject = new JSONObject(data);
                String dp = jsonObject.getString("developerPayload");
                String token = jsonObject.getString("purchaseToken");
                String orderId = jsonObject.getString("orderId");
                String productId = jsonObject.getString("productId");
                int id = Integer.parseInt(dp.split(",")[2]);
                consumePurchase(id, orderId, productId, token, progress);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getActivity(), R.string.error_purchasing, 0).show();
        }
    }

    private void finishPurchase(int id, String orderId, String productId, String token) {
        ProgressDialog progress = new ProgressDialog(getActivity());
        progress.setMessage(getString(R.string.completing_purchase));
        progress.setCancelable(false);
        progress.show();
        consumePurchase(id, orderId, productId, token, progress);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void consumePurchase(final int id, final String orderId, final String productId, final String token, final ProgressDialog progress) {
        new StorePurchase(id, productId, orderId, token, "votes").setCallback(new SimpleCallback<StorePurchase.Result>(this) { // from class: com.vkontakte.android.fragments.VotesFragment.3
            @Override // com.vkontakte.android.api.Callback
            public void success(StorePurchase.Result r) {
                if (r != null) {
                    if (r.state == 0 || (r.state < 0 && r.fatal)) {
                        VotesFragment.this.consumePurchase(id, orderId, productId, token, progress);
                        return;
                    }
                    if (r.state == 1) {
                        try {
                            if (VotesFragment.this.mService != null) {
                                VotesFragment.this.mService.consumePurchase(3, VotesFragment.this.mPackage, token);
                            }
                            if (VotesFragment.this.mLastPurchase != null) {
                                VotesFragment.this.notifyBalanceHasChanged(VotesFragment.this.mBalance + VotesFragment.this.mLastPurchase.product.votes);
                            } else if (VotesFragment.this.data != null) {
                                Iterator it2 = VotesFragment.this.data.iterator();
                                while (true) {
                                    if (!it2.hasNext()) {
                                        break;
                                    }
                                    GetGiftsStockBalance.VotesProduct product = (GetGiftsStockBalance.VotesProduct) it2.next();
                                    if (product.product.id == id) {
                                        VotesFragment.this.notifyBalanceHasChanged(VotesFragment.this.mBalance + product.product.votes);
                                        break;
                                    }
                                }
                            }
                        } catch (RemoteException e) {
                            e.printStackTrace();
                            Toast.makeText(VotesFragment.this.getActivity(), R.string.error_purchasing, 0).show();
                        }
                        progress.dismiss();
                        return;
                    }
                    Toast.makeText(VotesFragment.this.getActivity(), R.string.error_purchasing, 0).show();
                    progress.dismiss();
                }
            }

            @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse err) {
                APIUtils.showErrorToast(VotesFragment.this.getActivity(), err.code, err.message);
                progress.dismiss();
            }
        }).exec(getActivity());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyBalanceHasChanged(int newBalance) {
        Intent intent = new Intent(ACTION_BALANCE_CHANGED);
        intent.putExtra("balance", newBalance);
        if (this.mRequiredBalance > 0 && newBalance >= this.mRequiredBalance) {
            intent.putExtra("payment_required", true);
        }
        getActivity().sendBroadcast(intent, "com.vkontakte.android.permission.ACCESS_DATA");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onGPSError(PayNotAvailableException code) {
        onError(new APIRequest.ErrorResponse(-2, ""));
        new AlertDialog.Builder(getActivity()).setTitle(R.string.error).setMessage(R.string.error_no_google_play).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.fragments.VotesFragment.5
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                VotesFragment.this.getActivity().finish();
            }
        }).setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vkontakte.android.fragments.VotesFragment.4
            @Override // android.content.DialogInterface.OnCancelListener
            public void onCancel(DialogInterface dialog) {
                VotesFragment.this.getActivity().finish();
            }
        }).show();
    }

    private class VotesAdapter extends BaseAdapter {
        private static final int TYPE_HEADER = 1;
        private static final int TYPE_ITEM = 0;
        private String mMaxPrice;

        private VotesAdapter() {
        }

        @Override // android.widget.BaseAdapter
        public void notifyDataSetChanged() {
            super.notifyDataSetChanged();
            this.mMaxPrice = "";
            for (GetGiftsStockBalance.VotesProduct product : VotesFragment.this.data) {
                if (!TextUtils.isEmpty(product.description) && product.description.length() > this.mMaxPrice.length()) {
                    this.mMaxPrice = product.description;
                }
            }
        }

        @Override // android.widget.Adapter
        public int getCount() {
            if (isEmpty()) {
                return 0;
            }
            return VotesFragment.this.data.size() + 1;
        }

        @Override // android.widget.Adapter
        @Nullable
        public GetGiftsStockBalance.VotesProduct getItem(int position) {
            if (getItemViewType(position) == 0) {
                return (GetGiftsStockBalance.VotesProduct) VotesFragment.this.data.get(position - 1);
            }
            return null;
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            GetGiftsStockBalance.VotesProduct product = getItem(position);
            if (product != null) {
                return product.product.id;
            }
            return 0L;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public boolean isEmpty() {
            return VotesFragment.this.data == null || VotesFragment.this.data.isEmpty();
        }

        @Override // android.widget.BaseAdapter, android.widget.ListAdapter
        public boolean areAllItemsEnabled() {
            return false;
        }

        @Override // android.widget.BaseAdapter, android.widget.ListAdapter
        public boolean isEnabled(int position) {
            return getItemViewType(position) != 1;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public int getItemViewType(int position) {
            return position > 0 ? 0 : 1;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public int getViewTypeCount() {
            return 2;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            int i;
            switch (getItemViewType(position)) {
                case 0:
                    View convertView2 = (convertView == null ? new ItemHolder().inflate(parent) : (ItemHolder) convertView.getTag()).setData(getItem(position), this.mMaxPrice);
                    if (VotesFragment.this.data.size() == 1) {
                        i = R.drawable.bg_post;
                    } else {
                        i = position == 1 ? R.drawable.bg_post_comments_top : position == getCount() + (-1) ? R.drawable.bg_post_comments_btm : R.drawable.bg_post_comments_mid;
                    }
                    convertView2.setBackgroundResource(i);
                    return convertView2;
                case 1:
                    return (convertView == null ? new HeaderHolder().inflate(parent) : (HeaderHolder) convertView.getTag()).setData(VotesFragment.this.mBalance, VotesFragment.this.mRequiredBalance);
                default:
                    return null;
            }
        }
    }

    private class ItemHolder {
        private TextView mButton;
        private View.OnClickListener mClickHandler;
        private GetGiftsStockBalance.VotesProduct mData;
        private View mRoot;
        private TextView mTitle;

        private ItemHolder() {
            this.mClickHandler = new View.OnClickListener() { // from class: com.vkontakte.android.fragments.VotesFragment.ItemHolder.1
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    VotesFragment.this.startPurchase(ItemHolder.this.mData);
                }
            };
        }

        public ItemHolder inflate(ViewGroup parent) {
            this.mRoot = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_votes_purchase, parent, false);
            this.mTitle = (TextView) this.mRoot.findViewById(R.id.title);
            this.mButton = (TextView) this.mRoot.findViewById(R.id.action);
            this.mButton.setOnClickListener(this.mClickHandler);
            this.mRoot.setTag(this);
            return this;
        }

        public View setData(GetGiftsStockBalance.VotesProduct data, String maxTextLen) {
            this.mData = data;
            this.mTitle.setText(data.product.title);
            this.mButton.setText(data.description);
            this.mButton.setMinimumWidth((int) (this.mButton.getPaint().measureText(maxTextLen) + this.mButton.getPaddingLeft() + this.mButton.getPaddingRight()));
            return this.mRoot;
        }
    }

    private static class HeaderHolder {
        private TextView mBalance;
        private TextView mRequired;
        private TextView mRequiredLabel;
        private View mRoot;

        private HeaderHolder() {
        }

        public HeaderHolder inflate(ViewGroup parent) {
            this.mRoot = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_votes_balance, parent, false);
            this.mBalance = (TextView) this.mRoot.findViewById(R.id.balance);
            this.mRequired = (TextView) this.mRoot.findViewById(R.id.required);
            this.mRequiredLabel = (TextView) this.mRoot.findViewById(R.id.votes_required_label);
            this.mRoot.setTag(this);
            return this;
        }

        public View setData(int balance, int requiredBalance) {
            this.mBalance.setText(this.mBalance.getResources().getQuantityString(R.plurals.balance_votes, balance, Integer.valueOf(balance)));
            if (requiredBalance > 0) {
                this.mRequired.setText(this.mRequired.getResources().getQuantityString(R.plurals.balance_votes, requiredBalance, Integer.valueOf(requiredBalance)));
                this.mRequired.setVisibility(0);
                this.mRequiredLabel.setVisibility(0);
            } else {
                this.mRequired.setVisibility(8);
                this.mRequiredLabel.setVisibility(8);
            }
            return this.mRoot;
        }
    }

    private static class Loader extends AsyncTask<Void, Void, GetGiftsStockBalance.Result> {
        private final WeakReference<VotesFragment> mFragment;

        private Loader(VotesFragment fragment) {
            this.mFragment = new WeakReference<>(fragment);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.vkontakte.android.background.AsyncTask
        public GetGiftsStockBalance.Result doInBackground(Void... args) throws Throwable {
            Object response = new GetGiftsStockBalance().execSyncWithResult();
            if (response instanceof APIRequest.ErrorResponse) {
                throw new ErrorResponseException((APIRequest.ErrorResponse) response);
            }
            GetGiftsStockBalance.Result result = (GetGiftsStockBalance.Result) response;
            VotesFragment fragment = this.mFragment.get();
            if (fragment != null) {
                Map<String, GetGiftsStockBalance.VotesProduct> products = new HashMap<>(result.products.size());
                for (GetGiftsStockBalance.VotesProduct product : result.products) {
                    products.put(product.merchant_product_id, product);
                }
                Bundle bundle = new Bundle();
                bundle.putStringArrayList("ITEM_ID_LIST", new ArrayList<>(products.keySet()));
                if (fragment.mService != null && fragment.mService.isBillingSupported(3, fragment.mPackage, VotesFragment.type) == 0) {
                    Bundle details = fragment.mService.getSkuDetails(3, fragment.mPackage, VotesFragment.type, bundle);
                    try {
                        int responseCode = details.getInt("RESPONSE_CODE");
                        if (responseCode == 0) {
                            ArrayList<String> responseList = details.getStringArrayList("DETAILS_LIST");
                            for (String thisResponse : responseList) {
                                JSONObject object = new JSONObject(thisResponse);
                                String sku = object.optString("productId");
                                if (sku != null) {
                                    products.get(sku).description = object.optString("price");
                                }
                            }
                        } else {
                            throw new PayNotAvailableException(responseCode);
                        }
                    } catch (Exception e) {
                        throw new PayNotAvailableException(e);
                    }
                } else {
                    throw new PayNotAvailableException();
                }
            }
            return result;
        }

        @Override // com.vkontakte.android.background.AsyncTask
        protected void onError(Throwable t) {
            VotesFragment fragment = this.mFragment.get();
            if (fragment != null && fragment.mActive) {
                if (t instanceof PayNotAvailableException) {
                    fragment.onGPSError((PayNotAvailableException) t);
                } else if (!(t instanceof ErrorResponseException)) {
                    fragment.onError(new APIRequest.ErrorResponse(0, ""));
                } else {
                    fragment.onError(((ErrorResponseException) t).mResponse);
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.vkontakte.android.background.AsyncTask
        public void onPostExecute(GetGiftsStockBalance.Result result) {
            VotesFragment fragment = this.mFragment.get();
            if (fragment != null && fragment.mActive) {
                fragment.mBalance = result.balance;
                fragment.onDataLoaded(result.products);
            }
        }
    }

    private static class PayNotAvailableException extends Exception {
        private Integer mErrorCode;

        public PayNotAvailableException(Throwable throwable) {
            super(throwable);
        }

        public PayNotAvailableException(int errorCode) {
            this.mErrorCode = Integer.valueOf(errorCode);
        }

        public PayNotAvailableException() {
        }

        public int getCode() {
            if (this.mErrorCode == null) {
                return -1;
            }
            return this.mErrorCode.intValue();
        }

        public boolean hasCode() {
            return this.mErrorCode != null;
        }
    }

    private static class ErrorResponseException extends Exception {
        private final APIRequest.ErrorResponse mResponse;

        private ErrorResponseException(APIRequest.ErrorResponse mResponse) {
            this.mResponse = mResponse;
        }
    }
}

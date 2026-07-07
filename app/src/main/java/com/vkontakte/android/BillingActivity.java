package com.vkontakte.android;

import android.app.PendingIntent;
import android.app.ProgressDialog;
import android.content.ComponentName;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentSender;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.text.TextUtils;
import android.widget.Toast;
import com.android.vending.billing.IInAppBillingService;
import com.facebook.internal.ServerProtocol;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.api.APIController;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.store.StoreBuyProduct;
import com.vkontakte.android.api.store.StoreGetInventory;
import com.vkontakte.android.api.store.StorePurchase;
import com.vkontakte.android.data.StickerPack;
import com.vkontakte.android.data.Stickers;
import com.vkontakte.android.fragments.VotesFragment;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class BillingActivity extends VKActivity {
    private static final int BUY_VOTES_RESULT = 2451;
    private IInAppBillingService service;
    private boolean needRestore = false;
    ServiceConnection serviceConn = new ServiceConnection() { // from class: com.vkontakte.android.BillingActivity.1
        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName name) {
            BillingActivity.this.service = null;
        }

        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName name, IBinder binder) {
            BillingActivity.this.service = IInAppBillingService.Stub.asInterface(binder);
            if (BillingActivity.this.getIntent().hasExtra("restore") || BillingActivity.this.needRestore) {
                BillingActivity.this.processRestore();
            } else {
                BillingActivity.this.processPurchase();
            }
        }
    };

    @Override // com.vkontakte.android.VKActivity, android.app.Activity
    public void onCreate(Bundle b) {
        super.onCreate(b);
        if (Stickers.isPlayStoreInstalled() || getIntent().getBooleanExtra("from_balance", false)) {
            new StoreGetInventory(getIntent().getIntExtra("product", 0)).setCallback(new SimpleCallback<List<StickerPack>>(this) { // from class: com.vkontakte.android.BillingActivity.2
                @Override // com.vkontakte.android.api.Callback
                public void success(List<StickerPack> result) {
                    boolean changedState = false;
                    for (StickerPack pck : result) {
                        int state = Stickers.getPackState(pck.id);
                        Log.i("vk", "local " + state + ", api " + pck.state);
                        if (state != 4 && state != pck.state) {
                            if (pck.state == 3) {
                                BillingActivity.this.getSharedPreferences("stickers", 0).edit().putBoolean("owned" + pck.id, true).putBoolean("confirmed" + pck.id, true).putString("content" + pck.id, pck.downloadLink).putString("base_url" + pck.id, pck.baseURL).putString("s_base_url" + pck.id, pck.stickersBaseURL).putString("ordering" + pck.id, TextUtils.join(",", pck.ids)).commit();
                                changedState = true;
                            } else {
                                pck.state = state;
                            }
                        } else {
                            pck.state = state;
                        }
                    }
                    if (changedState) {
                        Stickers.broadcastUpdate();
                    }
                    if (result.size() > 0) {
                        int state2 = result.get(0).state;
                        if (state2 != 0 && state2 != 7) {
                            BillingActivity.this.needRestore = true;
                        } else if (state2 != 0 && state2 != 6) {
                            BillingActivity.this.finish();
                            return;
                        }
                        if (BillingActivity.this.getIntent().getBooleanExtra("from_balance", false)) {
                            BillingActivity.this.processFromBalance();
                            return;
                        }
                        Intent intent = new Intent("com.android.vending.billing.InAppBillingService.BIND");
                        List<ResolveInfo> info = BillingActivity.this.getPackageManager().queryIntentServices(intent, 0);
                        if (info.size() > 0) {
                            intent.setComponent(new ComponentName(info.get(0).serviceInfo.packageName, info.get(0).serviceInfo.name));
                            BillingActivity.this.bindService(intent, BillingActivity.this.serviceConn, 1);
                            return;
                        }
                        return;
                    }
                    BillingActivity.this.finish();
                }

                @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
                public void fail(APIRequest.ErrorResponse error) {
                    super.fail(error);
                    BillingActivity.this.finish();
                }
            }).wrapProgress(this).exec(this);
            return;
        }
        Toast.makeText(this, R.string.sticker_pack_not_available, 0).show();
        setResult(0);
        finish();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void processPurchase() {
        try {
            Bundle buyIntentBundle = this.service.getBuyIntent(3, getPackageName(), getIntent().getStringExtra("store_id"), "inapp", Global.uid + ",1," + getIntent().getIntExtra("product", 0));
            int code = buyIntentBundle.getInt("RESPONSE_CODE");
            if (code == 7) {
                processRestore();
            } else {
                PendingIntent pendingIntent = (PendingIntent) buyIntentBundle.getParcelable("BUY_INTENT");
                IntentSender intentSender = pendingIntent.getIntentSender();
                Intent intent = new Intent();
                Integer num = 0;
                int iIntValue = num.intValue();
                Integer num2 = 0;
                int iIntValue2 = num2.intValue();
                Integer num3 = 0;
                startIntentSenderForResult(intentSender, 1001, intent, iIntValue, iIntValue2, num3.intValue());
            }
        } catch (Exception x) {
            Log.w("vk", x);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void processRestore() {
        final int restoreID = getIntent().getIntExtra("product", 0);
        final ProgressDialog progress = new ProgressDialog(this);
        progress.setMessage(getString(R.string.completing_purchase));
        progress.setCancelable(false);
        progress.show();
        APIController.runInBg(new Runnable() { // from class: com.vkontakte.android.BillingActivity.3
            @Override // java.lang.Runnable
            public void run() {
                try {
                    Bundle info = BillingActivity.this.service.getPurchases(3, BillingActivity.this.getPackageName(), "inapp", null);
                    final ArrayList<String> dataList = info.getStringArrayList("INAPP_PURCHASE_DATA_LIST");
                    Runnable r = new Runnable() { // from class: com.vkontakte.android.BillingActivity.3.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (dataList.size() == 0) {
                                Stickers.broadcastUpdate();
                                BillingActivity.this.setResult(-1);
                                BillingActivity.this.finish();
                                return;
                            }
                            try {
                                String d = (String) dataList.remove(0);
                                JSONObject o = new JSONObject(d);
                                String dp = o.getString("developerPayload");
                                String token = o.getString("purchaseToken");
                                String orderId = o.getString("orderId");
                                String[] t = dp.split(",");
                                int uid = Integer.parseInt(t[0]);
                                if (uid != Global.uid) {
                                    new Handler().post(this);
                                } else {
                                    int id = Integer.parseInt(t[2]);
                                    if (restoreID != 0 && id != restoreID) {
                                        new Handler().post(this);
                                    } else {
                                        String productId = o.getString("productId");
                                        SharedPreferences prefs = BillingActivity.this.getSharedPreferences("stickers", 0);
                                        prefs.edit().putBoolean("owned" + id, true).putString(ServerProtocol.DIALOG_RESPONSE_TYPE_TOKEN + id, token).putString("order" + id, orderId).commit();
                                        BillingActivity.this.pollForResult(id, orderId, productId, token, progress, false, this);
                                    }
                                }
                            } catch (Exception x) {
                                Log.w("vk", x);
                            }
                        }
                    };
                    r.run();
                } catch (Exception x) {
                    Log.w("vk", x);
                    BillingActivity.this.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.BillingActivity.3.2
                        @Override // java.lang.Runnable
                        public void run() {
                            Toast.makeText(BillingActivity.this, R.string.error, 0).show();
                            BillingActivity.this.setResult(0);
                            BillingActivity.this.finish();
                        }
                    });
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void processFromBalance() {
        new StoreBuyProduct(getIntent().getIntExtra("product", 0)).setCallback(new SimpleCallback<StickerPack>(this) { // from class: com.vkontakte.android.BillingActivity.4
            @Override // com.vkontakte.android.api.Callback
            public void success(StickerPack pack) {
                int id = pack.id;
                SharedPreferences prefs = BillingActivity.this.getSharedPreferences("stickers", 0);
                prefs.edit().remove(ServerProtocol.DIALOG_RESPONSE_TYPE_TOKEN + id).remove("order" + id).putString("content" + id, pack.baseURL + "content.zip").putString("ordering" + id, TextUtils.join(",", pack.ids)).putBoolean("confirmed" + id, true).putBoolean("owned" + id, true).commit();
                ArrayList<Integer> order = new ArrayList<>();
                order.addAll(Global.stringToIntArray(prefs.getString("order", "")));
                order.add(0, Integer.valueOf(id));
                prefs.edit().putString("order", TextUtils.join(",", order)).commit();
                Intent intent = new Intent();
                intent.putExtra("product", id);
                BillingActivity.this.setResult(-1, intent);
                BillingActivity.this.finish();
                BillingActivity.this.sendBroadcast(new Intent(Stickers.ACTION_STICKERS_RELOAD_STORE), "com.vkontakte.android.permission.ACCESS_DATA");
            }

            @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                if (error.code == 504) {
                    BillingActivity.this.onNotEnoughVotes();
                } else {
                    super.fail(error);
                    BillingActivity.this.finish();
                }
            }
        }).wrapProgress(this).exec(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onNotEnoughVotes() {
        new VKAlertDialog.Builder(this).setTitle(R.string.error).setMessage(R.string.gifts_error_balance).setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.BillingActivity.7
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                Bundle args = new Bundle();
                args.putInt(VotesFragment.Extra.RequiredBalance, BillingActivity.this.getIntent().getIntExtra("price_votes", -1));
                Intent intent = Navigate.intent("VotesFragment", args, BillingActivity.this);
                BillingActivity.this.startActivityForResult(intent, BillingActivity.BUY_VOTES_RESULT);
            }
        }).setNegativeButton(R.string.no, new DialogInterface.OnClickListener() { // from class: com.vkontakte.android.BillingActivity.6
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                BillingActivity.this.finish();
            }
        }).setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: com.vkontakte.android.BillingActivity.5
            @Override // android.content.DialogInterface.OnCancelListener
            public void onCancel(DialogInterface dialog) {
                BillingActivity.this.finish();
            }
        }).show();
    }

    @Override // android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        if (this.service != null) {
            unbindService(this.serviceConn);
        }
    }

    private void confirmAndConsume(int id, String orderId, String productId, String token) {
        SharedPreferences prefs = getSharedPreferences("stickers", 0);
        prefs.edit().putBoolean("owned" + id, true).putString(ServerProtocol.DIALOG_RESPONSE_TYPE_TOKEN + id, token).putString("order" + id, orderId).commit();
        ProgressDialog progress = new ProgressDialog(this);
        progress.setMessage(getString(R.string.completing_purchase));
        progress.setCancelable(false);
        progress.show();
        pollForResult(id, orderId, productId, token, progress, true, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void pollForResult(final int id, final String orderId, final String productId, final String token, final ProgressDialog progress, final boolean finish, final Runnable onDone) {
        final SharedPreferences prefs = getSharedPreferences("stickers", 0);
        final int[] count = {0};
        new StorePurchase(id, productId, orderId, token, "stickers").setCallback(new SimpleCallback<StorePurchase.Result>(this) { // from class: com.vkontakte.android.BillingActivity.8
            @Override // com.vkontakte.android.api.Callback
            public void success(final StorePurchase.Result r) {
                int[] iArr = count;
                iArr[0] = iArr[0] + 1;
                if (r.state == 0) {
                    if (count[0] >= 30) {
                        if (finish) {
                            Intent intent = new Intent();
                            intent.putExtra("product", id);
                            intent.putExtra("incomplete", true);
                            intent.putExtra(LongPollService.EXTRA_MESSAGE, r.msg);
                            BillingActivity.this.setResult(-1, intent);
                            BillingActivity.this.finish();
                        }
                        if (onDone != null) {
                            onDone.run();
                            return;
                        }
                        return;
                    }
                    new Handler().postDelayed(new Runnable() { // from class: com.vkontakte.android.BillingActivity.8.1
                        @Override // java.lang.Runnable
                        public void run() {
                            BillingActivity.this.pollForResult(id, orderId, productId, token, progress, finish, onDone);
                        }
                    }, 1000L);
                    return;
                }
                if (r.state < 0 || r.state != 1) {
                    APIController.runInBg(new Runnable() { // from class: com.vkontakte.android.BillingActivity.8.2
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                BillingActivity.this.service.consumePurchase(3, BillingActivity.this.getPackageName(), token);
                            } catch (Exception e) {
                            }
                            prefs.edit().remove("owned" + id).commit();
                            if (r.fatal) {
                                prefs.edit().remove(ServerProtocol.DIALOG_RESPONSE_TYPE_TOKEN + id).remove("order" + id).commit();
                            }
                            if (finish) {
                                Intent intent2 = new Intent();
                                intent2.putExtra("fatal", r.fatal);
                                intent2.putExtra(LongPollService.EXTRA_MESSAGE, r.msg);
                                BillingActivity.this.setResult(-1, intent2);
                                BillingActivity.this.finish();
                            }
                            if (onDone != null) {
                                BillingActivity.this.runOnUiThread(onDone);
                            }
                        }
                    });
                } else {
                    prefs.edit().putBoolean("confirmed" + id, true).commit();
                    APIController.runInBg(new Runnable() { // from class: com.vkontakte.android.BillingActivity.8.3
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                int result = BillingActivity.this.service.consumePurchase(3, BillingActivity.this.getPackageName(), token);
                                if (result == 0) {
                                    prefs.edit().remove(ServerProtocol.DIALOG_RESPONSE_TYPE_TOKEN + id).remove("order" + id).putString("content" + id, r.pack.baseURL + "content.zip").putString("ordering" + id, TextUtils.join(",", r.pack.ids)).commit();
                                    ArrayList<Integer> order = new ArrayList<>();
                                    order.addAll(Global.stringToIntArray(prefs.getString("order", "")));
                                    order.add(0, Integer.valueOf(id));
                                    prefs.edit().putString("order", TextUtils.join(",", order)).commit();
                                    if (finish) {
                                        Intent intent2 = new Intent();
                                        intent2.putExtra("product", id);
                                        intent2.putExtra(LongPollService.EXTRA_MESSAGE, r.msg);
                                        BillingActivity.this.setResult(-1, intent2);
                                        BillingActivity.this.finish();
                                    }
                                } else {
                                    prefs.edit().putBoolean("incomplete" + id, true).commit();
                                    if (finish) {
                                        Intent intent3 = new Intent();
                                        intent3.putExtra("product", id);
                                        intent3.putExtra("incomplete", true);
                                        intent3.putExtra(LongPollService.EXTRA_MESSAGE, r.msg);
                                        BillingActivity.this.setResult(-1, intent3);
                                        BillingActivity.this.finish();
                                    }
                                }
                            } catch (Exception x) {
                                Log.w("vk", x);
                                prefs.edit().putBoolean("incomplete" + id, true).commit();
                                if (finish) {
                                    Intent intent4 = new Intent();
                                    intent4.putExtra("product", id);
                                    intent4.putExtra("incomplete", true);
                                    intent4.putExtra(LongPollService.EXTRA_MESSAGE, r.msg);
                                    BillingActivity.this.setResult(-1, intent4);
                                    BillingActivity.this.finish();
                                }
                            }
                            if (onDone != null) {
                                onDone.run();
                            }
                        }
                    });
                }
            }

            @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse err) {
                super.fail(err);
                prefs.edit().putBoolean("incomplete" + id, true).commit();
                if (finish) {
                    Intent intent = new Intent();
                    intent.putExtra("product", id);
                    intent.putExtra("incomplete", true);
                    BillingActivity.this.setResult(-1, intent);
                    BillingActivity.this.finish();
                }
                if (onDone != null) {
                    onDone.run();
                }
            }
        }).exec(this);
    }

    @Override // android.app.Activity
    public void onActivityResult(int reqCode, int resCode, Intent data) {
        if (reqCode == 1001) {
            int responseCode = data.getIntExtra("RESPONSE_CODE", 0);
            String purchaseData = data.getStringExtra("INAPP_PURCHASE_DATA");
            data.getStringExtra("INAPP_DATA_SIGNATURE");
            if (responseCode == 6) {
                Toast.makeText(this, R.string.error, 0).show();
            }
            if (resCode == -1 && responseCode == 0) {
                try {
                    JSONObject jo = new JSONObject(purchaseData);
                    String orderId = jo.getString("orderId");
                    String productId = jo.getString("productId");
                    String token = jo.getString("purchaseToken");
                    confirmAndConsume(getIntent().getIntExtra("product", 0), orderId, productId, token);
                } catch (Exception e) {
                    Log.w("vk", e);
                }
            } else {
                finish();
            }
        }
        if (reqCode == BUY_VOTES_RESULT && resCode == -1) {
            processFromBalance();
        }
    }
}

package com.vkontakte.android.data;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.app.Activity;
import android.content.ComponentName;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.ResolveInfo;
import android.graphics.Point;
import android.os.Bundle;
import android.os.IBinder;
import android.text.TextUtils;
import android.widget.Toast;
import com.android.vending.billing.IInAppBillingService;
import com.facebook.internal.ServerProtocol;
import com.google.android.gms.analytics.ecommerce.ProductAction;
import com.google.android.gms.auth.GoogleAuthUtil;
import com.google.android.gms.common.GooglePlayServicesUtil;
import com.google.android.gms.plus.PlusShare;
import com.vkontakte.android.Global;
import com.vkontakte.android.Log;
import com.vkontakte.android.R;
import com.vkontakte.android.StickerAttachment;
import com.vkontakte.android.StickerDownloaderService;
import com.vkontakte.android.VKAlertDialog;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIController;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.SimpleCallback;
import com.vkontakte.android.api.messages.MessagesGetRecentStickers;
import com.vkontakte.android.api.store.StoreGetInventory;
import com.vkontakte.android.api.store.StoreGetPurchases;
import com.vkontakte.android.api.store.StorePurchase;
import com.vkontakte.android.fragments.StickersDetailsFragment;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class Stickers {
    public static final String ACTION_STICKERS_DOWNLOAD_PROGRESS = "com.vkontakte.android.STICKERS_DOWNLOAD_PROGRESS";
    public static final String ACTION_STICKERS_RELOAD_STORE = "com.vkontakte.android.STICKERS_RELOAD_STORE";
    public static final String ACTION_STICKERS_UPDATED = "com.vkontakte.android.STICKERS_UPDATED";
    private static HashMap<Integer, StickerPack> storePacks = new HashMap<>();

    public interface GetPricesCallback {
        void onError(int i, String str);

        void onSuccess(HashMap<String, String> map);
    }

    public static int getPackState(int id) {
        SharedPreferences prefs = VKApplication.context.getSharedPreferences("stickers", 0);
        if (!prefs.getBoolean("owned" + id, false)) {
            return 0;
        }
        if (prefs.getBoolean("confirmed" + id, false)) {
            if (prefs.contains(ServerProtocol.DIALOG_RESPONSE_TYPE_TOKEN + id)) {
                return 2;
            }
            if (!Arrays.asList(prefs.getString("order", "").split(",")).contains(id + "")) {
                return 5;
            }
            File dir = new File(VKApplication.context.getFilesDir(), "stickers/" + id + "/");
            if (dir.exists()) {
                return 4;
            }
            return 3;
        }
        return 1;
    }

    public static void updateInfo(final Runnable runAfter) {
        new StoreGetPurchases().setCallback(new SimpleCallback<List<StickerPack>>() { // from class: com.vkontakte.android.data.Stickers.1
            @Override // com.vkontakte.android.api.Callback
            public void success(List<StickerPack> packs) {
                Stickers.doUpdateInfo(packs);
                if (runAfter != null) {
                    runAfter.run();
                }
            }

            @Override // com.vkontakte.android.api.SimpleCallback, com.vkontakte.android.api.Callback
            public void fail(APIRequest.ErrorResponse error) {
                super.fail(error);
                if (runAfter != null) {
                    runAfter.run();
                }
            }
        }).setBackground(true).exec();
        new MessagesGetRecentStickers().setCallback(new SimpleCallback<List<Integer>>() { // from class: com.vkontakte.android.data.Stickers.2
            @Override // com.vkontakte.android.api.Callback
            public void success(List<Integer> stickers) {
                VKApplication.context.getSharedPreferences("emoji", 0).edit().putString("recent_stickers", TextUtils.join(",", stickers)).commit();
            }
        }).setBackground(true).exec();
    }

    public static void doUpdateInfo(List<StickerPack> packs) {
        ArrayList<Integer> builtIn = new ArrayList<>();
        try {
            String[] assets = VKApplication.context.getAssets().list("stickers");
            for (String file : assets) {
                try {
                    builtIn.add(Integer.valueOf(Integer.parseInt(file.split("\\.")[0])));
                } catch (NumberFormatException e) {
                }
            }
        } catch (Exception x) {
            Log.w("vk", x);
        }
        SharedPreferences prefs = VKApplication.context.getSharedPreferences("stickers", 0);
        Map<String, ?> all = prefs.getAll();
        ArrayList<Integer> currentIds = new ArrayList<>();
        Set<String> keys = all.keySet();
        for (String key : keys) {
            if (key.startsWith("owned")) {
                try {
                    currentIds.add(Integer.valueOf(Integer.parseInt(key.replace("owned", ""))));
                } catch (Exception x2) {
                    Log.w("vk", x2);
                }
            }
        }
        ArrayList<Integer> promotedIds = new ArrayList<>();
        ArrayList<Integer> order = new ArrayList<>();
        for (StickerPack pack : packs) {
            if (pack.state != 6) {
                prefs.edit().putBoolean("owned" + pack.id, true).putBoolean("confirmed" + pack.id, true).putString("content" + pack.id, pack.downloadLink).putString("base_url" + pack.id, pack.baseURL).putString("s_base_url" + pack.id, pack.stickersBaseURL).putString("ordering" + pack.id, TextUtils.join(",", pack.ids)).commit();
                currentIds.remove(Integer.valueOf(pack.id));
                if (pack.state != 5) {
                    order.add(Integer.valueOf(pack.id));
                }
                if (pack.state == 4) {
                    File dir = new File(VKApplication.context.getFilesDir(), "stickers/" + pack.id);
                    Iterator<Integer> it2 = pack.ids.iterator();
                    while (it2.hasNext()) {
                        int id = it2.next().intValue();
                        if (!new File(dir, id + "_64b.png").exists()) {
                            Log.d("vk", "image for sticker " + id + " is missing!");
                            int[] sizes = {64, 128, 256};
                            for (int size : sizes) {
                                Intent intent = new Intent(VKApplication.context, (Class<?>) StickerDownloaderService.class);
                                intent.putExtra("url", pack.stickersBaseURL + id + "/" + size + "b.png");
                                intent.putExtra("dest_path", new File(VKApplication.context.getFilesDir(), "stickers/" + pack.id + "/" + id + "_" + size + "b.png").getAbsolutePath());
                                VKApplication.context.startService(intent);
                            }
                        }
                    }
                }
                if (pack.state == 3 && builtIn.contains(Integer.valueOf(pack.id))) {
                    Intent intent2 = new Intent(VKApplication.context, (Class<?>) StickerDownloaderService.class);
                    intent2.putExtra("id", pack.id);
                    intent2.putExtra("url", VKApplication.context.getSharedPreferences("stickers", 0).getString("content" + pack.id, ""));
                    intent2.putExtra("title", pack.title);
                    intent2.putExtra("silent", true);
                    VKApplication.context.startService(intent2);
                }
            } else {
                promotedIds.add(Integer.valueOf(pack.id));
            }
        }
        prefs.edit().putString("promoted", TextUtils.join(",", promotedIds)).putString("order", TextUtils.join(",", order)).commit();
        if (currentIds.size() > 0) {
            Iterator<Integer> it3 = currentIds.iterator();
            while (it3.hasNext()) {
                int id2 = it3.next().intValue();
                prefs.edit().remove("owned" + id2).remove("confirmed" + id2).remove("content" + id2).remove(ServerProtocol.DIALOG_RESPONSE_TYPE_TOKEN + id2).commit();
            }
        }
        broadcastUpdate();
    }

    public static int getNumNewStockItems() {
        SharedPreferences prefs = VKApplication.context.getSharedPreferences("stickers", 0);
        return prefs.getInt("num_new", 0);
    }

    public static void activateFreePack(final int id, final Activity act, final Runnable onSuccess) {
        new StorePurchase(id, null, null, null, "stickers").setCallback(new SimpleCallback<StorePurchase.Result>(act) { // from class: com.vkontakte.android.data.Stickers.3
            @Override // com.vkontakte.android.api.Callback
            public void success(StorePurchase.Result r) {
                if (r.msg != null) {
                    new VKAlertDialog.Builder(act).setTitle(R.string.error).setMessage(r.msg).setPositiveButton(R.string.ok, (DialogInterface.OnClickListener) null).show();
                }
                if (r.state == 1) {
                    SharedPreferences prefs = VKApplication.context.getSharedPreferences("stickers", 0);
                    prefs.edit().putBoolean("owned" + id, true).putBoolean("confirmed" + id, true).putString("content" + id, r.pack.baseURL + "content.zip").putString("ordering" + id, TextUtils.join(",", r.pack.ids)).commit();
                    ArrayList<String> order = new ArrayList<>();
                    order.addAll(Arrays.asList(prefs.getString("order", "").split(",")));
                    order.add(0, id + "");
                    prefs.edit().putString("order", TextUtils.join(",", order)).commit();
                    Stickers.broadcastUpdate();
                    if (onSuccess != null) {
                        onSuccess.run();
                    }
                }
            }
        }).wrapProgress(act).exec(act);
    }

    public static List<Integer> getActivePacks() {
        SharedPreferences prefs = VKApplication.context.getSharedPreferences("stickers", 0);
        List<Integer> ls = Global.stringToIntArray(prefs.getString("order", ""));
        ArrayList<Integer> result = new ArrayList<>();
        Iterator<Integer> it2 = ls.iterator();
        while (it2.hasNext()) {
            int id = it2.next().intValue();
            int state = getPackState(id);
            if (state == 4 || state == 3) {
                if (!result.contains(Integer.valueOf(id))) {
                    result.add(Integer.valueOf(id));
                }
            }
        }
        return result;
    }

    public static List<Integer> getPromotedPacks() {
        SharedPreferences prefs = VKApplication.context.getSharedPreferences("stickers", 0);
        List<Integer> ls = Global.stringToIntArray(prefs.getString("promoted", ""));
        ArrayList<Integer> result = new ArrayList<>();
        Iterator<Integer> it2 = ls.iterator();
        while (it2.hasNext()) {
            int id = it2.next().intValue();
            if (getPackState(id) == 0) {
                result.add(Integer.valueOf(id));
            }
        }
        return result;
    }

    public static List<StickerAttachment> getByIds(List<Integer> ids) {
        ArrayList arrayList = new ArrayList();
        ArrayList<Integer> needPacks = new ArrayList<>();
        ArrayList<Integer> remainingIds = new ArrayList<>();
        remainingIds.addAll(ids);
        List<Integer> allPacks = getActivePacks();
        SharedPreferences prefs = VKApplication.context.getSharedPreferences("stickers", 0);
        Iterator<Integer> it2 = allPacks.iterator();
        while (it2.hasNext()) {
            int pack = it2.next().intValue();
            List<Integer> stickers = Global.stringToIntArray(prefs.getString("ordering" + pack, ""));
            if (remainingIds.removeAll(stickers)) {
                needPacks.add(Integer.valueOf(pack));
            }
        }
        HashMap<Integer, StickerAttachment> atts = new HashMap<>();
        Iterator<Integer> it3 = needPacks.iterator();
        while (it3.hasNext()) {
            List<StickerAttachment> packData = getStickers(it3.next().intValue());
            for (StickerAttachment a : packData) {
                atts.put(Integer.valueOf(a.id), a);
            }
        }
        Iterator<Integer> it4 = ids.iterator();
        while (it4.hasNext()) {
            int id = it4.next().intValue();
            if (atts.containsKey(Integer.valueOf(id))) {
                arrayList.add(atts.get(Integer.valueOf(id)));
            }
        }
        Log.d("vk", "Stickers.getById: needed " + ids + ", returning " + arrayList + ", remaining " + remainingIds);
        Log.d("vk", "Requested: " + ids.size() + ", returned: " + arrayList.size());
        return arrayList;
    }

    public static List<StickerAttachment> getStickers(int pack) {
        SharedPreferences prefs = VKApplication.context.getSharedPreferences("stickers", 0);
        ArrayList<StickerAttachment> res = new ArrayList<>();
        File dir = new File(VKApplication.context.getFilesDir(), "stickers/" + pack);
        if (dir.exists()) {
            int[] sizes = {64, 128, 256};
            List<Integer> ids = Global.stringToIntArray(prefs.getString("ordering" + pack, ""));
            try {
                File isizes = new File(dir, "sizes");
                DataInputStream in = new DataInputStream(new FileInputStream(isizes));
                HashMap<Integer, Point> fsizes = new HashMap<>();
                int version = in.readInt();
                if (version != 1) {
                    in.close();
                    StickerDownloaderService.generateSizesFile(dir);
                    return getStickers(pack);
                }
                int count = in.readInt();
                for (int i = 0; i < count; i++) {
                    int id = in.readInt();
                    Point pt = new Point();
                    pt.x = in.readInt();
                    pt.y = in.readInt();
                    fsizes.put(Integer.valueOf(id), pt);
                }
                in.close();
                Iterator<Integer> it2 = ids.iterator();
                while (it2.hasNext()) {
                    int id2 = it2.next().intValue();
                    StickerAttachment att = new StickerAttachment();
                    att.id = id2;
                    att.images = new String[3];
                    for (int i2 = 0; i2 < 3; i2++) {
                        att.images[i2] = "A|file://" + new File(dir, id2 + "_" + sizes[i2] + "b.png").getAbsolutePath() + "|" + prefs.getString("s_base_url" + pack, "") + id2 + "/" + sizes[i2] + "b.png";
                    }
                    Point p = fsizes.get(Integer.valueOf(id2));
                    if (p != null) {
                        att.width = p.x;
                        att.height = p.y;
                    } else {
                        att.height = 256;
                        att.width = 256;
                        Log.w("vk", "Size for sticker " + id2 + " is unknown!");
                    }
                    att.packID = pack;
                    res.add(att);
                }
                return res;
            } catch (Exception e) {
                return res;
            }
        }
        return res;
    }

    public static String getPackBackgroundImage(int pack) {
        return "file://" + new File(VKApplication.context.getFilesDir(), "stickers/" + pack + "/background.png").getAbsolutePath();
    }

    public static void deleteDownloadedPack(int id) {
        try {
            File dir = new File(VKApplication.context.getFilesDir(), "stickers/" + id);
            if (dir.exists()) {
                File[] content = dir.listFiles();
                for (File f : content) {
                    if (!f.getName().equals(".") && !f.getName().equals("..")) {
                        f.delete();
                    }
                }
                dir.delete();
            }
        } catch (Exception e) {
        }
    }

    public static void getPrices(final Activity act, final List<String> ids, final GetPricesCallback callback) {
        class StickersServiceConnection implements ServiceConnection {
            @Override
            public void onServiceDisconnected(ComponentName name) {
            }

            @Override
            public void onServiceConnected(ComponentName name, IBinder binder) {
                final IInAppBillingService service = IInAppBillingService.Stub.asInterface(binder);
                APIController.runInBg(new Runnable() { // from class: com.vkontakte.android.data.Stickers.4.1
                    @Override // java.lang.Runnable
                    public void run() {
                        Bundle details;
                        int response;
                        Bundle bundle = new Bundle();
                        ArrayList<String> skuList = new ArrayList<>();
                        skuList.addAll(ids);
                        Log.d("vk", "Getting prices for " + skuList);
                        bundle.putStringArrayList("ITEM_ID_LIST", skuList);
                        try {
                            details = service.getSkuDetails(3, act.getPackageName(), "inapp", bundle);
                            response = details.getInt("RESPONSE_CODE");
                        } catch (Exception x) {
                            Log.w("vk", x);
                            callback.onError(-1, x.getMessage());
                            return;
                        }
                        if (response == 0) {
                            HashMap<String, String> prices = new HashMap<>();
                            ArrayList<String> responseList = details.getStringArrayList("DETAILS_LIST");
                            if (responseList != null) {
                                try {
                                    for (String thisResponse : responseList) {
                                        JSONObject object = new JSONObject(thisResponse);
                                        String sku = object.getString("productId");
                                        String price = object.getString("price");
                                        prices.put(sku, price);
                                    }
                                } catch (org.json.JSONException e) {
                                }
                            }
                            callback.onSuccess(prices);
                            try {
                                act.unbindService(StickersServiceConnection.this);
                                return;
                            } catch (Exception e) {
                                return;
                            }
                        }
                        throw new RuntimeException("error getting prices");
                    }
                });
            }
        }

        StickersServiceConnection serviceConn = new StickersServiceConnection();
        boolean result = false;
        Intent intent = new Intent("com.android.vending.billing.InAppBillingService.BIND");
        List<ResolveInfo> info = act.getPackageManager().queryIntentServices(intent, 0);
        if (info.size() > 0) {
            intent.setComponent(new ComponentName(info.get(0).serviceInfo.packageName, info.get(0).serviceInfo.name));
            result = act.bindService(intent, serviceConn, 1);
        }
        if (!result) {
            callback.onError(-2, "Google Play not available");
        }
    }

    public static boolean isPlayStoreInstalled() {
        if (!Global.isAppInstalled(VKApplication.context, GooglePlayServicesUtil.GOOGLE_PLAY_STORE_PACKAGE)) {
            return false;
        }
        Intent intent = new Intent("com.android.vending.billing.InAppBillingService.BIND");
        return VKApplication.context.getPackageManager().resolveService(intent, 0) != null;
    }

    public static boolean hasGoogleAccount() {
        AccountManager am = AccountManager.get(VKApplication.context);
        Account[] accounts = am.getAccountsByType(GoogleAuthUtil.GOOGLE_ACCOUNT_TYPE);
        return accounts.length > 0;
    }

    public static String getBaseURL(int pack) {
        return VKApplication.context.getSharedPreferences("stickers", 0).getString("base_url" + pack, "http://openvk.xyz/images/store/stickers/" + pack);
    }

    public static String[] getTabIcon(int pack) {
        int res = 34;
        if (Global.displayDensity > 1.0f) {
            res = 51;
        }
        if (Global.displayDensity > 1.5f) {
            res = 68;
        }
        if (Global.displayDensity > 2.0f) {
            res = 102;
        }
        if (getPackState(pack) == 4) {
            return new String[]{"file://" + new File(VKApplication.context.getFilesDir(), "stickers/" + pack + "/thumb_" + res + ".png").getAbsolutePath(), "file://" + new File(VKApplication.context.getFilesDir(), "stickers/" + pack + "/thumb_" + res + "b.png").getAbsolutePath()};
        }
        return new String[]{getBaseURL(pack) + "/thumb_" + res + ".png", getBaseURL(pack) + "/thumb_" + res + "b.png"};
    }

    public static void broadcastUpdate() {
        VKApplication.context.sendBroadcast(new Intent(ACTION_STICKERS_UPDATED), "com.vkontakte.android.permission.ACCESS_DATA");
    }

    public static void showPackDetails(final StickerPack stickerPack, final Activity activity) {
        boolean z = true;
        if (!stickerPack.payFromBalance) {
            getPrices(activity, new ArrayList<String>(z ? 1 : 0) { // from class: com.vkontakte.android.data.Stickers.5
                {
                    add(stickerPack.storeID);
                }
            }, new GetPricesCallback() { // from class: com.vkontakte.android.data.Stickers.6
                @Override // com.vkontakte.android.data.Stickers.GetPricesCallback
                public void onSuccess(HashMap<String, String> prices) {
                    if (prices.containsKey(stickerPack.storeID)) {
                        stickerPack.price = prices.get(stickerPack.storeID);
                        Stickers.openPackDetails(stickerPack, activity, false);
                        Stickers.storePacks.put(Integer.valueOf(stickerPack.id), stickerPack);
                        return;
                    }
                    Stickers.openPackDetails(stickerPack, activity, true);
                }

                @Override // com.vkontakte.android.data.Stickers.GetPricesCallback
                public void onError(int code, String msg) {
                    Stickers.openPackDetails(stickerPack, activity, true);
                    if (code == -2) {
                        Stickers.storePacks.put(Integer.valueOf(stickerPack.id), stickerPack);
                    }
                }
            });
        } else {
            openPackDetails(stickerPack, activity, stickerPack.storeID != null && stickerPack.price == null);
        }
    }

    public static void showPackDetails(final int id, final Activity act) {
        if (storePacks.containsKey(Integer.valueOf(id))) {
            StickerPack pack = storePacks.get(Integer.valueOf(id));
            pack.state = getPackState(id);
            openPackDetails(pack, act, pack.storeID != null && pack.price == null);
            return;
        }
        new StoreGetInventory(id).setCallback(new SimpleCallback<List<StickerPack>>(act) { // from class: com.vkontakte.android.data.Stickers.7
            @Override // com.vkontakte.android.api.Callback
            public void success(List<StickerPack> packs) {
                if (packs.size() < 1) {
                    Toast.makeText(act, R.string.sticker_pack_not_available, 0).show();
                    return;
                }
                final StickerPack pack2 = packs.get(0);
                if (pack2.storeID == null || pack2.state == 3 || pack2.state == 5 || pack2.state == 1 || pack2.state == 4) {
                    Stickers.openPackDetails(pack2, act, false);
                    Stickers.storePacks.put(Integer.valueOf(id), pack2);
                } else {
                    Stickers.getPrices(act, Arrays.asList(pack2.storeID), new GetPricesCallback() { // from class: com.vkontakte.android.data.Stickers.7.1
                        @Override // com.vkontakte.android.data.Stickers.GetPricesCallback
                        public void onSuccess(HashMap<String, String> prices) {
                            if (prices.containsKey(pack2.storeID)) {
                                pack2.price = prices.get(pack2.storeID);
                                Stickers.openPackDetails(pack2, act, false);
                                Stickers.storePacks.put(Integer.valueOf(id), pack2);
                                return;
                            }
                            Stickers.openPackDetails(pack2, act, true);
                        }

                        @Override // com.vkontakte.android.data.Stickers.GetPricesCallback
                        public void onError(int code, String msg) {
                            Stickers.openPackDetails(pack2, act, true);
                            if (code == -2) {
                                Stickers.storePacks.put(Integer.valueOf(id), pack2);
                            }
                        }
                    });
                }
            }
        }).wrapProgress(act).exec(act);
    }

    public static void openPackDetails(final StickerPack pck, final Activity act, final boolean na) {
        act.runOnUiThread(new Runnable() { // from class: com.vkontakte.android.data.Stickers.8
            @Override // java.lang.Runnable
            public void run() {
                StickersDetailsFragment fragment = new StickersDetailsFragment();
                Bundle args = new Bundle();
                args.putInt("id", pck.id);
                args.putString("title", pck.title);
                args.putString(PlusShare.KEY_CONTENT_DEEP_LINK_METADATA_DESCRIPTION, pck.description);
                args.putInt("count", pck.count);
                args.putString("price", pck.price);
                args.putString("storeID", pck.storeID);
                args.putString("background_src", pck.background);
                args.putString("author", pck.author);
                args.putStringArrayList("slides", pck.previews);
                if (na) {
                    args.putBoolean("unavailable", true);
                }
                if (pck.payFromBalance) {
                    args.putBoolean("from_balance", true);
                    args.putInt("price_votes", pck.priceVotes);
                }
                fragment.setArguments(args);
                fragment.show(act.getFragmentManager(), ProductAction.ACTION_DETAIL);
            }
        });
    }

    public static void addToCache(StickerPack pack) {
        storePacks.put(Integer.valueOf(pack.id), pack);
    }
}

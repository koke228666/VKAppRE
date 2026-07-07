package com.vkontakte.android.api.account;

import android.os.Bundle;
import com.facebook.AppEventsConstants;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.APIRequest;

/* JADX INFO: loaded from: classes.dex */
public class AccountSaveProfileInfo extends APIRequest<AccountSaveProfileInfo.Result> {
    public AccountSaveProfileInfo(Bundle info) {
        super("execute.saveProfileInfo");
        if (info.containsKey("first_name")) {
            param("first_name", info.getString("first_name"));
            param("last_name", info.getString("last_name"));
        }
        if (info.containsKey("gender")) {
            param("sex", info.getInt("gender"));
        }
        if (info.containsKey("relation")) {
            param("relation", info.getInt("relation") + "");
        }
        if (info.containsKey("relation_partner")) {
            UserProfile p = (UserProfile) info.getParcelable("relation_partner");
            param("relation_partner_id", p != null ? p.uid + "" : AppEventsConstants.EVENT_PARAM_VALUE_NO);
        }
        if (info.containsKey("bday")) {
            param("bdate", info.getInt("bday") + "." + info.getInt("bmonth") + "." + info.getInt("byear"));
        }
        if (info.containsKey("bdate_vis")) {
            param("bdate_visibility", info.getInt("bdate_vis") + "");
        }
        if (info.containsKey("country_id")) {
            param("country_id", info.getInt("country_id") + "");
        }
        if (info.containsKey("city_id")) {
            param("city_id", info.getInt("city_id") + "");
        }
    }

    public AccountSaveProfileInfo(int cancelNameReq) {
        super("account.saveProfileInfo");
        param("cancel_request_id", cancelNameReq);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    /* JADX WARN: Removed duplicated region for block: B:21:0x0075 A[Catch: Exception -> 0x003f, TRY_LEAVE, TryCatch #0 {Exception -> 0x003f, blocks: (B:3:0x0001, B:5:0x000f, B:7:0x0023, B:9:0x002d, B:11:0x0035, B:15:0x0047, B:17:0x004f, B:18:0x005e, B:20:0x0066, B:21:0x0075), top: B:24:0x0001 }] */
    @Override // com.vkontakte.android.api.APIRequest
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public com.vkontakte.android.api.account.AccountSaveProfileInfo.Result parse(org.json.JSONObject r11) {
        /*
            r10 = this;
            r5 = 0
            java.lang.String r4 = "response"
            org.json.JSONObject r1 = r11.getJSONObject(r4)     // Catch: java.lang.Exception -> L3f
            java.lang.String r4 = "name_request"
            boolean r4 = r1.has(r4)     // Catch: java.lang.Exception -> L3f
            if (r4 == 0) goto L75
            java.lang.String r4 = "name_request"
            org.json.JSONObject r0 = r1.getJSONObject(r4)     // Catch: java.lang.Exception -> L3f
            java.lang.String r4 = "status"
            java.lang.String r2 = r0.getString(r4)     // Catch: java.lang.Exception -> L3f
            java.lang.String r4 = "processing"
            boolean r4 = r4.equals(r2)     // Catch: java.lang.Exception -> L3f
            if (r4 == 0) goto L2d
            com.vkontakte.android.api.account.AccountSaveProfileInfo$Result r4 = new com.vkontakte.android.api.account.AccountSaveProfileInfo$Result     // Catch: java.lang.Exception -> L3f
            r6 = 1
            r7 = 0
            r8 = 0
            r9 = 0
            r4.<init>(r6, r7, r8, r9)     // Catch: java.lang.Exception -> L3f
        L2c:
            return r4
        L2d:
            java.lang.String r4 = "declined"
            boolean r4 = r4.equals(r2)     // Catch: java.lang.Exception -> L3f
            if (r4 == 0) goto L47
            com.vkontakte.android.api.account.AccountSaveProfileInfo$Result r4 = new com.vkontakte.android.api.account.AccountSaveProfileInfo$Result     // Catch: java.lang.Exception -> L3f
            r6 = 2
            r7 = 0
            r8 = 0
            r9 = 0
            r4.<init>(r6, r7, r8, r9)     // Catch: java.lang.Exception -> L3f
            goto L2c
        L3f:
            r3 = move-exception
            java.lang.String r4 = "vk"
            com.vkontakte.android.Log.w(r4, r3)
            r4 = r5
            goto L2c
        L47:
            java.lang.String r4 = "was_accepted"
            boolean r4 = r4.equals(r2)     // Catch: java.lang.Exception -> L3f
            if (r4 == 0) goto L5e
            com.vkontakte.android.api.account.AccountSaveProfileInfo$Result r4 = new com.vkontakte.android.api.account.AccountSaveProfileInfo$Result     // Catch: java.lang.Exception -> L3f
            r6 = 3
            java.lang.String r7 = "repeat_date"
            int r7 = r0.getInt(r7)     // Catch: java.lang.Exception -> L3f
            r8 = 0
            r9 = 0
            r4.<init>(r6, r7, r8, r9)     // Catch: java.lang.Exception -> L3f
            goto L2c
        L5e:
            java.lang.String r4 = "was_declined"
            boolean r4 = r4.equals(r2)     // Catch: java.lang.Exception -> L3f
            if (r4 == 0) goto L75
            com.vkontakte.android.api.account.AccountSaveProfileInfo$Result r4 = new com.vkontakte.android.api.account.AccountSaveProfileInfo$Result     // Catch: java.lang.Exception -> L3f
            r6 = 4
            java.lang.String r7 = "repeat_date"
            int r7 = r0.getInt(r7)     // Catch: java.lang.Exception -> L3f
            r8 = 0
            r9 = 0
            r4.<init>(r6, r7, r8, r9)     // Catch: java.lang.Exception -> L3f
            goto L2c
        L75:
            com.vkontakte.android.api.account.AccountSaveProfileInfo$Result r4 = new com.vkontakte.android.api.account.AccountSaveProfileInfo$Result     // Catch: java.lang.Exception -> L3f
            r6 = 0
            r7 = 0
            java.lang.String r8 = "new_first"
            java.lang.String r8 = r1.optString(r8)     // Catch: java.lang.Exception -> L3f
            java.lang.String r9 = "new_last"
            java.lang.String r9 = r1.optString(r9)     // Catch: java.lang.Exception -> L3f
            r4.<init>(r6, r7, r8, r9)     // Catch: java.lang.Exception -> L3f
            goto L2c
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vkontakte.android.api.account.AccountSaveProfileInfo.parse(org.json.JSONObject):com.vkontakte.android.api.account.AccountSaveProfileInfo$Result");
    }

    public static class Result {
        public int nameRetryIn;
        public int nameStatus;
        public String newFirst;
        public String newLast;

        public Result(int nameStatus, int nameRetryIn, String newFirst, String newLast) {
            this.nameStatus = nameStatus;
            this.nameRetryIn = nameRetryIn;
            this.newFirst = newFirst;
            this.newLast = newLast;
        }
    }
}

package com.vkontakte.android.api.gifts;

import android.content.Context;
import android.text.TextUtils;
import com.facebook.AppEventsConstants;
import com.google.android.gms.common.GooglePlayServicesUtil;
import com.vkontakte.android.LongPollService;
import com.vkontakte.android.UserProfile;
import com.vkontakte.android.api.APIRequest;
import com.vkontakte.android.api.CatalogedGift;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class GiftsSend extends APIRequest<GiftsSend.Result> {
    public GiftsSend(Context context, List<UserProfile> users, CatalogedGift gift, CharSequence message, boolean privacy) {
        super("gifts.send");
        ArrayList<Integer> ids = new ArrayList<>();
        for (UserProfile profile : users) {
            ids.add(Integer.valueOf(profile.uid));
        }
        param("user_ids", TextUtils.join(",", ids));
        param("gift_id", gift.gift.id);
        param("privacy", privacy ? AppEventsConstants.EVENT_PARAM_VALUE_YES : AppEventsConstants.EVENT_PARAM_VALUE_NO);
        if (!TextUtils.isEmpty(message)) {
            param(LongPollService.EXTRA_MESSAGE, message.toString());
        }
        param("guid", new Random().nextInt());
        param("no_inapp", GooglePlayServicesUtil.isGooglePlayServicesAvailable(context) != 0 ? AppEventsConstants.EVENT_PARAM_VALUE_YES : AppEventsConstants.EVENT_PARAM_VALUE_NO);
        param("force_payment", 1);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // com.vkontakte.android.api.APIRequest
    public Result parse(JSONObject r) {
        return new Result(r.optJSONObject("response"));
    }

    public static class Result {
        public boolean success;
        public int[] user_ids;
        public int withdrawn_votes;

        public Result(JSONObject source) {
            if (source != null) {
                this.success = source.optInt("success", 0) == 1;
                this.withdrawn_votes = source.optInt("withdrawn_votes");
                JSONArray array = source.optJSONArray("user_ids");
                if (array != null) {
                    this.user_ids = new int[array.length()];
                    for (int i = 0; i < array.length(); i++) {
                        this.user_ids[i] = array.optInt(i);
                    }
                    Arrays.sort(this.user_ids);
                }
            }
        }
    }
}

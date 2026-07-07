package com.vkontakte.android.ui.holder;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.view.ViewCompat;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import com.vkontakte.android.R;
import com.vkontakte.android.data.GameFeedEntry;
import com.vkontakte.android.ui.imageloader.ListImageLoaderWrapper;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public class GameFeedHolder extends ListHolder<GameFeedEntry> {
    private ImageView icon;
    private final View.OnClickListener mProfileHandler;
    private ImageView photo;
    private TextView text;

    public GameFeedHolder(@NonNull Context context, @Nullable ListImageLoaderWrapper imageLoader, View.OnClickListener profileHandler) {
        super(context, imageLoader);
        this.mProfileHandler = profileHandler;
    }

    @Override // com.vkontakte.android.ui.holder.ListHolder
    /* JADX INFO: renamed from: inflate, reason: merged with bridge method [inline-methods] */
    public ListHolder<GameFeedEntry> inflate() {
        setContentView(R.layout.apps_feed_item);
        this.text = (TextView) findViewById(R.id.nc_user_name);
        this.photo = (ImageView) findViewById(R.id.nc_user_photo);
        this.icon = (ImageView) findViewById(R.id.nc_post_photo);
        this.photo.setOnClickListener(this.mProfileHandler);
        return this;
    }

    @Override // com.vkontakte.android.ui.holder.ListHolder
    public View setData(GameFeedEntry data) {
        this.photo.setTag(Integer.valueOf(data.user.uid));
        CharSequence formattedText = (CharSequence) data.getTag();
        if (formattedText == null) {
            formattedText = formatText(data);
            data.setTag(formattedText);
        }
        this.text.setText(formattedText);
        setImage(this.photo, data.user.photo, R.drawable.user_placeholder);
        setImage(this.icon, data.app.icons[4], R.drawable.group_placeholder);
        return super.setData(data);
    }

    CharSequence formatText(GameFeedEntry data) {
        SpannableStringBuilder result;
        String act;
        String group;
        String replacement;
        Object foregroundColorSpan;
        if (!TextUtils.isEmpty(data.text_format) && data.text_parameters != null) {
            Matcher matcher = Pattern.compile("\\{([a-zA-Z0-9_]+)\\}").matcher(data.text_format);
            result = new SpannableStringBuilder(data.text_format);
            int offset = 0;
            while (matcher.find()) {
                group = matcher.group(1);
                switch (group) {
                    case "user_name":
                        replacement = data.user.firstName;
                        foregroundColorSpan = new ForegroundColorSpan(ViewCompat.MEASURED_STATE_MASK);
                        break;
                    case "app_name":
                        replacement = data.app.title;
                        foregroundColorSpan = new ForegroundColorSpan(getResources().getColorStateList(R.color.link).getDefaultColor());
                        break;
                    default:
                        replacement = String.valueOf(data.text_parameters.opt(group));
                        foregroundColorSpan = new StyleSpan(1);
                        break;
                }
                int start = matcher.start() + offset;
                int end = matcher.end() + offset;
                result.replace(start, end, (CharSequence) replacement);
                result.setSpan(foregroundColorSpan, start, replacement.length() + start, 0);
                offset += replacement.length() - (end - start);
            }
        } else {
            result = new SpannableStringBuilder(data.user.firstName);
            int nameLength = result.length();
            result.append(" ");
            if (data.type == 1) {
                act = getString(data.user.f ? R.string.games_installed_f : R.string.games_installed_m);
            } else {
                act = getString(data.user.f ? R.string.games_level_f : R.string.games_level_m, Integer.valueOf(data.level));
            }
            Spannable acts = Spannable.Factory.getInstance().newSpannable(act.replace("<b>", "").replace("</b>", ""));
            result.append((CharSequence) acts);
            result.append(" ");
            result.setSpan(new ForegroundColorSpan(ViewCompat.MEASURED_STATE_MASK), 0, nameLength, 0);
            Spannable link = Spannable.Factory.getInstance().newSpannable(data.app.title);
            link.setSpan(new ForegroundColorSpan(getResources().getColorStateList(R.color.link).getDefaultColor()), 0, link.length(), 0);
            result.append((CharSequence) link);
        }
        return result;
    }
}

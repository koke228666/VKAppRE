package com.vkontakte.android;

import android.net.Uri;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public class LinkParser {
    public static final int HASHTAGS = 4;
    public static final int URLS = 1;
    public static final int VK_MENTIONS = 2;
    public static final Pattern URL_PATTERN = Pattern.compile("(?:http(?:s)?:\\/\\/)?(?:(?:[a-zа-я]|[a-zа-я0-9_-]{2,})\\.)+(?:[a-z][a-z0-9-]{1,20}|рф)(?:\\/[!a-z0-9а-яё_z%~:\\.,-]*)*(?:[\\?&#][a-z0-9\\[\\]_]*(?:=?[a-z0-9~\\._=,%\\|+!-]*))*(?<![\\.,:!?-])", 66);
    public static final Pattern MENTIONS_PATTERN = Pattern.compile("\\[((?:id|club)[0-9]+)\\|([^\\]]+)\\]");
    public static final Pattern HASHTAGS_PATTERN = Pattern.compile("(#[a-zA-Zа-яА-ЯёЁєЄҐґЇїІіЈјЎў_\\d]*[a-zA-Zа-яА-ЯёЁіјїєґІЈЄЇҐЎў][a-zA-Zа-яА-ЯёЁіјїєґІЈЄЇҐЎў_\\d]+|#[a-zA-Zа-яА-ЯёЁіјїєґІЈЄЇҐЎў_\\d]+[a-zA-Zа-яА-ЯёЁіјїєґІЈЄЇҐЎў][a-zA-Zа-яА-ЯёЁіјїєґІЈЄЇҐЎў_\\d]*)(?:@([a-zA-Z0-9\\._]{2,}))?(?<![\\.,:-])");

    public static CharSequence parseLinks(CharSequence in, int flags) {
        ArrayList<CharRange> usedRanges = new ArrayList<>();
        SpannableStringBuilder result = new SpannableStringBuilder(in);
        if ((flags & 1) > 0) {
            Matcher matcher = URL_PATTERN.matcher(in);
            while (matcher.find()) {
                if (matcher.start() > 0) {
                    char prev = result.charAt(matcher.start() - 1);
                    if (prev != '@') {
                    }
                }
                LinkSpan span = new LinkSpan(matcher.group());
                result.setSpan(span, matcher.start(), matcher.end(), 0);
                usedRanges.add(new CharRange(matcher.start(), matcher.end()));
            }
        }
        if ((flags & 4) > 0) {
            Matcher matcher2 = HASHTAGS_PATTERN.matcher(in);
            while (matcher2.find()) {
                int s = matcher2.start();
                int e = matcher2.end();
                boolean intersects = false;
                for (CharRange r : usedRanges) {
                    if ((s >= r.start && s <= r.end) || (e >= r.start && e <= r.end)) {
                        intersects = true;
                        break;
                    }
                }
                if (!intersects) {
                    if (matcher2.group(2) == null) {
                        LinkSpan span2 = new LinkSpan("vkontakte://search/" + matcher2.group());
                        result.setSpan(span2, matcher2.start(), matcher2.end(), 0);
                    } else {
                        LinkSpan span3 = new LinkSpan("vkontakte://openvk.xyz/" + matcher2.group(2) + "/" + Uri.encode(matcher2.group(1).substring(1)));
                        result.setSpan(span3, matcher2.start(), matcher2.end(), 0);
                    }
                }
            }
        }
        if ((flags & 2) > 0) {
            Matcher matcher3 = MENTIONS_PATTERN.matcher(in);
            int offset = 0;
            while (matcher3.find()) {
                LinkSpan span4 = new LinkSpan("vkontakte://openvk.xyz/" + matcher3.group(1));
                result = result.replace(matcher3.start() - offset, matcher3.end() - offset, (CharSequence) matcher3.group(2));
                result.setSpan(span4, matcher3.start() - offset, (matcher3.start() - offset) + matcher3.group(2).length(), 0);
                offset += matcher3.group().length() - matcher3.group(2).length();
            }
        }
        return result;
    }

    public static CharSequence truncatePost(CharSequence in) {
        int truncateAt = -1;
        if (in.toString().split("\n").length > 6) {
            int index = 0;
            String str = in.toString();
            for (int i = 0; i < 6; i++) {
                index = str.indexOf(10, index + 1);
            }
            truncateAt = index;
        }
        if (in.length() > 280 && (truncateAt = Math.min(in.toString().indexOf(32, 280), 300)) == -1) {
            truncateAt = 280;
        }
        if (truncateAt != -1) {
            SpannableStringBuilder ssb = new SpannableStringBuilder();
            ssb.append(in, 0, truncateAt);
            ssb.append("...\n");
            Spannable showMore = Spannable.Factory.getInstance().newSpannable(VKApplication.context.getResources().getString(R.string.post_show_full));
            ForegroundColorSpan span = new ForegroundColorSpan(VKApplication.context.getResources().getColorStateList(R.color.link).getDefaultColor());
            showMore.setSpan(span, 0, showMore.length(), 0);
            ssb.append((CharSequence) showMore);
            return ssb;
        }
        return in;
    }

    public static CharSequence parseLinks(CharSequence in) {
        return parseLinks(in, 7);
    }

    public static String tryExtractLink(CharSequence in) {
        Matcher matcher = URL_PATTERN.matcher(in);
        if (matcher.find()) {
            return matcher.group();
        }
        return null;
    }

    public static boolean isLink(String in) {
        Matcher matcher = URL_PATTERN.matcher(in);
        return matcher.find() && matcher.start() == 0 && matcher.end() == in.length();
    }

    private static class CharRange {
        int end;
        int start;

        public CharRange(int s, int e) {
            this.start = s;
            this.end = e;
        }
    }
}

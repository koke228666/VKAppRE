package com.vkontakte.android.media;

import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.support.v4.view.MotionEventCompat;
import android.telephony.CellIdentityGsm;
import android.telephony.CellIdentityLte;
import android.telephony.CellIdentityWcdma;
import android.telephony.CellInfo;
import android.telephony.CellInfoGsm;
import android.telephony.CellInfoLte;
import android.telephony.CellInfoWcdma;
import android.telephony.CellLocation;
import android.telephony.CellSignalStrengthGsm;
import android.telephony.CellSignalStrengthLte;
import android.telephony.CellSignalStrengthWcdma;
import android.telephony.TelephonyManager;
import android.telephony.gsm.GsmCellLocation;
import android.text.TextUtils;
import android.util.Base64;
import com.vkontakte.android.Global;
import com.vkontakte.android.VKApplication;
import com.vkontakte.android.api.APIRequest;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/* JADX INFO: loaded from: classes.dex */
public class Vigo {
    public static Uri.Builder fillUrlParams(Uri.Builder bldr) {
        List<CellInfo> cells;
        try {
            ArrayList<String> clientInfoParts = new ArrayList<>();
            clientInfoParts.add("os=Android/" + Build.VERSION.SDK_INT);
            clientInfoParts.add("model=" + Build.MANUFACTURER + "/" + Build.MODEL);
            clientInfoParts.add("ss=" + (VKApplication.context.getResources().getConfiguration().screenLayout & 15));
            ArrayList<String> networkInfoParts = new ArrayList<>();
            ConnectivityManager cm = (ConnectivityManager) VKApplication.context.getSystemService("connectivity");
            TelephonyManager tm = (TelephonyManager) VKApplication.context.getSystemService("phone");
            NetworkInfo ni = cm.getActiveNetworkInfo();
            if (ni != null) {
                networkInfoParts.add("type=" + ni.getTypeName() + (!ni.getSubtypeName().isEmpty() ? "/" + ni.getSubtypeName() : ""));
            }
            List<String> cellId = new ArrayList<>(1);
            int mcc = -1;
            int mnci = -1;
            int lac = -1;
            int cid = -1;
            String networkOperator = tm.getNetworkOperator();
            try {
                if (networkOperator.length() >= 5 && networkOperator.length() <= 6) {
                    mcc = Integer.parseInt(networkOperator.substring(0, 3));
                    mnci = Integer.parseInt(networkOperator.substring(3, networkOperator.length()));
                    CellLocation cell = tm.getCellLocation();
                    if (cell instanceof GsmCellLocation) {
                        GsmCellLocation ci = (GsmCellLocation) cell;
                        lac = ci.getLac();
                        cid = ci.getCid();
                    }
                }
            } catch (NumberFormatException e) {
            }
            if (Build.VERSION.SDK_INT >= 17 && (cells = tm.getAllCellInfo()) != null) {
                for (CellInfo cell2 : cells) {
                    if (cell2.isRegistered()) {
                        if (cell2 instanceof CellInfoGsm) {
                            CellIdentityGsm ci2 = ((CellInfoGsm) cell2).getCellIdentity();
                            CellSignalStrengthGsm cs = ((CellInfoGsm) cell2).getCellSignalStrength();
                            if (ci2.getMcc() != Integer.MAX_VALUE && ci2.getMnc() != Integer.MAX_VALUE && ci2.getLac() != Integer.MAX_VALUE) {
                                if (ci2.getMcc() == mcc && ci2.getMnc() == mnci && ci2.getLac() == lac && ci2.getCid() == cid) {
                                    lac = -1;
                                }
                                String mnc = ci2.getMnc() < 100 ? String.format("%02dF", Integer.valueOf(ci2.getMnc())) : String.format("%03d", Integer.valueOf(ci2.getMnc()));
                                String sf = String.format("00%03d%s%04X%08X", Integer.valueOf(ci2.getMcc()), mnc, Integer.valueOf(ci2.getLac() & 65535), Integer.valueOf(ci2.getCid() & 268435455));
                                try {
                                    Field field = cs.getClass().getDeclaredField("mSignalStrength");
                                    boolean isAccessible = field.isAccessible();
                                    field.setAccessible(true);
                                    int rss = field.getInt(cs);
                                    field.setAccessible(isAccessible);
                                    Field field2 = cs.getClass().getDeclaredField("mBitErrorRate");
                                    boolean isAccessible2 = field2.isAccessible();
                                    field2.setAccessible(true);
                                    int ber = field2.getInt(cs);
                                    field2.setAccessible(isAccessible2);
                                    sf = sf + String.format("00%02X%02X", Integer.valueOf(rss & MotionEventCompat.ACTION_MASK), Integer.valueOf(ber & MotionEventCompat.ACTION_MASK));
                                } catch (IllegalAccessException e2) {
                                    e2.printStackTrace();
                                } catch (NoSuchFieldException e3) {
                                    e3.printStackTrace();
                                }
                                cellId.add(sf);
                            }
                        } else if (Build.VERSION.SDK_INT > 17 && (cell2 instanceof CellInfoWcdma)) {
                            CellIdentityWcdma ci3 = ((CellInfoWcdma) cell2).getCellIdentity();
                            CellSignalStrengthWcdma cs2 = ((CellInfoWcdma) cell2).getCellSignalStrength();
                            if (ci3.getMcc() != Integer.MAX_VALUE && ci3.getMnc() != Integer.MAX_VALUE && ci3.getLac() != Integer.MAX_VALUE) {
                                if (ci3.getMcc() == mcc && ci3.getMnc() == mnci && ci3.getLac() == lac && ci3.getCid() == cid) {
                                    lac = -1;
                                }
                                String mnc2 = ci3.getMnc() < 100 ? String.format("%02dF", Integer.valueOf(ci3.getMnc())) : String.format("%03d", Integer.valueOf(ci3.getMnc()));
                                String sf2 = String.format("11%03d%s%04X%08X", Integer.valueOf(ci3.getMcc()), mnc2, Integer.valueOf(ci3.getLac() & 65535), Integer.valueOf(ci3.getCid() & 268435455));
                                try {
                                    Field field3 = cs2.getClass().getDeclaredField("mSignalStrength");
                                    boolean isAccessible3 = field3.isAccessible();
                                    field3.setAccessible(true);
                                    int rss2 = field3.getInt(cs2);
                                    field3.setAccessible(isAccessible3);
                                    Field field4 = cs2.getClass().getDeclaredField("mBitErrorRate");
                                    boolean isAccessible4 = field4.isAccessible();
                                    field4.setAccessible(true);
                                    int ber2 = field4.getInt(cs2);
                                    field4.setAccessible(isAccessible4);
                                    sf2 = sf2 + String.format("00%02X%02X", Integer.valueOf(rss2 & MotionEventCompat.ACTION_MASK), Integer.valueOf(ber2 & MotionEventCompat.ACTION_MASK));
                                } catch (IllegalAccessException e4) {
                                    e4.printStackTrace();
                                } catch (NoSuchFieldException e5) {
                                    e5.printStackTrace();
                                }
                                cellId.add(sf2);
                            }
                        } else if (cell2 instanceof CellInfoLte) {
                            CellIdentityLte ci4 = ((CellInfoLte) cell2).getCellIdentity();
                            CellSignalStrengthLte cs3 = ((CellInfoLte) cell2).getCellSignalStrength();
                            if (ci4.getMcc() != Integer.MAX_VALUE && ci4.getMnc() != Integer.MAX_VALUE && ci4.getTac() != Integer.MAX_VALUE) {
                                if (ci4.getMcc() == mcc && ci4.getMnc() == mnci && ci4.getTac() == lac && ci4.getCi() == cid) {
                                    lac = -1;
                                }
                                String mnc3 = ci4.getMnc() < 100 ? String.format("%02dF", Integer.valueOf(ci4.getMnc())) : String.format("%03d", Integer.valueOf(ci4.getMnc()));
                                String sf3 = String.format("91%03d%s%04X%08X", Integer.valueOf(ci4.getMcc()), mnc3, Integer.valueOf(ci4.getTac() & 65535), Integer.valueOf(ci4.getCi() & 268435455));
                                try {
                                    Field field5 = cs3.getClass().getDeclaredField("mSignalStrength");
                                    boolean isAccessible5 = field5.isAccessible();
                                    field5.setAccessible(true);
                                    int rss3 = field5.getInt(cs3);
                                    field5.setAccessible(isAccessible5);
                                    Field field6 = cs3.getClass().getDeclaredField("mRsrp");
                                    boolean isAccessible6 = field6.isAccessible();
                                    field6.setAccessible(true);
                                    int rsrp = field6.getInt(cs3);
                                    field6.setAccessible(isAccessible6);
                                    Field field7 = cs3.getClass().getDeclaredField("mRsrq");
                                    boolean isAccessible7 = field7.isAccessible();
                                    field7.setAccessible(true);
                                    int rsrq = field7.getInt(cs3);
                                    field7.setAccessible(isAccessible7);
                                    sf3 = sf3 + String.format("01%02X%02X%02X", Integer.valueOf(rss3 & MotionEventCompat.ACTION_MASK), Integer.valueOf(rsrp & MotionEventCompat.ACTION_MASK), Integer.valueOf(rsrq & MotionEventCompat.ACTION_MASK));
                                } catch (IllegalAccessException e6) {
                                    e6.printStackTrace();
                                } catch (NoSuchFieldException e7) {
                                    e7.printStackTrace();
                                }
                                cellId.add(sf3);
                            }
                        }
                    }
                }
            }
            if (lac != -1) {
                if (mnci < 100) {
                    String.format("%02dF", Integer.valueOf(mnci));
                } else {
                    String.format("%03d", Integer.valueOf(mnci));
                }
                cellId.add(String.format("F1%03d%s%04X%08X", Integer.valueOf(mcc), Integer.valueOf(mnci), Integer.valueOf(65535 & lac), Integer.valueOf(268435455 & cid)));
            }
            for (String s : cellId) {
                networkInfoParts.add("cell=" + s);
            }
            networkInfoParts.add("operator=" + tm.getNetworkOperator());
            networkInfoParts.add("mobile_type=" + tm.getNetworkType());
            Cipher aes = Cipher.getInstance("AES/CBC/PKCS5Padding");
            aes.init(1, new SecretKeySpec(new byte[]{39, 59, 109, 108, 126, 115, 68, 52, 73, 118, 62, 85, 49, 49, 70, 126}, "AES"), new IvParameterSpec(new byte[16]));
            return bldr.appendQueryParameter("svcid", "5d18").appendQueryParameter("cid", APIRequest.md5(Settings.Secure.getString(VKApplication.context.getContentResolver(), "android_id") + "/" + Global.uid)).appendQueryParameter("client", TextUtils.join(",", clientInfoParts)).appendQueryParameter("ne", Base64.encodeToString(aes.doFinal(TextUtils.join(",", networkInfoParts).getBytes("UTF-8")), 11));
        } catch (Exception e8) {
            return null;
        }
    }
}

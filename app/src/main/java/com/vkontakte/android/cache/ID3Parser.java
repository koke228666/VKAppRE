package com.vkontakte.android.cache;

import com.vkontakte.android.Log;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
public class ID3Parser {
    private static final boolean DEBUG = false;
    private byte[] albumArt;
    HashMap<String, String> textData = new HashMap<>();

    public ID3Parser(byte[] data) {
        int l;
        try {
            DataInputStream s = new DataInputStream(new ByteArrayInputStream(data));
            s.skip(3L);
            int ver = s.read();
            if (ver != 3 && ver != 4 && ver != 2) {
                Log.w("vk", "ID3 tag of unsupported version " + ver);
                return;
            }
            s.read();
            int gflags = s.read();
            boolean unsync = (gflags & 128) > 0;
            boolean extHead = (gflags & 64) > 0;
            s.skip(4L);
            if (unsync) {
                byte[] b = new byte[s.available()];
                s.read(b);
                s = new DataInputStream(new ByteArrayInputStream(unsynchronize(b)));
            }
            if (extHead && ver != 2) {
                s.skip(10L);
            }
            while (s.available() > 4) {
                byte[] _fid = new byte[ver > 2 ? 4 : 3];
                s.read(_fid);
                if (_fid[0] != 0) {
                    String frameId = new String(_fid);
                    int len = ver > 2 ? s.readInt() : (s.read() << 16) | (s.read() << 8) | s.read();
                    if (ver > 2) {
                        s.readShort();
                    }
                    if (frameId.startsWith("T") && !"TXXX".equals(frameId) && !"TXX".equals(frameId)) {
                        int enc = s.read();
                        byte[] sdat = new byte[len - 1];
                        s.read(sdat);
                        int slen = sdat.length;
                        String str = new String(sdat, 0, slen, enc == 1 ? "UCS-2" : "cp1251");
                        this.textData.put(frameId, str.replace("\u0000", ""));
                    } else if ("APIC".equals(frameId) || "PIC".equals(frameId)) {
                        s.read();
                        int l2 = 0 + 1;
                        if (ver == 2) {
                            l = l2 + 3;
                            s.skip(3L);
                        } else {
                            while (s.read() != 0) {
                                l2++;
                            }
                            l = l2 + 1;
                        }
                        s.read();
                        int l3 = l + 1;
                        while (s.read() != 0) {
                            l3++;
                        }
                        this.albumArt = new byte[len - (l3 + 1)];
                        Log.i("vk", "Allocated " + this.albumArt.length + " bytes, available = " + s.available());
                        s.readFully(this.albumArt);
                        Log.d("vk", "Available after cover = " + s.available());
                    } else {
                        s.skip(len);
                    }
                } else {
                    return;
                }
            }
        } catch (Throwable x) {
            Log.w("vk", x);
        }
    }

    private byte[] unsynchronize(byte[] src) {
        ByteArrayInputStream in = new ByteArrayInputStream(src);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int prev = 0;
        while (in.available() > 0) {
            int b = in.read();
            if (b != 0 || prev != 255) {
                out.write(b);
            }
            prev = b;
        }
        return out.toByteArray();
    }

    public byte[] getAlbumArt() {
        return this.albumArt;
    }

    public String getArtist() {
        return this.textData.get(this.textData.containsKey("TPE1") ? "TPE1" : "TP1");
    }

    public String getAlbum() {
        return this.textData.get(this.textData.containsKey("TALB") ? "TALB" : "TAL");
    }

    public String getTitle() {
        return this.textData.get(this.textData.containsKey("TIT2") ? "TIT2" : "TT2");
    }
}

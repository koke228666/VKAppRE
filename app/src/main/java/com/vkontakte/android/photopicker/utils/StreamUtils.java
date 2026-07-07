package com.vkontakte.android.photopicker.utils;

import android.view.KeyEvent;
import android.support.v4.view.MotionEventCompat;
import com.vkontakte.android.photopicker.core.Logger;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;

/* JADX INFO: loaded from: classes.dex */
public class StreamUtils {
    public static void writeByte(OutputStream stream, byte i) throws IOException {
        stream.write(i);
    }

    public static void writeRaw(OutputStream stream, byte[] i) throws IOException {
        stream.write(i);
    }

    public static void writeRaw(OutputStream stream, byte[] i, int limit) throws IOException {
        stream.write(i, 0, limit);
    }

    public static void writeInt(OutputStream stream, int i) throws IOException {
        stream.write((byte) ((i >> 24) & MotionEventCompat.ACTION_MASK));
        stream.write((byte) ((i >> 16) & MotionEventCompat.ACTION_MASK));
        stream.write((byte) ((i >> 8) & MotionEventCompat.ACTION_MASK));
        stream.write((byte) ((i >> 0) & MotionEventCompat.ACTION_MASK));
    }

    public static void writeVarInt(OutputStream stream, long i) throws IOException {
        int index = 0;
        while (((-128) & i) != 0) {
            stream.write((byte) ((i & 127) | 128));
            index++;
            i >>>= 7;
        }
        stream.write((byte) (i & 127));
    }

    public static void writeLong(OutputStream stream, long i) throws IOException {
        stream.write((byte) ((i >> 56) & 255));
        stream.write((byte) ((i >> 48) & 255));
        stream.write((byte) ((i >> 40) & 255));
        stream.write((byte) ((i >> 32) & 255));
        stream.write((byte) ((i >> 24) & 255));
        stream.write((byte) ((i >> 16) & 255));
        stream.write((byte) ((i >> 8) & 255));
        stream.write((byte) ((i >> 0) & 255));
    }

    public static void writeByteArray(OutputStream stream, byte[] i) throws IOException {
        writeVarInt(stream, i.length);
        writeRaw(stream, i);
    }

    public static void writeIntArray(OutputStream stream, int[] i) throws IOException {
        writeVarInt(stream, i.length);
        for (int j : i) {
            writeInt(stream, j);
        }
    }

    public static void writeLongArray(OutputStream stream, long[] i) throws IOException {
        writeVarInt(stream, i.length);
        for (long j : i) {
            writeLong(stream, j);
        }
    }

    public static void writeString(OutputStream stream, String i) throws IOException {
        try {
            byte[] rawString = i.getBytes("UTF-8");
            writeByteArray(stream, rawString);
        } catch (UnsupportedEncodingException e) {
            Logger.d("StreamUtils", "", e);
        }
    }

    public static void writeBool(OutputStream stream, boolean bool) throws IOException {
        writeByte(stream, bool ? (byte) 1 : (byte) 0);
    }

    public static byte readByte(InputStream stream) throws IOException {
        byte[] bytes = new byte[1];
        stream.read(bytes, 0, 1);
        byte b = bytes[0];
        return b;
    }

    public static byte[] readRaw(InputStream stream, int length) throws IOException {
        byte[] bytes = new byte[length];
        stream.read(bytes, 0, length);
        return bytes;
    }

    public static int readInt(InputStream stream) throws IOException {
        byte[] bytes = new byte[4];
        stream.read(bytes, 0, 4);
        int value = 0;
        for (int i = 0; i < 4; i++) {
            value = (value << 8) + (bytes[i] & 255);
        }
        return value;
    }

    public static long readVarInt(InputStream stream) throws IOException {
        long value = 0;
        long i = 0;
        byte[] singleByte = new byte[1];
        do {
            stream.read(singleByte, 0, 1);
            int b = singleByte[0];
            if ((b & 128) != 0) {
                value |= (long) ((b & KeyEvent.KEYCODE_MEDIA_PAUSE) << ((int) i));
                i += 7;
            } else {
                return ((long) (b << ((int) i))) | value;
            }
        } while (i <= 70);
        throw new IOException();
    }

    public static long readLong(InputStream stream) throws IOException {
        byte[] bytes = new byte[8];
        stream.read(bytes, 0, 8);
        long value = 0;
        for (int i = 0; i < 8; i++) {
            value = (value << 8) + ((long) (bytes[i] & 255));
        }
        return value;
    }

    public static byte[] readByteArray(InputStream stream) throws IOException {
        int arrayLength = (int) readVarInt(stream);
        byte[] bytes = new byte[arrayLength];
        stream.read(bytes, 0, arrayLength);
        return bytes;
    }

    public static int[] readIntArray(InputStream stream) throws IOException {
        int arrayLength = (int) readVarInt(stream);
        int[] array = new int[arrayLength];
        for (int j = 0; j < array.length; j++) {
            array[j] = readInt(stream);
        }
        return array;
    }

    public static long[] readLongArray(InputStream stream) throws IOException {
        int arrayLength = (int) readVarInt(stream);
        long[] array = new long[arrayLength];
        for (int j = 0; j < array.length; j++) {
            array[j] = readLong(stream);
        }
        return array;
    }

    public static String readString(InputStream stream) throws IOException {
        try {
            return new String(readByteArray(stream), "UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException("String read failed");
        }
    }

    public static boolean readBool(InputStream stream) throws IOException {
        return readByte(stream) != 0;
    }

    public static int getStringSize(String s) {
        if (s == null) {
            return 0;
        }
        try {
            int stringSize = s.getBytes("UTF-8").length;
            return stringSize;
        } catch (UnsupportedEncodingException e) {
            int stringSize2 = s.length();
            Logger.d("StreamUtils", "", e);
            return stringSize2;
        }
    }

    public static int getVarIntSize(long value) {
        if (value < 0) {
            throw new RuntimeException("VarInt must be >= 0");
        }
        if (value <= 127) {
            return 1;
        }
        if (value <= 16383) {
            return 2;
        }
        if (value <= 2097151) {
            return 3;
        }
        if (value <= 268435455) {
            return 4;
        }
        if (value <= 2147483647L) {
            return 5;
        }
        if (value <= 34359738367L) {
            return 6;
        }
        if (value <= 4398046511103L) {
            return 7;
        }
        if (value <= 562949953421311L) {
            return 8;
        }
        if (value <= 72057594037927935L) {
            return 9;
        }
        return 10;
    }
}

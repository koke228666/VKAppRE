package com.vkontakte.android.media.audio;

import java.io.IOException;

/* JADX INFO: loaded from: classes.dex */
public abstract class MediaBuffer {
    public abstract int getMaxBufferedPosition();

    public abstract int getReadOffset();

    public abstract int getWriteOffset();

    public abstract boolean isEndOfStream();

    public abstract boolean isOffsetDownloaded(int i);

    public abstract void read(byte[] bArr, int i, int i2) throws IOException;

    public abstract void release(boolean z);

    public abstract void setReadOffset(int i);

    public abstract void setWriteOffset(int i);

    public abstract void write(byte[] bArr, int i, int i2) throws IOException;

    public static class ByteRange implements Comparable<ByteRange> {
        public int end;
        public int start;

        public ByteRange() {
        }

        public ByteRange(ByteRange other) {
            this.start = other.start;
            this.end = other.end;
        }

        public boolean contains(ByteRange other) {
            return other.end <= this.end && other.start >= this.start;
        }

        public String toString() {
            return "{" + this.start + " - " + this.end + "}";
        }

        @Override // java.lang.Comparable
        public int compareTo(ByteRange byteRange) {
            return this.start - byteRange.start;
        }
    }
}

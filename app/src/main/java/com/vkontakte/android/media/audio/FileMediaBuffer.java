package com.vkontakte.android.media.audio;

import com.vkontakte.android.Log;
import com.vkontakte.android.media.audio.MediaBuffer;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.concurrent.Semaphore;

/* JADX INFO: loaded from: classes.dex */
public class FileMediaBuffer extends MediaBuffer {
    private static final int MEM_BUFFER_SIZE = 10485760;
    private File dataFile;
    private RandomAccessFile file;
    private RandomAccessFile readFile;
    private int readOffset = 0;
    private int writeOffset = 0;
    private ArrayList<MediaBuffer.ByteRange> loadedRanges = new ArrayList<>();
    private MediaBuffer.ByteRange wantedRange = new MediaBuffer.ByteRange();
    private Semaphore semaphore = new Semaphore(1, true);
    private int fileSize = 0;
    private boolean downloadDone = false;
    private boolean closed = false;
    private int bufferReadOffset = 0;

    public FileMediaBuffer(File f) throws FileNotFoundException {
        this.dataFile = f;
        File fp = new File(f.getAbsolutePath() + ".part");
        this.file = new RandomAccessFile(fp, "rws");
        this.readFile = new RandomAccessFile(fp, "r");
        File partsFile = new File(this.dataFile.getAbsolutePath() + ".ranges");
        if (fp.exists() && partsFile.exists()) {
            try {
                DataInputStream in = new DataInputStream(new FileInputStream(partsFile));
                int len = in.readInt();
                for (int i = 0; i < len; i++) {
                    MediaBuffer.ByteRange r = new MediaBuffer.ByteRange();
                    r.start = in.readInt();
                    r.end = in.readInt();
                    this.loadedRanges.add(r);
                }
                in.close();
            } catch (Exception e) {
            }
        }
    }

    @Override // com.vkontakte.android.media.audio.MediaBuffer
    public void write(byte[] data, int offset, int count) throws IOException {
        MediaBuffer.ByteRange range = null;
        this.file.seek(this.writeOffset);
        this.file.write(data, offset, count);
        try {
            this.semaphore.acquire();
        } catch (Exception e) {
        }
        for (MediaBuffer.ByteRange r : this.loadedRanges) {
            if (r.end == this.writeOffset) {
                range = r;
            }
        }
        if (range != null) {
            range.end = this.writeOffset + count;
        } else {
            range = new MediaBuffer.ByteRange();
            range.start = this.writeOffset;
            range.end = this.writeOffset + count;
            this.loadedRanges.add(range);
        }
        this.writeOffset += count;
        joinOverlappingRanges();
        if (this.loadedRanges.size() == 1 && this.loadedRanges.get(0).start == 0 && this.loadedRanges.get(0).end == this.fileSize) {
            this.downloadDone = true;
        }
        this.semaphore.release();
        if (this.wantedRange != null && range.contains(this.wantedRange)) {
            synchronized (this) {
                MediaBuffer.ByteRange byteRange = this.wantedRange;
                this.wantedRange.end = -2;
                byteRange.start = -2;
                notifyAll();
            }
        }
    }

    @Override // com.vkontakte.android.media.audio.MediaBuffer
    public void read(byte[] data, int offset, int count) throws IOException {
        int start = this.readOffset;
        int end = this.readOffset + count;
        if (this.fileSize > 0 && end > this.fileSize) {
            throw new EOFException("One doesn't simply read beyond the end of the file");
        }
        boolean canReadRightNow = false;
        try {
            this.semaphore.acquire();
        } catch (Exception e) {
        }
        Iterator<MediaBuffer.ByteRange> it2 = this.loadedRanges.iterator();
        while (true) {
            if (!it2.hasNext()) {
                break;
            }
            MediaBuffer.ByteRange range = it2.next();
            if (range.start <= start && range.end >= end) {
                canReadRightNow = true;
                break;
            }
        }
        this.semaphore.release();
        if (!canReadRightNow) {
            this.wantedRange.start = this.readOffset;
            this.wantedRange.end = this.readOffset + count;
            Log.i("vk", "Waiting for range " + this.wantedRange + " to be downloaded, size=" + this.fileSize);
            synchronized (this) {
                try {
                    wait();
                } catch (InterruptedException e2) {
                }
            }
            Log.i("vk", "Wait done");
        }
        this.readFile.seek(this.readOffset);
        this.readFile.readFully(data, offset, count);
        this.readOffset += count;
    }

    @Override // com.vkontakte.android.media.audio.MediaBuffer
    public void setReadOffset(int offset) {
        this.readOffset = offset;
    }

    @Override // com.vkontakte.android.media.audio.MediaBuffer
    public int getReadOffset() {
        return this.readOffset;
    }

    @Override // com.vkontakte.android.media.audio.MediaBuffer
    public void setWriteOffset(int offset) {
        this.writeOffset = offset;
    }

    @Override // com.vkontakte.android.media.audio.MediaBuffer
    public int getWriteOffset() {
        return this.writeOffset;
    }

    @Override // com.vkontakte.android.media.audio.MediaBuffer
    public void release(boolean deleteTempFiles) {
        try {
            this.closed = true;
            this.file.close();
            if (this.readFile != null) {
                this.readFile.close();
            }
            if (deleteTempFiles) {
                if (!this.downloadDone) {
                    new File(this.dataFile.getAbsolutePath() + ".part").delete();
                    return;
                } else {
                    new File(this.dataFile.getAbsolutePath() + ".part").renameTo(this.dataFile);
                    return;
                }
            }
            if (!this.downloadDone) {
                File partsFile = new File(this.dataFile.getAbsolutePath() + ".ranges");
                partsFile.createNewFile();
                DataOutputStream os = new DataOutputStream(new FileOutputStream(partsFile));
                os.writeInt(this.loadedRanges.size());
                for (MediaBuffer.ByteRange r : this.loadedRanges) {
                    os.writeInt(r.start);
                    os.writeInt(r.end);
                }
                os.close();
                return;
            }
            new File(this.dataFile.getAbsolutePath() + ".part").renameTo(this.dataFile);
        } catch (IOException e) {
        }
    }

    @Override // com.vkontakte.android.media.audio.MediaBuffer
    public boolean isEndOfStream() {
        return this.fileSize > 0 && this.readOffset >= this.fileSize + (-1);
    }

    @Override // com.vkontakte.android.media.audio.MediaBuffer
    public int getMaxBufferedPosition() {
        int max = 0;
        try {
            this.semaphore.acquire();
        } catch (Exception e) {
        }
        for (MediaBuffer.ByteRange r : this.loadedRanges) {
            max = Math.max(max, r.end);
        }
        this.semaphore.release();
        return max;
    }

    @Override // com.vkontakte.android.media.audio.MediaBuffer
    public boolean isOffsetDownloaded(int offset) {
        boolean dl = false;
        try {
            this.semaphore.acquire();
        } catch (Exception e) {
        }
        Iterator<MediaBuffer.ByteRange> it2 = this.loadedRanges.iterator();
        while (true) {
            if (!it2.hasNext()) {
                break;
            }
            MediaBuffer.ByteRange r = it2.next();
            if (r.start <= offset && r.end >= offset) {
                dl = true;
                break;
            }
        }
        this.semaphore.release();
        return dl;
    }

    public void setFileSize(int size) {
        if (this.fileSize == 0) {
            this.fileSize = size;
        }
    }

    private void joinOverlappingRanges() {
        int sz = this.loadedRanges.size();
        for (int j = 0; j < sz; j++) {
            Collections.sort(this.loadedRanges);
            int i = 1;
            while (true) {
                if (i < this.loadedRanges.size()) {
                    MediaBuffer.ByteRange prev = this.loadedRanges.get(i - 1);
                    MediaBuffer.ByteRange n = this.loadedRanges.get(i);
                    if (prev.end < n.start) {
                        i++;
                    } else {
                        this.loadedRanges.remove(prev);
                        this.loadedRanges.remove(n);
                        MediaBuffer.ByteRange merged = new MediaBuffer.ByteRange();
                        merged.start = prev.start;
                        merged.end = n.end;
                        this.loadedRanges.add(merged);
                        break;
                    }
                }
            }
        }
    }

    public boolean isFullyLoaded() {
        return this.downloadDone;
    }

    public ArrayList<MediaBuffer.ByteRange> getNeededRanges() {
        ArrayList<MediaBuffer.ByteRange> res = new ArrayList<>();
        if (this.loadedRanges.size() != 0) {
            try {
                this.semaphore.acquire();
            } catch (Exception e) {
            }
            Collections.sort(this.loadedRanges);
            if (this.loadedRanges.get(0).start != 0) {
                MediaBuffer.ByteRange r = new MediaBuffer.ByteRange();
                r.start = 0;
                r.end = this.loadedRanges.get(0).start;
                res.add(r);
            }
            int prev = this.loadedRanges.get(0).end;
            for (int i = 1; i < this.loadedRanges.size(); i++) {
                MediaBuffer.ByteRange r2 = new MediaBuffer.ByteRange();
                r2.start = prev;
                r2.end = this.loadedRanges.get(i).start;
                prev = this.loadedRanges.get(i).end;
                res.add(r2);
            }
            if (this.loadedRanges.get(this.loadedRanges.size() - 1).end != this.fileSize) {
                MediaBuffer.ByteRange r3 = new MediaBuffer.ByteRange();
                r3.start = this.loadedRanges.get(this.loadedRanges.size() - 1).end;
                r3.end = this.fileSize;
                res.add(r3);
            }
            this.semaphore.release();
        }
        return res;
    }

    public int getLoadedOffsetAfter(int offset) {
        int l = Integer.MAX_VALUE;
        try {
            this.semaphore.acquire();
        } catch (Exception e) {
        }
        for (MediaBuffer.ByteRange r : this.loadedRanges) {
            if (r.start > offset) {
                l = Math.min(l, r.start);
            }
        }
        this.semaphore.release();
        return l;
    }

    private static void dbgRanges(ArrayList<MediaBuffer.ByteRange> r, int len) {
        if (r.size() != 0) {
            int cs = len / 30;
            String s = "";
            for (int i = 0; i < 30; i++) {
                int l = cs * i;
                boolean f = false;
                Iterator<MediaBuffer.ByteRange> it2 = r.iterator();
                while (true) {
                    if (!it2.hasNext()) {
                        break;
                    }
                    MediaBuffer.ByteRange rn = it2.next();
                    if (rn.start <= l && rn.end >= l) {
                        f = true;
                        break;
                    }
                }
                s = f ? s + "#" : s + "-";
            }
            Log.d("vk", s + " [" + r.get(0).start + " - " + r.get(r.size() - 1).end + "]");
        }
    }
}

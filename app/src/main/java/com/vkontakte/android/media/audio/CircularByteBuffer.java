package com.vkontakte.android.media.audio;

import android.support.v4.view.MotionEventCompat;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/* JADX INFO: loaded from: classes.dex */
public class CircularByteBuffer {
    private static final int DEFAULT_SIZE = 1024;
    public static final int INFINITE_SIZE = -1;
    protected boolean blockingWrite;
    protected byte[] buffer;
    protected InputStream in;
    protected volatile boolean infinite;
    protected boolean inputStreamClosed;
    protected volatile int markPosition;
    protected volatile int markSize;
    protected OutputStream out;
    protected boolean outputStreamClosed;
    protected volatile int readPosition;
    protected volatile int writePosition;

    public void clear() {
        synchronized (this) {
            this.readPosition = 0;
            this.writePosition = 0;
            this.markPosition = 0;
            this.outputStreamClosed = false;
            this.inputStreamClosed = false;
        }
    }

    public OutputStream getOutputStream() {
        return this.out;
    }

    public InputStream getInputStream() {
        return this.in;
    }

    public int getAvailable() {
        int iAvailable;
        synchronized (this) {
            iAvailable = available();
        }
        return iAvailable;
    }

    public int getSpaceLeft() {
        int iSpaceLeft;
        synchronized (this) {
            iSpaceLeft = spaceLeft();
        }
        return iSpaceLeft;
    }

    public int getSize() {
        int length;
        synchronized (this) {
            length = this.buffer.length;
        }
        return length;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resize() {
        byte[] newBuffer = new byte[this.buffer.length * 2];
        int marked = marked();
        int available = available();
        if (this.markPosition <= this.writePosition) {
            int length = this.writePosition - this.markPosition;
            System.arraycopy(this.buffer, this.markPosition, newBuffer, 0, length);
        } else {
            int length1 = this.buffer.length - this.markPosition;
            System.arraycopy(this.buffer, this.markPosition, newBuffer, 0, length1);
            int length2 = this.writePosition;
            System.arraycopy(this.buffer, 0, newBuffer, length1, length2);
        }
        this.buffer = newBuffer;
        this.markPosition = 0;
        this.readPosition = marked;
        this.writePosition = marked + available;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int spaceLeft() {
        return this.writePosition < this.markPosition ? (this.markPosition - this.writePosition) - 1 : (this.buffer.length - 1) - (this.writePosition - this.markPosition);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int available() {
        return this.readPosition <= this.writePosition ? this.writePosition - this.readPosition : this.buffer.length - (this.readPosition - this.writePosition);
    }

    private int marked() {
        return this.markPosition <= this.readPosition ? this.readPosition - this.markPosition : this.buffer.length - (this.markPosition - this.readPosition);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void ensureMark() {
        if (marked() > this.markSize) {
            this.markPosition = this.readPosition;
            this.markSize = 0;
        }
    }

    public CircularByteBuffer() {
        this(1024, true);
    }

    public CircularByteBuffer(int size) {
        this(size, true);
    }

    public CircularByteBuffer(boolean blockingWrite) {
        this(1024, blockingWrite);
    }

    public CircularByteBuffer(int size, boolean blockingWrite) {
        this.readPosition = 0;
        this.writePosition = 0;
        this.markPosition = 0;
        this.markSize = 0;
        this.infinite = false;
        this.blockingWrite = true;
        this.in = new CircularByteBufferInputStream();
        this.inputStreamClosed = false;
        this.out = new CircularByteBufferOutputStream();
        this.outputStreamClosed = false;
        if (size == -1) {
            this.buffer = new byte[1024];
            this.infinite = true;
        } else {
            this.buffer = new byte[size];
            this.infinite = false;
        }
        this.blockingWrite = blockingWrite;
    }

    protected class CircularByteBufferInputStream extends InputStream {
        protected CircularByteBufferInputStream() {
        }

        @Override // java.io.InputStream
        public int available() throws IOException {
            int iAvailable;
            synchronized (CircularByteBuffer.this) {
                if (CircularByteBuffer.this.inputStreamClosed) {
                    throw new IOException("InputStream has been closed, it is not ready.");
                }
                iAvailable = CircularByteBuffer.this.available();
            }
            return iAvailable;
        }

        @Override // java.io.InputStream, java.io.Closeable, java.lang.AutoCloseable
        public void close() throws IOException {
            synchronized (CircularByteBuffer.this) {
                CircularByteBuffer.this.inputStreamClosed = true;
            }
        }

        @Override // java.io.InputStream
        public void mark(int readAheadLimit) {
            synchronized (CircularByteBuffer.this) {
                if (CircularByteBuffer.this.buffer.length - 1 > readAheadLimit) {
                    CircularByteBuffer.this.markSize = readAheadLimit;
                    CircularByteBuffer.this.markPosition = CircularByteBuffer.this.readPosition;
                }
            }
        }

        @Override // java.io.InputStream
        public boolean markSupported() {
            return true;
        }

        /* JADX WARN: Code restructure failed: missing block: B:26:0x0053, code lost:
        
            java.lang.Thread.sleep(100);
         */
        /* JADX WARN: Code restructure failed: missing block: B:30:0x005f, code lost:
        
            throw new java.io.IOException("Blocking read operation interrupted.");
         */
        @Override // java.io.InputStream
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public int read() throws java.io.IOException {
            /*
                r6 = this;
            L0:
                com.vkontakte.android.media.audio.CircularByteBuffer r4 = com.vkontakte.android.media.audio.CircularByteBuffer.this
                monitor-enter(r4)
                com.vkontakte.android.media.audio.CircularByteBuffer r3 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                boolean r3 = r3.inputStreamClosed     // Catch: java.lang.Throwable -> L11
                if (r3 == 0) goto L14
                java.io.IOException r3 = new java.io.IOException     // Catch: java.lang.Throwable -> L11
                java.lang.String r5 = "InputStream has been closed; cannot read from a closed InputStream."
                r3.<init>(r5)     // Catch: java.lang.Throwable -> L11
                throw r3     // Catch: java.lang.Throwable -> L11
            L11:
                r3 = move-exception
                monitor-exit(r4)     // Catch: java.lang.Throwable -> L11
                throw r3
            L14:
                com.vkontakte.android.media.audio.CircularByteBuffer r3 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                int r0 = com.vkontakte.android.media.audio.CircularByteBuffer.access$000(r3)     // Catch: java.lang.Throwable -> L11
                if (r0 <= 0) goto L47
                com.vkontakte.android.media.audio.CircularByteBuffer r3 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                byte[] r3 = r3.buffer     // Catch: java.lang.Throwable -> L11
                com.vkontakte.android.media.audio.CircularByteBuffer r5 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                int r5 = r5.readPosition     // Catch: java.lang.Throwable -> L11
                r3 = r3[r5]     // Catch: java.lang.Throwable -> L11
                r1 = r3 & 255(0xff, float:3.57E-43)
                com.vkontakte.android.media.audio.CircularByteBuffer r3 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                int r5 = r3.readPosition     // Catch: java.lang.Throwable -> L11
                int r5 = r5 + 1
                r3.readPosition = r5     // Catch: java.lang.Throwable -> L11
                com.vkontakte.android.media.audio.CircularByteBuffer r3 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                int r3 = r3.readPosition     // Catch: java.lang.Throwable -> L11
                com.vkontakte.android.media.audio.CircularByteBuffer r5 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                byte[] r5 = r5.buffer     // Catch: java.lang.Throwable -> L11
                int r5 = r5.length     // Catch: java.lang.Throwable -> L11
                if (r3 != r5) goto L40
                com.vkontakte.android.media.audio.CircularByteBuffer r3 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                r5 = 0
                r3.readPosition = r5     // Catch: java.lang.Throwable -> L11
            L40:
                com.vkontakte.android.media.audio.CircularByteBuffer r3 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                com.vkontakte.android.media.audio.CircularByteBuffer.access$100(r3)     // Catch: java.lang.Throwable -> L11
                monitor-exit(r4)     // Catch: java.lang.Throwable -> L11
            L46:
                return r1
            L47:
                com.vkontakte.android.media.audio.CircularByteBuffer r3 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                boolean r3 = r3.outputStreamClosed     // Catch: java.lang.Throwable -> L11
                if (r3 == 0) goto L50
                r1 = -1
                monitor-exit(r4)     // Catch: java.lang.Throwable -> L11
                goto L46
            L50:
                monitor-exit(r4)     // Catch: java.lang.Throwable -> L11
                r3 = 100
                java.lang.Thread.sleep(r3)     // Catch: java.lang.Exception -> L57
                goto L0
            L57:
                r2 = move-exception
                java.io.IOException r3 = new java.io.IOException
                java.lang.String r4 = "Blocking read operation interrupted."
                r3.<init>(r4)
                throw r3
            */
            throw new UnsupportedOperationException("Method not decompiled: com.vkontakte.android.media.audio.CircularByteBuffer.CircularByteBufferInputStream.read():int");
        }

        @Override // java.io.InputStream
        public int read(byte[] cbuf) throws IOException {
            return read(cbuf, 0, cbuf.length);
        }

        /* JADX WARN: Code restructure failed: missing block: B:30:0x0076, code lost:
        
            java.lang.Thread.sleep(100);
         */
        /* JADX WARN: Code restructure failed: missing block: B:34:0x0082, code lost:
        
            throw new java.io.IOException("Blocking read operation interrupted.");
         */
        @Override // java.io.InputStream
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public int read(byte[] r10, int r11, int r12) throws java.io.IOException {
            /*
                r9 = this;
            L0:
                com.vkontakte.android.media.audio.CircularByteBuffer r6 = com.vkontakte.android.media.audio.CircularByteBuffer.this
                monitor-enter(r6)
                com.vkontakte.android.media.audio.CircularByteBuffer r5 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                boolean r5 = r5.inputStreamClosed     // Catch: java.lang.Throwable -> L11
                if (r5 == 0) goto L14
                java.io.IOException r5 = new java.io.IOException     // Catch: java.lang.Throwable -> L11
                java.lang.String r7 = "InputStream has been closed; cannot read from a closed InputStream."
                r5.<init>(r7)     // Catch: java.lang.Throwable -> L11
                throw r5     // Catch: java.lang.Throwable -> L11
            L11:
                r5 = move-exception
                monitor-exit(r6)     // Catch: java.lang.Throwable -> L11
                throw r5
            L14:
                com.vkontakte.android.media.audio.CircularByteBuffer r5 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                int r0 = com.vkontakte.android.media.audio.CircularByteBuffer.access$000(r5)     // Catch: java.lang.Throwable -> L11
                if (r0 <= 0) goto L6a
                int r2 = java.lang.Math.min(r12, r0)     // Catch: java.lang.Throwable -> L11
                com.vkontakte.android.media.audio.CircularByteBuffer r5 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                byte[] r5 = r5.buffer     // Catch: java.lang.Throwable -> L11
                int r5 = r5.length     // Catch: java.lang.Throwable -> L11
                com.vkontakte.android.media.audio.CircularByteBuffer r7 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                int r7 = r7.readPosition     // Catch: java.lang.Throwable -> L11
                int r5 = r5 - r7
                int r1 = java.lang.Math.min(r2, r5)     // Catch: java.lang.Throwable -> L11
                int r3 = r2 - r1
                com.vkontakte.android.media.audio.CircularByteBuffer r5 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                byte[] r5 = r5.buffer     // Catch: java.lang.Throwable -> L11
                com.vkontakte.android.media.audio.CircularByteBuffer r7 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                int r7 = r7.readPosition     // Catch: java.lang.Throwable -> L11
                java.lang.System.arraycopy(r5, r7, r10, r11, r1)     // Catch: java.lang.Throwable -> L11
                if (r3 <= 0) goto L62
                com.vkontakte.android.media.audio.CircularByteBuffer r5 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                byte[] r5 = r5.buffer     // Catch: java.lang.Throwable -> L11
                r7 = 0
                int r8 = r11 + r1
                java.lang.System.arraycopy(r5, r7, r10, r8, r3)     // Catch: java.lang.Throwable -> L11
                com.vkontakte.android.media.audio.CircularByteBuffer r5 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                r5.readPosition = r3     // Catch: java.lang.Throwable -> L11
            L4b:
                com.vkontakte.android.media.audio.CircularByteBuffer r5 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                int r5 = r5.readPosition     // Catch: java.lang.Throwable -> L11
                com.vkontakte.android.media.audio.CircularByteBuffer r7 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                byte[] r7 = r7.buffer     // Catch: java.lang.Throwable -> L11
                int r7 = r7.length     // Catch: java.lang.Throwable -> L11
                if (r5 != r7) goto L5b
                com.vkontakte.android.media.audio.CircularByteBuffer r5 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                r7 = 0
                r5.readPosition = r7     // Catch: java.lang.Throwable -> L11
            L5b:
                com.vkontakte.android.media.audio.CircularByteBuffer r5 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                com.vkontakte.android.media.audio.CircularByteBuffer.access$100(r5)     // Catch: java.lang.Throwable -> L11
                monitor-exit(r6)     // Catch: java.lang.Throwable -> L11
            L61:
                return r2
            L62:
                com.vkontakte.android.media.audio.CircularByteBuffer r5 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                int r7 = r5.readPosition     // Catch: java.lang.Throwable -> L11
                int r7 = r7 + r2
                r5.readPosition = r7     // Catch: java.lang.Throwable -> L11
                goto L4b
            L6a:
                com.vkontakte.android.media.audio.CircularByteBuffer r5 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                boolean r5 = r5.outputStreamClosed     // Catch: java.lang.Throwable -> L11
                if (r5 == 0) goto L73
                r2 = -1
                monitor-exit(r6)     // Catch: java.lang.Throwable -> L11
                goto L61
            L73:
                monitor-exit(r6)     // Catch: java.lang.Throwable -> L11
                r5 = 100
                java.lang.Thread.sleep(r5)     // Catch: java.lang.Exception -> L7a
                goto L0
            L7a:
                r4 = move-exception
                java.io.IOException r5 = new java.io.IOException
                java.lang.String r6 = "Blocking read operation interrupted."
                r5.<init>(r6)
                throw r5
            */
            throw new UnsupportedOperationException("Method not decompiled: com.vkontakte.android.media.audio.CircularByteBuffer.CircularByteBufferInputStream.read(byte[], int, int):int");
        }

        @Override // java.io.InputStream
        public void reset() throws IOException {
            synchronized (CircularByteBuffer.this) {
                if (CircularByteBuffer.this.inputStreamClosed) {
                    throw new IOException("InputStream has been closed; cannot reset a closed InputStream.");
                }
                CircularByteBuffer.this.readPosition = CircularByteBuffer.this.markPosition;
            }
        }

        /* JADX WARN: Code restructure failed: missing block: B:30:0x0064, code lost:
        
            java.lang.Thread.sleep(100);
         */
        /* JADX WARN: Code restructure failed: missing block: B:34:0x0070, code lost:
        
            throw new java.io.IOException("Blocking read operation interrupted.");
         */
        @Override // java.io.InputStream
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public long skip(long r9) throws java.io.IOException, java.lang.IllegalArgumentException {
            /*
                r8 = this;
            L0:
                com.vkontakte.android.media.audio.CircularByteBuffer r7 = com.vkontakte.android.media.audio.CircularByteBuffer.this
                monitor-enter(r7)
                com.vkontakte.android.media.audio.CircularByteBuffer r5 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                boolean r5 = r5.inputStreamClosed     // Catch: java.lang.Throwable -> L11
                if (r5 == 0) goto L14
                java.io.IOException r5 = new java.io.IOException     // Catch: java.lang.Throwable -> L11
                java.lang.String r6 = "InputStream has been closed; cannot skip bytes on a closed InputStream."
                r5.<init>(r6)     // Catch: java.lang.Throwable -> L11
                throw r5     // Catch: java.lang.Throwable -> L11
            L11:
                r5 = move-exception
                monitor-exit(r7)     // Catch: java.lang.Throwable -> L11
                throw r5
            L14:
                com.vkontakte.android.media.audio.CircularByteBuffer r5 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                int r0 = com.vkontakte.android.media.audio.CircularByteBuffer.access$000(r5)     // Catch: java.lang.Throwable -> L11
                if (r0 <= 0) goto L57
                int r5 = (int) r9     // Catch: java.lang.Throwable -> L11
                int r2 = java.lang.Math.min(r5, r0)     // Catch: java.lang.Throwable -> L11
                com.vkontakte.android.media.audio.CircularByteBuffer r5 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                byte[] r5 = r5.buffer     // Catch: java.lang.Throwable -> L11
                int r5 = r5.length     // Catch: java.lang.Throwable -> L11
                com.vkontakte.android.media.audio.CircularByteBuffer r6 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                int r6 = r6.readPosition     // Catch: java.lang.Throwable -> L11
                int r5 = r5 - r6
                int r1 = java.lang.Math.min(r2, r5)     // Catch: java.lang.Throwable -> L11
                int r3 = r2 - r1
                if (r3 <= 0) goto L4f
                com.vkontakte.android.media.audio.CircularByteBuffer r5 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                r5.readPosition = r3     // Catch: java.lang.Throwable -> L11
            L37:
                com.vkontakte.android.media.audio.CircularByteBuffer r5 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                int r5 = r5.readPosition     // Catch: java.lang.Throwable -> L11
                com.vkontakte.android.media.audio.CircularByteBuffer r6 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                byte[] r6 = r6.buffer     // Catch: java.lang.Throwable -> L11
                int r6 = r6.length     // Catch: java.lang.Throwable -> L11
                if (r5 != r6) goto L47
                com.vkontakte.android.media.audio.CircularByteBuffer r5 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                r6 = 0
                r5.readPosition = r6     // Catch: java.lang.Throwable -> L11
            L47:
                com.vkontakte.android.media.audio.CircularByteBuffer r5 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                com.vkontakte.android.media.audio.CircularByteBuffer.access$100(r5)     // Catch: java.lang.Throwable -> L11
                long r5 = (long) r2     // Catch: java.lang.Throwable -> L11
                monitor-exit(r7)     // Catch: java.lang.Throwable -> L11
            L4e:
                return r5
            L4f:
                com.vkontakte.android.media.audio.CircularByteBuffer r5 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                int r6 = r5.readPosition     // Catch: java.lang.Throwable -> L11
                int r6 = r6 + r2
                r5.readPosition = r6     // Catch: java.lang.Throwable -> L11
                goto L37
            L57:
                com.vkontakte.android.media.audio.CircularByteBuffer r5 = com.vkontakte.android.media.audio.CircularByteBuffer.this     // Catch: java.lang.Throwable -> L11
                boolean r5 = r5.outputStreamClosed     // Catch: java.lang.Throwable -> L11
                if (r5 == 0) goto L61
                r5 = 0
                monitor-exit(r7)     // Catch: java.lang.Throwable -> L11
                goto L4e
            L61:
                monitor-exit(r7)     // Catch: java.lang.Throwable -> L11
                r5 = 100
                java.lang.Thread.sleep(r5)     // Catch: java.lang.Exception -> L68
                goto L0
            L68:
                r4 = move-exception
                java.io.IOException r5 = new java.io.IOException
                java.lang.String r6 = "Blocking read operation interrupted."
                r5.<init>(r6)
                throw r5
            */
            throw new UnsupportedOperationException("Method not decompiled: com.vkontakte.android.media.audio.CircularByteBuffer.CircularByteBufferInputStream.skip(long):long");
        }
    }

    protected class CircularByteBufferOutputStream extends OutputStream {
        protected CircularByteBufferOutputStream() {
        }

        @Override // java.io.OutputStream, java.io.Closeable, java.lang.AutoCloseable
        public void close() throws IOException {
            synchronized (CircularByteBuffer.this) {
                if (!CircularByteBuffer.this.outputStreamClosed) {
                    flush();
                }
                CircularByteBuffer.this.outputStreamClosed = true;
            }
        }

        @Override // java.io.OutputStream, java.io.Flushable
        public void flush() throws IOException {
            synchronized (CircularByteBuffer.this) {
                if (CircularByteBuffer.this.outputStreamClosed) {
                    throw new IOException("OutputStream has been closed; cannot flush a closed OutputStream.");
                }
                if (CircularByteBuffer.this.inputStreamClosed) {
                    throw new IOException("Buffer closed by inputStream; cannot flush.");
                }
            }
        }

        @Override // java.io.OutputStream
        public void write(byte[] cbuf) throws IOException {
            write(cbuf, 0, cbuf.length);
        }

        @Override // java.io.OutputStream
        public void write(byte[] cbuf, int off, int len) throws IOException {
            while (len > 0) {
                synchronized (CircularByteBuffer.this) {
                    if (CircularByteBuffer.this.outputStreamClosed) {
                        throw new IOException("OutputStream has been closed; cannot write to a closed OutputStream.");
                    }
                    if (CircularByteBuffer.this.inputStreamClosed) {
                        throw new IOException("Buffer closed by InputStream; cannot write to a closed buffer.");
                    }
                    int spaceLeft = CircularByteBuffer.this.spaceLeft();
                    while (CircularByteBuffer.this.infinite && spaceLeft < len) {
                        CircularByteBuffer.this.resize();
                        spaceLeft = CircularByteBuffer.this.spaceLeft();
                    }
                    if (!CircularByteBuffer.this.blockingWrite && spaceLeft < len) {
                        throw new IOException("CircularByteBuffer is full; cannot write " + len + " bytes");
                    }
                    int realLen = Math.min(len, spaceLeft);
                    int firstLen = Math.min(realLen, CircularByteBuffer.this.buffer.length - CircularByteBuffer.this.writePosition);
                    int secondLen = Math.min(realLen - firstLen, (CircularByteBuffer.this.buffer.length - CircularByteBuffer.this.markPosition) - 1);
                    int written = firstLen + secondLen;
                    if (firstLen > 0) {
                        System.arraycopy(cbuf, off, CircularByteBuffer.this.buffer, CircularByteBuffer.this.writePosition, firstLen);
                    }
                    if (secondLen > 0) {
                        System.arraycopy(cbuf, off + firstLen, CircularByteBuffer.this.buffer, 0, secondLen);
                        CircularByteBuffer.this.writePosition = secondLen;
                    } else {
                        CircularByteBuffer.this.writePosition += written;
                    }
                    if (CircularByteBuffer.this.writePosition == CircularByteBuffer.this.buffer.length) {
                        CircularByteBuffer.this.writePosition = 0;
                    }
                    off += written;
                    len -= written;
                }
                if (len > 0) {
                    try {
                        Thread.sleep(100L);
                    } catch (Exception e) {
                        throw new IOException("Waiting for available space in buffer interrupted.");
                    }
                }
            }
        }

        @Override // java.io.OutputStream
        public void write(int c) throws IOException {
            boolean written = false;
            while (!written) {
                synchronized (CircularByteBuffer.this) {
                    if (CircularByteBuffer.this.outputStreamClosed) {
                        throw new IOException("OutputStream has been closed; cannot write to a closed OutputStream.");
                    }
                    if (CircularByteBuffer.this.inputStreamClosed) {
                        throw new IOException("Buffer closed by InputStream; cannot write to a closed buffer.");
                    }
                    int spaceLeft = CircularByteBuffer.this.spaceLeft();
                    while (CircularByteBuffer.this.infinite && spaceLeft < 1) {
                        CircularByteBuffer.this.resize();
                        spaceLeft = CircularByteBuffer.this.spaceLeft();
                    }
                    if (!CircularByteBuffer.this.blockingWrite && spaceLeft < 1) {
                        throw new IOException("CircularByteBuffer is full; cannot write 1 byte");
                    }
                    if (spaceLeft > 0) {
                        CircularByteBuffer.this.buffer[CircularByteBuffer.this.writePosition] = (byte) (c & MotionEventCompat.ACTION_MASK);
                        CircularByteBuffer.this.writePosition++;
                        if (CircularByteBuffer.this.writePosition == CircularByteBuffer.this.buffer.length) {
                            CircularByteBuffer.this.writePosition = 0;
                        }
                        written = true;
                    }
                }
                if (!written) {
                    try {
                        Thread.sleep(100L);
                    } catch (Exception e) {
                        throw new IOException("Waiting for available space in buffer interrupted.");
                    }
                }
            }
        }
    }
}

package com.vkontakte.android.media;

import android.content.Context;
import android.graphics.SurfaceTexture;
import android.opengl.GLES20;
import android.opengl.GLUtils;
import android.util.Log;
import android.view.TextureView;
import java.io.DataInputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import javax.microedition.khronos.egl.EGL10;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.egl.EGLContext;
import javax.microedition.khronos.egl.EGLDisplay;
import javax.microedition.khronos.egl.EGLSurface;
import javax.microedition.khronos.opengles.GL;

/* JADX INFO: loaded from: classes.dex */
public class FFMpegVideoPlayer extends AbsVideoPlayer {
    private boolean completed;
    private HttpURLConnection conn;
    private int height;
    private DataInputStream in;
    private int ioOffset;
    private RenderThread renderThread;
    private boolean running;
    private URL srcUrl;
    private SurfaceTexture texture;
    private int width;

    /* JADX INFO: Access modifiers changed from: private */
    public native void doPlay(String str);

    /* JADX INFO: Access modifiers changed from: private */
    public native void fillFrame();

    /* JADX INFO: Access modifiers changed from: private */
    public native double nativeGetPosition();

    private native void nativePause();

    private native void nativeResume();

    private native void nativeSeek(int i);

    private native void nativeStop();

    static {
        System.loadLibrary("vkplayer");
    }

    public FFMpegVideoPlayer(Context context, TextureView texView) {
        super(context, texView);
        this.width = 1;
        this.height = 1;
        this.ioOffset = 0;
        this.running = true;
        this.completed = false;
    }

    @Override // com.vkontakte.android.media.AbsVideoPlayer
    public void setDataSourceAndPrepare(final String url, int unused) {
        new Thread(new Runnable() { // from class: com.vkontakte.android.media.FFMpegVideoPlayer.1
            @Override // java.lang.Runnable
            public void run() {
                try {
                    FFMpegVideoPlayer.this.srcUrl = new URL(url);
                    FFMpegVideoPlayer.this.conn = (HttpURLConnection) FFMpegVideoPlayer.this.srcUrl.openConnection();
                    FFMpegVideoPlayer.this.conn.connect();
                    FFMpegVideoPlayer.this.in = new DataInputStream(FFMpegVideoPlayer.this.conn.getInputStream());
                    FFMpegVideoPlayer.this.doPlay(url);
                } catch (Exception x) {
                    Log.w("vk", x);
                    if (FFMpegVideoPlayer.this.listener != null) {
                        FFMpegVideoPlayer.this.listener.onError(-1);
                    }
                }
            }
        }).start();
    }

    @Override // com.vkontakte.android.media.AbsVideoPlayer
    public void play() {
        nativeResume();
    }

    @Override // com.vkontakte.android.media.AbsVideoPlayer
    public void pause() {
        nativePause();
    }

    @Override // com.vkontakte.android.media.AbsVideoPlayer
    public void seek(int offset) {
        nativeSeek(offset / 1000);
    }

    @Override // com.vkontakte.android.media.AbsVideoPlayer
    public void stopAndRelease() {
        this.running = false;
        if (this.renderThread != null) {
            this.renderThread.finish();
        }
        nativeStop();
    }

    @Override // com.vkontakte.android.media.AbsVideoPlayer
    protected void surfaceTextureReady(SurfaceTexture texture) {
        this.texture = texture;
    }

    @Override // com.vkontakte.android.media.AbsVideoPlayer
    protected void surfaceTextureDestroyed(SurfaceTexture texture) {
    }

    @Override // com.vkontakte.android.media.AbsVideoPlayer
    public int getPosition() {
        return (int) (nativeGetPosition() * 1000.0d);
    }

    private void playerReady(int w, int h) {
        if (this.listener != null) {
            this.listener.onPlayerReady(w, h);
        }
        this.width = w;
        this.height = h;
        new Thread(new Runnable() { // from class: com.vkontakte.android.media.FFMpegVideoPlayer.2
            @Override // java.lang.Runnable
            public void run() {
                while (FFMpegVideoPlayer.this.running) {
                    try {
                        if (FFMpegVideoPlayer.this.listener != null) {
                            FFMpegVideoPlayer.this.listener.onUpdatePlaybackPosition((int) FFMpegVideoPlayer.this.nativeGetPosition());
                        }
                        Thread.sleep(1000L);
                    } catch (Exception e) {
                    }
                }
            }
        }).start();
        if (this.renderThread == null) {
            this.renderThread = new RenderThread(this.texture);
            this.renderThread.start();
        }
    }

    private int ioRead(byte[] buf, int len) {
        try {
            int read = this.in.read(buf, 0, len);
            this.ioOffset += read;
            return read;
        } catch (Exception x) {
            Log.w("vk", x);
            return 0;
        }
    }

    private long ioSeek(long offset, int whence) {
        boolean result = false;
        if (whence == 0) {
            result = reconnectAndSeek((int) offset);
        }
        if (whence == 1) {
            result = reconnectAndSeek(this.ioOffset + ((int) offset));
        }
        if (result) {
            return this.ioOffset;
        }
        return -1L;
    }

    private void playbackCompleted() {
        this.completed = true;
        if (this.listener != null) {
            this.listener.onPlaybackCompleted();
        }
    }

    private boolean reconnectAndSeek(int offset) {
        Log.d("vk", "reconnect and seek to " + offset);
        if (this.listener != null) {
            this.listener.onEndOfBuffer();
        }
        try {
            this.in.close();
            this.conn.disconnect();
            this.conn = (HttpURLConnection) this.srcUrl.openConnection();
            this.conn.setRequestProperty("Range", "bytes=" + offset + "-");
            this.conn.connect();
            this.in = new DataInputStream(this.conn.getInputStream());
            this.ioOffset = offset;
            Log.d("vk", "offset after seek is " + offset);
            if (this.listener != null) {
                this.listener.onPlaybackResumed();
            }
            return true;
        } catch (Exception x) {
            Log.w("vk", x);
            if (this.listener != null) {
                this.listener.onError(-1);
            }
            return false;
        }
    }

    private class RenderThread extends Thread {
        static final int EGL_CONTEXT_CLIENT_VERSION = 12440;
        static final int EGL_OPENGL_ES2_BIT = 4;
        private static final int FLOAT_SIZE_BYTES = 4;
        private static final String LOG_TAG = "GLTextureView";
        private static final int TRIANGLE_VERTICES_DATA_POS_OFFSET = 0;
        private static final int TRIANGLE_VERTICES_DATA_STRIDE_BYTES = 20;
        private static final int TRIANGLE_VERTICES_DATA_UV_OFFSET = 3;
        private static final String sSimpleFS = "precision highp float;\n\nvarying vec2 outTexCoords;\nuniform sampler2D texture;\n\nvoid main(void) {\n    vec4 yuv = texture2D(texture, outTexCoords);\ngl_FragColor=vec4(yuv.x+1.13983*(yuv.z-0.5), yuv.x-0.39465*(yuv.y-0.5)-0.58060*(yuv.z-0.5), yuv.x+2.03211*(yuv.y-0.5), 1.0);\n}\n\n";
        private static final String sSimpleVS = "attribute vec4 position;\nattribute vec2 texCoords;\nvarying vec2 outTexCoords;\n\nvoid main(void) {\n    outTexCoords = texCoords;\n    gl_Position = position;\n}\n\n";
        private EGL10 mEgl;
        private EGLConfig mEglConfig;
        private EGLContext mEglContext;
        private EGLDisplay mEglDisplay;
        private EGLSurface mEglSurface;
        private volatile boolean mFinished;
        private GL mGL;
        private final SurfaceTexture mSurface;
        private int texH;
        private int texW;

        RenderThread(SurfaceTexture surface) {
            this.mSurface = surface;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            initGL();
            float texX = (FFMpegVideoPlayer.this.width / getTextureSize(FFMpegVideoPlayer.this.width)) - 5.0E-4f;
            float texY = (FFMpegVideoPlayer.this.height / getTextureSize(FFMpegVideoPlayer.this.height)) - 5.0E-4f;
            float[] mTriangleVerticesData = {-1.0f, -1.0f, 0.0f, 0.0f, texY, 1.0f, -1.0f, 0.0f, texX, texY, -1.0f, 1.0f, 0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 0.0f, texX, 0.0f};
            FloatBuffer triangleVertices = ByteBuffer.allocateDirect(mTriangleVerticesData.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
            triangleVertices.put(mTriangleVerticesData).position(0);
            int texture = loadTexture();
            int program = buildProgram(sSimpleVS, sSimpleFS);
            int attribPosition = GLES20.glGetAttribLocation(program, "position");
            checkGlError();
            int attribTexCoords = GLES20.glGetAttribLocation(program, "texCoords");
            checkGlError();
            int uniformTexture = GLES20.glGetUniformLocation(program, "texture");
            checkGlError();
            GLES20.glActiveTexture(33984);
            GLES20.glBindTexture(3553, texture);
            GLES20.glUniform1i(uniformTexture, 0);
            checkGlError();
            GLES20.glUseProgram(program);
            checkGlError();
            GLES20.glEnableVertexAttribArray(attribPosition);
            checkGlError();
            GLES20.glEnableVertexAttribArray(attribTexCoords);
            checkGlError();
            GLES20.glUniform1i(uniformTexture, texture);
            checkGlError();
            while (!this.mFinished) {
                checkCurrent();
                GLES20.glClearColor(0.0f, 0.0f, 0.0f, 0.0f);
                checkGlError();
                GLES20.glClear(16384);
                checkGlError();
                GLES20.glActiveTexture(33984);
                GLES20.glBindTexture(3553, texture);
                GLES20.glUniform1i(uniformTexture, 0);
                FFMpegVideoPlayer.this.fillFrame();
                triangleVertices.position(0);
                GLES20.glVertexAttribPointer(attribPosition, 3, 5126, false, 20, (Buffer) triangleVertices);
                triangleVertices.position(3);
                GLES20.glVertexAttribPointer(attribTexCoords, 3, 5126, false, 20, (Buffer) triangleVertices);
                GLES20.glDrawArrays(5, 0, 4);
                if (!this.mEgl.eglSwapBuffers(this.mEglDisplay, this.mEglSurface)) {
                    finishGL();
                    return;
                }
                checkEglError();
            }
            finishGL();
        }

        private int getTextureSize(int size) {
            for (int i = 2; i < 10; i++) {
                if ((1 << i) > size) {
                    return 1 << i;
                }
            }
            return 512;
        }

        private int loadTexture() {
            int[] textures = new int[1];
            GLES20.glActiveTexture(33984);
            GLES20.glGenTextures(1, textures, 0);
            checkGlError();
            int texture = textures[0];
            GLES20.glBindTexture(3553, texture);
            checkGlError();
            GLES20.glTexParameteri(3553, 10241, 9729);
            GLES20.glTexParameteri(3553, 10240, 9729);
            GLES20.glTexParameteri(3553, 10242, 33071);
            GLES20.glTexParameteri(3553, 10243, 33071);
            int textureSize = getTextureSize(FFMpegVideoPlayer.this.width);
            this.texW = textureSize;
            int textureSize2 = getTextureSize(FFMpegVideoPlayer.this.height);
            this.texH = textureSize2;
            GLES20.glTexImage2D(3553, 0, 6408, textureSize, textureSize2, 0, 6408, 5121, null);
            checkGlError();
            return texture;
        }

        private int buildProgram(String vertex, String fragment) {
            int fragmentShader;
            int vertexShader = buildShader(vertex, 35633);
            if (vertexShader != 0 && (fragmentShader = buildShader(fragment, 35632)) != 0) {
                int program = GLES20.glCreateProgram();
                GLES20.glAttachShader(program, vertexShader);
                checkGlError();
                GLES20.glAttachShader(program, fragmentShader);
                checkGlError();
                GLES20.glLinkProgram(program);
                checkGlError();
                int[] status = new int[1];
                GLES20.glGetProgramiv(program, 35714, status, 0);
                if (status[0] != 1) {
                    String error = GLES20.glGetProgramInfoLog(program);
                    Log.d(LOG_TAG, "Error while linking program:\n" + error);
                    GLES20.glDeleteShader(vertexShader);
                    GLES20.glDeleteShader(fragmentShader);
                    GLES20.glDeleteProgram(program);
                    return 0;
                }
                return program;
            }
            return 0;
        }

        private int buildShader(String source, int type) {
            int shader = GLES20.glCreateShader(type);
            GLES20.glShaderSource(shader, source);
            checkGlError();
            GLES20.glCompileShader(shader);
            checkGlError();
            int[] status = new int[1];
            GLES20.glGetShaderiv(shader, 35713, status, 0);
            if (status[0] != 1) {
                String error = GLES20.glGetShaderInfoLog(shader);
                Log.d(LOG_TAG, "Error while compiling shader:\n" + error);
                GLES20.glDeleteShader(shader);
                return 0;
            }
            return shader;
        }

        private void checkEglError() {
            int error = this.mEgl.eglGetError();
            if (error != 12288) {
                Log.w(LOG_TAG, "EGL error = 0x" + Integer.toHexString(error));
            }
        }

        private void checkGlError() {
            int error = GLES20.glGetError();
            if (error != 0) {
                Log.w(LOG_TAG, "GL error = 0x" + Integer.toHexString(error));
            }
        }

        private void finishGL() {
            this.mEgl.eglDestroyContext(this.mEglDisplay, this.mEglContext);
            this.mEgl.eglDestroySurface(this.mEglDisplay, this.mEglSurface);
        }

        private void checkCurrent() {
            if ((!this.mEglContext.equals(this.mEgl.eglGetCurrentContext()) || !this.mEglSurface.equals(this.mEgl.eglGetCurrentSurface(12377))) && !this.mEgl.eglMakeCurrent(this.mEglDisplay, this.mEglSurface, this.mEglSurface, this.mEglContext)) {
                throw new RuntimeException("eglMakeCurrent failed " + GLUtils.getEGLErrorString(this.mEgl.eglGetError()));
            }
        }

        private void initGL() {
            if (this.mEgl == null) {
                this.mEgl = (EGL10) EGLContext.getEGL();
                this.mEglDisplay = this.mEgl.eglGetDisplay(EGL10.EGL_DEFAULT_DISPLAY);
                if (this.mEglDisplay == EGL10.EGL_NO_DISPLAY) {
                    throw new RuntimeException("eglGetDisplay failed " + GLUtils.getEGLErrorString(this.mEgl.eglGetError()));
                }
                int[] version = new int[2];
                if (!this.mEgl.eglInitialize(this.mEglDisplay, version)) {
                    throw new RuntimeException("eglInitialize failed " + GLUtils.getEGLErrorString(this.mEgl.eglGetError()));
                }
                this.mEglConfig = chooseEglConfig();
                if (this.mEglConfig == null) {
                    throw new RuntimeException("eglConfig not initialized");
                }
                this.mEglContext = createContext(this.mEgl, this.mEglDisplay, this.mEglConfig);
                this.mEglSurface = this.mEgl.eglCreateWindowSurface(this.mEglDisplay, this.mEglConfig, this.mSurface, null);
                if (this.mEglSurface == null || this.mEglSurface == EGL10.EGL_NO_SURFACE) {
                    int error = this.mEgl.eglGetError();
                    if (error == 12299) {
                        Log.e(LOG_TAG, "createWindowSurface returned EGL_BAD_NATIVE_WINDOW.");
                        return;
                    }
                    throw new RuntimeException("createWindowSurface failed " + GLUtils.getEGLErrorString(error));
                }
                if (!this.mEgl.eglMakeCurrent(this.mEglDisplay, this.mEglSurface, this.mEglSurface, this.mEglContext)) {
                    throw new RuntimeException("eglMakeCurrent failed " + GLUtils.getEGLErrorString(this.mEgl.eglGetError()));
                }
                this.mGL = this.mEglContext.getGL();
            }
        }

        EGLContext createContext(EGL10 egl, EGLDisplay eglDisplay, EGLConfig eglConfig) {
            int[] attrib_list = {EGL_CONTEXT_CLIENT_VERSION, 2, 12344};
            return egl.eglCreateContext(eglDisplay, eglConfig, EGL10.EGL_NO_CONTEXT, attrib_list);
        }

        private EGLConfig chooseEglConfig() {
            int[] configsCount = new int[1];
            EGLConfig[] configs = new EGLConfig[1];
            int[] configSpec = getConfig();
            if (!this.mEgl.eglChooseConfig(this.mEglDisplay, configSpec, configs, 1, configsCount)) {
                throw new IllegalArgumentException("eglChooseConfig failed " + GLUtils.getEGLErrorString(this.mEgl.eglGetError()));
            }
            if (configsCount[0] > 0) {
                return configs[0];
            }
            return null;
        }

        private int[] getConfig() {
            return new int[]{12352, 4, 12324, 8, 12323, 8, 12322, 8, 12321, 8, 12325, 0, 12326, 0, 12344};
        }

        void finish() {
            this.mFinished = true;
        }
    }
}

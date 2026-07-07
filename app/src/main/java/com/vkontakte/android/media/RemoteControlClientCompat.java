package com.vkontakte.android.media;

import android.app.PendingIntent;
import android.graphics.Bitmap;
import android.os.Looper;
import com.vkontakte.android.Log;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/* JADX INFO: loaded from: classes.dex */
public class RemoteControlClientCompat {
    private static final String TAG = "RemoteControlCompat";
    private static boolean sHasRemoteControlAPIs;
    private static Method sRCCEditMetadataMethod;
    private static Method sRCCSetPlayStateMethod;
    private static Method sRCCSetTransportControlFlags;
    private static Class sRemoteControlClientClass;
    private Object mActualRemoteControlClient;

    static {
        sHasRemoteControlAPIs = false;
        try {
            try {
                ClassLoader classLoader = RemoteControlClientCompat.class.getClassLoader();
                sRemoteControlClientClass = getActualRemoteControlClientClass(classLoader);
                for (Field field : RemoteControlClientCompat.class.getFields()) {
                    try {
                        Field realField = sRemoteControlClientClass.getField(field.getName());
                        Object realValue = realField.get(null);
                        field.set(null, realValue);
                    } catch (IllegalAccessException e) {
                        Log.w(TAG, "Error trying to pull field value for: " + field.getName() + " " + e.getMessage());
                    } catch (IllegalArgumentException e2) {
                        Log.w(TAG, "Error trying to pull field value for: " + field.getName() + " " + e2.getMessage());
                    } catch (NoSuchFieldException e3) {
                        Log.w(TAG, "Could not get real field: " + field.getName());
                    }
                }
                sRCCEditMetadataMethod = sRemoteControlClientClass.getMethod("editMetadata", Boolean.TYPE);
                sRCCSetPlayStateMethod = sRemoteControlClientClass.getMethod("setPlaybackState", Integer.TYPE);
                sRCCSetTransportControlFlags = sRemoteControlClientClass.getMethod("setTransportControlFlags", Integer.TYPE);
                sHasRemoteControlAPIs = true;
            } catch (ClassNotFoundException e4) {
            } catch (NoSuchMethodException e5) {
            } catch (SecurityException e6) {
            }
        } catch (IllegalArgumentException e7) {
        }
    }

    public static Class getActualRemoteControlClientClass(ClassLoader classLoader) throws ClassNotFoundException {
        return classLoader.loadClass("android.media.RemoteControlClient");
    }

    public RemoteControlClientCompat(PendingIntent pendingIntent) {
        if (sHasRemoteControlAPIs) {
            try {
                this.mActualRemoteControlClient = sRemoteControlClientClass.getConstructor(PendingIntent.class).newInstance(pendingIntent);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    public RemoteControlClientCompat(PendingIntent pendingIntent, Looper looper) {
        if (sHasRemoteControlAPIs) {
            try {
                this.mActualRemoteControlClient = sRemoteControlClientClass.getConstructor(PendingIntent.class, Looper.class).newInstance(pendingIntent, looper);
            } catch (Exception e) {
                Log.e(TAG, "Error creating new instance of " + sRemoteControlClientClass.getName(), e);
            }
        }
    }

    public class MetadataEditorCompat {
        public static final int METADATA_KEY_ARTWORK = 100;
        private Object mActualMetadataEditor;
        private Method mApplyMethod;
        private Method mClearMethod;
        private Method mPutBitmapMethod;
        private Method mPutLongMethod;
        private Method mPutStringMethod;

        private MetadataEditorCompat(Object actualMetadataEditor) {
            if (!RemoteControlClientCompat.sHasRemoteControlAPIs || actualMetadataEditor != null) {
                if (RemoteControlClientCompat.sHasRemoteControlAPIs) {
                    Class<?> cls = actualMetadataEditor.getClass();
                    try {
                        this.mPutStringMethod = cls.getMethod("putString", Integer.TYPE, String.class);
                        this.mPutBitmapMethod = cls.getMethod("putBitmap", Integer.TYPE, Bitmap.class);
                        this.mPutLongMethod = cls.getMethod("putLong", Integer.TYPE, Long.TYPE);
                        this.mClearMethod = cls.getMethod("clear", new Class[0]);
                        this.mApplyMethod = cls.getMethod("apply", new Class[0]);
                    } catch (Exception e) {
                        throw new RuntimeException(e.getMessage(), e);
                    }
                }
                this.mActualMetadataEditor = actualMetadataEditor;
                return;
            }
            throw new IllegalArgumentException("Remote Control API's exist, should not be given a null MetadataEditor");
        }

        public MetadataEditorCompat putString(int key, String value) {
            if (RemoteControlClientCompat.sHasRemoteControlAPIs) {
                try {
                    this.mPutStringMethod.invoke(this.mActualMetadataEditor, Integer.valueOf(key), value);
                } catch (Exception e) {
                    throw new RuntimeException(e.getMessage(), e);
                }
            }
            return this;
        }

        public MetadataEditorCompat putBitmap(int key, Bitmap bitmap) {
            if (RemoteControlClientCompat.sHasRemoteControlAPIs) {
                try {
                    this.mPutBitmapMethod.invoke(this.mActualMetadataEditor, Integer.valueOf(key), bitmap);
                } catch (Exception e) {
                    throw new RuntimeException(e.getMessage(), e);
                }
            }
            return this;
        }

        public MetadataEditorCompat putLong(int key, long value) {
            if (RemoteControlClientCompat.sHasRemoteControlAPIs) {
                try {
                    this.mPutLongMethod.invoke(this.mActualMetadataEditor, Integer.valueOf(key), Long.valueOf(value));
                } catch (Exception e) {
                    throw new RuntimeException(e.getMessage(), e);
                }
            }
            return this;
        }

        public void clear() {
            if (RemoteControlClientCompat.sHasRemoteControlAPIs) {
                try {
                    this.mClearMethod.invoke(this.mActualMetadataEditor, (Object[]) null);
                } catch (Exception e) {
                    throw new RuntimeException(e.getMessage(), e);
                }
            }
        }

        public void apply() {
            if (RemoteControlClientCompat.sHasRemoteControlAPIs) {
                try {
                    this.mApplyMethod.invoke(this.mActualMetadataEditor, (Object[]) null);
                } catch (Exception e) {
                    throw new RuntimeException(e.getMessage(), e);
                }
            }
        }
    }

    public MetadataEditorCompat editMetadata(boolean startEmpty) {
        Object objInvoke;
        if (sHasRemoteControlAPIs) {
            try {
                objInvoke = sRCCEditMetadataMethod.invoke(this.mActualRemoteControlClient, Boolean.valueOf(startEmpty));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        } else {
            objInvoke = null;
        }
        return new MetadataEditorCompat(objInvoke);
    }

    public void setPlaybackState(int state) {
        if (sHasRemoteControlAPIs) {
            try {
                sRCCSetPlayStateMethod.invoke(this.mActualRemoteControlClient, Integer.valueOf(state));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    public void setTransportControlFlags(int transportControlFlags) {
        if (sHasRemoteControlAPIs) {
            try {
                sRCCSetTransportControlFlags.invoke(this.mActualRemoteControlClient, Integer.valueOf(transportControlFlags));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    public final Object getActualRemoteControlClientObject() {
        return this.mActualRemoteControlClient;
    }
}

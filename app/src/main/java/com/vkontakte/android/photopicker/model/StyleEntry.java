package com.vkontakte.android.photopicker.model;

import android.graphics.RectF;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;
import android.util.Base64;
import com.vkontakte.android.photopicker.core.Logger;
import com.vkontakte.android.photopicker.utils.StreamUtils;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Iterator;
import java.util.LinkedList;

/* JADX INFO: loaded from: classes.dex */
public class StyleEntry implements Parcelable {
    public static final Parcelable.Creator<StyleEntry> CREATOR = new Parcelable.Creator<StyleEntry>() { // from class: com.vkontakte.android.photopicker.model.StyleEntry.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public StyleEntry createFromParcel(Parcel source) {
            return new StyleEntry(source);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public StyleEntry[] newArray(int size) {
            return new StyleEntry[size];
        }
    };
    private static final long SERIALIZE_PRECISION = 1000000;
    private final int CROP_FLAG;
    private final int ENHANCE_FLAG;
    private final int FILTER_FLAG;
    private final int ROTATION_FLAG;
    private final int TEXT_FLAG;
    public boolean enhanced;
    public int filterId;
    public final LinkedList<GeometryOperation> geometryOperations;
    public String hiddenText;
    public String text;

    public enum GeometryOperationType {
        ROTATE,
        CROP
    }

    public static StyleEntry getDefaultInstance() {
        return new StyleEntry();
    }

    public String serializeToString() {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            if (isFilter()) {
                StreamUtils.writeInt(baos, 1);
                StreamUtils.writeInt(baos, this.filterId);
            }
            if (isEnhanced()) {
                StreamUtils.writeInt(baos, 2);
                StreamUtils.writeBool(baos, true);
            }
            if (isText()) {
                StreamUtils.writeInt(baos, 3);
                StreamUtils.writeString(baos, this.text);
            }
            if (this.geometryOperations.size() > 0) {
                for (GeometryOperation go : this.geometryOperations) {
                    if (go.type == GeometryOperationType.ROTATE) {
                        StreamUtils.writeInt(baos, 4);
                    } else if (go.type == GeometryOperationType.CROP) {
                        StreamUtils.writeInt(baos, 5);
                        StreamUtils.writeLongArray(baos, new long[]{(long) (go.data.left * 1000000.0f), (long) (go.data.top * 1000000.0f), (long) (go.data.right * 1000000.0f), (long) (go.data.bottom * 1000000.0f)});
                    }
                }
            }
            return Base64.encodeToString(baos.toByteArray(), 0);
        } catch (Exception e) {
            return null;
        }
    }

    public void deserializeFromString(String s) {
        try {
            ByteArrayInputStream bais = new ByteArrayInputStream(Base64.decode(s, 0));
            deserialize(bais);
            bais.close();
        } catch (Exception e) {
            Logger.e("StyleEntry", "", e);
        }
    }

    private void deserialize(ByteArrayInputStream bais) {
        try {
            int what = StreamUtils.readInt(bais);
            switch (what) {
                case 1:
                    this.filterId = StreamUtils.readInt(bais);
                    break;
                case 2:
                    this.enhanced = StreamUtils.readBool(bais);
                    break;
                case 3:
                    this.text = StreamUtils.readString(bais);
                    break;
                case 4:
                    this.geometryOperations.add(GeometryOperation.getRotationInstance());
                    break;
                case 5:
                    long[] cropData = StreamUtils.readLongArray(bais);
                    this.geometryOperations.add(GeometryOperation.getCropInstance(new RectF(cropData[0] / 1000000.0f, cropData[1] / 1000000.0f, cropData[2] / 1000000.0f, cropData[3] / 1000000.0f)));
                    break;
            }
            if (bais.available() != 0) {
                deserialize(bais);
            }
        } catch (Exception e) {
            Logger.e("StyleEntry", "", e);
        }
    }

    public boolean isDefaultInstance() {
        return this.filterId == 0 && !this.enhanced && TextUtils.isEmpty(this.text) && this.geometryOperations.size() == 0;
    }

    public boolean isFilter() {
        return this.filterId != 0;
    }

    public boolean isEnhanced() {
        return this.enhanced;
    }

    public boolean isText() {
        return !TextUtils.isEmpty(this.text);
    }

    public boolean isGeomertyOperation() {
        return this.geometryOperations.size() > 0;
    }

    public boolean isRotate() {
        clearReduntantRotation();
        return containsGeometryOperation(GeometryOperationType.ROTATE);
    }

    public boolean isCrop() {
        return containsGeometryOperation(GeometryOperationType.CROP);
    }

    public void hideText() {
        this.hiddenText = this.text;
        this.text = null;
    }

    public void unhideText() {
        this.text = this.hiddenText;
        this.hiddenText = null;
    }

    public void rotate() {
        this.geometryOperations.add(GeometryOperation.getRotationInstance());
        clearReduntantRotation();
    }

    public void crop(RectF cropData) {
        dropCrop();
        this.geometryOperations.add(GeometryOperation.getCropInstance(cropData));
        clearReduntantRotation();
    }

    public void dropCrop() {
        Iterator<GeometryOperation> it2 = this.geometryOperations.iterator();
        while (it2.hasNext()) {
            GeometryOperation go = it2.next();
            if (go.type == GeometryOperationType.CROP) {
                it2.remove();
                return;
            }
        }
    }

    public boolean containsGeometryOperation(GeometryOperationType geometryOperationType) {
        for (GeometryOperation go : this.geometryOperations) {
            if (go.type == geometryOperationType) {
                return true;
            }
        }
        return false;
    }

    private void clearReduntantRotation() {
        if (this.geometryOperations.size() >= 4) {
            for (int i = 0; i < this.geometryOperations.size() - 3; i++) {
                if (this.geometryOperations.get(i).type == GeometryOperationType.ROTATE && this.geometryOperations.get(i + 1).type == GeometryOperationType.ROTATE && this.geometryOperations.get(i + 2).type == GeometryOperationType.ROTATE && this.geometryOperations.get(i + 3).type == GeometryOperationType.ROTATE) {
                    this.geometryOperations.remove(i);
                    this.geometryOperations.remove(i);
                    this.geometryOperations.remove(i);
                    this.geometryOperations.remove(i);
                    return;
                }
            }
        }
    }

    public void clear() {
        this.filterId = 0;
        this.enhanced = false;
        this.text = null;
        this.hiddenText = null;
        this.geometryOperations.clear();
    }

    public static class GeometryOperation implements Parcelable {
        public static final Parcelable.Creator<GeometryOperation> CREATOR = new Parcelable.Creator<GeometryOperation>() { // from class: com.vkontakte.android.photopicker.model.StyleEntry.GeometryOperation.1
            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public GeometryOperation createFromParcel(Parcel source) {
                return new GeometryOperation(source);
            }

            /* JADX WARN: Can't rename method to resolve collision */
            @Override // android.os.Parcelable.Creator
            public GeometryOperation[] newArray(int size) {
                return new GeometryOperation[size];
            }
        };
        public final RectF data;
        public final GeometryOperationType type;

        private GeometryOperation(GeometryOperationType type, RectF data) {
            this.type = type;
            this.data = data;
        }

        public static GeometryOperation getRotationInstance() {
            return new GeometryOperation(GeometryOperationType.ROTATE, (RectF) null);
        }

        public static GeometryOperation getCropInstance(RectF cropData) {
            return new GeometryOperation(GeometryOperationType.CROP, cropData);
        }

        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            GeometryOperation that = (GeometryOperation) o;
            if (this.data == null ? that.data != null : !this.data.equals(that.data)) {
                return false;
            }
            return this.type == that.type;
        }

        public int hashCode() {
            int result = this.type != null ? this.type.hashCode() : 0;
            return (result * 31) + (this.data != null ? this.data.hashCode() : 0);
        }

        public String toString() {
            return "GeometryOperation{type=" + this.type + ", data=" + this.data + '}';
        }

        @Override // android.os.Parcelable
        public int describeContents() {
            return 0;
        }

        @Override // android.os.Parcelable
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeInt(this.type == null ? -1 : this.type.ordinal());
            dest.writeParcelable(this.data, 0);
        }

        private GeometryOperation(Parcel in) {
            int tmpType = in.readInt();
            this.type = tmpType == -1 ? null : GeometryOperationType.values()[tmpType];
            this.data = (RectF) in.readParcelable(RectF.class.getClassLoader());
        }
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.filterId);
        dest.writeByte(this.enhanced ? (byte) 1 : (byte) 0);
        dest.writeString(this.text);
        dest.writeString(this.hiddenText);
        dest.writeList(this.geometryOperations);
    }

    public StyleEntry() {
        this.FILTER_FLAG = 1;
        this.filterId = 0;
        this.ENHANCE_FLAG = 2;
        this.enhanced = false;
        this.TEXT_FLAG = 3;
        this.text = null;
        this.hiddenText = null;
        this.ROTATION_FLAG = 4;
        this.CROP_FLAG = 5;
        this.geometryOperations = new LinkedList<>();
    }

    private StyleEntry(Parcel in) {
        this.FILTER_FLAG = 1;
        this.filterId = 0;
        this.ENHANCE_FLAG = 2;
        this.enhanced = false;
        this.TEXT_FLAG = 3;
        this.text = null;
        this.hiddenText = null;
        this.ROTATION_FLAG = 4;
        this.CROP_FLAG = 5;
        this.geometryOperations = new LinkedList<>();
        this.filterId = in.readInt();
        this.enhanced = in.readByte() != 0;
        this.text = in.readString();
        this.hiddenText = in.readString();
        in.readList(this.geometryOperations, null);
    }
}

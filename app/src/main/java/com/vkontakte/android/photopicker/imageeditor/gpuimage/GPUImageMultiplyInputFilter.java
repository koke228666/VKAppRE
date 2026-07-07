package com.vkontakte.android.photopicker.imageeditor.gpuimage;

import android.graphics.Bitmap;
import android.opengl.GLES20;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class GPUImageMultiplyInputFilter extends GPUImageFilter {
    private static final int[] ACTIVE_TEXTURE = {33987, 33988, 33989, 33990, 33991};
    public final ArrayList<InputImageContainer> inputImages;

    private static int getGLTextureUnitNumber(int texture) {
        return texture - 33984;
    }

    public GPUImageMultiplyInputFilter(String fragmentShader) {
        super(GPUImageFilter.NO_FILTER_VERTEX_SHADER, fragmentShader);
        this.inputImages = new ArrayList<>();
        setRotation(Rotation.NORMAL, false, false);
    }

    @Override // com.vkontakte.android.photopicker.imageeditor.gpuimage.GPUImageFilter
    public void onInit() {
        super.onInit();
        for (int i = 0; i < this.inputImages.size(); i++) {
            InputImageContainer iic = this.inputImages.get(i);
            iic.textureCoordinateAttribute = GLES20.glGetAttribLocation(getProgram(), "inputTextureCoordinate" + (i + 2));
            iic.filterInputTextureUniform = GLES20.glGetUniformLocation(getProgram(), "inputImageTexture" + (i + 2));
            GLES20.glEnableVertexAttribArray(iic.textureCoordinateAttribute);
            if ((iic.bitmap != null && !iic.bitmap.isRecycled()) || (iic.ints != null && iic.size != null)) {
                addOnDraw(iic, i);
            }
        }
    }

    public void addBitmap(Bitmap bitmap) {
        if (this.inputImages.size() == 5) {
            throw new RuntimeException();
        }
        if (bitmap == null || !bitmap.isRecycled()) {
            InputImageContainer container = new InputImageContainer();
            container.bitmap = bitmap;
            container.textureCoordinatesBuffer = getRotationBuffer(Rotation.NORMAL, false, false);
            this.inputImages.add(container);
        }
    }

    public void addBitmap(IntBuffer ints, Size size) {
        if (this.inputImages.size() == 5) {
            throw new RuntimeException();
        }
        InputImageContainer container = new InputImageContainer();
        container.ints = ints;
        container.size = size;
        container.textureCoordinatesBuffer = getRotationBuffer(Rotation.NORMAL, false, false);
        this.inputImages.add(container);
    }

    private void addOnDraw(final InputImageContainer container, final int position) {
        runOnDraw(new Runnable() { // from class: com.vkontakte.android.photopicker.imageeditor.gpuimage.GPUImageMultiplyInputFilter.1
            @Override // java.lang.Runnable
            public void run() {
                if (container.filterSourceTexture == -1) {
                    GLES20.glActiveTexture(GPUImageMultiplyInputFilter.ACTIVE_TEXTURE[position]);
                    if (container.bitmap != null) {
                        container.filterSourceTexture = OpenGlUtils.loadTexture(container.bitmap, -1, false);
                    } else if (container.ints != null && container.size != null) {
                        container.filterSourceTexture = OpenGlUtils.loadTexture(container.ints, container.size, -1);
                    }
                }
            }
        });
    }

    @Override // com.vkontakte.android.photopicker.imageeditor.gpuimage.GPUImageFilter
    public void onDestroy() {
        super.onDestroy();
        for (InputImageContainer iic : this.inputImages) {
            GLES20.glDeleteTextures(1, new int[]{iic.filterSourceTexture}, 0);
            iic.filterSourceTexture = -1;
        }
    }

    @Override // com.vkontakte.android.photopicker.imageeditor.gpuimage.GPUImageFilter
    protected void onDrawArraysPre() {
        for (int i = 0; i < this.inputImages.size(); i++) {
            InputImageContainer iic = this.inputImages.get(i);
            GLES20.glEnableVertexAttribArray(iic.textureCoordinateAttribute);
            GLES20.glActiveTexture(ACTIVE_TEXTURE[i]);
            GLES20.glBindTexture(3553, iic.filterSourceTexture);
            GLES20.glUniform1i(iic.filterInputTextureUniform, getGLTextureUnitNumber(ACTIVE_TEXTURE[i]));
            iic.textureCoordinatesBuffer.position(0);
            GLES20.glVertexAttribPointer(iic.textureCoordinateAttribute, 2, 5126, false, 0, (Buffer) iic.textureCoordinatesBuffer);
        }
    }

    public void setRotation(Rotation rotation, boolean flipHorizontal, boolean flipVertical) {
        for (InputImageContainer iic : this.inputImages) {
            iic.textureCoordinatesBuffer = getRotationBuffer(rotation, flipHorizontal, flipVertical);
        }
    }

    private ByteBuffer getRotationBuffer(Rotation rotation, boolean flipHorizontal, boolean flipVertical) {
        float[] buffer = TextureRotationUtil.getRotation(rotation, flipHorizontal, flipVertical);
        ByteBuffer bBuffer = ByteBuffer.allocateDirect(32).order(ByteOrder.nativeOrder());
        FloatBuffer fBuffer = bBuffer.asFloatBuffer();
        fBuffer.put(buffer);
        fBuffer.flip();
        return bBuffer;
    }

    private static class InputImageContainer {
        Bitmap bitmap;
        int filterInputTextureUniform;
        int filterSourceTexture;
        IntBuffer ints;
        Size size;
        int textureCoordinateAttribute;
        ByteBuffer textureCoordinatesBuffer;

        private InputImageContainer() {
            this.filterSourceTexture = -1;
        }
    }
}

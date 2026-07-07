package com.vkontakte.android.photopicker.imageeditor;

import com.vkontakte.android.photopicker.imageeditor.gpuimage.GPUImageFilter;
import com.vkontakte.android.photopicker.imageeditor.gpuimage.GPUImageMultiplyInputFilter;

/* JADX INFO: loaded from: classes.dex */
public class Filter {
    public final String filterName;
    protected GPUImageFilter gpuImageFilter;
    public final int previewResId;
    public final String shortName;
    public final String[] textures;

    public Filter(String filterName, String shortName, int previewResId, String... textures) {
        this.filterName = filterName;
        this.shortName = shortName;
        this.previewResId = previewResId;
        this.textures = textures;
    }

    public GPUImageFilter getGPUImageFilter() {
        GPUImageMultiplyInputFilter filter = new GPUImageMultiplyInputFilter(FilterResourceProvider.getShader(this));
        for (String textureName : this.textures) {
            filter.addBitmap(FilterResourceProvider.getTexture(this, textureName));
        }
        return filter;
    }
}

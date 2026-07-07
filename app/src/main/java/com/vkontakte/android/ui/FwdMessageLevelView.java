package com.vkontakte.android.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import com.vkontakte.android.Global;

/* JADX INFO: loaded from: classes.dex */
public class FwdMessageLevelView extends View {
    private int level;
    private Paint paint;

    public FwdMessageLevelView(Context context) {
        super(context);
        this.level = 1;
        init();
    }

    public FwdMessageLevelView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.level = 1;
        init();
    }

    public FwdMessageLevelView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.level = 1;
        init();
    }

    public void init() {
        this.paint = new Paint();
        this.paint.setColor(-2136100685);
    }

    @Override // android.view.View
    public void onMeasure(int wms, int hms) {
        setMeasuredDimension(this.level * Global.scale(6.0f), View.MeasureSpec.getSize(hms));
    }

    public void setLevel(int l) {
        this.level = l;
    }

    @Override // android.view.View
    public void onDraw(Canvas c) {
        for (int i = 0; i < this.level; i++) {
            c.drawRect(Global.scale(6.0f) * i, 0.0f, (Global.scale(6.0f) * i) + Global.scale(2.0f), c.getHeight(), this.paint);
        }
    }
}

package com.kdss.portal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

/** Reusable circular attendance indicator, rendered at native device resolution. */
public class AttendanceRingView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bounds = new RectF();
    private int percent;
    public AttendanceRingView(Context c, AttributeSet a) { super(c,a); setPercent(0); }
    public AttendanceRingView(Context c) { this(c,null); }
    public void setPercent(int value) {
        percent=value<0?-1:Math.min(100,value);
        setContentDescription(percent<0?"Attendance unavailable":percent+" percent attendance"); invalidate();
    }
    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        float side=Math.min(getWidth(),getHeight());
        float stroke=side*0.085f, cx=getWidth()/2f, cy=getHeight()/2f;
        float radius=(side-stroke)/2f-2;
        if(radius<=0)return;
        bounds.set(cx-radius,cy-radius,cx+radius,cy+radius);
        paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(stroke); paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(0xffEDEEF5); c.drawCircle(cx,cy,radius,paint);
        paint.setColor(0xff24965D); if(percent>0)c.drawArc(bounds,-90,360f*percent/100,false,paint);
        paint.setStyle(Paint.Style.FILL);paint.setColor(0xff171744);paint.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));paint.setTextAlign(Paint.Align.CENTER);paint.setTextSize(side*0.235f);
        c.drawText(percent<0?"—":percent+"%",cx,cy-(paint.ascent()+paint.descent())/2,paint);
    }
}

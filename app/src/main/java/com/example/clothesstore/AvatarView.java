package com.example.clothesstore;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.view.View;

import java.util.Locale;

class AvatarView extends View {
    private final int size;
    private final int color;
    private final Bitmap bitmap;
    private final String userName;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    AvatarView(Context context, int size, Bitmap bitmap, String userName, int color) {
        super(context);
        this.size = size;
        this.bitmap = bitmap;
        this.userName = userName;
        this.color = color;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float radius = size / 2f;
        if (bitmap != null) {
            Bitmap scaled = Bitmap.createScaledBitmap(bitmap, size, size, true);
            Path circle = new Path();
            circle.addCircle(radius, radius, radius, Path.Direction.CW);
            canvas.save();
            canvas.clipPath(circle);
            canvas.drawBitmap(scaled, 0, 0, paint);
            canvas.restore();
            return;
        }
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        canvas.drawCircle(radius, radius, radius, paint);
        paint.setColor(Color.WHITE);
        paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(size > dp(70) ? dp(34) : dp(18));
        Paint.FontMetrics metrics = paint.getFontMetrics();
        String initial = userName.substring(0, 1).toUpperCase(Locale.ROOT);
        canvas.drawText(initial, radius, radius - (metrics.ascent + metrics.descent) / 2f, paint);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}

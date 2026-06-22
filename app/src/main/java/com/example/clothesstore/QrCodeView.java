package com.example.clothesstore;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

class QrCodeView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    QrCodeView(Context context) {
        super(context);
        setBackgroundColor(Color.WHITE);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int size = Math.min(getWidth(), getHeight());
        int modules = 25;
        int cell = size / modules;
        int left = (getWidth() - cell * modules) / 2;
        int top = (getHeight() - cell * modules) / 2;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.WHITE);
        canvas.drawRect(0, 0, getWidth(), getHeight(), paint);
        paint.setColor(Color.BLACK);
        drawFinder(canvas, left, top, cell);
        drawFinder(canvas, left + cell * 18, top, cell);
        drawFinder(canvas, left, top + cell * 18, cell);
        for (int row = 0; row < modules; row++) {
            for (int col = 0; col < modules; col++) {
                boolean finder = (row < 7 && col < 7) || (row < 7 && col > 17) || (row > 17 && col < 7);
                boolean pattern = ((row * 7 + col * 11 + row * col) % 5 == 0)
                        || ((row + col * 2) % 7 == 0)
                        || (row % 6 == 0 && col % 3 == 0);
                if (!finder && pattern) {
                    canvas.drawRect(left + col * cell, top + row * cell, left + (col + 1) * cell, top + (row + 1) * cell, paint);
                }
            }
        }
    }

    private void drawFinder(Canvas canvas, int left, int top, int cell) {
        canvas.drawRect(left, top, left + cell * 7, top + cell * 7, paint);
        paint.setColor(Color.WHITE);
        canvas.drawRect(left + cell, top + cell, left + cell * 6, top + cell * 6, paint);
        paint.setColor(Color.BLACK);
        canvas.drawRect(left + cell * 2, top + cell * 2, left + cell * 5, top + cell * 5, paint);
    }
}

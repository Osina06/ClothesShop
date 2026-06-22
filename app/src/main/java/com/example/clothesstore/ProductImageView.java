package com.example.clothesstore;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.widget.ImageView;

class ProductImageView extends ImageView {
    ProductImageView(Context context, Product product, int cardColor) {
        super(context);
        setBackground(rounded(cardColor, dp(12)));
        setScaleType(ScaleType.FIT_CENTER);
        setAdjustViewBounds(true);
        setPadding(dp(4), dp(4), dp(4), dp(4));
        load(product.images[0]);
    }

    void load(String imageName) {
        if (imageName.startsWith("res:")) {
            int resourceId = getResources().getIdentifier(imageName.substring(4), "drawable", getContext().getPackageName());
            if (resourceId != 0) {
                setImageResource(resourceId);
            }
        }
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}

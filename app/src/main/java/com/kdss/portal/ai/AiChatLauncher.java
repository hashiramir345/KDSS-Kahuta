package com.kdss.portal.ai;

import android.app.Activity;
import android.content.Intent;
import android.view.Gravity;
import android.widget.Button;
import android.widget.FrameLayout;

public class AiChatLauncher {

    public static void attach(
        Activity activity,
        FrameLayout root
    ) {

        Button aiButton = new Button(activity);

        aiButton.setText("AI");

        aiButton.setTextColor(0xFFFFFFFF);
        aiButton.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                0xFF1267A5
            )
        );

        float density=activity.getResources().getDisplayMetrics().density;
        FrameLayout.LayoutParams params =
            new FrameLayout.LayoutParams(
                Math.round(56*density),
                Math.round(56*density),
                Gravity.BOTTOM | Gravity.END
            );

        params.setMargins(Math.round(16*density),Math.round(16*density),Math.round(20*density),Math.round(24*density));

        root.addView(aiButton, params);

        aiButton.setOnClickListener(v -> {

            Intent intent = new Intent(
                activity,
                AiChatActivity.class
            );

            activity.startActivity(intent);
        });
    }
}

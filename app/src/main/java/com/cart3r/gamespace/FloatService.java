package com.cart3r.gamespace;

import android.app.*;
import android.content.*;
import android.graphics.PixelFormat;
import android.os.*;
import android.view.*;
import android.webkit.WebView;
import android.widget.*;

public class FloatService extends Service {
    private WindowManager wm;
    private LinearLayout box;
    private WebView web;

    @Override public IBinder onBind(Intent i) { return null; }

    @Override public void onCreate() {
        super.onCreate();
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("float", "Panel mengambang", NotificationManager.IMPORTANCE_LOW));
        startForeground(1, new Notification.Builder(this, "float")
                .setSmallIcon(android.R.drawable.ic_menu_view)
                .setContentTitle("Panel Game Space aktif").build());
        if (!android.provider.Settings.canDrawOverlays(this)) { stopSelf(); return; }

        float dp = getResources().getDisplayMetrics().density;
        wm = getSystemService(WindowManager.class);
        final WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                (int) (170 * dp), WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.LEFT;
        p.y = (int) (80 * dp);

        box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        TextView bar = new TextView(this);
        bar.setText("Geser · ketuk untuk kecilkan");
        bar.setTextColor(0xffffffff);
        bar.setBackgroundColor(0xff7a0f1f);
        bar.setTextSize(11);
        bar.setPadding(16, 16, 16, 16);

        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.loadUrl("file:///android_asset/float.html");
        box.addView(bar);
        box.addView(web, new LinearLayout.LayoutParams(-1, (int) (110 * dp)));

        bar.setOnTouchListener(new View.OnTouchListener() {
            float downX, downY; int startX, startY; boolean moved;
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    downX = e.getRawX(); downY = e.getRawY(); startX = p.x; startY = p.y; moved = false;
                } else if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    int dx = (int) (e.getRawX() - downX), dy = (int) (e.getRawY() - downY);
                    if (Math.abs(dx) > 12 || Math.abs(dy) > 12) moved = true;
                    if (moved) { p.x = startX + dx; p.y = startY + dy; wm.updateViewLayout(box, p); }
                } else if (e.getAction() == MotionEvent.ACTION_UP && !moved) {
                    web.setVisibility(web.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
                }
                return true;
            }
        });
        wm.addView(box, p);
    }

    @Override public void onDestroy() {
        if (box != null && box.isAttachedToWindow()) wm.removeView(box);
        if (web != null) web.destroy();
        super.onDestroy();
    }
}

package com.example.countdownwp;
import android.graphics.Canvas;
import android.os.Handler;
import android.os.Looper;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;
import android.view.View;
import android.webkit.WebView;

public class WebWallpaperService extends WallpaperService {
    @Override public Engine onCreateEngine() { return new E(); }

    class E extends Engine {
        WebView web;
        final Handler h = new Handler(Looper.getMainLooper());
        boolean visible;
        int w, hgt;
        final Runnable tick = new Runnable() {
            @Override public void run() {
                draw();
                if (visible) h.postDelayed(this, 50);
            }
        };

        @Override public void onCreate(SurfaceHolder s) {
            super.onCreate(s);
            web = new WebView(WebWallpaperService.this);
            web.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
            web.setBackgroundColor(0xFF000000);
            web.getSettings().setJavaScriptEnabled(true);
            web.loadUrl("file:///android_asset/index.html");
        }
        @Override public void onSurfaceChanged(SurfaceHolder s, int f, int width, int height) {
            super.onSurfaceChanged(s, f, width, height);
            w = width; hgt = height;
            web.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(hgt, View.MeasureSpec.EXACTLY));
            web.layout(0, 0, w, hgt);
        }
        @Override public void onVisibilityChanged(boolean v) {
            visible = v;
            h.removeCallbacks(tick);
            if (v) { web.onResume(); web.reload(); h.post(tick); }
            else web.onPause();
        }
        void draw() {
            SurfaceHolder s = getSurfaceHolder();
            Canvas c = null;
            try {
                c = s.lockCanvas();
                if (c != null) web.draw(c);
            } catch (Exception ignored) {
            } finally { if (c != null) s.unlockCanvasAndPost(c); }
        }
        @Override public void onDestroy() {
            h.removeCallbacks(tick);
            web.destroy();
            super.onDestroy();
        }
    }
}

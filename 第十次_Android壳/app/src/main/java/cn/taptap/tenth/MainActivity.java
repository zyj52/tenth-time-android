package cn.taptap.tenth;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * 《第十次》纯离线 WebView 壳。
 * 设计约束：
 *  - 不声明 INTERNET 权限，从系统层保证零联网；
 *  - 必须开 DOM storage，否则 localStorage 存档不工作；
 *  - 页面被系统回收前强制调用游戏内 saveCheckpoint(true) 落盘；
 *  - 竖屏锁定 + configChanges，避免旋转重建导致 WebView 重载。
 */
public class MainActivity extends Activity {
    private WebView web;

    @SuppressLint("SetJavaScriptEnabled")
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                             WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_main);

        web = findViewById(R.id.web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);            // 存档必需
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(false);
        s.setBlockNetworkLoads(true);            // 双保险：页面不得发起网络加载
        s.setCacheMode(WebSettings.LOAD_NO_CACHE);
        s.setUseWideViewPort(false);
        s.setLoadWithOverviewMode(false);
        s.setMediaPlaybackRequiresUserGesture(false);
        web.setWebViewClient(new WebViewClient());
        web.setBackgroundColor(0xFF080B12);
        web.loadUrl("file:///android_asset/game.html");
    }

    @Override protected void onPause() {
        flushSave();
        super.onPause();
    }

    @Override public void onBackPressed() {
        flushSave();
        finish();
    }

    @Override protected void onDestroy() {
        if (web != null) { web.destroy(); web = null; }
        super.onDestroy();
    }

    private void flushSave() {
        if (web == null) return;
        // 游戏内 v1.11/v1.12 暴露的强制落盘函数；页面未就绪时静默忽略
        web.evaluateJavascript("try{saveCheckpoint(true)}catch(e){}", null);
    }
}

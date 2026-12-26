package com.night.ludo;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.webkit.*;
import java.util.Locale;

public class MainActivity extends Activity {
  private WebView web; private TextToSpeech tts; private ValueCallback<Uri[]> picker;
  @Override public void onCreate(Bundle b) {
    super.onCreate(b);
    requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO}, 1);
    tts = new TextToSpeech(this, s -> { if (s == TextToSpeech.SUCCESS) tts.setLanguage(new Locale("hi","IN")); });
    web = new WebView(this); setContentView(web);
    WebSettings s = web.getSettings();
    s.setTextZoom(100); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setMediaPlaybackRequiresUserGesture(false);
    web.addJavascriptInterface(new Object(){ @JavascriptInterface public void open(String u){ if(u.startsWith("https://")) startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(u))); }
      @JavascriptInterface public void share(String x){ startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, x), "Share")); }
      @JavascriptInterface public void quit(){ finish(); }
      @JavascriptInterface public void say(String t){ tts.speak(t, TextToSpeech.QUEUE_ADD, null, "l"); } }, "Android");
    web.setWebViewClient(new WebViewClient(){
      @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
        if (!"app.local".equals(r.getUrl().getHost())) return null;
        String p = r.getUrl().getPath().substring(1);
        try { return new WebResourceResponse(p.endsWith(".mp3") ? "audio/mpeg" : p.endsWith(".js") ? "text/javascript" : "text/html", null, getAssets().open(p)); }
        catch (Exception e) { return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found", null, null); }
      }
    });
    web.setWebChromeClient(new WebChromeClient(){
      @Override public void onPermissionRequest(PermissionRequest r) { r.grant(r.getResources()); }
      @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
        picker = cb; startActivityForResult(p.createIntent(), 2); return true; }
    });
    web.loadUrl("https://app.local/index.html");
  }
  @Override protected void onActivityResult(int q, int res, Intent d) {
    if (q == 2 && picker != null) { picker.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res, d)); picker = null; }
  }
  @Override public void onBackPressed() { web.evaluateJavascript("goBack()", null); }
  @Override protected void onDestroy() { tts.shutdown(); web.destroy(); super.onDestroy(); }
}

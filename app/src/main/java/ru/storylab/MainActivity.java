package ru.storylab;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import org.json.JSONObject;

public final class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WebView view = new WebView(this);
        WebSettings settings = view.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setBlockNetworkLoads(true);
        view.setWebChromeClient(new WebChromeClient());
        view.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView webView, WebResourceRequest request) {
                return true;
            }
        });

        view.addJavascriptInterface(new StoryBridge(), "Storylab");
        setContentView(view);
        view.loadUrl("file:///android_asset/index.html");
    }

    public static final class StoryBridge {
        private final StoryGenerator generator = new StoryGenerator();

        @JavascriptInterface
        public String generate(String name, String traits, String place, String genre, String length) {
            try {
                String story = generator.generate(name, traits, place,
                        StoryGenerator.Genre.valueOf(genre), StoryGenerator.Length.valueOf(length));
                return "{\"story\":" + JSONObject.quote(story) + "}";
            } catch (IllegalArgumentException error) {
                return "{\"error\":" + JSONObject.quote(error.getMessage()) + "}";
            }
        }
    }
}

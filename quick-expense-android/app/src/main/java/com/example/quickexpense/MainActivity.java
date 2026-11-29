package com.example.quickexpense;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.print.PrintManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.widget.Toast;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private static final int SAVE_CSV = 1;
    private WebView web;
    private String pendingCsv;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.setWebChromeClient(new WebChromeClient());
        web.addJavascriptInterface(new Bridge(), "Android");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }

    private class Bridge {
        @JavascriptInterface
        public void saveCsv(final String name, final String text) {
            runOnUiThread(() -> {
                pendingCsv = text;
                Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("text/csv");
                i.putExtra(Intent.EXTRA_TITLE, name);
                startActivityForResult(i, SAVE_CSV);
            });
        }

        @JavascriptInterface
        public void print() {
            runOnUiThread(() -> {
                PrintManager pm = (PrintManager) getSystemService(Context.PRINT_SERVICE);
                pm.print("expenses", web.createPrintDocumentAdapter("expenses"), null);
            });
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        if (request != SAVE_CSV || result != RESULT_OK || data == null || pendingCsv == null) return;
        try (OutputStream out = getContentResolver().openOutputStream(data.getData())) {
            out.write(pendingCsv.getBytes(StandardCharsets.UTF_8));
            Toast.makeText(this, "CSV \u2713", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "CSV \u2717", Toast.LENGTH_LONG).show();
        }
        pendingCsv = null;
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript(
            "(function(){if(document.getElementById('home').classList.contains('active'))return false;"
            + "document.getElementById('toHome').click();return true;})()",
            handled -> { if (!"true".equals(handled)) finish(); });
    }
}

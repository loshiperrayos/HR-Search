package com.hiperayosh.search;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private WebView web;
    private EditText search;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.rgb(7,12,28));
        getWindow().setNavigationBarColor(Color.rgb(7,12,28));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20,28,20,12);
        root.setBackgroundColor(Color.rgb(7,12,28));
        TextView logo = new TextView(this);
        logo.setText("HR  SEARCH");
        logo.setTextColor(Color.rgb(65,180,255));
        logo.setTextSize(30);
        logo.setGravity(Gravity.CENTER);
        logo.setPadding(0,18,0,22);
        logo.setTypeface(null,1);
        root.addView(logo);
        search = new EditText(this);
        search.setSingleLine(true);
        search.setHint("Busca en Google...");
        search.setHintTextColor(Color.LTGRAY);
        search.setTextColor(Color.WHITE);
        search.setTextSize(16);
        search.setPadding(18,12,18,12);
        search.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(65,180,255)));
        search.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        root.addView(search,new LinearLayout.LayoutParams(-1,-2));
        Button button = new Button(this);
        button.setText("BUSCAR");
        button.setTextColor(Color.WHITE);
        button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(0,115,210)));
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1,-2);
        bp.topMargin=12;
        root.addView(button,bp);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient());
        LinearLayout.LayoutParams wp = new LinearLayout.LayoutParams(-1,0,1);
        wp.topMargin=14;
        root.addView(web,wp);
        button.setOnClickListener(v -> doSearch());
        search.setOnEditorActionListener((v, actionId, event) -> {
            if(actionId==EditorInfo.IME_ACTION_SEARCH){doSearch();return true;}
            return false;
        });
        setContentView(root);
        web.loadUrl("https://www.google.com/");
    }
    private void doSearch() {
        String q=search.getText().toString().trim();
        if(q.isEmpty()){Toast.makeText(this,"Escribe algo para buscar",Toast.LENGTH_SHORT).show();return;}
        try{web.loadUrl("https://www.google.com/search?q="+java.net.URLEncoder.encode(q,"UTF-8"));}
        catch(Exception e){Toast.makeText(this,"No se pudo realizar la búsqueda",Toast.LENGTH_SHORT).show();}
    }
    @Override public void onBackPressed(){if(web!=null&&web.canGoBack())web.goBack();else super.onBackPressed();}
}

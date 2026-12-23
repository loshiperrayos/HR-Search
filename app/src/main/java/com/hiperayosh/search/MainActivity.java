package com.hiperayosh.search;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.BitmapFactory;
import android.graphics.Bitmap;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class MainActivity extends Activity {
    private WebView web;
    private EditText search;
    private LinearLayout welcome;
    private TextView homeButton;

    private int dp(float n) { return (int)(n * getResources().getDisplayMetrics().density + 0.5f); }
    private GradientDrawable shape(int color, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size);
        t.setTextColor(color); t.setGravity(Gravity.CENTER);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.rgb(5, 10, 25));
        getWindow().setNavigationBarColor(Color.rgb(5, 10, 25));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(12), dp(18), dp(10));
        root.setBackgroundColor(Color.rgb(5, 10, 25));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(LinearLayout.HORIZONTAL);
        ImageView miniLogo = new ImageView(this);
        miniLogo.setImageBitmap(loadLogo());
        miniLogo.setScaleType(ImageView.ScaleType.CENTER_CROP);
        header.addView(miniLogo, new LinearLayout.LayoutParams(dp(54), dp(54)));
        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);
        TextView brandTitle = text("HR SEARCH", 20, Color.WHITE, true);
        brandTitle.setGravity(Gravity.CENTER_VERTICAL);
        TextView brandSub = text("EL BUSCADOR DE LOS HIPER RAYOS", 9, Color.rgb(0, 205, 255), true);
        brandSub.setGravity(Gravity.CENTER_VERTICAL);
        brand.addView(brandTitle); brand.addView(brandSub);
        LinearLayout.LayoutParams brandParams = new LinearLayout.LayoutParams(0, -2, 1);
        brandParams.leftMargin = dp(10);
        header.addView(brand, brandParams);
        homeButton = text("⌂ INICIO", 12, Color.WHITE, true);
        homeButton.setPadding(dp(12), dp(9), dp(12), dp(9));
        homeButton.setBackground(shape(Color.rgb(20, 34, 62), Color.rgb(0, 190, 255), 18));
        homeButton.setVisibility(View.GONE);
        header.addView(homeButton);
        root.addView(header);

        LinearLayout searchCard = new LinearLayout(this);
        searchCard.setGravity(Gravity.CENTER_VERTICAL);
        searchCard.setPadding(dp(14), dp(4), dp(6), dp(4));
        searchCard.setBackground(shape(Color.rgb(16, 27, 49), Color.rgb(0, 190, 255), 24));
        search = new EditText(this);
        search.setSingleLine(true);
        search.setTextColor(Color.WHITE);
        search.setHintTextColor(Color.rgb(145, 165, 195));
        search.setHint("¿Qué quieres descubrir?");
        search.setTextSize(15);
        search.setPadding(dp(6), dp(10), dp(6), dp(10));
        search.setBackgroundColor(Color.TRANSPARENT);
        search.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        searchCard.addView(search, new LinearLayout.LayoutParams(0, -2, 1));
        TextView magnify = text("⌕", 28, Color.rgb(0, 220, 255), true);
        searchCard.addView(magnify, new LinearLayout.LayoutParams(dp(42), dp(46)));
        LinearLayout.LayoutParams scp = new LinearLayout.LayoutParams(-1, -2);
        scp.topMargin = dp(14);
        root.addView(searchCard, scp);

        TextView searchBtn = text("✦  BUSCAR EN HR  ✦", 15, Color.WHITE, true);
        searchBtn.setPadding(0, dp(14), 0, dp(14));
        searchBtn.setBackground(shape(Color.rgb(0, 111, 190), Color.rgb(0, 220, 255), 22));
        LinearLayout.LayoutParams sbp = new LinearLayout.LayoutParams(-1, -2);
        sbp.topMargin = dp(10);
        root.addView(searchBtn, sbp);

        welcome = new LinearLayout(this);
        welcome.setGravity(Gravity.CENTER);
        welcome.setOrientation(LinearLayout.VERTICAL);
        welcome.setPadding(dp(8), dp(14), dp(8), dp(10));
        ImageView heroLogo = new ImageView(this);
        heroLogo.setImageBitmap(loadLogo());
        heroLogo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        welcome.addView(heroLogo, new LinearLayout.LayoutParams(dp(210), dp(210)));
        TextView welcomeTitle = text("EXPLORA SIN LÍMITES", 22, Color.WHITE, true);
        LinearLayout.LayoutParams wtp = new LinearLayout.LayoutParams(-1, -2);
        wtp.topMargin = dp(10);
        welcome.addView(welcomeTitle, wtp);
        TextView tagline = text("Tu mundo. Tus búsquedas. Tu comunidad.", 13, Color.rgb(150, 190, 225), false);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, -2);
        tp.topMargin = dp(6);
        welcome.addView(tagline, tp);
        TextView hint = text("HR  •  RÁPIDO  •  FUTURISTA  •  HECHO PARA HR", 10, Color.rgb(0, 205, 255), true);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.topMargin = dp(18);
        welcome.addView(hint, hp);
        root.addView(welcome, new LinearLayout.LayoutParams(-1, 0, 1));

        web = new WebView(this);
        web.setBackgroundColor(Color.rgb(5, 10, 25));
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient());
        web.setVisibility(View.GONE);
        root.addView(web, new LinearLayout.LayoutParams(-1, 0, 1));

        searchBtn.setOnClickListener(v -> doSearch());
        magnify.setOnClickListener(v -> doSearch());
        homeButton.setOnClickListener(v -> showHome());
        search.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) { doSearch(); return true; }
            return false;
        });
        setContentView(root);
    }

    private Bitmap loadLogo() {
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(getAssets().open("hr_logo.b64")));
            StringBuilder encoded = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) encoded.append(line);
            reader.close();
            byte[] bytes = Base64.decode(encoded.toString(), Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        } catch (Exception e) { return null; }
    }
    private void doSearch() {
        String q = search.getText().toString().trim();
        if (q.isEmpty()) {
            Toast.makeText(this, "Escribe algo para buscar, explorador HR", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            String url = "https://www.google.com/search?q=" + java.net.URLEncoder.encode(q, "UTF-8");
            welcome.setVisibility(View.GONE);
            web.setVisibility(View.VISIBLE);
            homeButton.setVisibility(View.VISIBLE);
            web.loadUrl(url);
            ((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE))
                .hideSoftInputFromWindow(search.getWindowToken(), 0);
        } catch (Exception e) {
            Toast.makeText(this, "No se pudo realizar la búsqueda", Toast.LENGTH_SHORT).show();
        }
    }
    private void showHome() {
        if (web != null) web.setVisibility(View.GONE);
        welcome.setVisibility(View.VISIBLE);
        homeButton.setVisibility(View.GONE);
        search.setText("");
    }
    @Override public void onBackPressed() {
        if (web != null && web.getVisibility() == View.VISIBLE && web.canGoBack()) web.goBack();
        else if (web != null && web.getVisibility() == View.VISIBLE) showHome();
        else super.onBackPressed();
    }
}

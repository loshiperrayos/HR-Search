package net.hrgames.hrsearch

import android.app.Activity
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient

class MainActivity : Activity() {
    private lateinit var webView: WebView

    @Suppress("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        webView = WebView(this)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.loadWithOverviewMode = true
        webView.settings.useWideViewPort = true
        webView.webViewClient = WebViewClient()
        webView.webChromeClient = WebChromeClient()
        setContentView(webView)
        if (savedInstanceState == null) {
            webView.loadDataWithBaseURL("https://hr-search.local/", HOME_PAGE, "text/html", "UTF-8", null)
        } else {
            webView.restoreState(savedInstanceState)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }

    companion object {
        private val HOME_PAGE = """
<!doctype html>
<html lang="es"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1"><meta name="theme-color" content="#080d1b"><title>HR Search</title>
<style>
*{box-sizing:border-box}body{margin:0;min-height:100vh;color:#f4f7ff;font-family:system-ui,sans-serif;background:radial-gradient(ellipse at 50% 28%,#142c58 0%,#0a1429 42%,#070b15 100%);display:flex;align-items:center;justify-content:center;padding:24px}
main{width:100%;max-width:560px;text-align:center;margin-top:-8vh}.logo{display:inline-flex;align-items:center;justify-content:center;width:82px;height:82px;border-radius:24px;background:linear-gradient(145deg,#173c78,#07152d);border:1px solid #398cff;box-shadow:0 0 34px #147bff55;font-size:35px;font-weight:900;letter-spacing:-3px;text-shadow:0 0 18px #54aaff}
h1{font-size:34px;margin:18px 0 6px;letter-spacing:-1px}h1 span{color:#55a7ff}p{color:#aab9d2;margin:0 0 30px;font-size:14px}
form{display:flex;align-items:center;gap:10px;padding:7px;background:#111d33;border:1px solid #29466f;border-radius:18px;box-shadow:0 12px 40px #0006}
input{min-width:0;flex:1;border:0;outline:0;color:white;background:transparent;padding:13px 12px;font-size:16px}input::placeholder{color:#8294b2}
button{border:0;border-radius:13px;padding:13px 18px;color:white;font-weight:750;font-size:14px;background:linear-gradient(135deg,#258bff,#1760d3)}
.tag{margin-top:24px;color:#7186a8;font-size:12px;letter-spacing:1.4px}
</style></head><body><main><div class="logo">HR</div><h1>HR <span>Search</span></h1><p>Explora internet con el estilo de Los Hiper Rayos.</p>
<form action="https://www.google.com/search" method="get"><input name="q" type="search" placeholder="¿Qué quieres buscar?" autocomplete="off" required><button type="submit">Buscar</button></form>
<div class="tag">LOS HIPER RAYOS · HR</div></main></body></html>
        """.trimIndent()
    }
}
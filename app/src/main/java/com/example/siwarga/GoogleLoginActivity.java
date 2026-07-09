package com.example.siwarga;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class GoogleLoginActivity extends AppCompatActivity {

    private WebView webView;
    private ProgressBar progressBar;
    private SharedPreferences prefs;
    private boolean isProcessing = false;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_google_login_beautiful);

        prefs = getSharedPreferences("SiWargaPrefs", MODE_PRIVATE);

        webView = findViewById(R.id.webViewGoogle);
        progressBar = findViewById(R.id.progressBar);

        setupWebView();
        loadGoogleAccountPicker();
    }

    private void setupWebView() {
        // HAPUS SEMUA COOKIES - WAJIB!
        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.removeAllCookies(value -> {});
        cookieManager.removeSessionCookies(value -> {});
        cookieManager.flush();

        // Clear cache
        webView.clearCache(true);
        webView.clearHistory();

        // Settings
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setLoadWithOverviewMode(true);
        webView.getSettings().setUseWideViewPort(true);

        // Progress
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progressBar.setVisibility(newProgress < 100 ? ProgressBar.VISIBLE : ProgressBar.GONE);
                progressBar.setProgress(newProgress);
            }
        });

        // Navigation
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (isLoginSuccess(url)) {
                    if (!isProcessing) {
                        handleSuccessfulLogin(url);
                    }
                    return true;
                }
                return false;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                if (isLoginSuccess(url) && !isProcessing) {
                    handleSuccessfulLogin(url);
                }
            }
        });
    }

    private boolean isLoginSuccess(String url) {
        return url != null && (
                url.contains("myaccount.google.com") ||
                        url.contains("mail.google.com") ||
                        (url.contains("accounts.google.com") &&
                                !url.contains("signin") &&
                                !url.contains("identifier") &&
                                !url.contains("chooser") &&
                                !url.contains("AddSession"))
        );
    }

    private void loadGoogleAccountPicker() {
        // URL paling sederhana - akan redirect otomatis ke halaman yang tepat
        String url = "https://accounts.google.com/signin";
        webView.loadUrl(url);
    }

    private void handleSuccessfulLogin(String url) {
        isProcessing = true;

        String email = extractEmail(url);
        String nama = email.split("@")[0]
                .replace(".", " ")
                .replace("_", " ");
        if (nama.length() > 0) {
            nama = Character.toUpperCase(nama.charAt(0)) + nama.substring(1);
        }

        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean("isLoggedIn", true);
        editor.putString("username", email);
        editor.putString("nama", nama);
        editor.apply();

        Toast.makeText(this, "Berhasil login: " + email, Toast.LENGTH_LONG).show();

        Intent intent = new Intent(GoogleLoginActivity.this, DashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private String extractEmail(String url) {
        try {
            if (url.contains("Email=")) {
                String email = url.substring(url.indexOf("Email=") + 6);
                if (email.contains("&")) {
                    email = email.substring(0, email.indexOf("&"));
                }
                return java.net.URLDecoder.decode(email, "UTF-8");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            String cookies = CookieManager.getInstance().getCookie("https://accounts.google.com");
            if (cookies != null) {
                for (String cookie : cookies.split(";")) {
                    cookie = cookie.trim();
                    if (cookie.startsWith("Email=")) {
                        return cookie.substring(6);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return "user@gmail.com";
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
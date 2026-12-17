package io.github.batslang.packageinfo;

/** How a call of the plugin answers its caller, once. */
interface Answer {
    /** Resolves with the app's package. */
    void appPackage(AppPackage appPackage);

    /** Resolves with the WebView package. */
    void webViewPackage(WebViewPackage webViewPackage);

    /** Resolves with no WebView package: the platform reports none. */
    void noWebViewPackage();

    /** Rejects. */
    void failed(Failure failure);
}

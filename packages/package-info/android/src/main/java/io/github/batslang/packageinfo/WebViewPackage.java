package io.github.batslang.packageinfo;

/** What getWebViewPackage resolves with when there is a package (definitions.ts, WebViewPackage). */
final class WebViewPackage {

    final String packageName;
    /** Null when the package names none. */
    final String versionName;
    /** Milliseconds since 1970, as decimal digits. */
    final String lastUpdateTime;

    WebViewPackage(String packageName, String versionName, String lastUpdateTime) {
        this.packageName = packageName;
        this.versionName = versionName;
        this.lastUpdateTime = lastUpdateTime;
    }
}

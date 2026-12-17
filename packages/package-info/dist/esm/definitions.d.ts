/**
 * The app's own package and the WebView's package, as Android's package manager reports them: `getAppPackage` is
 * `PackageManager.getPackageInfo` of the app's own package name, `getWebViewPackage` is androidx.webkit's
 * `WebViewCompat.getCurrentWebViewPackage`. Android only: in a browser and on iOS each method rejects with Capacitor's
 * `UNIMPLEMENTED`.
 *
 * A time is the platform's `long` in milliseconds since 1970-01-01 UTC (`System.currentTimeMillis()`'s units), written
 * as its decimal digits, so no number is rounded.
 *
 * Each method takes no options: a call given any rejects with `INVALID_OPTIONS`, naming them, before the platform is
 * asked.
 *
 * @since 0.1.0
 */
export interface PackageInfoPlugin {
    /**
     * The app's own package (`PackageManager.getPackageInfo(getPackageName(), flags)`): its name, version name, first
     * install and last update times, and the SHA-256 of its signing certificates.
     *
     * The certificates are read as the platform documents them for the device's API level. On API 28 and later, with
     * `GET_SIGNING_CERTIFICATES`, from `PackageInfo.signingInfo`: when `SigningInfo.hasMultipleSigners()`, every
     * certificate of `getApkContentsSigners()`; otherwise the current one, the last of `getSigningCertificateHistory()`
     * (the platform orders it from the original certificate to the current one). On API 24 to 27, with `GET_SIGNATURES`,
     * every certificate of `PackageInfo.signatures`.
     *
     * With Play App Signing the certificate an app installed from Google Play is signed with is Google's app signing key,
     * not the upload key: the fingerprint is the one Play Console shows as the app signing key certificate.
     *
     * Rejects with `NAME_NOT_FOUND` (the package manager's `NameNotFoundException`, with its message), `UNEXPECTED` (said
     * in the message, and only these: an answer with no package name or a blank one; on API 28 and later no `signingInfo`,
     * or an empty or absent `getApkContentsSigners()` for multiple signers or `getSigningCertificateHistory()` for one; on
     * API 24 to 27 empty or absent `signatures`; any exception the platform does not document, named by its class), or
     * `INVALID_OPTIONS`.
     *
     * @since 0.1.0
     */
    getAppPackage(): Promise<AppPackage>;
    /**
     * The WebView package the app's WebView loads, or would load if it were loaded now
     * (`WebViewCompat.getCurrentWebViewPackage`, `WebView.getCurrentWebViewPackage` on API 26 and later): its name,
     * version name and last update time. The answer's `webViewPackage` is `null` when the platform reports none.
     *
     * Rejects with `UNEXPECTED` (said in the message, and only these: a package with no name or a blank one; any exception
     * the platform does not document, named by its class), or `INVALID_OPTIONS`.
     *
     * @since 0.1.0
     */
    getWebViewPackage(): Promise<WebViewPackageAnswer>;
}
export interface AppPackage {
    /**
     * The package name (`PackageInfo.packageName`), the app's application id.
     *
     * @since 0.1.0
     */
    packageName: string;
    /**
     * The version name (`PackageInfo.versionName`), or `null` when the manifest names none.
     *
     * @since 0.1.0
     */
    versionName: string | null;
    /**
     * When the app was first installed (`PackageInfo.firstInstallTime`): milliseconds since 1970-01-01 UTC, as decimal
     * digits.
     *
     * @since 0.1.0
     */
    firstInstallTime: string;
    /**
     * When the app was last updated (`PackageInfo.lastUpdateTime`): milliseconds since 1970-01-01 UTC, as decimal digits.
     *
     * @since 0.1.0
     */
    lastUpdateTime: string;
    /**
     * The SHA-256 of each signing certificate (the bytes of its `Signature`, the DER encoding of the X.509 certificate),
     * as 64 lowercase hex digits with no separator, in the platform's order: at least one, one for an app with one
     * signer.
     *
     * @since 0.1.0
     */
    signingCertificatesSha256: string[];
}
export interface WebViewPackageAnswer {
    /**
     * The WebView package, or `null` when the platform reports none. (A plugin call resolves with an object, never with
     * `null` itself.)
     *
     * @since 0.1.0
     */
    webViewPackage: WebViewPackage | null;
}
export interface WebViewPackage {
    /**
     * The package name (`PackageInfo.packageName`), such as `com.google.android.webview`.
     *
     * @since 0.1.0
     */
    packageName: string;
    /**
     * The version name (`PackageInfo.versionName`), or `null` when the package names none.
     *
     * @since 0.1.0
     */
    versionName: string | null;
    /**
     * When the WebView package was last updated (`PackageInfo.lastUpdateTime`): milliseconds since 1970-01-01 UTC, as
     * decimal digits.
     *
     * @since 0.1.0
     */
    lastUpdateTime: string;
}

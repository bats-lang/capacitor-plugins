# @bats-lang/capacitor-package-info

<docgen-index>

* [`getAppPackage()`](#getapppackage)
* [`getWebViewPackage()`](#getwebviewpackage)
* [Interfaces](#interfaces)

</docgen-index>

<docgen-api>
<!--Update the source file JSDoc comments and rerun docgen to update the docs below-->

The app's own package and the WebView's package, as Android's package manager reports them: `getAppPackage` is
`PackageManager.getPackageInfo` of the app's own package name, `getWebViewPackage` is androidx.webkit's
`WebViewCompat.getCurrentWebViewPackage`. Android only: in a browser and on iOS each method rejects with Capacitor's
`UNIMPLEMENTED`.

A time is the platform's `long` in milliseconds since 1970-01-01 UTC (`System.currentTimeMillis()`'s units), written
as its decimal digits, so no number is rounded.

Each method takes no options: a call given any rejects with `INVALID_OPTIONS`, naming them, before the platform is
asked.

### getAppPackage()

```typescript
getAppPackage() => Promise<AppPackage>
```

The app's own package (`PackageManager.getPackageInfo(getPackageName(), flags)`): its name, version name, first
install and last update times, and the SHA-256 of its signing certificates.

The certificates are read as the platform documents them for the device's API level. On API 28 and later, with
`GET_SIGNING_CERTIFICATES`, from `PackageInfo.signingInfo`: when `SigningInfo.hasMultipleSigners()`, every
certificate of `getApkContentsSigners()`; otherwise the current one, the last of `getSigningCertificateHistory()`
(the platform orders it from the original certificate to the current one). On API 24 to 27, with `GET_SIGNATURES`,
every certificate of `PackageInfo.signatures`.

With Play App Signing the certificate an app installed from Google Play is signed with is Google's app signing key,
not the upload key: the fingerprint is the one Play Console shows as the app signing key certificate.

Rejects with `NAME_NOT_FOUND` (the package manager's `NameNotFoundException`, with its message), `UNEXPECTED` (said
in the message, and only these: an answer with no package name or a blank one; on API 28 and later no `signingInfo`,
or an empty or absent `getApkContentsSigners()` for multiple signers or `getSigningCertificateHistory()` for one; on
API 24 to 27 empty or absent `signatures`; any exception the platform does not document, named by its class), or
`INVALID_OPTIONS`.

**Returns:** <code>Promise&lt;<a href="#apppackage">AppPackage</a>&gt;</code>

**Since:** 0.1.0

--------------------


### getWebViewPackage()

```typescript
getWebViewPackage() => Promise<WebViewPackageAnswer>
```

The WebView package the app's WebView loads, or would load if it were loaded now
(`WebViewCompat.getCurrentWebViewPackage`, `WebView.getCurrentWebViewPackage` on API 26 and later): its name,
version name and last update time. The answer's `webViewPackage` is `null` when the platform reports none.

Rejects with `UNEXPECTED` (said in the message, and only these: a package with no name or a blank one; any exception
the platform does not document, named by its class), or `INVALID_OPTIONS`.

**Returns:** <code>Promise&lt;<a href="#webviewpackageanswer">WebViewPackageAnswer</a>&gt;</code>

**Since:** 0.1.0

--------------------


### Interfaces


#### AppPackage

| Prop                            | Type                  | Description                                                                                                                                                                                                                             | Since |
| ------------------------------- | --------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----- |
| **`packageName`**               | <code>string</code>   | The package name (`PackageInfo.packageName`), the app's application id.                                                                                                                                                                 | 0.1.0 |
| **`versionName`**               | <code>string</code>   | The version name (`PackageInfo.versionName`), or `null` when the manifest names none.                                                                                                                                                   | 0.1.0 |
| **`firstInstallTime`**          | <code>string</code>   | When the app was first installed (`PackageInfo.firstInstallTime`): milliseconds since 1970-01-01 UTC, as decimal digits.                                                                                                                | 0.1.0 |
| **`lastUpdateTime`**            | <code>string</code>   | When the app was last updated (`PackageInfo.lastUpdateTime`): milliseconds since 1970-01-01 UTC, as decimal digits.                                                                                                                     | 0.1.0 |
| **`signingCertificatesSha256`** | <code>string[]</code> | The SHA-256 of each signing certificate (the bytes of its `Signature`, the DER encoding of the X.509 certificate), as 64 lowercase hex digits with no separator, in the platform's order: at least one, one for an app with one signer. | 0.1.0 |


#### WebViewPackageAnswer

| Prop                 | Type                                                      | Description                                                                                                                       | Since |
| -------------------- | --------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------- | ----- |
| **`webViewPackage`** | <code><a href="#webviewpackage">WebViewPackage</a></code> | The WebView package, or `null` when the platform reports none. (A plugin call resolves with an object, never with `null` itself.) | 0.1.0 |


#### WebViewPackage

| Prop                 | Type                | Description                                                                                                                     | Since |
| -------------------- | ------------------- | ------------------------------------------------------------------------------------------------------------------------------- | ----- |
| **`packageName`**    | <code>string</code> | The package name (`PackageInfo.packageName`), such as `com.google.android.webview`.                                             | 0.1.0 |
| **`versionName`**    | <code>string</code> | The version name (`PackageInfo.versionName`), or `null` when the package names none.                                            | 0.1.0 |
| **`lastUpdateTime`** | <code>string</code> | When the WebView package was last updated (`PackageInfo.lastUpdateTime`): milliseconds since 1970-01-01 UTC, as decimal digits. | 0.1.0 |

</docgen-api>

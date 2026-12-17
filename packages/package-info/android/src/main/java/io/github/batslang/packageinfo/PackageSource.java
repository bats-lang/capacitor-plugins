package io.github.batslang.packageinfo;

/**
 * What the plugin asks Android's package manager, each method one of its calls, so that the plugin's logic is tested
 * with a stand-in.
 */
interface PackageSource {
    /** PackageManager.getPackageInfo(getPackageName(), GET_SIGNING_CERTIFICATES): API 28 and later. */
    InstalledPackage appPackageWithSigningCertificates() throws PackageNotFound;

    /** PackageManager.getPackageInfo(getPackageName(), GET_SIGNATURES): API 24 to 27. */
    InstalledPackage appPackageWithSignatures() throws PackageNotFound;

    /** WebViewCompat.getCurrentWebViewPackage, or null when the platform reports none. */
    InstalledPackage webViewPackage();
}

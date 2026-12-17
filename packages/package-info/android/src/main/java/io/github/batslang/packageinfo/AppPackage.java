package io.github.batslang.packageinfo;

import java.util.List;

/** What getAppPackage resolves with (definitions.ts, AppPackage). */
final class AppPackage {

    final String packageName;
    /** Null when the manifest names none. */
    final String versionName;
    /** Milliseconds since 1970, as decimal digits. */
    final String firstInstallTime;
    /** Milliseconds since 1970, as decimal digits. */
    final String lastUpdateTime;
    /** The SHA-256 of each signing certificate, as lowercase hex digits. */
    final List<String> signingCertificatesSha256;

    AppPackage(
        String packageName,
        String versionName,
        String firstInstallTime,
        String lastUpdateTime,
        List<String> signingCertificatesSha256
    ) {
        this.packageName = packageName;
        this.versionName = versionName;
        this.firstInstallTime = firstInstallTime;
        this.lastUpdateTime = lastUpdateTime;
        this.signingCertificatesSha256 = signingCertificatesSha256;
    }
}

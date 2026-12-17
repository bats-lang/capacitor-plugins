package io.github.batslang.packageinfo;

import java.util.List;

/** The fields of a PackageInfo the plugin reads, as the package manager gives them (null where it gives null). */
final class InstalledPackage {

    /** PackageInfo.packageName. */
    final String packageName;
    /** PackageInfo.versionName, or null when the manifest names none. */
    final String versionName;
    /** PackageInfo.firstInstallTime, in milliseconds since 1970. */
    final long firstInstallTime;
    /** PackageInfo.lastUpdateTime, in milliseconds since 1970. */
    final long lastUpdateTime;
    /** PackageInfo.signingInfo: filled in only when GET_SIGNING_CERTIFICATES was asked for, else null. */
    final Signing signingInfo;
    /** PackageInfo.signatures, each the bytes of its Signature: filled in only when GET_SIGNATURES was asked for. */
    final List<byte[]> signatures;

    InstalledPackage(
        String packageName,
        String versionName,
        long firstInstallTime,
        long lastUpdateTime,
        Signing signingInfo,
        List<byte[]> signatures
    ) {
        this.packageName = packageName;
        this.versionName = versionName;
        this.firstInstallTime = firstInstallTime;
        this.lastUpdateTime = lastUpdateTime;
        this.signingInfo = signingInfo;
        this.signatures = signatures;
    }
}

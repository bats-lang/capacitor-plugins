package io.github.batslang.packageinfo;

import java.util.List;

/**
 * What PackageInfo.signingInfo (API 28 and later) holds, as SigningInfo gives it: each certificate is the bytes of its
 * Signature, and a list is null when SigningInfo answers null.
 */
final class Signing {

    /** SigningInfo.hasMultipleSigners. */
    final boolean hasMultipleSigners;
    /** SigningInfo.getApkContentsSigners, or null. */
    final List<byte[]> apkContentsSigners;
    /** SigningInfo.getSigningCertificateHistory, from the original certificate to the current one, or null. */
    final List<byte[]> signingCertificateHistory;

    Signing(boolean hasMultipleSigners, List<byte[]> apkContentsSigners, List<byte[]> signingCertificateHistory) {
        this.hasMultipleSigners = hasMultipleSigners;
        this.apkContentsSigners = apkContentsSigners;
        this.signingCertificateHistory = signingCertificateHistory;
    }
}

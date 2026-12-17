package io.github.batslang.packageinfo;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * The plugin's logic, over a PackageSource and the device's API level: each call reads its package once and answers
 * as definitions.ts says, every outcome its own.
 */
final class PackageReader {

    /** The package manager's NameNotFoundException. */
    static final String NAME_NOT_FOUND = "NAME_NOT_FOUND";
    /**
     * An answer the platform documents no meaning for (an exception it does not document, a package with no name, no
     * signing certificate): never folded into a known code. Its message says what it was.
     */
    static final String UNEXPECTED = "UNEXPECTED";
    /** The call was given options, and neither method takes any. */
    static final String INVALID_OPTIONS = "INVALID_OPTIONS";
    /** Build.VERSION_CODES.P, the first API level with GET_SIGNING_CERTIFICATES and SigningInfo. */
    static final int SIGNING_INFO_LEVEL = 28;

    private final PackageSource source;
    /** Build.VERSION.SDK_INT. */
    private final int apiLevel;

    PackageReader(PackageSource source, int apiLevel) {
        this.source = source;
        this.apiLevel = apiLevel;
    }

    /** The app's package, with the certificates as the API level reads them; optionNames are the call's keys. */
    void appPackage(Collection<String> optionNames, Answer answer) {
        if (!optionNames.isEmpty()) {
            answer.failed(invalidOptions("getAppPackage", optionNames));
            return;
        }
        InstalledPackage installed;
        List<String> digests = new ArrayList<>();
        try {
            List<byte[]> certificates;
            if (apiLevel >= SIGNING_INFO_LEVEL) {
                installed = source.appPackageWithSigningCertificates();
                certificates = signingCertificatesOf(installed.signingInfo);
            } else {
                installed = source.appPackageWithSignatures();
                certificates = signaturesOf(installed.signatures);
            }
            for (byte[] certificate : certificates) {
                digests.add(sha256Hex(certificate));
            }
        } catch (PackageNotFound notFound) {
            answer.failed(new Failure(NAME_NOT_FOUND, String.valueOf(notFound.getMessage())));
            return;
        } catch (MissingCertificates missing) {
            answer.failed(new Failure(UNEXPECTED, missing.getMessage()));
            return;
        } catch (RuntimeException exception) {
            answer.failed(unexpected(exception));
            return;
        }
        if (!named(installed)) {
            answer.failed(new Failure(UNEXPECTED, "The package info has no package name"));
            return;
        }
        answer.appPackage(
            new AppPackage(
                installed.packageName,
                installed.versionName,
                Long.toString(installed.firstInstallTime),
                Long.toString(installed.lastUpdateTime),
                digests
            )
        );
    }

    /** The WebView package, or none when the platform reports none; optionNames are the call's keys. */
    void webViewPackage(Collection<String> optionNames, Answer answer) {
        if (!optionNames.isEmpty()) {
            answer.failed(invalidOptions("getWebViewPackage", optionNames));
            return;
        }
        InstalledPackage installed;
        try {
            installed = source.webViewPackage();
        } catch (RuntimeException exception) {
            answer.failed(unexpected(exception));
            return;
        }
        if (installed == null) {
            answer.noWebViewPackage();
            return;
        }
        if (!named(installed)) {
            answer.failed(new Failure(UNEXPECTED, "The WebView package has no package name"));
            return;
        }
        answer.webViewPackage(
            new WebViewPackage(installed.packageName, installed.versionName, Long.toString(installed.lastUpdateTime))
        );
    }

    /** A package without a name, or with a blank one, is not one the platform documents. */
    private static boolean named(InstalledPackage installed) {
        return installed.packageName != null && !installed.packageName.isBlank();
    }

    /** What a SigningInfo the plugin could not read lacked: answered as UNEXPECTED, with this message. */
    private static final class MissingCertificates extends Exception {

        MissingCertificates(String message) {
            super(message);
        }
    }

    /**
     * The certificates of a SigningInfo: every APK contents signer when there are several (the platform's history is
     * null then), else the current certificate, the last of the history (ordered from the original to the current).
     */
    private static List<byte[]> signingCertificatesOf(Signing signing) throws MissingCertificates {
        if (signing == null) {
            throw new MissingCertificates("The package info has no signingInfo");
        }
        if (signing.hasMultipleSigners) {
            if (signing.apkContentsSigners == null || signing.apkContentsSigners.isEmpty()) {
                throw new MissingCertificates("The signingInfo has multiple signers but no APK contents signer");
            }
            return signing.apkContentsSigners;
        }
        List<byte[]> history = signing.signingCertificateHistory;
        if (history == null || history.isEmpty()) {
            throw new MissingCertificates("The signingInfo has one signer but no signing certificate history");
        }
        return List.of(history.get(history.size() - 1));
    }

    /** The certificates of PackageInfo.signatures (API 24 to 27), at least one. */
    private static List<byte[]> signaturesOf(List<byte[]> signatures) throws MissingCertificates {
        if (signatures == null || signatures.isEmpty()) {
            throw new MissingCertificates("The package info has no signatures");
        }
        return signatures;
    }

    private static Failure invalidOptions(String method, Collection<String> optionNames) {
        return new Failure(
            INVALID_OPTIONS,
            method + " takes no options, and was given: " + String.join(", ", optionNames)
        );
    }

    /** An exception the platform does not document, named by its class, with its message when it has one. */
    private static Failure unexpected(RuntimeException exception) {
        String name = exception.getClass().getSimpleName();
        String message = exception.getMessage();
        return new Failure(UNEXPECTED, message == null ? name : name + ": " + message);
    }

    private static final char[] HEX_DIGITS = "0123456789abcdef".toCharArray();

    /** The SHA-256 of the bytes, as 64 lowercase hex digits. */
    static String sha256Hex(byte[] bytes) {
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException absent) {
            // Every Java platform, Android's included, must provide SHA-256 (MessageDigest's documentation)
            throw new IllegalStateException(absent);
        }
        StringBuilder hex = new StringBuilder();
        for (byte value : digest.digest(bytes)) {
            hex.append(HEX_DIGITS[(value >> 4) & 0xf]).append(HEX_DIGITS[value & 0xf]);
        }
        return hex.toString();
    }
}

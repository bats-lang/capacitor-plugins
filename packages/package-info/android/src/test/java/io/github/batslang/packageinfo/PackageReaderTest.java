package io.github.batslang.packageinfo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/** Each branch of PackageReader, over a stand-in for Android's package manager. */
public class PackageReaderTest {

    private static final List<String> NO_OPTIONS = List.of();

    /** The SHA-256 of "abc" (FIPS 180-2, appendix B.1). */
    private static final String ABC_SHA256 = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad";
    /** The SHA-256 of the empty message. */
    private static final String EMPTY_SHA256 = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855";

    private static final byte[] ORIGINAL = "abc".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] CURRENT = new byte[0];

    /** A time past 2^32 milliseconds, so a cut to an int would show. */
    private static final long INSTALLED = 1765958400123L;
    private static final long UPDATED = 1781596800456L;

    /** Answers each call as the test set it, and records which calls were made. */
    private static final class StandInSource implements PackageSource {

        final List<String> calls = new ArrayList<>();
        InstalledPackage appPackage;
        InstalledPackage webViewPackage;
        PackageNotFound notFound;
        RuntimeException thrown;

        private InstalledPackage answer(String call, InstalledPackage installed) throws PackageNotFound {
            calls.add(call);
            if (notFound != null) {
                throw notFound;
            }
            if (thrown != null) {
                throw thrown;
            }
            return installed;
        }

        @Override
        public InstalledPackage appPackageWithSigningCertificates() throws PackageNotFound {
            return answer("withSigningCertificates", appPackage);
        }

        @Override
        public InstalledPackage appPackageWithSignatures() throws PackageNotFound {
            return answer("withSignatures", appPackage);
        }

        @Override
        public InstalledPackage webViewPackage() {
            calls.add("webView");
            if (thrown != null) {
                throw thrown;
            }
            return webViewPackage;
        }
    }

    /** What a call answered: exactly one of its kinds, once. */
    private static final class RecordedAnswer implements Answer {

        final List<String> kinds = new ArrayList<>();
        AppPackage appPackage;
        WebViewPackage webViewPackage;
        Failure failure;

        @Override
        public void appPackage(AppPackage given) {
            kinds.add("appPackage");
            appPackage = given;
        }

        @Override
        public void webViewPackage(WebViewPackage given) {
            kinds.add("webViewPackage");
            webViewPackage = given;
        }

        @Override
        public void noWebViewPackage() {
            kinds.add("noWebViewPackage");
        }

        @Override
        public void failed(Failure given) {
            kinds.add("failed");
            failure = given;
        }

        String only() {
            assertEquals("answered exactly once", 1, kinds.size());
            return kinds.get(0);
        }
    }

    private StandInSource source;

    @Before
    public void setUp() {
        source = new StandInSource();
    }

    private static InstalledPackage signedWith(String name, String versionName, Signing signing) {
        return new InstalledPackage(name, versionName, INSTALLED, UPDATED, signing, null);
    }

    private static InstalledPackage withSignatures(List<byte[]> signatures) {
        return new InstalledPackage("org.example.app", "1.2", INSTALLED, UPDATED, null, signatures);
    }

    private RecordedAnswer appPackageAt(int apiLevel) {
        RecordedAnswer answer = new RecordedAnswer();
        new PackageReader(source, apiLevel).appPackage(NO_OPTIONS, answer);
        return answer;
    }

    private RecordedAnswer webViewPackage() {
        RecordedAnswer answer = new RecordedAnswer();
        new PackageReader(source, 36).webViewPackage(NO_OPTIONS, answer);
        return answer;
    }

    private static void assertFailed(RecordedAnswer answer, String code, String message) {
        assertEquals("failed", answer.only());
        assertEquals(code, answer.failure.code);
        assertEquals(message, answer.failure.message);
    }

    @Test
    public void theHexIsTheSha256OfTheBytes() {
        assertEquals(ABC_SHA256, PackageReader.sha256Hex(ORIGINAL));
        assertEquals(EMPTY_SHA256, PackageReader.sha256Hex(CURRENT));
    }

    @Test
    public void oneSignerGivesTheCurrentCertificateTheLastOfTheHistory() {
        source.appPackage = signedWith("org.example.app", "1.2", new Signing(false, null, List.of(ORIGINAL, CURRENT)));
        RecordedAnswer answer = appPackageAt(28);
        assertEquals("appPackage", answer.only());
        assertEquals(List.of("withSigningCertificates"), source.calls);
        assertEquals("org.example.app", answer.appPackage.packageName);
        assertEquals("1.2", answer.appPackage.versionName);
        assertEquals("1765958400123", answer.appPackage.firstInstallTime);
        assertEquals("1781596800456", answer.appPackage.lastUpdateTime);
        assertEquals(List.of(EMPTY_SHA256), answer.appPackage.signingCertificatesSha256);
    }

    @Test
    public void multipleSignersGiveEveryApkContentsSigner() {
        source.appPackage = signedWith("org.example.app", "1.2", new Signing(true, List.of(ORIGINAL, CURRENT), null));
        RecordedAnswer answer = appPackageAt(36);
        assertEquals("appPackage", answer.only());
        assertEquals(List.of(ABC_SHA256, EMPTY_SHA256), answer.appPackage.signingCertificatesSha256);
    }

    @Test
    public void noVersionNameIsNull() {
        source.appPackage = signedWith("org.example.app", null, new Signing(false, null, List.of(ORIGINAL)));
        RecordedAnswer answer = appPackageAt(36);
        assertEquals("appPackage", answer.only());
        assertNull(answer.appPackage.versionName);
    }

    @Test
    public void noSigningInfoIsUnexpected() {
        source.appPackage = signedWith("org.example.app", "1.2", null);
        assertFailed(appPackageAt(28), PackageReader.UNEXPECTED, "The package info has no signingInfo");
    }

    @Test
    public void multipleSignersWithNoApkContentsSignersAreUnexpected() {
        source.appPackage = signedWith("org.example.app", "1.2", new Signing(true, null, null));
        assertFailed(
            appPackageAt(28),
            PackageReader.UNEXPECTED,
            "The signingInfo has multiple signers but no APK contents signer"
        );
    }

    @Test
    public void multipleSignersWithAnEmptyListAreUnexpected() {
        source.appPackage = signedWith("org.example.app", "1.2", new Signing(true, Collections.emptyList(), null));
        assertFailed(
            appPackageAt(28),
            PackageReader.UNEXPECTED,
            "The signingInfo has multiple signers but no APK contents signer"
        );
    }

    @Test
    public void oneSignerWithNoHistoryIsUnexpected() {
        source.appPackage = signedWith("org.example.app", "1.2", new Signing(false, List.of(ORIGINAL), null));
        assertFailed(
            appPackageAt(28),
            PackageReader.UNEXPECTED,
            "The signingInfo has one signer but no signing certificate history"
        );
    }

    @Test
    public void oneSignerWithAnEmptyHistoryIsUnexpected() {
        source.appPackage = signedWith("org.example.app", "1.2", new Signing(false, null, Collections.emptyList()));
        assertFailed(
            appPackageAt(28),
            PackageReader.UNEXPECTED,
            "The signingInfo has one signer but no signing certificate history"
        );
    }

    @Test
    public void beforeApi28EverySignatureIsGiven() {
        source.appPackage = withSignatures(List.of(ORIGINAL, CURRENT));
        RecordedAnswer answer = appPackageAt(27);
        assertEquals("appPackage", answer.only());
        assertEquals(List.of("withSignatures"), source.calls);
        assertEquals(List.of(ABC_SHA256, EMPTY_SHA256), answer.appPackage.signingCertificatesSha256);
        assertEquals("1765958400123", answer.appPackage.firstInstallTime);
        assertEquals("1781596800456", answer.appPackage.lastUpdateTime);
    }

    @Test
    public void api24ReadsSignatures() {
        source.appPackage = withSignatures(List.of(ORIGINAL));
        RecordedAnswer answer = appPackageAt(24);
        assertEquals("appPackage", answer.only());
        assertEquals(List.of("withSignatures"), source.calls);
        assertEquals(List.of(ABC_SHA256), answer.appPackage.signingCertificatesSha256);
    }

    @Test
    public void noSignaturesAreUnexpected() {
        source.appPackage = withSignatures(null);
        assertFailed(appPackageAt(27), PackageReader.UNEXPECTED, "The package info has no signatures");
    }

    @Test
    public void emptySignaturesAreUnexpected() {
        source.appPackage = withSignatures(Collections.emptyList());
        assertFailed(appPackageAt(27), PackageReader.UNEXPECTED, "The package info has no signatures");
    }

    @Test
    public void nameNotFoundIsItsOwnCode() {
        source.notFound = new PackageNotFound("org.example.app");
        assertFailed(appPackageAt(28), PackageReader.NAME_NOT_FOUND, "org.example.app");
    }

    @Test
    public void nameNotFoundBeforeApi28IsItsOwnCode() {
        source.notFound = new PackageNotFound("org.example.app");
        assertFailed(appPackageAt(27), PackageReader.NAME_NOT_FOUND, "org.example.app");
    }

    @Test
    public void anUndocumentedExceptionIsUnexpectedAndNamed() {
        source.thrown = new SecurityException("not allowed");
        assertFailed(appPackageAt(28), PackageReader.UNEXPECTED, "SecurityException: not allowed");
    }

    @Test
    public void anExceptionWithNoMessageIsNamedByItsClassAlone() {
        source.thrown = new NullPointerException();
        assertFailed(appPackageAt(28), PackageReader.UNEXPECTED, "NullPointerException");
    }

    @Test
    public void noPackageNameIsUnexpected() {
        source.appPackage = signedWith(null, "1.2", new Signing(false, null, List.of(ORIGINAL)));
        assertFailed(appPackageAt(28), PackageReader.UNEXPECTED, "The package info has no package name");
    }

    @Test
    public void aBlankPackageNameIsUnexpected() {
        source.appPackage = new InstalledPackage(" ", "1.2", INSTALLED, UPDATED, null, List.of(ORIGINAL));
        assertFailed(appPackageAt(27), PackageReader.UNEXPECTED, "The package info has no package name");
    }

    @Test
    public void getAppPackageWithOptionsIsInvalidAndAsksNothing() {
        RecordedAnswer answer = new RecordedAnswer();
        new PackageReader(source, 36).appPackage(List.of("flags"), answer);
        assertFailed(answer, PackageReader.INVALID_OPTIONS, "getAppPackage takes no options, and was given: flags");
        assertTrue(source.calls.isEmpty());
    }

    @Test
    public void theWebViewPackageIsGiven() {
        source.webViewPackage = new InstalledPackage(
            "com.google.android.webview",
            "143.0.7499.34",
            INSTALLED,
            UPDATED,
            null,
            null
        );
        RecordedAnswer answer = webViewPackage();
        assertEquals("webViewPackage", answer.only());
        assertEquals(List.of("webView"), source.calls);
        assertEquals("com.google.android.webview", answer.webViewPackage.packageName);
        assertEquals("143.0.7499.34", answer.webViewPackage.versionName);
        assertEquals("1781596800456", answer.webViewPackage.lastUpdateTime);
    }

    @Test
    public void aWebViewPackageWithNoVersionNameIsNull() {
        source.webViewPackage = new InstalledPackage("com.android.webview", null, INSTALLED, UPDATED, null, null);
        RecordedAnswer answer = webViewPackage();
        assertEquals("webViewPackage", answer.only());
        assertNull(answer.webViewPackage.versionName);
    }

    @Test
    public void noWebViewPackageIsItsOwnAnswer() {
        assertEquals("noWebViewPackage", webViewPackage().only());
    }

    @Test
    public void aWebViewPackageWithNoNameIsUnexpected() {
        source.webViewPackage = new InstalledPackage(null, "1", INSTALLED, UPDATED, null, null);
        assertFailed(webViewPackage(), PackageReader.UNEXPECTED, "The WebView package has no package name");
    }

    @Test
    public void aWebViewPackageWithABlankNameIsUnexpected() {
        source.webViewPackage = new InstalledPackage("", "1", INSTALLED, UPDATED, null, null);
        assertFailed(webViewPackage(), PackageReader.UNEXPECTED, "The WebView package has no package name");
    }

    @Test
    public void anExceptionFromTheWebViewLookupIsUnexpectedAndNamed() {
        source.thrown = new IllegalStateException("no provider");
        assertFailed(webViewPackage(), PackageReader.UNEXPECTED, "IllegalStateException: no provider");
    }

    @Test
    public void getWebViewPackageWithOptionsIsInvalidAndAsksNothing() {
        RecordedAnswer answer = new RecordedAnswer();
        new PackageReader(source, 36).webViewPackage(List.of("context", "flags"), answer);
        assertFailed(
            answer,
            PackageReader.INVALID_OPTIONS,
            "getWebViewPackage takes no options, and was given: context, flags"
        );
        assertTrue(source.calls.isEmpty());
    }
}

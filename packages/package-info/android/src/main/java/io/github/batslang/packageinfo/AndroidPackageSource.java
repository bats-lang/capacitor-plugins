package io.github.batslang.packageinfo;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.os.Build;
import androidx.annotation.RequiresApi;
import androidx.webkit.WebViewCompat;
import java.util.ArrayList;
import java.util.List;

/** The PackageSource of Android's PackageManager and androidx.webkit's WebViewCompat. */
final class AndroidPackageSource implements PackageSource {

    private final Context context;

    AndroidPackageSource(Context context) {
        this.context = context;
    }

    private PackageInfo appPackageInfo(int flags) throws PackageNotFound {
        try {
            return context.getPackageManager().getPackageInfo(context.getPackageName(), flags);
        } catch (PackageManager.NameNotFoundException notFound) {
            throw new PackageNotFound(notFound.getMessage());
        }
    }

    /** Each Signature's bytes, in the platform's order, or null for a null array. */
    private static List<byte[]> bytesOf(Signature[] signatures) {
        if (signatures == null) {
            return null;
        }
        List<byte[]> certificates = new ArrayList<>();
        for (Signature signature : signatures) {
            certificates.add(signature.toByteArray());
        }
        return certificates;
    }

    private static InstalledPackage installedOf(PackageInfo info, Signing signing, List<byte[]> signatures) {
        return new InstalledPackage(
            info.packageName,
            info.versionName,
            info.firstInstallTime,
            info.lastUpdateTime,
            signing,
            signatures
        );
    }

    // PackageReader asks this only on API 28 and later, where GET_SIGNING_CERTIFICATES and SigningInfo exist
    @Override
    @RequiresApi(Build.VERSION_CODES.P)
    public InstalledPackage appPackageWithSigningCertificates() throws PackageNotFound {
        PackageInfo info = appPackageInfo(PackageManager.GET_SIGNING_CERTIFICATES);
        SigningInfo signingInfo = info.signingInfo;
        Signing signing =
            signingInfo == null
                ? null
                : new Signing(
                      signingInfo.hasMultipleSigners(),
                      bytesOf(signingInfo.getApkContentsSigners()),
                      bytesOf(signingInfo.getSigningCertificateHistory())
                  );
        return installedOf(info, signing, null);
    }

    // GET_SIGNATURES and PackageInfo.signatures, deprecated by API 28: the only way on API 24 to 27
    @Override
    public InstalledPackage appPackageWithSignatures() throws PackageNotFound {
        PackageInfo info = appPackageInfo(PackageManager.GET_SIGNATURES);
        return installedOf(info, null, bytesOf(info.signatures));
    }

    @Override
    public InstalledPackage webViewPackage() {
        PackageInfo info = WebViewCompat.getCurrentWebViewPackage(context);
        return info == null ? null : installedOf(info, null, null);
    }
}

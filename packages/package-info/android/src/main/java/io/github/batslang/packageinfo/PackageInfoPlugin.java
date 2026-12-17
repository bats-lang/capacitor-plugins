package io.github.batslang.packageinfo;

import android.os.Build;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.json.JSONArray;

/**
 * The app's package and the WebView's package, over Android's package manager (bats-lang/quire#1479): the calls of
 * PackageInfo, each answered as definitions.ts says.
 */
@CapacitorPlugin(name = "PackageInfo")
public class PackageInfoPlugin extends Plugin {

    private PackageReader reader;

    @Override
    public void load() {
        reader = new PackageReader(new AndroidPackageSource(getContext()), Build.VERSION.SDK_INT);
    }

    /** The names of the options the call was given, as given. */
    private static List<String> optionNamesOf(PluginCall call) {
        List<String> names = new ArrayList<>();
        Iterator<String> keys = call.getData().keys();
        while (keys.hasNext()) {
            names.add(keys.next());
        }
        return names;
    }

    private static Object orNull(String text) {
        return text == null ? JSObject.NULL : text;
    }

    private static Answer answerOf(PluginCall call) {
        return new Answer() {
            @Override
            public void appPackage(AppPackage appPackage) {
                JSObject answer = new JSObject();
                answer.put("packageName", appPackage.packageName);
                answer.put("versionName", orNull(appPackage.versionName));
                answer.put("firstInstallTime", appPackage.firstInstallTime);
                answer.put("lastUpdateTime", appPackage.lastUpdateTime);
                answer.put("signingCertificatesSha256", new JSONArray(appPackage.signingCertificatesSha256));
                call.resolve(answer);
            }

            @Override
            public void webViewPackage(WebViewPackage webViewPackage) {
                JSObject given = new JSObject();
                given.put("packageName", webViewPackage.packageName);
                given.put("versionName", orNull(webViewPackage.versionName));
                given.put("lastUpdateTime", webViewPackage.lastUpdateTime);
                JSObject answer = new JSObject();
                answer.put("webViewPackage", given);
                call.resolve(answer);
            }

            @Override
            public void noWebViewPackage() {
                JSObject answer = new JSObject();
                answer.put("webViewPackage", JSObject.NULL);
                call.resolve(answer);
            }

            @Override
            public void failed(Failure failure) {
                call.reject(failure.message, failure.code);
            }
        };
    }

    // Each method only reads the names of its options; PackageReader refuses any (INVALID_OPTIONS) before asking Android

    @PluginMethod
    public void getAppPackage(PluginCall call) {
        reader.appPackage(optionNamesOf(call), answerOf(call));
    }

    @PluginMethod
    public void getWebViewPackage(PluginCall call) {
        reader.webViewPackage(optionNamesOf(call), answerOf(call));
    }
}

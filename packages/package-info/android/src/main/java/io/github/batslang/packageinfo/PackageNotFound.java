package io.github.batslang.packageinfo;

/** PackageManager.NameNotFoundException, as the plugin's own type, so that the logic is tested with no Android class. */
final class PackageNotFound extends Exception {

    PackageNotFound(String message) {
        super(message);
    }
}

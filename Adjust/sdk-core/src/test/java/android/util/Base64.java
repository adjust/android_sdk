package android.util;

/**
 * Stand-in for the framework class, which the JVM unit tests' android.jar only stubs. Takes
 * precedence on the unit test classpath, so that code under test can Base64 encode. Supports
 * only the flags the SDK uses.
 */
public class Base64 {
    public static final int DEFAULT = 0;
    public static final int NO_WRAP = 2;

    private Base64() {}

    public static String encodeToString(byte[] input, int flags) {
        if ((flags & ~NO_WRAP) != 0) {
            throw new UnsupportedOperationException("Base64 flags not supported here: " + flags);
        }
        if ((flags & NO_WRAP) == 0) {
            throw new UnsupportedOperationException("Base64 with line breaks not supported here");
        }
        return java.util.Base64.getEncoder().encodeToString(input);
    }
}

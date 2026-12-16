package android.text;

/**
 * Stand-in for the framework class, which the JVM unit tests' android.jar only stubs. Takes
 * precedence on the unit test classpath, so that code under test can check for empty strings.
 */
public class TextUtils {
    private TextUtils() {}

    public static boolean isEmpty(CharSequence str) {
        return str == null || str.length() == 0;
    }
}

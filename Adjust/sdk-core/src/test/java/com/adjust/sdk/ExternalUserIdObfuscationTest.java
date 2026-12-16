package com.adjust.sdk;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * Encoding of the external user ID sent in packages: base64(utf8(id) XOR utf8(app token)),
 * the token repeated over the ID bytes.
 */
public class ExternalUserIdObfuscationTest {
    @Test
    public void encodesAgreedTestVector() {
        // vector agreed for all platforms and the backend
        assertEquals("K6HfFgIDCUWN18uJxN9OlPr/5UVYWFg=",
                Util.obfuscateExternalUserId("Jürgen-你好-🙂-123",
                        "abcdefghijkl"));
    }

    @Test
    public void repeatsTokenOverLongerId() {
        // 'a' ^ 'a' = 0, 'b' ^ 'b' = 0, then the token starts again
        assertEquals("AAAAAA==", Util.obfuscateExternalUserId("abab", "ab"));
    }

    @Test
    public void usesTokenPrefixForShorterId() {
        // 0x41 ^ 0x61 = 0x20
        assertEquals("IA==", Util.obfuscateExternalUserId("A", "abc"));
    }

    @Test
    public void returnsNullForEmptyIdOrToken() {
        assertNull(Util.obfuscateExternalUserId("", "abc"));
        assertNull(Util.obfuscateExternalUserId(null, "abc"));
        assertNull(Util.obfuscateExternalUserId("user", ""));
        assertNull(Util.obfuscateExternalUserId("user", null));
    }
}

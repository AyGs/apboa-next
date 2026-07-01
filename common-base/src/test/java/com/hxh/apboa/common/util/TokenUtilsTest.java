package com.hxh.apboa.common.util;

import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TokenUtils 单元测试 — 仅测试不依赖 Spring 容器的方法
 */
class TokenUtilsTest {

    // Use a valid base64-encoded 256-bit key for HMAC-SHA
    private static final String TEST_SECRET = Base64.getEncoder().encodeToString(
            "apboa-test-secret-key-32-bytes!!".getBytes()
    );

    // ======================== generalKey ========================

    @Test
    void generalKey_returnsNonNull() {
        SecretKey key = TokenUtils.generalKey(TEST_SECRET);
        assertNotNull(key);
    }

    @Test
    void generalKey_sameSecret_produceSameKey() {
        SecretKey key1 = TokenUtils.generalKey(TEST_SECRET);
        SecretKey key2 = TokenUtils.generalKey(TEST_SECRET);
        assertEquals(key1, key2);
    }

    @Test
    void generalKey_algorithmIsHmacSHA() {
        SecretKey key = TokenUtils.generalKey(TEST_SECRET);
        assertTrue(key.getAlgorithm().startsWith("HmacSHA"));
    }

    // ======================== createToken / parseToken ========================

    @Test
    void createAndParseToken_roundTrip() {
        String token = TokenUtils.createToken("user-123", "subject-data", 60000L, TEST_SECRET);
        assertNotNull(token);
        assertFalse(token.isEmpty());

        var claims = TokenUtils.parseToken(token, TEST_SECRET);
        assertEquals("user-123", claims.getId());
        assertEquals("subject-data", claims.getSubject());
        assertNotNull(claims.getExpiration());
    }

    @Test
    void createToken_withPositiveTtl_hasExpiration() {
        String token = TokenUtils.createToken("id", "sub", 60000L, TEST_SECRET);
        var claims = TokenUtils.parseToken(token, TEST_SECRET);
        assertNotNull(claims.getExpiration());
    }

    @Test
    void createToken_withNegativeTtl_noExpiration() {
        String token = TokenUtils.createToken("id", "sub", -1L, TEST_SECRET);
        var claims = TokenUtils.parseToken(token, TEST_SECRET);
        // negative ttl means no expiration set
        assertNull(claims.getExpiration());
    }

    @Test
    void parseToken_wrongSecret_throwsException() {
        String otherSecret = Base64.getEncoder().encodeToString(
                "different-secret-key-32-bytes!!!".getBytes()
        );
        String token = TokenUtils.createToken("id", "sub", 60000L, TEST_SECRET);
        assertThrows(Exception.class, () -> TokenUtils.parseToken(token, otherSecret));
    }

    // ======================== compressJwt / decompressJwt ========================

    @Test
    void compressDecompressJwt_roundTrip() {
        String jwt = TokenUtils.createToken("id", "subject", 60000L, TEST_SECRET);
        String compressed = TokenUtils.compressJwt(jwt);
        String decompressed = TokenUtils.decompressJwt(compressed);
        assertEquals(jwt, decompressed);
    }

    @Test
    void compressJwt_outputIsShorterOrBase64URL() {
        String jwt = TokenUtils.createToken("id", "a-long-subject-payload-data", 60000L, TEST_SECRET);
        String compressed = TokenUtils.compressJwt(jwt);
        // compressed should be valid base64url (no padding)
        assertFalse(compressed.contains("="));
        assertTrue(compressed.matches("[A-Za-z0-9_-]+"));
    }

    @Test
    void compressJwt_emptyString() {
        String compressed = TokenUtils.compressJwt("");
        String decompressed = TokenUtils.decompressJwt(compressed);
        assertEquals("", decompressed);
    }
}

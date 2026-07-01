package com.hxh.apboa.common.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CryptoUtils 单元测试
 */
class CryptoUtilsTest {

    // ======================== md5 ========================

    @Test
    void md5_returnsDeterministicHash() {
        String hash1 = CryptoUtils.md5("hello");
        String hash2 = CryptoUtils.md5("hello");
        assertEquals(hash1, hash2);
    }

    @Test
    void md5_returnsCorrectKnownHash() {
        // MD5("hello") = 5d41402abc4b2a76b9719d911017c592
        assertEquals("5d41402abc4b2a76b9719d911017c592", CryptoUtils.md5("hello"));
    }

    @Test
    void md5_differentInputsProduceDifferentHashes() {
        assertNotEquals(CryptoUtils.md5("hello"), CryptoUtils.md5("world"));
    }

    @Test
    void md5_returns32CharHexString() {
        String hash = CryptoUtils.md5("test");
        assertEquals(32, hash.length());
        assertTrue(hash.matches("[0-9a-f]{32}"));
    }

    @Test
    void md5_emptyString() {
        // MD5("") = d41d8cd98f00b204e9800998ecf8427e
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", CryptoUtils.md5(""));
    }

    // ======================== md5 with salt ========================

    @Test
    void md5WithSalt_differentSaltsProduceDifferentHashes() {
        String hash1 = CryptoUtils.md5("password", "salt1");
        String hash2 = CryptoUtils.md5("password", "salt2");
        assertNotEquals(hash1, hash2);
    }

    @Test
    void md5WithSalt_sameSaltProducesSameHash() {
        String hash1 = CryptoUtils.md5("password", "salt");
        String hash2 = CryptoUtils.md5("password", "salt");
        assertEquals(hash1, hash2);
    }

    @Test
    void md5WithSalt_differentFromUnsalted() {
        String salted = CryptoUtils.md5("hello", "salt");
        String unsalted = CryptoUtils.md5("hello");
        assertNotEquals(salted, unsalted);
    }

    // ======================== uuid ========================

    @Test
    void uuid_returnsNonNull() {
        assertNotNull(CryptoUtils.uuid());
    }

    @Test
    void uuid_noDashes() {
        String uuid = CryptoUtils.uuid();
        assertFalse(uuid.contains("-"));
    }

    @Test
    void uuid_returns32CharHexString() {
        String uuid = CryptoUtils.uuid();
        assertEquals(32, uuid.length());
        assertTrue(uuid.matches("[0-9a-f]{32}"));
    }

    @Test
    void uuid_uniqueEachCall() {
        String uuid1 = CryptoUtils.uuid();
        String uuid2 = CryptoUtils.uuid();
        assertNotEquals(uuid1, uuid2);
    }

    // ======================== Base64 encode/decode ========================

    @Test
    void encode_basicString() {
        String encoded = CryptoUtils.encode("hello");
        assertNotNull(encoded);
        assertNotEquals("hello", encoded);
    }

    @Test
    void decode_revertsEncode() {
        String original = "hello world 你好";
        String encoded = CryptoUtils.encode(original);
        String decoded = CryptoUtils.decode(encoded);
        assertEquals(original, decoded);
    }

    @Test
    void encode_emptyString() {
        String encoded = CryptoUtils.encode("");
        String decoded = CryptoUtils.decode(encoded);
        assertEquals("", decoded);
    }

    // ======================== ROT13 encrypt/decrypt ========================

    @Test
    void encryptRot13_nullReturnsNull() {
        assertNull(CryptoUtils.encryptRot13(null));
    }

    @Test
    void decryptRot13_nullReturnsNull() {
        assertNull(CryptoUtils.decryptRot13(null));
    }

    @Test
    void rot13_roundTrip() {
        String original = "Hello World 123";
        String encrypted = CryptoUtils.encryptRot13(original);
        String decrypted = CryptoUtils.decryptRot13(encrypted);
        assertEquals(original, decrypted);
    }

    @Test
    void encryptRot13_producesObfuscatedOutput() {
        String original = "password";
        String encrypted = CryptoUtils.encryptRot13(original);
        assertNotEquals(original, encrypted);
    }

    @Test
    void rot13_roundTripWithSpecialChars() {
        String original = "数据库密码: Admin@123!";
        String encrypted = CryptoUtils.encryptRot13(original);
        String decrypted = CryptoUtils.decryptRot13(encrypted);
        assertEquals(original, decrypted);
    }

    @Test
    void rot13_roundTripEmptyString() {
        String original = "";
        String encrypted = CryptoUtils.encryptRot13(original);
        String decrypted = CryptoUtils.decryptRot13(encrypted);
        assertEquals(original, decrypted);
    }
}

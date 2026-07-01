package com.hxh.apboa.common.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * RedisKeyBuilder 单元测试
 */
class RedisKeyBuilderTest {

    // ======================== globalKey ========================

    @Test
    void globalKey_returnsCorrectFormat() {
        String key = RedisKeyBuilder.globalKey("session:abc");
        assertEquals("apboa:global:session:abc", key);
    }

    @Test
    void globalKey_emptyString() {
        String key = RedisKeyBuilder.globalKey("");
        assertEquals("apboa:global:", key);
    }

    // ======================== tenantKey(Long, String) ========================

    @Test
    void tenantKey_withExplicitId_returnsCorrectFormat() {
        String key = RedisKeyBuilder.tenantKey(100L, "agents:list");
        assertEquals("apboa:tenant:100:agents:list", key);
    }

    @Test
    void tenantKey_withNullId_throwsException() {
        assertThrows(IllegalArgumentException.class, () ->
                RedisKeyBuilder.tenantKey((Long) null, "test"));
    }

    @Test
    void tenantKey_differentTenants_produceDifferentKeys() {
        String key1 = RedisKeyBuilder.tenantKey(1L, "data");
        String key2 = RedisKeyBuilder.tenantKey(2L, "data");
        assertNotEquals(key1, key2);
    }

    @Test
    void tenantKey_sameTenantSameSuffix_produceSameKey() {
        String key1 = RedisKeyBuilder.tenantKey(1L, "data");
        String key2 = RedisKeyBuilder.tenantKey(1L, "data");
        assertEquals(key1, key2);
    }
}

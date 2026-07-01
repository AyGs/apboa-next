package com.hxh.apboa.common.util;

import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * FuncUtils 单元测试
 */
class FuncUtilsTest {

    // ======================== isEmpty(Object) ========================

    @Test
    void isEmpty_null_returnsTrue() {
        assertTrue(FuncUtils.isEmpty((Object) null));
    }

    @Test
    void isEmpty_emptyString_returnsTrue() {
        assertTrue(FuncUtils.isEmpty(""));
    }

    @Test
    void isEmpty_nonEmptyString_returnsFalse() {
        assertFalse(FuncUtils.isEmpty("hello"));
    }

    @Test
    void isEmpty_emptyOptional_returnsTrue() {
        assertTrue(FuncUtils.isEmpty(Optional.empty()));
    }

    @Test
    void isEmpty_presentOptional_returnsFalse() {
        assertFalse(FuncUtils.isEmpty(Optional.of("value")));
    }

    @Test
    void isEmpty_emptyArray_returnsTrue() {
        assertTrue(FuncUtils.isEmpty(new int[0]));
    }

    @Test
    void isEmpty_nonEmptyArray_returnsFalse() {
        assertFalse(FuncUtils.isEmpty(new int[]{1, 2, 3}));
    }

    @Test
    void isEmpty_emptyCollection_returnsTrue() {
        assertTrue(FuncUtils.isEmpty(new ArrayList<>()));
    }

    @Test
    void isEmpty_nonEmptyCollection_returnsFalse() {
        assertFalse(FuncUtils.isEmpty(List.of("a")));
    }

    @Test
    void isEmpty_emptyMap_returnsTrue() {
        assertTrue(FuncUtils.isEmpty(new HashMap<>()));
    }

    @Test
    void isEmpty_nonEmptyMap_returnsFalse() {
        assertFalse(FuncUtils.isEmpty(Map.of("key", "value")));
    }

    @Test
    void isEmpty_nonEmptyObjectArray_returnsFalse() {
        assertFalse(FuncUtils.isEmpty(new String[]{"a"}));
    }

    @Test
    void isEmpty_integerObject_returnsFalse() {
        // integer is not empty
        assertFalse(FuncUtils.isEmpty(42));
    }

    // ======================== isEmpty(Object[]) ========================

    @Test
    void isEmpty_nullArray_returnsTrue() {
        assertTrue(FuncUtils.isEmpty((Object[]) null));
    }

    @Test
    void isEmpty_emptyObjectArray_returnsTrue() {
        assertTrue(FuncUtils.isEmpty(new Object[0]));
    }

    @Test
    void isEmpty_nonEmptyObjectArrayOverload_returnsFalse() {
        assertFalse(FuncUtils.isEmpty(new Object[]{"a", "b"}));
    }

    // ======================== getEvn ========================

    @Test
    void getEvn_nonExistentVar_returnsNull() {
        assertNull(FuncUtils.getEvn("NON_EXISTENT_VAR_12345"));
    }

    @Test
    void getEvn_withDefault_returnsDefault() {
        assertEquals("default", FuncUtils.getEvn("NON_EXISTENT_VAR_12345", "default"));
    }

    @Test
    void getEvn_existingVar_returnsValue() {
        // PATH should always exist
        String path = FuncUtils.getEvn("PATH");
        assertNotNull(path);
    }

    @Test
    void getEvn_cachedValue_returnsSameResult() {
        String val1 = FuncUtils.getEvn("PATH");
        String val2 = FuncUtils.getEvn("PATH");
        assertEquals(val1, val2);
    }

    // ======================== getDataTime ========================

    @Test
    void getDataTime_returnsFormattedString() {
        String dateTime = FuncUtils.getDataTime(new Date());
        assertNotNull(dateTime);
        assertTrue(dateTime.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"));
    }

    @Test
    void currentDataTime_returnsFormattedString() {
        String dateTime = FuncUtils.currentDataTime();
        assertNotNull(dateTime);
        assertTrue(dateTime.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"));
    }

    // ======================== catchThrowableStackInfo ========================

    @Test
    void catchThrowableStackInfo_null_returnsEmpty() {
        assertEquals("", FuncUtils.catchThrowableStackInfo(null));
    }

    @Test
    void catchThrowableStackInfo_exception_containsMessage() {
        String stackInfo = FuncUtils.catchThrowableStackInfo(new RuntimeException("test error"));
        assertTrue(stackInfo.contains("test error"));
        assertTrue(stackInfo.contains("RuntimeException"));
    }

    @Test
    void catchThrowableStackInfo_nestedCause_containsBoth() {
        Exception cause = new IllegalArgumentException("root cause");
        Exception wrapper = new RuntimeException("wrapper", cause);
        String stackInfo = FuncUtils.catchThrowableStackInfo(wrapper);
        assertTrue(stackInfo.contains("wrapper"));
        assertTrue(stackInfo.contains("root cause"));
    }
}

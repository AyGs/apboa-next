package com.hxh.apboa.common.r;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * R (响应体包装类) 单元测试
 */
class RTest {

    // ======================== data ========================

    @Test
    void data_withNonNullData_returnsSuccess() {
        R<String> r = R.data("hello");
        assertEquals(200, r.getCode());
        assertTrue(r.isSuccess());
        assertEquals("hello", r.getData());
    }

    @Test
    void data_withNullData_returnsNoDataMsg() {
        R<String> r = R.data(null);
        assertEquals(200, r.getCode());
        assertEquals("暂无数据", r.getMsg());
    }

    @Test
    void data_withCustomMsg() {
        R<Integer> r = R.data(42, "custom message");
        assertEquals(42, r.getData());
        assertEquals("custom message", r.getMsg());
    }

    // ======================== success ========================

    @Test
    void success_withMsg() {
        R<Object> r = R.success("操作成功");
        assertEquals(200, r.getCode());
        assertEquals("操作成功", r.getMsg());
    }

    // ======================== fail ========================

    @Test
    void fail_withMsg() {
        R<Object> r = R.fail("something went wrong");
        assertFalse(r.isSuccess());
        assertEquals("something went wrong", r.getMsg());
    }

    @Test
    void fail_withCodeAndMsg() {
        R<Object> r = R.fail(400, "bad request");
        assertEquals(400, r.getCode());
        assertFalse(r.isSuccess());
        assertEquals("bad request", r.getMsg());
    }

    // ======================== status ========================

    @Test
    void status_true_returnsSuccess() {
        R<Object> r = R.status(true);
        assertTrue(r.isSuccess());
    }

    @Test
    void status_false_returnsFail() {
        R<Object> r = R.status(false);
        assertFalse(r.isSuccess());
    }

    // ======================== isSuccess static ========================

    @Test
    void isSuccess_static_null_returnsFalse() {
        assertFalse(R.isSuccess(null));
    }

    @Test
    void isSuccess_static_successResult_returnsTrue() {
        assertTrue(R.isSuccess(R.data("ok")));
    }

    @Test
    void isNotSuccess_failResult_returnsTrue() {
        assertTrue(R.isNotSuccess(R.fail("err")));
    }

    // ======================== constructor with Throwable ========================

    @Test
    void constructor_withThrowable_containsMessage() {
        R<Object> r = new R<>(new RuntimeException("boom"));
        assertEquals("boom", r.getMsg());
        assertFalse(r.isSuccess());
    }

    // ======================== toString ========================

    @Test
    void toString_containsFields() {
        R<String> r = R.data("test");
        String str = r.toString();
        assertTrue(str.contains("code=200"));
        assertTrue(str.contains("data=test"));
        assertTrue(str.contains("success=true"));
    }

    // ======================== setter chain ========================

    @Test
    void setters_returnThis() {
        R<String> r = new R<>();
        R<String> result = r.setCode(201).setMsg("created").setData("item").setSuccess(true);
        assertSame(r, result);
        assertEquals(201, r.getCode());
        assertEquals("created", r.getMsg());
        assertEquals("item", r.getData());
        assertTrue(r.isSuccess());
    }
}

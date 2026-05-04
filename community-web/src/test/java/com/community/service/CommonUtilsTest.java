package com.community.service;

import com.community.common.enums.ActivityStatus;
import com.community.common.util.CommonUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("通用工具类测试")
class CommonUtilsTest {

    @Test
    @DisplayName("测试时间重叠检测 - 完全不重叠")
    void testIsTimeOverlap_NoOverlap() {
        LocalDateTime start1 = LocalDateTime.of(2024, 1, 1, 9, 0);
        LocalDateTime end1 = LocalDateTime.of(2024, 1, 1, 10, 0);
        LocalDateTime start2 = LocalDateTime.of(2024, 1, 1, 11, 0);
        LocalDateTime end2 = LocalDateTime.of(2024, 1, 1, 12, 0);

        assertFalse(CommonUtils.isTimeOverlap(start1, end1, start2, end2));
        assertFalse(CommonUtils.isTimeOverlap(start2, end2, start1, end1));
    }

    @Test
    @DisplayName("测试时间重叠检测 - 完全重叠")
    void testIsTimeOverlap_FullOverlap() {
        LocalDateTime start1 = LocalDateTime.of(2024, 1, 1, 9, 0);
        LocalDateTime end1 = LocalDateTime.of(2024, 1, 1, 12, 0);
        LocalDateTime start2 = LocalDateTime.of(2024, 1, 1, 10, 0);
        LocalDateTime end2 = LocalDateTime.of(2024, 1, 1, 11, 0);

        assertTrue(CommonUtils.isTimeOverlap(start1, end1, start2, end2));
        assertTrue(CommonUtils.isTimeOverlap(start2, end2, start1, end1));
    }

    @Test
    @DisplayName("测试时间重叠检测 - 部分重叠 - 左边界")
    void testIsTimeOverlap_PartialOverlap_Left() {
        LocalDateTime start1 = LocalDateTime.of(2024, 1, 1, 9, 0);
        LocalDateTime end1 = LocalDateTime.of(2024, 1, 1, 11, 0);
        LocalDateTime start2 = LocalDateTime.of(2024, 1, 1, 10, 0);
        LocalDateTime end2 = LocalDateTime.of(2024, 1, 1, 12, 0);

        assertTrue(CommonUtils.isTimeOverlap(start1, end1, start2, end2));
    }

    @Test
    @DisplayName("测试时间重叠检测 - 部分重叠 - 右边界")
    void testIsTimeOverlap_PartialOverlap_Right() {
        LocalDateTime start1 = LocalDateTime.of(2024, 1, 1, 10, 0);
        LocalDateTime end1 = LocalDateTime.of(2024, 1, 1, 12, 0);
        LocalDateTime start2 = LocalDateTime.of(2024, 1, 1, 9, 0);
        LocalDateTime end2 = LocalDateTime.of(2024, 1, 1, 11, 0);

        assertTrue(CommonUtils.isTimeOverlap(start1, end1, start2, end2));
    }

    @Test
    @DisplayName("测试时间重叠检测 - 边界接触")
    void testIsTimeOverlap_Touching() {
        LocalDateTime start1 = LocalDateTime.of(2024, 1, 1, 9, 0);
        LocalDateTime end1 = LocalDateTime.of(2024, 1, 1, 10, 0);
        LocalDateTime start2 = LocalDateTime.of(2024, 1, 1, 10, 0);
        LocalDateTime end2 = LocalDateTime.of(2024, 1, 1, 11, 0);

        assertFalse(CommonUtils.isTimeOverlap(start1, end1, start2, end2));
    }

    @Test
    @DisplayName("测试时间重叠检测 - 完全相同时间段")
    void testIsTimeOverlap_SameTime() {
        LocalDateTime start1 = LocalDateTime.of(2024, 1, 1, 9, 0);
        LocalDateTime end1 = LocalDateTime.of(2024, 1, 1, 10, 0);
        LocalDateTime start2 = LocalDateTime.of(2024, 1, 1, 9, 0);
        LocalDateTime end2 = LocalDateTime.of(2024, 1, 1, 10, 0);

        assertTrue(CommonUtils.isTimeOverlap(start1, end1, start2, end2));
    }

    @Test
    @DisplayName("测试时间包含检测 - 时间在范围内")
    void testIsTimeWithin_WithinRange() {
        LocalDateTime time = LocalDateTime.of(2024, 1, 1, 10, 0);
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 9, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 1, 12, 0);

        assertTrue(CommonUtils.isTimeWithin(time, start, end));
    }

    @Test
    @DisplayName("测试时间包含检测 - 时间在边界上")
    void testIsTimeWithin_OnBoundary() {
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 9, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 1, 12, 0);

        assertTrue(CommonUtils.isTimeWithin(start, start, end));
        assertTrue(CommonUtils.isTimeWithin(end, start, end));
    }

    @Test
    @DisplayName("测试时间包含检测 - 时间在范围外")
    void testIsTimeWithin_OutsideRange() {
        LocalDateTime before = LocalDateTime.of(2024, 1, 1, 8, 0);
        LocalDateTime after = LocalDateTime.of(2024, 1, 1, 13, 0);
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 9, 0);
        LocalDateTime end = LocalDateTime.of(2024, 1, 1, 12, 0);

        assertFalse(CommonUtils.isTimeWithin(before, start, end));
        assertFalse(CommonUtils.isTimeWithin(after, start, end));
    }

    @Test
    @DisplayName("测试ID生成 - 不为空")
    void testGenerateId_NotNull() {
        String id1 = CommonUtils.generateId();
        String id2 = CommonUtils.generateId();

        assertNotNull(id1);
        assertNotNull(id2);
        assertNotEquals(id1, id2);
    }

    @Test
    @DisplayName("测试JSON序列化和反序列化")
    void testJsonSerialization() {
        TestObject obj = new TestObject("test", 123);

        String json = CommonUtils.toJson(obj);
        assertNotNull(json);

        TestObject result = CommonUtils.fromJson(json, TestObject.class);
        assertNotNull(result);
        assertEquals("test", result.getName());
        assertEquals(123, result.getValue());
    }

    static class TestObject {
        private String name;
        private int value;

        public TestObject() {}

        public TestObject(String name, int value) {
            this.name = name;
            this.value = value;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public int getValue() { return value; }
        public void setValue(int value) { this.value = value; }
    }
}

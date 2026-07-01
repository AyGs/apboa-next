package com.hxh.apboa.engine.workspace.hook;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * PathValidator 单元测试
 */
class PathValidatorTest {

    private PathValidator validator;

    @BeforeEach
    void setUp() {
        validator = new PathValidator();
    }

    // ======================== validateRelativePath ========================

    @Test
    void validateRelativePath_null_noException() {
        assertDoesNotThrow(() -> validator.validateRelativePath(null, "path", false));
    }

    @Test
    void validateRelativePath_blank_noException() {
        assertDoesNotThrow(() -> validator.validateRelativePath("   ", "path", false));
    }

    @Test
    void validateRelativePath_relativePath_noException() {
        assertDoesNotThrow(() -> validator.validateRelativePath("src/main/file.txt", "path", false));
    }

    @Test
    void validateRelativePath_absoluteUnixPath_throws() {
        assertThrows(WorkspaceSecurityException.class, () ->
                validator.validateRelativePath("/etc/passwd", "path", false));
    }

    @Test
    void validateRelativePath_absoluteWindowsPath_throws() {
        assertThrows(WorkspaceSecurityException.class, () ->
                validator.validateRelativePath("C:\\Users\\file.txt", "path", false));
    }

    @Test
    void validateRelativePath_dotDotWithoutSkillsPrefix_throws() {
        assertThrows(WorkspaceSecurityException.class, () ->
                validator.validateRelativePath("../secret/file.txt", "path", false));
    }

    @Test
    void validateRelativePath_dotDotWithSkillsPrefixAllowed_noException() {
        assertDoesNotThrow(() ->
                validator.validateRelativePath("../../skills/my_skill.sh", "path", true));
    }

    @Test
    void validateRelativePath_dotDotWithSkillsPrefixNotAllowed_throws() {
        assertThrows(WorkspaceSecurityException.class, () ->
                validator.validateRelativePath("../../skills/my_skill.sh", "path", false));
    }

    @Test
    void validateRelativePath_dotDotAfterSkillsPrefix_throws() {
        assertThrows(WorkspaceSecurityException.class, () ->
                validator.validateRelativePath("../../skills/../etc/passwd", "path", true));
    }

    @Test
    void validateRelativePath_backslashNormalized() {
        assertThrows(WorkspaceSecurityException.class, () ->
                validator.validateRelativePath("..\\..\\secrets\\key.txt", "path", false));
    }

    // ======================== validatePathParam ========================

    @Test
    void validatePathParam_nullValue_noException() {
        Map<String, Object> input = new HashMap<>();
        assertDoesNotThrow(() -> validator.validatePathParam(input, "file", false));
    }

    @Test
    void validatePathParam_validRelativePath_noException() {
        Map<String, Object> input = Map.of("file", "src/main.java");
        assertDoesNotThrow(() -> validator.validatePathParam(input, "file", false));
    }

    @Test
    void validatePathParam_absolutePath_throws() {
        Map<String, Object> input = Map.of("file", "/etc/passwd");
        assertThrows(WorkspaceSecurityException.class, () ->
                validator.validatePathParam(input, "file", false));
    }

    // ======================== isPathViolation ========================

    @Test
    void isPathViolation_absoluteUnix_returnsTrue() {
        assertTrue(validator.isPathViolation("/etc/passwd"));
    }

    @Test
    void isPathViolation_absoluteWindows_returnsTrue() {
        assertTrue(validator.isPathViolation("C:\\Windows\\System32"));
    }

    @Test
    void isPathViolation_dotDot_returnsTrue() {
        assertTrue(validator.isPathViolation("../../secret"));
    }

    @Test
    void isPathViolation_relativeSafe_returnsFalse() {
        assertFalse(validator.isPathViolation("src/main/file.txt"));
    }

    @Test
    void isPathViolation_simpleFileName_returnsFalse() {
        assertFalse(validator.isPathViolation("file.txt"));
    }

    @Test
    void isPathViolation_backslashNormalized() {
        assertTrue(validator.isPathViolation("..\\..\\etc\\passwd"));
    }

    @Test
    void isPathViolation_dotDotInMiddle_returnsTrue() {
        assertTrue(validator.isPathViolation("src/../../../etc/passwd"));
    }
}

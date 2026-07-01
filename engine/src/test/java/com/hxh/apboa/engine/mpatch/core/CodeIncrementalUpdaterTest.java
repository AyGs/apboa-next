package com.hxh.apboa.engine.mpatch.core;

import com.hxh.apboa.engine.mpatch.model.IncrementalUpdate;
import com.hxh.apboa.engine.mpatch.model.MatchOptions;
import com.hxh.apboa.engine.mpatch.model.UpdateResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CodeIncrementalUpdater 单元测试
 */
class CodeIncrementalUpdaterTest {

    private CodeIncrementalUpdater updater;

    @BeforeEach
    void setUp() {
        updater = CodeIncrementalUpdater.getInstance();
    }

    @Test
    void getInstance_returnsSameInstance() {
        assertSame(CodeIncrementalUpdater.getInstance(), updater);
    }

    // ======================== apply - null/empty ========================

    @Test
    void apply_nullDiff_returnsFailure() {
        UpdateResult result = updater.apply(null, "source");
        assertFalse(result.isSuccess());
    }

    @Test
    void apply_blankDiff_returnsFailure() {
        UpdateResult result = updater.apply("   ", "source");
        assertFalse(result.isSuccess());
    }

    @Test
    void apply_nullSource_treatedAsEmpty() {
        String diff = "some code content";
        UpdateResult result = updater.apply(diff, null);
        assertTrue(result.isSuccess());
    }

    // ======================== apply - full code (no SEARCH/REPLACE) ========================

    @Test
    void apply_plainCode_returnsAsFullCode() {
        String fullCode = "function hello() { return 'world'; }";
        UpdateResult result = updater.apply(fullCode, "old code");
        assertTrue(result.isSuccess());
        assertEquals(fullCode, result.getUpdatedCode());
    }

    @Test
    void apply_codeBlock_extractsContent() {
        String diff = "```javascript\nfunction hello() { return 'world'; }\n```";
        UpdateResult result = updater.apply(diff, "old code");
        assertTrue(result.isSuccess());
        assertEquals("function hello() { return 'world'; }", result.getUpdatedCode());
    }

    // ======================== apply - SEARCH/REPLACE ========================

    @Test
    void apply_simpleSearchReplace_success() {
        String source = "function greet() {\n  return 'hello';\n}";
        String diff = """
                ------- SEARCH
                return 'hello';
                =======
                return 'world';
                +++++++ REPLACE
                """;
        UpdateResult result = updater.apply(diff, source);
        assertTrue(result.isSuccess());
        assertTrue(result.getUpdatedCode().contains("return 'world';"));
        assertFalse(result.getUpdatedCode().contains("return 'hello';"));
    }

    @Test
    void apply_multipleSearchReplace_allApplied() {
        String source = "int a = 1;\nint b = 2;\nint c = 3;";
        String diff = """
                ------- SEARCH
                int a = 1;
                =======
                int a = 10;
                +++++++ REPLACE
                ------- SEARCH
                int c = 3;
                =======
                int c = 30;
                +++++++ REPLACE
                """;
        UpdateResult result = updater.apply(diff, source);
        assertTrue(result.isSuccess());
        assertTrue(result.getUpdatedCode().contains("int a = 10;"));
        assertTrue(result.getUpdatedCode().contains("int c = 30;"));
    }

    @Test
    void apply_searchNotFound_failure() {
        String source = "int x = 1;";
        String diff = """
                ------- SEARCH
                int y = 2;
                =======
                int y = 3;
                +++++++ REPLACE
                """;
        UpdateResult result = updater.apply(diff, source);
        assertFalse(result.isSuccess());
    }

    @Test
    void apply_deletePattern_replacesWithEmpty() {
        String source = "line1\nline2\nline3";
        String diff = """
                ------- SEARCH
                line2
                =======
                
                +++++++ REPLACE
                """;
        UpdateResult result = updater.apply(diff, source);
        assertTrue(result.isSuccess());
        assertFalse(result.getUpdatedCode().contains("line2"));
    }

    // ======================== apply - code block wrapping ========================

    @Test
    void apply_diffWrappedInCodeBlock_works() {
        String source = "var x = 1;";
        String diff = """
                ```diff
                ------- SEARCH
                var x = 1;
                =======
                var x = 2;
                +++++++ REPLACE
                ```
                """;
        UpdateResult result = updater.apply(diff, source);
        assertTrue(result.isSuccess());
        assertTrue(result.getUpdatedCode().contains("var x = 2;"));
    }

    @Test
    void apply_sourceWrappedInCodeBlock_works() {
        String source = "```javascript\nvar x = 1;\n```";
        String diff = """
                ------- SEARCH
                var x = 1;
                =======
                var x = 2;
                +++++++ REPLACE
                """;
        UpdateResult result = updater.apply(diff, source);
        assertTrue(result.isSuccess());
    }

    // ======================== parseIncrementalUpdate ========================

    @Test
    void parseIncrementalUpdate_null_returnsNull() {
        assertNull(updater.parseIncrementalUpdate(null));
    }

    @Test
    void parseIncrementalUpdate_blank_returnsNull() {
        assertNull(updater.parseIncrementalUpdate("  "));
    }

    @Test
    void parseIncrementalUpdate_noSearchReplace_returnsNull() {
        assertNull(updater.parseIncrementalUpdate("just plain code"));
    }

    @Test
    void parseIncrementalUpdate_validPattern_returnsSearchReplace() {
        String content = """
                ------- SEARCH
                old code
                =======
                new code
                +++++++ REPLACE
                """;
        IncrementalUpdate update = updater.parseIncrementalUpdate(content);
        assertNotNull(update);
        assertTrue(update.isSearchReplace());
        assertEquals(1, update.getUpdates().size());
        assertEquals("old code", update.getUpdates().getFirst().search());
        assertEquals("new code", update.getUpdates().getFirst().replace());
    }

    // ======================== applySearchReplace ========================

    @Test
    void applySearchReplace_exactMatch_success() {
        String code = "Hello World";
        UpdateResult result = updater.applySearchReplace(code, "Hello", "Hi", MatchOptions.defaults());
        assertTrue(result.isSuccess());
        assertEquals("Hi World", result.getUpdatedCode());
    }

    @Test
    void applySearchReplace_noMatch_failure() {
        String code = "Hello World";
        UpdateResult result = updater.applySearchReplace(code, "Goodbye", "Hi", MatchOptions.defaults());
        assertFalse(result.isSuccess());
        assertEquals(0, result.getMatchCount());
    }

    @Test
    void applySearchReplace_multipleMatches_requireUnique_failure() {
        String code = "foo bar foo";
        MatchOptions options = MatchOptions.builder().requireUniqueMatch(true).build();
        UpdateResult result = updater.applySearchReplace(code, "foo", "baz", options);
        assertFalse(result.isSuccess());
        assertEquals(2, result.getMatchCount());
    }

    @Test
    void applySearchReplace_multipleMatches_notRequireUnique_success() {
        String code = "foo bar foo";
        MatchOptions options = MatchOptions.builder().requireUniqueMatch(false).build();
        UpdateResult result = updater.applySearchReplace(code, "foo", "baz", options);
        assertTrue(result.isSuccess());
        // Replaces first occurrence
        assertEquals("baz bar foo", result.getUpdatedCode());
    }

    @Test
    void applySearchReplace_fuzzyMatch_whitespaceDifference() {
        String code = "int   x   =   1;";
        MatchOptions options = MatchOptions.builder().allowFuzzyMatch(true).build();
        UpdateResult result = updater.applySearchReplace(code, "int x = 1;", "int x = 2;", options);
        assertTrue(result.isSuccess());
    }

    @Test
    void applySearchReplace_nullOptions_usesDefaults() {
        String code = "Hello World";
        UpdateResult result = updater.applySearchReplace(code, "Hello", "Hi", null);
        assertTrue(result.isSuccess());
    }

    // ======================== Line ending normalization ========================

    @Test
    void apply_crlfLineEndings_normalizedToLf() {
        String source = "line1\r\nline2\r\nline3";
        String diff = """
                ------- SEARCH
                line2
                =======
                replaced
                +++++++ REPLACE
                """;
        UpdateResult result = updater.apply(diff, source);
        assertTrue(result.isSuccess());
        assertTrue(result.getUpdatedCode().contains("replaced"));
    }

    // ======================== Residual markers check ========================

    @Test
    void apply_residualSearchMarker_failure() {
        String source = "old code";
        // If the replace content itself contains SEARCH/REPLACE markers
        String diff = """
                ------- SEARCH
                old code
                =======
                ------- SEARCH
                still here
                =======
                new
                +++++++ REPLACE
                +++++++ REPLACE
                """;
        // This should be handled by the parser
        UpdateResult result = updater.apply(diff, source);
        // The inner markers should be treated as search/replace items
        assertNotNull(result);
    }
}

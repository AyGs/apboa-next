package com.hxh.apboa.engine.security.script.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ScriptType 单元测试
 */
class ScriptTypeTest {

    // ======================== fromFileName ========================

    @ParameterizedTest
    @ValueSource(strings = {"install.sh", "deploy.bash", "setup.zsh", "run.ksh", "config.fish"})
    void fromFileName_shellExtensions(String fileName) {
        assertEquals(Optional.of(ScriptType.SHELL), ScriptType.fromFileName(fileName));
    }

    @ParameterizedTest
    @ValueSource(strings = {"main.py", "test.py3", "gui.pyw", "notebook.ipy", "fast.pyx"})
    void fromFileName_pythonExtensions(String fileName) {
        assertEquals(Optional.of(ScriptType.PYTHON), ScriptType.fromFileName(fileName));
    }

    @ParameterizedTest
    @ValueSource(strings = {"app.js", "module.mjs", "common.cjs", "component.jsx", "index.ts", "component.tsx"})
    void fromFileName_nodeJsExtensions(String fileName) {
        assertEquals(Optional.of(ScriptType.NODEJS), ScriptType.fromFileName(fileName));
    }

    @ParameterizedTest
    @ValueSource(strings = {"page.html", "page.htm", "doc.xhtml", "server.shtml", "icon.svg"})
    void fromFileName_htmlExtensions(String fileName) {
        assertEquals(Optional.of(ScriptType.HTML), ScriptType.fromFileName(fileName));
    }

    @Test
    void fromFileName_unknownExtension_returnsEmpty() {
        assertEquals(Optional.empty(), ScriptType.fromFileName("image.png"));
    }

    @Test
    void fromFileName_null_returnsEmpty() {
        assertEquals(Optional.empty(), ScriptType.fromFileName(null));
    }

    @Test
    void fromFileName_blank_returnsEmpty() {
        assertEquals(Optional.empty(), ScriptType.fromFileName("   "));
    }

    @Test
    void fromFileName_caseInsensitive() {
        assertEquals(Optional.of(ScriptType.SHELL), ScriptType.fromFileName("SCRIPT.SH"));
        assertEquals(Optional.of(ScriptType.PYTHON), ScriptType.fromFileName("Main.PY"));
    }

    // ======================== fromTypeName ========================

    @Test
    void fromTypeName_shell() {
        assertEquals(Optional.of(ScriptType.SHELL), ScriptType.fromTypeName("shell"));
    }

    @Test
    void fromTypeName_python() {
        assertEquals(Optional.of(ScriptType.PYTHON), ScriptType.fromTypeName("python"));
    }

    @Test
    void fromTypeName_nodejs() {
        assertEquals(Optional.of(ScriptType.NODEJS), ScriptType.fromTypeName("nodejs"));
    }

    @Test
    void fromTypeName_html() {
        assertEquals(Optional.of(ScriptType.HTML), ScriptType.fromTypeName("html"));
    }

    @Test
    void fromTypeName_caseInsensitive() {
        assertEquals(Optional.of(ScriptType.SHELL), ScriptType.fromTypeName("SHELL"));
        assertEquals(Optional.of(ScriptType.PYTHON), ScriptType.fromTypeName("Python"));
    }

    @Test
    void fromTypeName_null_returnsEmpty() {
        assertEquals(Optional.empty(), ScriptType.fromTypeName(null));
    }

    @Test
    void fromTypeName_unknown_returnsEmpty() {
        assertEquals(Optional.empty(), ScriptType.fromTypeName("rust"));
    }

    // ======================== getTypeName / getExtensions ========================

    @Test
    void getTypeName_shell() {
        assertEquals("shell", ScriptType.SHELL.getTypeName());
    }

    @Test
    void getExtensions_notEmpty() {
        for (ScriptType type : ScriptType.values()) {
            assertFalse(type.getExtensions().isEmpty());
        }
    }
}

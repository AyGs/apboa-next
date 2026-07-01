package com.hxh.apboa.engine.security.script.checker;

import com.hxh.apboa.engine.security.script.model.FindingCategory;
import com.hxh.apboa.engine.security.script.model.ScriptType;
import com.hxh.apboa.engine.security.script.model.SecurityFinding;
import com.hxh.apboa.engine.security.script.model.Severity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * PythonSecurityChecker 单元测试
 */
class PythonSecurityCheckerTest {

    private PythonSecurityChecker checker;

    @BeforeEach
    void setUp() {
        checker = new PythonSecurityChecker();
    }

    @Test
    void supportedType_isPython() {
        assertEquals(ScriptType.PYTHON, checker.supportedType());
    }

    @Test
    void check_safeScript_noFindings() {
        String script = """
                import json
                data = json.loads('{"key": "value"}')
                print(data)
                """;
        List<SecurityFinding> findings = checker.check(script);
        assertTrue(findings.isEmpty());
    }

    // ======================== Command Execution ========================

    @Test
    void check_osSystem_detects() {
        String script = "os.system('ls -la')";
        List<SecurityFinding> findings = checker.check(script);
        assertTrue(findings.stream().anyMatch(f ->
                f.category() == FindingCategory.COMMAND_INJECTION));
    }

    @Test
    void check_subprocessShellTrue_detectsCritical() {
        String script = "subprocess.call('ls', shell=True)";
        List<SecurityFinding> findings = checker.check(script);
        assertTrue(findings.stream().anyMatch(f ->
                f.severity() == Severity.CRITICAL));
    }

    @Test
    void check_osPopen_detects() {
        String script = "os.popen('cat /etc/passwd')";
        List<SecurityFinding> findings = checker.check(script);
        assertFalse(findings.isEmpty());
    }

    // ======================== Code Execution ========================

    @Test
    void check_eval_detectsCritical() {
        String script = "eval(user_input)";
        List<SecurityFinding> findings = checker.check(script);
        assertTrue(findings.stream().anyMatch(f ->
                f.category() == FindingCategory.CODE_EXECUTION &&
                        f.severity() == Severity.CRITICAL));
    }

    @Test
    void check_exec_detectsCritical() {
        String script = "exec(code_string)";
        List<SecurityFinding> findings = checker.check(script);
        assertTrue(findings.stream().anyMatch(f ->
                f.category() == FindingCategory.CODE_EXECUTION));
    }

    // ======================== Deserialization ========================

    @Test
    void check_pickleLoads_detectsCritical() {
        String script = "pickle.loads(data)";
        List<SecurityFinding> findings = checker.check(script);
        assertTrue(findings.stream().anyMatch(f ->
                f.category() == FindingCategory.DESERIALIZATION &&
                        f.severity() == Severity.CRITICAL));
    }

    @Test
    void check_yamlUnsafeLoad_detectsCritical() {
        String script = "yaml.unsafe_load(content)";
        List<SecurityFinding> findings = checker.check(script);
        assertTrue(findings.stream().anyMatch(f ->
                f.category() == FindingCategory.DESERIALIZATION));
    }

    // ======================== Sandbox Escape ========================

    @Test
    void check_subclasses_detectsCritical() {
        String script = "''.__class__.__mro__[2].__subclasses__()";
        List<SecurityFinding> findings = checker.check(script);
        assertTrue(findings.stream().anyMatch(f ->
                f.category() == FindingCategory.SANDBOX_ESCAPE));
    }

    @Test
    void check_ctypes_detectsCritical() {
        String script = "ctypes.CDLL('libc.so.6')";
        List<SecurityFinding> findings = checker.check(script);
        assertTrue(findings.stream().anyMatch(f ->
                f.category() == FindingCategory.SANDBOX_ESCAPE));
    }

    // ======================== File Destruction ========================

    @Test
    void check_shutilRmtreeRoot_detectsCritical() {
        String script = "shutil.rmtree('/')";
        List<SecurityFinding> findings = checker.check(script);
        assertTrue(findings.stream().anyMatch(f ->
                f.category() == FindingCategory.FILE_DESTRUCTION &&
                        f.severity() == Severity.CRITICAL));
    }

    // ======================== Privilege Escalation ========================

    @Test
    void check_setuid0_detectsCritical() {
        String script = "os.setuid(0)";
        List<SecurityFinding> findings = checker.check(script);
        assertTrue(findings.stream().anyMatch(f ->
                f.category() == FindingCategory.PRIVILEGE_ESCALATION));
    }

    // ======================== Information Gathering ========================

    @Test
    void check_readEtcPasswd_detects() {
        String script = "open('/etc/passwd')";
        List<SecurityFinding> findings = checker.check(script);
        assertTrue(findings.stream().anyMatch(f ->
                f.category() == FindingCategory.INFORMATION_GATHERING));
    }

    @Test
    void check_readEnvFile_detectsCritical() {
        String script = "open('.env')";
        List<SecurityFinding> findings = checker.check(script);
        assertTrue(findings.stream().anyMatch(f ->
                f.category() == FindingCategory.INFORMATION_GATHERING &&
                        f.severity() == Severity.CRITICAL));
    }

    // ======================== Reverse Shell ========================

    @Test
    void check_osDup2_detectsCritical() {
        String script = "os.dup2(s.fileno(), 0)";
        List<SecurityFinding> findings = checker.check(script);
        assertTrue(findings.stream().anyMatch(f ->
                f.category() == FindingCategory.REVERSE_SHELL));
    }

    // ======================== Line Numbers ========================

    @Test
    void check_multipleFindings_correctLineNumbers() {
        String script = """
                import os
                os.system('ls')
                eval('print(1)')
                """;
        List<SecurityFinding> findings = checker.check(script);
        assertTrue(findings.stream().anyMatch(f -> f.lineNumber() == 2));
        assertTrue(findings.stream().anyMatch(f -> f.lineNumber() == 3));
    }

}

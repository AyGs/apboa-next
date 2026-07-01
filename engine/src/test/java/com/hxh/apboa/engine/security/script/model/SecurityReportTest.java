package com.hxh.apboa.engine.security.script.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * SecurityReport 单元测试
 */
class SecurityReportTest {

    @Test
    void of_emptyFindings_isSafe() {
        SecurityReport report = SecurityReport.of("test.sh", ScriptType.SHELL, List.of());
        assertTrue(report.safe());
        assertEquals(0, report.totalCount());
        assertTrue(report.findings().isEmpty());
        assertTrue(report.severityDistribution().isEmpty());
        assertTrue(report.categoryDistribution().isEmpty());
    }

    @Test
    void of_withOnlyLowFindings_isSafe() {
        SecurityFinding finding = SecurityFinding.of(
                Severity.LOW, FindingCategory.INFORMATION_GATHERING,
                "TEST-001", "low finding", "matched", 1, "suggestion"
        );
        SecurityReport report = SecurityReport.of("test.sh", ScriptType.SHELL, List.of(finding));
        assertTrue(report.safe());
        assertEquals(1, report.totalCount());
    }

    @Test
    void of_withMediumFindings_isSafe() {
        SecurityFinding finding = SecurityFinding.of(
                Severity.MEDIUM, FindingCategory.COMMAND_INJECTION,
                "TEST-002", "medium finding", "matched", 5, "suggestion"
        );
        SecurityReport report = SecurityReport.of("test.py", ScriptType.PYTHON, List.of(finding));
        assertTrue(report.safe());
    }

    @Test
    void of_withHighFinding_isNotSafe() {
        SecurityFinding finding = SecurityFinding.of(
                Severity.HIGH, FindingCategory.REVERSE_SHELL,
                "TEST-003", "high finding", "nc -e /bin/sh", 3, "remove it"
        );
        SecurityReport report = SecurityReport.of("test.sh", ScriptType.SHELL, List.of(finding));
        assertFalse(report.safe());
    }

    @Test
    void of_withCriticalFinding_isNotSafe() {
        SecurityFinding finding = SecurityFinding.of(
                Severity.CRITICAL, FindingCategory.FILE_DESTRUCTION,
                "TEST-004", "critical finding", "rm -rf /", 1, "don't do this"
        );
        SecurityReport report = SecurityReport.of("test.sh", ScriptType.SHELL, List.of(finding));
        assertFalse(report.safe());
    }

    @Test
    void of_severityDistribution_isCorrect() {
        List<SecurityFinding> findings = List.of(
                SecurityFinding.of(Severity.HIGH, FindingCategory.COMMAND_INJECTION, "A", "d", "m", 1, "s"),
                SecurityFinding.of(Severity.HIGH, FindingCategory.REVERSE_SHELL, "B", "d", "m", 2, "s"),
                SecurityFinding.of(Severity.CRITICAL, FindingCategory.FILE_DESTRUCTION, "C", "d", "m", 3, "s")
        );
        SecurityReport report = SecurityReport.of("test.sh", ScriptType.SHELL, findings);
        assertEquals(3, report.totalCount());
        assertEquals(2L, report.severityDistribution().get(Severity.HIGH));
        assertEquals(1L, report.severityDistribution().get(Severity.CRITICAL));
    }

    @Test
    void of_categoryDistribution_isCorrect() {
        List<SecurityFinding> findings = List.of(
                SecurityFinding.of(Severity.HIGH, FindingCategory.COMMAND_INJECTION, "A", "d", "m", 1, "s"),
                SecurityFinding.of(Severity.HIGH, FindingCategory.COMMAND_INJECTION, "B", "d", "m", 2, "s"),
                SecurityFinding.of(Severity.CRITICAL, FindingCategory.FILE_DESTRUCTION, "C", "d", "m", 3, "s")
        );
        SecurityReport report = SecurityReport.of("test.sh", ScriptType.SHELL, findings);
        assertEquals(2L, report.categoryDistribution().get(FindingCategory.COMMAND_INJECTION));
        assertEquals(1L, report.categoryDistribution().get(FindingCategory.FILE_DESTRUCTION));
    }

    @Test
    void of_findingsListIsUnmodifiable() {
        SecurityFinding finding = SecurityFinding.of(
                Severity.LOW, FindingCategory.INFORMATION_GATHERING, "A", "d", "m", 1, "s"
        );
        SecurityReport report = SecurityReport.of("test.sh", ScriptType.SHELL, List.of(finding));
        assertThrows(UnsupportedOperationException.class, () ->
                report.findings().add(finding));
    }

    @Test
    void of_preservesFileName() {
        SecurityReport report = SecurityReport.of("my_script.sh", ScriptType.SHELL, List.of());
        assertEquals("my_script.sh", report.fileName());
    }

    @Test
    void of_preservesScriptType() {
        SecurityReport report = SecurityReport.of("test.py", ScriptType.PYTHON, List.of());
        assertEquals(ScriptType.PYTHON, report.scriptType());
    }
}

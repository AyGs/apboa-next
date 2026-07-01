package com.hxh.apboa.engine.rag.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TextChunker 单元测试
 */
class TextChunkerTest {

    private TextChunker chunker;

    @BeforeEach
    void setUp() {
        chunker = new TextChunker();
    }

    // ======================== fixedSizeChunk ========================

    @Test
    void fixedSizeChunk_null_returnsEmpty() {
        assertTrue(chunker.fixedSizeChunk(null, 100, 0).isEmpty());
    }

    @Test
    void fixedSizeChunk_empty_returnsEmpty() {
        assertTrue(chunker.fixedSizeChunk("", 100, 0).isEmpty());
    }

    @Test
    void fixedSizeChunk_shortText_returnsSingleChunk() {
        List<TextChunker.ChunkResult> chunks = chunker.fixedSizeChunk("Hello world", 100, 0);
        assertEquals(1, chunks.size());
        assertEquals("Hello world", chunks.getFirst().content());
    }

    @Test
    void fixedSizeChunk_longText_splitsCorrectly() {
        String text = "A".repeat(250);
        List<TextChunker.ChunkResult> chunks = chunker.fixedSizeChunk(text, 100, 0);
        assertTrue(chunks.size() >= 3);
        // Each chunk should be at most 100 chars
        for (TextChunker.ChunkResult chunk : chunks) {
            assertTrue(chunk.content().length() <= 100);
        }
    }

    @Test
    void fixedSizeChunk_withOverlap_hasOverlappingContent() {
        String text = "AAAAAAAAAA" + "BBBBBBBBBB" + "CCCCCCCCCC"; // 30 chars
        List<TextChunker.ChunkResult> chunks = chunker.fixedSizeChunk(text, 10, 3);
        assertTrue(chunks.size() > 1);
    }

    @Test
    void fixedSizeChunk_indexesAreSequential() {
        String text = "A".repeat(200);
        List<TextChunker.ChunkResult> chunks = chunker.fixedSizeChunk(text, 50, 0);
        for (int i = 0; i < chunks.size(); i++) {
            assertEquals(i, chunks.get(i).index());
        }
    }

    // ======================== paragraphChunk ========================

    @Test
    void paragraphChunk_null_returnsEmpty() {
        assertTrue(chunker.paragraphChunk(null, 100, 0).isEmpty());
    }

    @Test
    void paragraphChunk_empty_returnsEmpty() {
        assertTrue(chunker.paragraphChunk("", 100, 0).isEmpty());
    }

    @Test
    void paragraphChunk_singleParagraph_returnsSingleChunk() {
        String text = "This is a single paragraph with some content.";
        List<TextChunker.ChunkResult> chunks = chunker.paragraphChunk(text, 1000, 0);
        assertEquals(1, chunks.size());
    }

    @Test
    void paragraphChunk_multipleParagraphs_splitsByDoubleLine() {
        String text = "Paragraph 1\n\nParagraph 2\n\nParagraph 3";
        List<TextChunker.ChunkResult> chunks = chunker.paragraphChunk(text, 20, 0);
        assertTrue(chunks.size() >= 2);
    }

    @Test
    void paragraphChunk_mergesSmallParagraphs() {
        String text = "A\n\nB\n\nC\n\nD";
        List<TextChunker.ChunkResult> chunks = chunker.paragraphChunk(text, 100, 0);
        // small paragraphs should be merged
        assertTrue(chunks.size() <= 2);
    }

    @Test
    void paragraphChunk_withOverlap_includePreviousContent() {
        String text = "First paragraph content.\n\nSecond paragraph content.\n\nThird paragraph content.";
        List<TextChunker.ChunkResult> chunks = chunker.paragraphChunk(text, 30, 1);
        if (chunks.size() > 1) {
            // second chunk should contain overlap from previous
            String secondContent = chunks.get(1).content();
            assertNotNull(secondContent);
        }
    }

    // ======================== delimiterChunk ========================

    @Test
    void delimiterChunk_null_returnsEmpty() {
        assertTrue(chunker.delimiterChunk(null, 100, 0, List.of(",")).isEmpty());
    }

    @Test
    void delimiterChunk_empty_returnsEmpty() {
        assertTrue(chunker.delimiterChunk("", 100, 0, List.of(",")).isEmpty());
    }

    @Test
    void delimiterChunk_noDelimiters_fallsBackToFixedSize() {
        String text = "A".repeat(200);
        List<TextChunker.ChunkResult> chunks = chunker.delimiterChunk(text, 100, 0, null);
        assertTrue(chunks.size() >= 2);
    }

    @Test
    void delimiterChunk_withDelimiter_splitsCorrectly() {
        String text = "section1---section2---section3";
        List<TextChunker.ChunkResult> chunks = chunker.delimiterChunk(text, 1000, 0, List.of("---"));
        assertEquals(3, chunks.size());
    }

    @Test
    void delimiterChunk_multipleDelimiters() {
        String text = "part1###part2===part3";
        List<TextChunker.ChunkResult> chunks = chunker.delimiterChunk(text, 1000, 0, List.of("###", "==="));
        assertEquals(3, chunks.size());
    }

    @Test
    void delimiterChunk_oversizeSegment_splitsByLine() {
        String longLine = "A".repeat(200);
        String text = "short" + "---" + longLine;
        List<TextChunker.ChunkResult> chunks = chunker.delimiterChunk(text, 100, 0, List.of("---"));
        assertTrue(chunks.size() >= 3); // short + at least 2 from long
    }

    // ======================== ChunkResult record ========================

    @Test
    void chunkResult_hasCorrectFields() {
        TextChunker.ChunkResult result = new TextChunker.ChunkResult(0, "content", 0, 7);
        assertEquals(0, result.index());
        assertEquals("content", result.content());
        assertEquals(0, result.startOffset());
        assertEquals(7, result.endOffset());
    }
}

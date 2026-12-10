package com.example.qlsv;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class TextSearchTest {
    @Test
    public void normalizesVietnameseAccentsAndWhitespace() {
        assertEquals("", TextSearch.normalize(null));
        assertEquals("nguyen van dat", TextSearch.normalize("  Nguyễn Văn Đạt  "));
        assertEquals("gv01", TextSearch.normalize("GV01"));
    }
}

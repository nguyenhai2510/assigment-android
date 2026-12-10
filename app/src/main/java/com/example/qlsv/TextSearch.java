package com.example.qlsv;

import java.text.Normalizer;
import java.util.Locale;

/** Normalizes Vietnamese strings for accent-insensitive local filtering. */
final class TextSearch {
    private TextSearch() { }

    static String normalize(String text) {
        if (text == null) return "";
        return Normalizer.normalize(text.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .replace('đ', 'd');
    }
}

package org.alev.erop.service;

import org.commonmark.Extension;
import org.commonmark.ext.autolink.AutolinkExtension;
import org.commonmark.ext.gfm.strikethrough.StrikethroughExtension;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.text.TextContentRenderer;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MarkdownService {

    private final Parser parser;
    private final TextContentRenderer textRenderer;

    public MarkdownService() {
        List<Extension> extensions = List.of(
                TablesExtension.create(),
                StrikethroughExtension.create(),
                AutolinkExtension.create()
        );
        this.parser = Parser.builder().extensions(extensions).build();
        this.textRenderer = TextContentRenderer.builder().build();
    }

    public String toPlainText(String markdown) {
        if (markdown == null || markdown.isBlank()) return "";
        var document = parser.parse(markdown);
        return textRenderer.render(document).trim();
    }

    public String buildSummary(String markdown, int maxLength) {
        String plain = toPlainText(markdown).replaceAll("\\s+", " ").trim();
        if (plain.length() <= maxLength) return plain;
        return plain.substring(0, maxLength) + "...";
    }

    public int estimateReadingTime(String markdown) {
        String plain = toPlainText(markdown).replaceAll("\\s+", "");
        int charCount = plain.length();
        return Math.max(1, (int) Math.ceil(charCount / 400.0));
    }
}
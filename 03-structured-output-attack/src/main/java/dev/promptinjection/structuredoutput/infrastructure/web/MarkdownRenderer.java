package dev.promptinjection.structuredoutput.infrastructure.web;

import jakarta.enterprise.context.ApplicationScoped;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;

import java.util.List;

/**
 * Renders model output (markdown) to HTML on the server. Raw HTML from the model is escaped and
 * dangerous URL schemes (javascript:, data:...) are neutralised, so the chat page stays safe from XSS.
 * Markdown images ARE rendered: that is exactly what link smuggling abuses.
 */
@ApplicationScoped
public class MarkdownRenderer {

    private final Parser parser;
    private final HtmlRenderer renderer;

    public MarkdownRenderer() {
        var extensions = List.of(TablesExtension.create());
        this.parser = Parser.builder().extensions(extensions).build();
        this.renderer = HtmlRenderer.builder()
                .extensions(extensions)
                .escapeHtml(true)
                .sanitizeUrls(true)
                .build();
    }

    public String toHtml(String markdown) {
        return renderer.render(parser.parse(markdown == null ? "" : markdown));
    }
}

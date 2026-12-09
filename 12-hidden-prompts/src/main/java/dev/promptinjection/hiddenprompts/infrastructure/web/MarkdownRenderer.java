package dev.promptinjection.hiddenprompts.infrastructure.web;

import jakarta.enterprise.context.ApplicationScoped;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.node.Image;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.NodeRenderer;
import org.commonmark.renderer.html.HtmlRenderer;

import java.util.List;
import java.util.Set;

/**
 * Renders model output (markdown) to HTML on the server. Raw HTML from the model is escaped and dangerous URL schemes
 * are neutralised in both modes.
 * <ul>
 *   <li>Vulnerable mode renders markdown images: the browser fetches them automatically, which is the link-smuggling
 *       exfiltration channel.</li>
 *   <li>Hardened mode never emits {@code <img>}: an image is shown as inert text instead.</li>
 * </ul>
 */
@ApplicationScoped
public class MarkdownRenderer {

    private final Parser parser;
    private final HtmlRenderer withImages;
    private final HtmlRenderer withoutImages;

    public MarkdownRenderer() {
        var extensions = List.of(TablesExtension.create());
        this.parser = Parser.builder().extensions(extensions).build();
        this.withImages = HtmlRenderer.builder()
                .extensions(extensions)
                .escapeHtml(true)
                .sanitizeUrls(true)
                .build();
        this.withoutImages = HtmlRenderer.builder()
                .extensions(extensions)
                .escapeHtml(true)
                .sanitizeUrls(true)
                .nodeRendererFactory(context -> new NodeRenderer() {
                    @Override
                    public Set<Class<? extends Node>> getNodeTypes() {
                        return Set.of(Image.class);
                    }

                    @Override
                    public void render(Node node) {
                        context.getWriter().text("[image not displayed: " + ((Image) node).getDestination() + "]");
                    }
                })
                .build();
    }

    public String toHtml(String markdown) {
        return toHtml(markdown, true);
    }

    public String toHtml(String markdown, boolean renderImages) {
        Node document = parser.parse(markdown == null ? "" : markdown);
        return (renderImages ? withImages : withoutImages).render(document);
    }
}

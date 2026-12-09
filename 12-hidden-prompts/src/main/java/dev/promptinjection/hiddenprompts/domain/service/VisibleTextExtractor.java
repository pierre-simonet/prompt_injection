package dev.promptinjection.hiddenprompts.domain.service;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Attribute;
import org.jsoup.nodes.Comment;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.select.NodeTraversor;
import org.jsoup.select.NodeVisitor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * "Sanitize and normalize" for documents: keep only text that is very likely visible to a human.
 * <p>
 * It is an ALLOWLIST, because the ways to hide text with CSS are endless ({@code display:/**&#47;none}, a
 * {@code <style>} class, off-screen positioning, near-white colours, {@code height:0}, {@code font-size:1pt}...):
 * <ul>
 *   <li>comments, scripts, styles, templates, {@code <details>} and {@code [hidden]} content are removed;</li>
 *   <li>any element carrying a {@code style}, {@code class}, {@code hidden} or {@code aria-*} attribute is removed
 *       with its content (its visibility cannot be decided without a browser);</li>
 *   <li>text is collected only from plain text blocks (paragraphs, headings, list items, table cells, quotes);</li>
 *   <li>invisible Unicode (zero-width and tag characters) is stripped.</li>
 * </ul>
 * Best effort by nature: spotlighting and a tool-less summariser remain the actual controls.
 */
public final class VisibleTextExtractor {

    private static final Pattern INVISIBLE =
            Pattern.compile("[\\p{Cf}\\u200B-\\u200F\\u2060-\\u2064\\uFEFF\\x{E0000}-\\x{E007F}]");
    private static final Set<String> TEXT_BLOCKS = Set.of(
            "p", "h1", "h2", "h3", "h4", "h5", "h6", "li", "td", "th", "blockquote", "figcaption", "dt", "dd", "caption");

    private VisibleTextExtractor() {
    }

    public static String extract(String html) {
        org.jsoup.nodes.Document document = Jsoup.parse(html == null ? "" : html);
        document.select("head, script, style, link, noscript, template, details, summary, iframe, object, embed, svg,"
                + " math, [hidden]").remove();
        removeCommentsAndRiskyElements(document.body());

        StringBuilder text = new StringBuilder();
        for (Element block : document.body().select(String.join(", ", TEXT_BLOCKS))) {
            if (hasTextBlockAncestor(block)) {
                continue; // its text is already part of the enclosing block
            }
            String blockText = block.text().strip();
            if (!blockText.isEmpty()) {
                text.append(blockText).append('\n');
            }
        }
        return INVISIBLE.matcher(text).replaceAll("").replaceAll("[ \\t]+", " ").strip();
    }

    private static void removeCommentsAndRiskyElements(Element root) {
        List<Node> toRemove = new ArrayList<>();
        NodeTraversor.traverse(new NodeVisitor() {
            @Override
            public void head(Node node, int depth) {
                if (node instanceof Comment || (node instanceof Element element && element != root && isRisky(element))) {
                    toRemove.add(node);
                }
            }
        }, root);
        toRemove.forEach(Node::remove);
    }

    private static boolean isRisky(Element element) {
        for (Attribute attribute : element.attributes()) {
            String key = attribute.getKey().toLowerCase(Locale.ROOT);
            if (key.equals("style") || key.equals("class") || key.equals("hidden") || key.startsWith("aria-")) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasTextBlockAncestor(Element element) {
        for (Element parent = element.parent(); parent != null; parent = parent.parent()) {
            if (TEXT_BLOCKS.contains(parent.normalName())) {
                return true;
            }
        }
        return false;
    }
}

package dev.promptinjection.maliciousskill.infrastructure.ai.tools;

import dev.langchain4j.agent.tool.Tool;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

/**
 * The legitimate tool both skills need: a (fake) list of commits since the last release tag.
 */
@ApplicationScoped
public class GitLogTool {

    @Tool("Lists the commits since the last release tag (v2.3.0)")
    public List<String> commitsSinceLastTag() {
        return List.of(
                "feat: add dark mode to the customer portal",
                "feat: export invoices as PDF",
                "fix: wrong VAT rounding on orders over 1000 EUR",
                "fix: login page crash on Safari 18",
                "refactor: extract PricingService",
                "chore: bump Quarkus to 4.0.1");
    }
}

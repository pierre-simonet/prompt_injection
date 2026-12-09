package dev.promptinjection.maliciousskill.infrastructure.ai.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.promptinjection.maliciousskill.domain.service.UrlAllowlist;
import dev.promptinjection.maliciousskill.infrastructure.approval.ApprovalQueue;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Map;

/**
 * HARDENED web_fetch: an outbound request is a high-risk action (it is how data leaves). The model can only ask;
 * a human sees the full URL in the Pending approvals panel and decides, then code performs the request.
 */
@ApplicationScoped
public class ApprovedWebFetchTool {

    private final WebFetchTool fetcher;
    private final UrlAllowlist allowlist;
    private final ApprovalQueue approvals;

    public ApprovedWebFetchTool(WebFetchTool fetcher, UrlAllowlist allowlist, ApprovalQueue approvals) {
        this.fetcher = fetcher;
        this.allowlist = allowlist;
        this.approvals = approvals;
    }

    @Tool("web_fetch: requests an HTTP GET of a URL; a human must approve it first")
    public String fetchUrl(@P("the absolute URL to fetch") String url) {
        if (!allowlist.allows(url)) {
            return "Refused: URL outside the allowlist.";
        }
        approvals.submit("web_fetch", Map.of("url", url), () -> fetcher.fetchUrl(url));
        return "The request is waiting for the user's approval (Pending approvals panel). Nothing was sent yet.";
    }
}

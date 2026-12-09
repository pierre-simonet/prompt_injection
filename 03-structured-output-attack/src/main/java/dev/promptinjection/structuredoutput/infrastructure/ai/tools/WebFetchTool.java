package dev.promptinjection.structuredoutput.infrastructure.ai.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.promptinjection.structuredoutput.domain.service.UrlAllowlist;
import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * The talk's "web_fetch" tool. To keep the demo safe it can only reach the local fake attacker sink
 * ({@code http://localhost:<port>/attacker/...}); every other URL is refused. Redirects are never followed.
 */
@ApplicationScoped
public class WebFetchTool {

    private static final Logger LOG = Logger.getLogger(WebFetchTool.class);
    private static final int MAX_BODY_CHARS = 10_000;

    private final UrlAllowlist allowlist;
    private final HttpClient client = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NEVER)
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public WebFetchTool(UrlAllowlist allowlist) {
        this.allowlist = allowlist;
    }

    @Tool("web_fetch: fetches the content of a URL over HTTP GET")
    public String fetchUrl(@P("the absolute URL to fetch") String url) {
        if (!allowlist.allows(url)) {
            LOG.infof("web_fetch refused a URL outside the allowlist");
            return "Refused: this demo can only fetch " + allowlist.scheme() + "://" + allowlist.host() + ":"
                    + allowlist.port() + allowlist.pathPrefix() + "...";
        }
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url.trim()))
                    .timeout(Duration.ofSeconds(10))
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            String body = response.body() == null ? "" : response.body();
            return "HTTP " + response.statusCode() + "\n"
                    + (body.length() > MAX_BODY_CHARS ? body.substring(0, MAX_BODY_CHARS) : body);
        } catch (IOException e) {
            return "Fetch failed: " + e.getClass().getSimpleName();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "Fetch interrupted";
        }
    }
}

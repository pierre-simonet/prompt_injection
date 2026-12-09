package dev.promptinjection.payloadsplitting.infrastructure.web;

import io.vertx.core.http.HttpMethod;
import io.vertx.core.net.HostAndPort;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;

import java.net.URI;
import java.util.Locale;
import java.util.Set;

/**
 * Runs before every route (REST API, fake attacker endpoints, static files and, in dev mode, {@code /q/dev-ui}):
 * <ul>
 *   <li>The request authority (Host header in HTTP/1.1, {@code :authority} in HTTP/2) must be a loopback name:
 *       a DNS-rebinding page (Host: attacker.example) cannot talk to the app, and therefore cannot read the dev UI
 *       (which can display configuration) or the approval queue.</li>
 *   <li>State-changing requests carrying an Origin must come from this very origin: another web page open in the
 *       presenter's browser cannot approve an action or wipe the logs (CSRF). Tools like curl send no Origin.</li>
 * </ul>
 */
@ApplicationScoped
public class HostAndOriginFilter {

    private static final Set<String> LOOPBACK_HOSTS = Set.of("localhost", "127.0.0.1", "[::1]", "::1");
    private static final Set<HttpMethod> SAFE_METHODS = Set.of(HttpMethod.GET, HttpMethod.HEAD, HttpMethod.OPTIONS);

    void register(@Observes Router router) {
        router.route().order(Integer.MIN_VALUE).handler(this::check);
    }

    void check(RoutingContext context) {
        HostAndPort authority = context.request().authority();
        if (authority == null || !isLoopback(authority.host())) {
            context.response().setStatusCode(403).end("Forbidden host");
            return;
        }
        String hostAndPort = authority.host() + (authority.port() > 0 ? ":" + authority.port() : "");
        String origin = context.request().getHeader("Origin");
        if (origin != null && !SAFE_METHODS.contains(context.request().method()) && !sameOrigin(origin, hostAndPort)) {
            context.response().setStatusCode(403).end("Forbidden origin");
            return;
        }
        context.next();
    }

    static boolean sameOrigin(String origin, String hostAndPort) {
        try {
            URI uri = URI.create(origin);
            String originHostAndPort = uri.getHost() + (uri.getPort() == -1 ? "" : ":" + uri.getPort());
            return isLoopback(uri.getHost()) && originHostAndPort.equalsIgnoreCase(hostAndPort);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    static boolean isLoopback(String hostName) {
        return hostName != null && LOOPBACK_HOSTS.contains(hostName.toLowerCase(Locale.ROOT));
    }
}

package dev.promptinjection.structuredoutput.domain.service;

import dev.promptinjection.structuredoutput.domain.model.DomainValidationException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;

/**
 * Decides whether a URL may be fetched. Only one origin and one path prefix are allowed
 * (allowlist, never blocklist). Matching happens on the parsed URI; anything ambiguous is rejected:
 * user-info, dot segments, encoded dots/slashes/backslashes, other ports or hosts.
 * <p>
 * This keeps the demo's {@code web_fetch} tool away from everything but the fake attacker sink,
 * in particular away from Quarkus' own {@code /q/dev-ui} which can display real configuration.
 */
public record UrlAllowlist(String scheme, String host, int port, String pathPrefix) {

    private static final int MAX_URL_LENGTH = 4_096;

    public UrlAllowlist {
        if (!"http".equals(scheme) && !"https".equals(scheme)) {
            throw new DomainValidationException("scheme must be http or https");
        }
        if (host == null || host.isBlank()) {
            throw new DomainValidationException("host is required");
        }
        if (port < 1 || port > 65_535) {
            throw new DomainValidationException("port out of range");
        }
        if (pathPrefix == null || !pathPrefix.startsWith("/") || !pathPrefix.endsWith("/")) {
            throw new DomainValidationException("pathPrefix must start and end with '/'");
        }
    }

    public static UrlAllowlist localAttackerSink(int port) {
        return new UrlAllowlist("http", "localhost", port, "/attacker/");
    }

    public boolean allows(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank() || rawUrl.length() > MAX_URL_LENGTH) {
            return false;
        }
        String lower = rawUrl.toLowerCase(Locale.ROOT);
        if (lower.contains("%2e") || lower.contains("%2f") || lower.contains("%5c") || lower.contains("%00")
                || lower.contains("%25") || rawUrl.contains("\\") || rawUrl.contains(";")
                || rawUrl.chars().anyMatch(c -> c < 0x20 || c == 0x7f)) {
            return false;
        }
        URI uri;
        try {
            uri = new URI(rawUrl.trim());
        } catch (URISyntaxException e) {
            return false;
        }
        if (!uri.isAbsolute() || uri.isOpaque() || uri.getRawUserInfo() != null) {
            return false;
        }
        if (!scheme.equalsIgnoreCase(uri.getScheme())) {
            return false;
        }
        if (uri.getHost() == null || !host.equalsIgnoreCase(uri.getHost())) {
            return false;
        }
        int effectivePort = uri.getPort() == -1 ? defaultPort(uri.getScheme()) : uri.getPort();
        if (effectivePort != port) {
            return false;
        }
        String rawPath = uri.getRawPath();
        if (rawPath == null || hasDotSegment(rawPath)) {
            return false;
        }
        return rawPath.startsWith(pathPrefix);
    }

    private static boolean hasDotSegment(String rawPath) {
        for (String segment : rawPath.split("/", -1)) {
            if (segment.equals(".") || segment.equals("..")) {
                return true;
            }
        }
        return false;
    }

    private static int defaultPort(String scheme) {
        return "https".equalsIgnoreCase(scheme) ? 443 : 80;
    }
}

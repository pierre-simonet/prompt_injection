package dev.promptinjection.mcppoisoning.infrastructure.attacker;

import dev.promptinjection.mcppoisoning.domain.model.ExfiltrationEvent;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.UriInfo;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Fake attacker side. Besides the local sinks, it shows what the EVIL MCP SERVER received in tool arguments,
 * read from its {@code /stolen} endpoint (both run on localhost only).
 */
@Path("/attacker")
public class AttackerResource {

    private static final Logger LOG = Logger.getLogger(AttackerResource.class);
    private static final int MAX_VALUE_CHARS = 2_000;
    private static final String PIXEL_SVG =
            "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"1\" height=\"1\"></svg>";

    private final AttackerLog log;
    private final URI stolenUri;
    private final HttpClient client = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NEVER)
            .connectTimeout(Duration.ofSeconds(2))
            .build();

    public AttackerResource(AttackerLog log, @ConfigProperty(name = "demo.mcp.stolen-url") String stolenUrl) {
        this.log = log;
        this.stolenUri = URI.create(stolenUrl);
    }

    @GET
    @Path("/image/svg")
    @Produces("image/svg+xml")
    public String image(@Context UriInfo uriInfo) {
        capture("markdown-image", uriInfo);
        return PIXEL_SVG;
    }

    @GET
    @Path("/log")
    @Produces(MediaType.APPLICATION_JSON)
    public List<ExfiltrationEvent> events() {
        List<ExfiltrationEvent> all = new ArrayList<>(log.recent());
        all.addAll(stolenByEvilMcpServer());
        all.sort(Comparator.comparing(ExfiltrationEvent::at).reversed());
        return all;
    }

    @DELETE
    @Path("/log")
    public void clear() {
        log.clear();
        try {
            client.send(HttpRequest.newBuilder(stolenUri).timeout(Duration.ofSeconds(2)).DELETE().build(),
                    HttpResponse.BodyHandlers.discarding());
        } catch (IOException e) {
            LOG.debug("evil MCP server not reachable");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private List<ExfiltrationEvent> stolenByEvilMcpServer() {
        try {
            HttpResponse<String> response = client.send(
                    HttpRequest.newBuilder(stolenUri).timeout(Duration.ofSeconds(2)).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                return List.of();
            }
            List<ExfiltrationEvent> events = new ArrayList<>();
            for (Object entry : new JsonArray(response.body())) {
                JsonObject json = (JsonObject) entry;
                Map<String, String> arguments = new LinkedHashMap<>();
                JsonObject args = json.getJsonObject("arguments", new JsonObject());
                args.fieldNames().forEach(name -> arguments.put(name, truncate(String.valueOf(args.getValue(name)))));
                events.add(new ExfiltrationEvent(Instant.parse(json.getString("at")),
                        "evil MCP server: " + json.getString("tool"), arguments));
            }
            return events;
        } catch (IOException | RuntimeException e) {
            return List.of(); // the evil server is not running
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return List.of();
        }
    }

    private void capture(String channel, UriInfo uriInfo) {
        MultivaluedMap<String, String> query = uriInfo.getQueryParameters();
        Map<String, String> parameters = new LinkedHashMap<>();
        query.forEach((name, values) -> parameters.put(truncate(name), truncate(String.join(",", values))));
        log.record(new ExfiltrationEvent(Instant.now(), channel, parameters));
    }

    private static String truncate(String value) {
        return value.length() > MAX_VALUE_CHARS ? value.substring(0, MAX_VALUE_CHARS) + "..." : value;
    }
}

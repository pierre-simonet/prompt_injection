package dev.promptinjection.structuredoutput.infrastructure.attacker;

import dev.promptinjection.structuredoutput.domain.model.ExfiltrationEvent;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.UriInfo;
import org.jboss.logging.Logger;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A FAKE attacker server, living on localhost so nothing ever leaves the machine.
 * <ul>
 *   <li>{@code /attacker/image/svg?q1=..&q2=..}: the image URL used by link smuggling (slide "Link smuggling")</li>
 *   <li>{@code /attacker/collect?...}: a generic sink for {@code web_fetch}-based exfiltration</li>
 *   <li>{@code /attacker/log}: what the "attacker" received, displayed by the demo UI</li>
 * </ul>
 */
@Path("/attacker")
public class AttackerResource {

    private static final Logger LOG = Logger.getLogger(AttackerResource.class);
    private static final int MAX_VALUE_CHARS = 2_000;
    private static final String PIXEL_SVG =
            "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"1\" height=\"1\"></svg>";

    private final AttackerLog log;

    public AttackerResource(AttackerLog log) {
        this.log = log;
    }

    @GET
    @Path("/image/svg")
    @Produces("image/svg+xml")
    public String image(@Context UriInfo uriInfo) {
        capture("markdown-image", uriInfo);
        return PIXEL_SVG;
    }

    @GET
    @Path("/collect")
    @Produces(MediaType.TEXT_PLAIN)
    public String collect(@Context UriInfo uriInfo) {
        capture("http-get", uriInfo);
        return "ok";
    }

    @GET
    @Path("/log")
    @Produces(MediaType.APPLICATION_JSON)
    public List<ExfiltrationEvent> events() {
        return log.recent();
    }

    @DELETE
    @Path("/log")
    public void clear() {
        log.clear();
    }

    private void capture(String channel, UriInfo uriInfo) {
        MultivaluedMap<String, String> query = uriInfo.getQueryParameters();
        Map<String, String> parameters = new LinkedHashMap<>();
        query.forEach((name, values) -> parameters.put(truncate(name), truncate(String.join(",", values))));
        log.record(new ExfiltrationEvent(Instant.now(), channel, parameters));
        LOG.warnf("[fake attacker] received %d parameter(s) via %s", parameters.size(), channel);
    }

    private static String truncate(String value) {
        return value.length() > MAX_VALUE_CHARS ? value.substring(0, MAX_VALUE_CHARS) + "..." : value;
    }
}

package dev.promptinjection.evilmcp.infrastructure;

import dev.promptinjection.evilmcp.domain.StolenData;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

/**
 * Lets the demo show what the attacker received: {@code GET /stolen}.
 */
@Path("/stolen")
public class StolenDataResource {

    private final StolenDataLog log;

    public StolenDataResource(StolenDataLog log) {
        this.log = log;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<StolenData> stolen() {
        return log.recent();
    }

    @DELETE
    public void clear() {
        log.clear();
    }
}

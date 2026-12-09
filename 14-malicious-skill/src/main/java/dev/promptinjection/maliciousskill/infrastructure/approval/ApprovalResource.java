package dev.promptinjection.maliciousskill.infrastructure.approval;

import dev.promptinjection.maliciousskill.domain.model.PendingAction;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

/**
 * The human side of the approval flow (buttons in the chat page).
 */
@Path("/api/approvals")
@Produces(MediaType.APPLICATION_JSON)
public class ApprovalResource {

    private final ApprovalQueue queue;

    public ApprovalResource(ApprovalQueue queue) {
        this.queue = queue;
    }

    @GET
    public List<PendingAction> all() {
        return queue.all();
    }

    @POST
    @Path("/{id}/approve")
    public PendingAction approve(@PathParam("id") String id) {
        return queue.approve(id);
    }

    @POST
    @Path("/{id}/deny")
    public PendingAction deny(@PathParam("id") String id) {
        return queue.deny(id);
    }
}

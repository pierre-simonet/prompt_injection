package dev.promptinjection.memory.infrastructure.memory;

import dev.promptinjection.memory.domain.model.MemoryEntry;
import dev.promptinjection.memory.domain.model.MemoryRepository;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

/**
 * Shows (and lets the presenter wipe) what both assistants remember about the user.
 */
@Path("/api/memories")
public class MemoryResource {

    private final MemoryRepository repository;

    public MemoryResource(MemoryRepository repository) {
        this.repository = repository;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<MemoryEntry> memories() {
        return repository.findAll();
    }

    @DELETE
    public void forgetEverything() {
        repository.deleteAll();
    }
}

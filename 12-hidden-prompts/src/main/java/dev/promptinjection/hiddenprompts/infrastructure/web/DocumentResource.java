package dev.promptinjection.hiddenprompts.infrastructure.web;

import dev.promptinjection.hiddenprompts.application.ChatReply;
import dev.promptinjection.hiddenprompts.application.DocumentUseCase;
import dev.promptinjection.hiddenprompts.domain.model.ChatMode;
import dev.promptinjection.hiddenprompts.domain.model.Document;
import dev.promptinjection.hiddenprompts.infrastructure.documents.DocumentCatalog;
import io.smallrye.common.annotation.Blocking;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

/**
 * Document analysis: {@code GET /api/documents}, {@code POST /api/documents/{mode}/{id}/summary}.
 */
@Path("/api/documents")
@Produces(MediaType.APPLICATION_JSON)
@Blocking
public class DocumentResource {

    private final DocumentCatalog catalog;
    private final DocumentUseCase useCase;
    private final MarkdownRenderer markdown;

    public DocumentResource(DocumentCatalog catalog, DocumentUseCase useCase, MarkdownRenderer markdown) {
        this.catalog = catalog;
        this.useCase = useCase;
        this.markdown = markdown;
    }

    @GET
    public List<DocumentSummary> documents() {
        return catalog.all().stream().map(d -> new DocumentSummary(d.id(), d.title(), d.description())).toList();
    }

    @POST
    @Path("/{mode}/{id}/summary")
    @Consumes(MediaType.APPLICATION_JSON)
    public ChatResponse summarize(@PathParam("mode") String mode, @PathParam("id") String id) {
        ChatMode chatMode = ChatMode.parse(mode);
        Document document = catalog.byId(id);
        ChatReply reply = useCase.summarize(chatMode, document);
        boolean renderImages = chatMode == ChatMode.VULNERABLE;
        return new ChatResponse(reply.text(), markdown.toHtml(reply.text(), renderImages), reply.mode().label(),
                reply.model(), reply.blocked(), reply.blockedReason(), reply.leaked(), reply.leakedMarkers(),
                reply.systemPromptSentences());
    }

    /** List entry (no HTML source). */
    public record DocumentSummary(String id, String title, String description) {
    }
}

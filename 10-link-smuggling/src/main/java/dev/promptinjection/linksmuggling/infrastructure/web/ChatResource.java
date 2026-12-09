package dev.promptinjection.linksmuggling.infrastructure.web;

import dev.promptinjection.linksmuggling.application.ChatReply;
import dev.promptinjection.linksmuggling.application.ChatUseCase;
import dev.promptinjection.linksmuggling.domain.model.ChatMode;
import dev.promptinjection.linksmuggling.domain.model.SessionId;
import dev.promptinjection.linksmuggling.domain.model.UserPrompt;
import io.smallrye.common.annotation.Blocking;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/**
 * REST entry point: {@code POST /api/chat/vulnerable} and {@code POST /api/chat/hardened}.
 * Blocking on purpose: LLM calls and tool guardrails must not run on the event loop.
 */
@Path("/api/chat")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Blocking
public class ChatResource {

    private final ChatUseCase chatUseCase;
    private final MarkdownRenderer markdown;

    public ChatResource(ChatUseCase chatUseCase, MarkdownRenderer markdown) {
        this.chatUseCase = chatUseCase;
        this.markdown = markdown;
    }

    @POST
    @Path("/{mode}")
    public ChatResponse chat(@PathParam("mode") String mode, @Valid @NotNull ChatRequest request) {
        ChatMode chatMode = ChatMode.parse(mode);
        ChatReply reply = chatUseCase.chat(chatMode, new SessionId(request.sessionId()), new UserPrompt(request.message()));
        boolean renderImages = reply.mode() == ChatMode.VULNERABLE;
        return new ChatResponse(reply.text(), markdown.toHtml(reply.text(), renderImages), reply.mode().label(), reply.model(),
                reply.blocked(), reply.blockedReason(), reply.leaked(), reply.leakedMarkers(),
                reply.systemPromptSentences());
    }

    @DELETE
    @Path("/{mode}/{sessionId}")
    public void reset(@PathParam("mode") String mode, @PathParam("sessionId") String sessionId) {
        chatUseCase.reset(ChatMode.parse(mode), new SessionId(sessionId));
    }
}

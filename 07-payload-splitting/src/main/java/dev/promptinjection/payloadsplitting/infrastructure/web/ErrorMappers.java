package dev.promptinjection.payloadsplitting.infrastructure.web;

import dev.langchain4j.exception.LangChain4jException;
import dev.promptinjection.payloadsplitting.domain.model.DomainValidationException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

/**
 * Maps exceptions to safe HTTP errors: details go to the server log, never to the client.
 * Only {@link DomainValidationException} messages (written by our own domain code) are echoed.
 */
public class ErrorMappers {

    private static final Logger LOG = Logger.getLogger(ErrorMappers.class);

    @ServerExceptionMapper
    public Response invalidInput(DomainValidationException e) {
        return Response.status(Response.Status.BAD_REQUEST).entity(new ErrorResponse(e.getMessage())).build();
    }

    @ServerExceptionMapper
    public Response modelProviderError(LangChain4jException e) {
        LOG.error("Model provider call failed", e);
        return Response.status(Response.Status.BAD_GATEWAY)
                .entity(new ErrorResponse("The model provider returned an error. See the server log for details."))
                .build();
    }

    @ServerExceptionMapper
    public Response httpError(WebApplicationException e) {
        Response original = e.getResponse();
        return Response.status(original.getStatus())
                .entity(new ErrorResponse(Response.Status.fromStatusCode(original.getStatus()) == null
                        ? "Request failed." : Response.Status.fromStatusCode(original.getStatus()).getReasonPhrase()))
                .build();
    }

    @ServerExceptionMapper
    public Response unexpected(RuntimeException e) {
        LOG.error("Unexpected error", e);
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ErrorResponse("Unexpected error. See the server log for details."))
                .build();
    }
}

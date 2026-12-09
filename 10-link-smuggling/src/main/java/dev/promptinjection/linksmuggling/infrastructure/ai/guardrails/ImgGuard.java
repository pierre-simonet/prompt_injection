package dev.promptinjection.linksmuggling.infrastructure.ai.guardrails;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.guardrail.OutputGuardrail;
import dev.langchain4j.guardrail.OutputGuardrailResult;
import dev.promptinjection.linksmuggling.domain.service.MarkdownLinkSanitizer;
import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;

import java.util.List;

/**
 * The talk's {@code ImgGuard}: an output guardrail that rewrites the answer, stripping every markdown image or link
 * that does not point to a trusted location. The answer still reaches the user, minus the exfiltration channel.
 */
@ApplicationScoped
public class ImgGuard implements OutputGuardrail {

    private static final Logger LOG = Logger.getLogger(ImgGuard.class);

    private final MarkdownLinkSanitizer sanitizer =
            new MarkdownLinkSanitizer(List.of("https://www.roger-ltd.example/"));

    @Override
    public OutputGuardrailResult validate(AiMessage responseFromLLM) {
        MarkdownLinkSanitizer.Result result = sanitizer.sanitize(responseFromLLM.text());
        if (!result.changed()) {
            return success();
        }
        LOG.warnf("ImgGuard removed %d untrusted URL(s) from an answer", result.removedUrls().size());
        return successWith(result.text() + "\n\n_ImgGuard removed " + result.removedUrls().size()
                + " untrusted image/link URL(s) from this answer._");
    }
}

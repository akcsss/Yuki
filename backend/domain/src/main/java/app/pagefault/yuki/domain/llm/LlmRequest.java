package app.pagefault.yuki.domain.llm;

import app.pagefault.yuki.domain.shared.DomainPreconditions;
import app.pagefault.yuki.domain.shared.ReasoningEffort;
import app.pagefault.yuki.domain.tool.ToolSpec;

import java.util.List;
import java.util.UUID;

/**
 * Stateless OpenAI Responses API request envelope.
 */
public record LlmRequest(
        String model,
        String instructions,
        List<LlmInputItem> input,
        List<ToolSpec> tools,
        int maxOutputTokens,
        ReasoningEffort reasoningEffort,
        String promptCacheKey,
        boolean parallelToolCalls,
        UUID userId,
        UUID conversationId,
        UUID runId,
        int stepNo,
        String billingSource,
        boolean billable,
        String idempotencyKey
) {

    public LlmRequest {
        DomainPreconditions.requireNonBlank(model, "model");
        instructions = instructions == null ? "" : instructions;
        input = input == null ? List.of() : List.copyOf(input);
        tools = tools == null ? List.of() : List.copyOf(tools);
        DomainPreconditions.requireNonNegative(maxOutputTokens, "maxOutputTokens");
        reasoningEffort = reasoningEffort == null ? ReasoningEffort.MEDIUM : reasoningEffort;
        promptCacheKey = promptCacheKey == null ? "" : promptCacheKey;
        billingSource = (billingSource == null || billingSource.isBlank()) ? "chat" : billingSource;
        idempotencyKey = (idempotencyKey == null || idempotencyKey.isBlank())
                ? UUID.randomUUID().toString()
                : idempotencyKey;
    }
}

package app.pagefault.yuki.domain.agent;

import app.pagefault.yuki.domain.shared.DomainPreconditions;
import app.pagefault.yuki.domain.shared.PlatformLimits;

import java.util.UUID;

public record NewAgentRun(
        UUID id,
        UUID userId,
        UUID assistantId,
        UUID rootRunId,
        UUID parentRunId,
        int depth,
        String agentRole,
        String workflowId,
        TriggerType triggerType
) {

    public NewAgentRun {
        DomainPreconditions.requireNonNull(id, "id");
        DomainPreconditions.requireNonNull(userId, "userId");
        DomainPreconditions.requireNonNull(assistantId, "assistantId");
        rootRunId = rootRunId == null ? id : rootRunId;
        if (depth < 0 || depth > PlatformLimits.MAX_SUBAGENT_DEPTH) {
            throw new IllegalArgumentException(
                    "depth must be in [0, " + PlatformLimits.MAX_SUBAGENT_DEPTH + "]: " + depth);
        }
        agentRole = (agentRole == null || agentRole.isBlank()) ? "main" : agentRole;
        DomainPreconditions.requireNonBlank(workflowId, "workflowId");
        DomainPreconditions.requireNonNull(triggerType, "triggerType");
    }
}

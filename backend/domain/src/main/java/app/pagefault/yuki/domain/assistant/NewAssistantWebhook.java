package app.pagefault.yuki.domain.assistant;

import app.pagefault.yuki.domain.shared.DomainPreconditions;

import java.util.UUID;

public record NewAssistantWebhook(
        UUID userId,
        UUID assistantId,
        String name,
        String description,
        String tokenHash,
        String tokenPrefix
) {

    public NewAssistantWebhook {
        DomainPreconditions.requireNonNull(userId, "userId");
        DomainPreconditions.requireNonNull(assistantId, "assistantId");
        DomainPreconditions.requireNonBlank(name, "name");
        description = description == null ? "" : description;
        DomainPreconditions.requireNonBlank(tokenHash, "tokenHash");
        DomainPreconditions.requireNonBlank(tokenPrefix, "tokenPrefix");
    }
}

package app.pagefault.yuki.domain.assistant;

import app.pagefault.yuki.domain.shared.JsonObject;

import java.util.UUID;

public record AssistantUpdate(
        String name,
        UUID avatarAssetId,
        boolean clearAvatar,
        String bio,
        String systemPrompt,
        String modelName,
        JsonObject modelConfig,
        JsonObject toolConfig,
        Boolean pinned,
        Boolean archived
) {
}

package app.pagefault.yuki.domain.account;

import app.pagefault.yuki.domain.shared.DomainPreconditions;
import app.pagefault.yuki.domain.shared.JsonObject;

public record NewUserAccount(
        String email,
        String username,
        String passwordHash,
        String displayName,
        String localDbKeyEnc,
        JsonObject settingsJson
) {

    public NewUserAccount {
        DomainPreconditions.requireNonBlank(email, "email");
        DomainPreconditions.requireNonBlank(username, "username");
        passwordHash = passwordHash == null ? "" : passwordHash;
        displayName = displayName == null ? "" : displayName;
        localDbKeyEnc = localDbKeyEnc == null ? "" : localDbKeyEnc;
        settingsJson = settingsJson == null ? JsonObject.EMPTY_OBJECT : settingsJson;
    }
}

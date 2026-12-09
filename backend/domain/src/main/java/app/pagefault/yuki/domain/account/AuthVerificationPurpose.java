package app.pagefault.yuki.domain.account;

import app.pagefault.yuki.domain.shared.WireEnum;
import app.pagefault.yuki.domain.shared.WireEnums;

public enum AuthVerificationPurpose implements WireEnum {
    EMAIL_VERIFY("email_verify"),
    PASSWORD_RESET("password_reset");

    private final String wireValue;

    AuthVerificationPurpose(String wireValue) {
        this.wireValue = wireValue;
    }

    @Override
    public String wireValue() {
        return wireValue;
    }

    public static AuthVerificationPurpose fromWire(String raw) {
        return WireEnums.fromWire(AuthVerificationPurpose.class, raw);
    }
}

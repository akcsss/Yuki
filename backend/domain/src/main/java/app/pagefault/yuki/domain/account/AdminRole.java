package app.pagefault.yuki.domain.account;

import app.pagefault.yuki.domain.shared.WireEnum;
import app.pagefault.yuki.domain.shared.WireEnums;

public enum AdminRole implements WireEnum {
    SUPER_ADMIN("super_admin"),
    ADMIN("admin"),
    AUDITOR("auditor");

    private final String wireValue;

    AdminRole(String wireValue) {
        this.wireValue = wireValue;
    }

    @Override
    public String wireValue() {
        return wireValue;
    }

    public static AdminRole fromWire(String raw) {
        return WireEnums.fromWire(AdminRole.class, raw);
    }
}

package app.pagefault.yuki.domain.account;

import app.pagefault.yuki.domain.shared.WireEnum;
import app.pagefault.yuki.domain.shared.WireEnums;

public enum AccountStatus implements WireEnum {
    ACTIVE("active"),
    SUSPENDED("suspended");

    private final String wireValue;

    AccountStatus(String wireValue) {
        this.wireValue = wireValue;
    }

    @Override
    public String wireValue() {
        return wireValue;
    }

    public static AccountStatus fromWire(String raw) {
        return WireEnums.fromWire(AccountStatus.class, raw);
    }
}

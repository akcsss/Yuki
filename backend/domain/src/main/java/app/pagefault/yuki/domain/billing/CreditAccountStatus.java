package app.pagefault.yuki.domain.billing;

import app.pagefault.yuki.domain.shared.WireEnum;
import app.pagefault.yuki.domain.shared.WireEnums;

public enum CreditAccountStatus implements WireEnum {
    ACTIVE("active"),
    FROZEN("frozen");

    private final String wireValue;

    CreditAccountStatus(String wireValue) {
        this.wireValue = wireValue;
    }

    @Override
    public String wireValue() {
        return wireValue;
    }

    public static CreditAccountStatus fromWire(String raw) {
        return WireEnums.fromWire(CreditAccountStatus.class, raw);
    }
}

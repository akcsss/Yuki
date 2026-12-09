package app.pagefault.yuki.domain.billing;

import app.pagefault.yuki.domain.shared.WireEnum;
import app.pagefault.yuki.domain.shared.WireEnums;

public enum CreditSourceType implements WireEnum {
    LLM("llm"),
    SANDBOX("sandbox"),
    SEARCH("search"),
    ADJUSTMENT("adjustment");

    private final String wireValue;

    CreditSourceType(String wireValue) {
        this.wireValue = wireValue;
    }

    @Override
    public String wireValue() {
        return wireValue;
    }

    public static CreditSourceType fromWire(String raw) {
        return WireEnums.fromWire(CreditSourceType.class, raw);
    }
}

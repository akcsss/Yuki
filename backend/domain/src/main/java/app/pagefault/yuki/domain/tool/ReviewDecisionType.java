package app.pagefault.yuki.domain.tool;

import app.pagefault.yuki.domain.shared.WireEnum;
import app.pagefault.yuki.domain.shared.WireEnums;

public enum ReviewDecisionType implements WireEnum {
    SKIPPED("skipped"),
    ALLOW("allow"),
    DENY("deny"),
    ESCALATE_TO_USER("escalate_to_user");

    private final String wireValue;

    ReviewDecisionType(String wireValue) {
        this.wireValue = wireValue;
    }

    @Override
    public String wireValue() {
        return wireValue;
    }

    public static ReviewDecisionType fromWire(String raw) {
        return WireEnums.fromWire(ReviewDecisionType.class, raw);
    }
}

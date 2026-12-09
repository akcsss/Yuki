package app.pagefault.yuki.domain.tool;

import app.pagefault.yuki.domain.shared.WireEnum;
import app.pagefault.yuki.domain.shared.WireEnums;

public enum RiskLevel implements WireEnum {
    LOW("low"),
    MEDIUM("medium"),
    HIGH("high"),
    CRITICAL("critical");

    private final String wireValue;

    RiskLevel(String wireValue) {
        this.wireValue = wireValue;
    }

    @Override
    public String wireValue() {
        return wireValue;
    }

    public static RiskLevel fromWire(String raw) {
        return WireEnums.fromWire(RiskLevel.class, raw);
    }
}

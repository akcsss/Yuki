package app.pagefault.yuki.domain.tool;

import app.pagefault.yuki.domain.shared.WireEnum;
import app.pagefault.yuki.domain.shared.WireEnums;

public enum ToolApprovalStatus implements WireEnum {
    PENDING("pending"),
    APPROVED("approved"),
    REJECTED("rejected"),
    EXPIRED("expired");

    private final String wireValue;

    ToolApprovalStatus(String wireValue) {
        this.wireValue = wireValue;
    }

    @Override
    public String wireValue() {
        return wireValue;
    }

    public boolean isTerminal() {
        return this != PENDING;
    }

    public static ToolApprovalStatus fromWire(String raw) {
        return WireEnums.fromWire(ToolApprovalStatus.class, raw);
    }
}

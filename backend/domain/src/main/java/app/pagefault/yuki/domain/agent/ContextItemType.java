package app.pagefault.yuki.domain.agent;

import app.pagefault.yuki.domain.shared.WireEnum;
import app.pagefault.yuki.domain.shared.WireEnums;

public enum ContextItemType implements WireEnum {
    USER_MESSAGE("user_message"),
    SYSTEM_REMINDER("system_reminder"),
    REASONING("reasoning"),
    ASSISTANT_MESSAGE("assistant_message"),
    FUNCTION_CALL("function_call"),
    FUNCTION_CALL_OUTPUT("function_call_output");

    private final String wireValue;

    ContextItemType(String wireValue) {
        this.wireValue = wireValue;
    }

    @Override
    public String wireValue() {
        return wireValue;
    }

    public static ContextItemType fromWire(String raw) {
        return WireEnums.fromWire(ContextItemType.class, raw);
    }
}

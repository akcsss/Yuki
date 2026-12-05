package app.pagefault.yuki.domain.conversation;

import app.pagefault.yuki.domain.shared.WireEnum;
import app.pagefault.yuki.domain.shared.WireEnums;

public enum MessageRole implements WireEnum {
    USER("user"),
    ASSISTANT("assistant"),
    SYSTEM("system");

    private final String wireValue;

    MessageRole(String wireValue) {
        this.wireValue = wireValue;
    }

    @Override
    public String wireValue() {
        return wireValue;
    }

    public static MessageRole fromWire(String raw) {
        return WireEnums.fromWire(MessageRole.class, raw);
    }
}

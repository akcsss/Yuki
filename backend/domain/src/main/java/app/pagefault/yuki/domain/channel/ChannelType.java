package app.pagefault.yuki.domain.channel;

import app.pagefault.yuki.domain.shared.WireEnum;
import app.pagefault.yuki.domain.shared.WireEnums;

public enum ChannelType implements WireEnum {
    TELEGRAM("telegram"),
    DISCORD("discord");

    private final String wireValue;

    ChannelType(String wireValue) {
        this.wireValue = wireValue;
    }

    @Override
    public String wireValue() {
        return wireValue;
    }

    public static ChannelType fromWire(String raw) {
        return WireEnums.fromWire(ChannelType.class, raw);
    }
}

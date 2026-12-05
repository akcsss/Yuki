package app.pagefault.yuki.domain.tool;

import app.pagefault.yuki.domain.shared.WireEnum;
import app.pagefault.yuki.domain.shared.WireEnums;

public enum ProgramAccess implements WireEnum {
    NONE("none"),
    READ("read"),
    WRITE("write");

    private final String wireValue;

    ProgramAccess(String wireValue) {
        this.wireValue = wireValue;
    }

    @Override
    public String wireValue() {
        return wireValue;
    }

    public static ProgramAccess fromWire(String raw) {
        return WireEnums.fromWire(ProgramAccess.class, raw);
    }
}

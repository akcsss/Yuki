package app.pagefault.yuki.domain.workspace;

import app.pagefault.yuki.domain.shared.WireEnum;
import app.pagefault.yuki.domain.shared.WireEnums;

public enum WorkspaceNodeType implements WireEnum {
    FILE("file"),
    DIRECTORY("directory");

    private final String wireValue;

    WorkspaceNodeType(String wireValue) {
        this.wireValue = wireValue;
    }

    @Override
    public String wireValue() {
        return wireValue;
    }

    public static WorkspaceNodeType fromWire(String raw) {
        return WireEnums.fromWire(WorkspaceNodeType.class, raw);
    }
}

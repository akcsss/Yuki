package app.pagefault.yuki.domain.desktop;

import app.pagefault.yuki.domain.shared.WireEnum;
import app.pagefault.yuki.domain.shared.WireEnums;

public enum ViewerProtocol implements WireEnum {
    RFB_WS("rfb_ws"),
    WEBRTC("webrtc");

    private final String wireValue;

    ViewerProtocol(String wireValue) {
        this.wireValue = wireValue;
    }

    @Override
    public String wireValue() {
        return wireValue;
    }

    public static ViewerProtocol fromWire(String raw) {
        return WireEnums.fromWire(ViewerProtocol.class, raw);
    }
}

package app.pagefault.yuki.domain.billing;

import app.pagefault.yuki.domain.shared.WireEnum;
import app.pagefault.yuki.domain.shared.WireEnums;

public enum ReservationStatus implements WireEnum {
    RESERVED("reserved"),
    SETTLED("settled"),
    RELEASED("released"),
    EXPIRED("expired");

    private final String wireValue;

    ReservationStatus(String wireValue) {
        this.wireValue = wireValue;
    }

    @Override
    public String wireValue() {
        return wireValue;
    }

    public static ReservationStatus fromWire(String raw) {
        return WireEnums.fromWire(ReservationStatus.class, raw);
    }
}

package app.pagefault.yuki.domain.memory;

import app.pagefault.yuki.domain.shared.WireEnum;
import app.pagefault.yuki.domain.shared.WireEnums;

public enum EpochSummaryStatus implements WireEnum {
    PENDING("pending"),
    RUNNING("running"),
    READY("ready"),
    FAILED("failed"),
    CANCELLED("cancelled");

    private final String wireValue;

    EpochSummaryStatus(String wireValue) {
        this.wireValue = wireValue;
    }

    @Override
    public String wireValue() {
        return wireValue;
    }

    public static EpochSummaryStatus fromWire(String raw) {
        return WireEnums.fromWire(EpochSummaryStatus.class, raw);
    }
}

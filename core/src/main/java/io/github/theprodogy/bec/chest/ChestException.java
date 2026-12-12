package io.github.theprodogy.bec.chest;

public final class ChestException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final Reason reason;

    public ChestException(Reason reason) {
        super(reason.name());
        this.reason = reason;
    }

    public ChestException(Reason reason, Throwable cause) {
        super(reason.name(), cause);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }

    public enum Reason {
        LOCKED,
        BUSY,
        BROKEN
    }
}

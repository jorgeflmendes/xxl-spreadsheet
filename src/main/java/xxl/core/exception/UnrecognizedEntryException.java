package xxl.core.exception;

/** Exception for unknown import file entries. */
public class UnrecognizedEntryException extends Exception {
    @java.io.Serial private static final long serialVersionUID = 1L;

    /** Unrecognized entry specification. */
    private String _entrySpecification;

    /**
     * Creates a new instance of UnrecognizedEntryException.
     *
     * @param entrySpecification the bad entry specification.
     */
    public UnrecognizedEntryException(String entrySpecification) {
        _entrySpecification = entrySpecification;
    }

    /**
     * Creates a new instance of UnrecognizedEntryException.
     *
     * @param entrySpecification the bad entry specification.
     * @param cause the cause of the exception.
     */
    public UnrecognizedEntryException(String entrySpecification, Exception cause) {
        super(cause);
        _entrySpecification = entrySpecification;
    }

    /**
     * Returns the bad entry specification.
     *
     * @return the bad entry specification.
     */
    public String getEntrySpecification() {
        return _entrySpecification;
    }
}

package xxl.core.exception;

/** Thrown when an error occurs while creating a cell range. */
public class FailedCellRangeCreationException extends Exception {
    @java.io.Serial private static final long serialVersionUID = 1L;

    /** The range that failed to be created. */
    String _range;

    /** Creates a new instance of FailedCellRangeCreationException. */
    public FailedCellRangeCreationException(String range) {
        super();
        _range = range;
    }

    /** Creates a new instance of FailedCellRangeCreationException. */
    public FailedCellRangeCreationException(String range, Exception cause) {
        super(cause);
        _range = range;
    }

    /** Returns the range that failed to be created. */
    public String getRange() {
        return _range;
    }
}

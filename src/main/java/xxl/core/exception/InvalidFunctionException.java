package xxl.core.exception;

/** Thrown when the parser tries to parse a invalid function. */
public class InvalidFunctionException extends Exception {
    @java.io.Serial private static final long serialVersionUID = 1L;

    /** The invalid function name. */
    private String _invalidFunctionName;

    /**
     * Creates a new instance of InvalidFunctionException.
     *
     * @param invalidFunctionName The name of the invalid function.
     * @param cause The cause of the exception.
     */
    public InvalidFunctionException(String invalidFunctionName, Exception cause) {
        super(invalidFunctionName, cause);
        _invalidFunctionName = invalidFunctionName;
    }

    /** Creates a new instance of InvalidFunctionException. */
    public InvalidFunctionException(String invalidFunctionName) {
        super();
        _invalidFunctionName = invalidFunctionName;
    }

    /**
     * Returns the name of the invalid function.
     *
     * @return The name of the invalid function.
     */
    public String getFunctionSpecification() {
        return _invalidFunctionName;
    }
}

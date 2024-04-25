package xxl.core.exception;

/** This exception is thrown if a content specification is invalid. */
public class InvalidContentSpecificationException extends Exception {

    /**
     * Creates a new instance of InvalidContentSpecificationException.
     *
     * @param cause The cause of the exception.
     */
    public InvalidContentSpecificationException(Exception cause) {
        super(cause);
    }
}

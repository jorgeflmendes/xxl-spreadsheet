package xxl.core.exception;

/**
 * Represents an error occurred during the serialization/desserialization process of the
 * apllication's state: - The specified file does not exist - There is an error while processing
 * this file using the serialization mechanism of Java.
 */
public class UnavailableFileException extends Exception {
    @java.io.Serial private static final long serialVersionUID = 1L;

    /** The requested filename. */
    private String _filename;

    /**
     * Creates a new instance of UnavailableFileException.
     *
     * @param filename The requested filename.
     * @param cause The cause of the exception.
     */
    public UnavailableFileException(String filename, Exception cause) {
        super("Erro a processar ficheiro " + filename, cause);
        _filename = filename;
    }

    /**
     * Returns the requested filename.
     *
     * @return the requested filename
     */
    public String getFilename() {
        return _filename;
    }
}

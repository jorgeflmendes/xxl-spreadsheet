package xxl.core.exception;

/** Class for representing an import problem. */
public class ImportFileException extends Exception {
    @java.io.Serial private static final long serialVersionUID = 1L;
    private static final String ERROR_MESSAGE = "Erro a processar ficheiro de import: ";

    /**
     * Creates a new instance of ImportFileException.
     *
     * @param filename name of the import file
     */
    public ImportFileException(String filename) {
        super(ERROR_MESSAGE + filename);
    }

    /**
     * Creates a new instance of ImportFileException.
     *
     * @param filename name of the import file
     * @param cause exception that triggered this exception
     */
    public ImportFileException(String filename, Exception cause) {
        super(ERROR_MESSAGE + filename, cause);
    }
}

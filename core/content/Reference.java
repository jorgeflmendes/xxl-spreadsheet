package xxl.core.content;

import xxl.core.Spreadsheet;
import xxl.core.cell.Cell;
import xxl.core.content.literal.ErrorLiteral;
import xxl.core.content.literal.Literal;
import xxl.core.exception.IncompatibleTypeException;
import xxl.core.observer.Observer;
import xxl.core.visitor.ContentVisitor;

import java.io.Serial;

/** A reference to a cell in a spreadsheet. */
public class Reference extends Content {
    @Serial private static final long serialVersionUID = 202310131953L;

    /** The referenced cell. */
    private Cell _refCell;

    /**
     * Creates a new reference to a cell.
     *
     * @param row The row of the referenced cell.
     * @param column The column of the referenced cell.
     * @param Spreadsheet The spreadsheet of the referenced cell.
     */
    public Reference(int row, int column, Spreadsheet spreadsheet) {
        _refCell = spreadsheet.getCell(row, column);
    }

    /**
     * Returns the reference as a String.
     *
     * @return The reference as a String.
     */
    @Override
    public String toString() {
        return String.format("%s=%d;%d", this.getValue(), _refCell.getRow(), _refCell.getColumn());
    }

    /**
     * Returns the reference as a String (with a argument form).
     *
     * @return The reference as a String with its argument form.
     */
    @Override
    public String argToString() {
        return String.format("%d;%d", _refCell.getRow(), _refCell.getColumn());
    }

    /**
     * Returns the referenced cell value as a int if possible.
     *
     * @return The referenced cell value as a int.
     * @throws IncompatibleTypeException If the referenced cell value can't be represented as a int.
     */
    @Override
    public int asInt() throws IncompatibleTypeException {
        Content cellContent = _refCell.getContent();

        if (cellContent != null) {
            return cellContent.getValue().asInt();
        } else {
            throw new IncompatibleTypeException();
        }
    }

    /**
     * Returns the referenced cell value as a string if possible.
     *
     * @return The referenced cell value as a string.
     * @throws IncompatibleTypeException If the referenced cell value can't be represented as a string.
     */
    @Override
    public String asString() throws IncompatibleTypeException {
        Content cellContent = _refCell.getContent();

        if (cellContent != null) {
            return cellContent.getValue().asString();
        } else {
            throw new IncompatibleTypeException();
        }
    }

    /**
     * Returns the referenced cell literal value if possible. Otherwise, returns a ErrorLiteral.
     *
     * @return The referenced cell literal value if possible, an ErrorLiteral if not.
     */
    @Override
     public Literal getValue() {
        if (_refCell.getContent() != null) {
            return _refCell.getContent().getValue();
        } else {
            return new ErrorLiteral();
        }
    }

    /**
     * Adds/Redirects an observer to the referenced cell so that it anything 
     * that uses this reference will be notified of changes to the referenced cell.
     *
     * @param observer The observer to be added/redirect.
     */
    @Override
    public void redirectObservers(Observer observer) {
        _refCell.addObserver(observer); // Adds the observer to the referenced cell.
    }

    /**
     * Accepts a ContentVisitor.
     * 
     * @param visitor The ContentVisitor to accept.
     */
    public void accept(ContentVisitor visitor) {
        visitor.visit(this);
    }
}

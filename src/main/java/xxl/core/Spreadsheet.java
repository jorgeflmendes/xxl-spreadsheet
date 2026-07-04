package xxl.core;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import xxl.core.cell.Cell;
import xxl.core.cell.CellArray;
import xxl.core.cell.CellCollection;
import xxl.core.cell.ranges.CellRange;
import xxl.core.cell.ranges.HorizontalCellRange;
import xxl.core.cell.ranges.SingularCellRange;
import xxl.core.cell.ranges.VerticalCellRange;
import xxl.core.clipboard.Clipboard;
import xxl.core.content.Content;
import xxl.core.exception.FailedCellRangeCreationException;
import xxl.core.exception.InvalidContentSpecificationException;
import xxl.core.exception.InvalidFunctionException;
import xxl.core.exception.UnrecognizedEntryException;
import xxl.core.visitor.FunctionNameGetterVisitor;

/** Class representing a spreadsheet. */
public final class Spreadsheet implements Serializable {
    @Serial private static final long serialVersionUID = 202310131953L;

    /** Number of spreadsheet rows. */
    private final int _rows;

    /** Number of spreadsheet columns. */
    private final int _columns;

    /** Users with access to this spreadsheet. */
    private final HashSet<User> _owners = new HashSet<>();

    /** Collection of the spreadsheet cells. */
    private final CellCollection _cellCollection;

    /** Indicates whether the spreadsheet has been altered since the last save operation. */
    private boolean _modifiedSinceLastSave;

    /** Clipboard assigned to this spreadsheet. */
    private final Clipboard _assignedClipboard = new Clipboard();

    /**
     * Creates a new spreadsheet with the specified number of rows and columns.
     *
     * @param rows the number of rows.
     * @param columns the number of columns.
     */
    public Spreadsheet(int rows, int columns) {
        if (rows <= 0 || columns <= 0) {
            throw new IllegalArgumentException("Spreadsheet dimensions must be positive");
        }
        _rows = rows;
        _columns = columns;
        _cellCollection = new CellArray(rows, columns);
        setModifiedState(true); // Sets the spreadsheet as modified (cause it was just created)
    }

    /**
     * Returns the number of rows of the spreadsheet.
     *
     * @return the number of rows of the spreadsheet.
     */
    public int getRows() {
        return _rows;
    }

    /**
     * Returns the number of columns of the spreadsheet.
     *
     * @return the number of columns of the spreadsheet.
     */
    public int getColumns() {
        return _columns;
    }

    /**
     * Returns the clipboard assigned to this spreadsheet.
     *
     * @return the clipboard assigned to this spreadsheet.
     */
    public Clipboard getAssignedClipboard() {
        return _assignedClipboard;
    }

    /**
     * Returns a boolean indicating if the spreadsheet has been modified since the last save
     * operation.
     *
     * @return true if the spreadsheet has been modified since the last save operation, false
     *     otherwise.
     */
    public boolean isModified() {
        return _modifiedSinceLastSave;
    }

    /**
     * Sets the modified state of the spreadsheet.
     *
     * @param value true if the spreadsheet has been modified since the last save operation, false
     *     otherwise.
     */
    public void setModifiedState(boolean value) {
        _modifiedSinceLastSave = value;
    }

    /**
     * Attachs the given user to this spreadsheet owners.
     *
     * @param givenUser the user to attach.
     */
    public void attachUser(User givenUser) {
        if (_owners.add(givenUser)) { // Try to add the user to the owners
            setModifiedState(true); // If the user was not attached, set the spreadsheet as modified
        }
    }

    /**
     * Detachs the given user from the spreadsheet owners.
     *
     * @param givenUser the user to detach.
     */
    public void detachUser(User givenUser) {
        if (_owners.remove(givenUser)) { // Try to remove the user from the owners
            setModifiedState(true); // If the user was attached, set the spreadsheet as modified
        }
    }

    /**
     * Returns the cell at the given row and column.
     *
     * @param row the row of the cell to return.
     * @param column the column of the cell to return.
     * @return the cell at the specified address.
     */
    public Cell getCell(int row, int column) {
        return _cellCollection.getCell(row, column);
    }

    /**
     * Returns the content of the cell at the given row and column.
     *
     * @param row the row of the cell to return.
     * @param column the column of the cell to return.
     * @return the content of the cell at the specified address.
     */
    public Content getCellContent(int row, int column) {
        return _cellCollection.getCellContent(row, column);
    }

    /**
     * Inserts the specified content in the specified address.
     *
     * @param row the row of the cell to change.
     * @param column the column of the cell to change.
     * @param content the content to put in the specified cell.
     */
    public void insertContent(int row, int column, Content content) {
        _cellCollection.setCellContent(row, column, content);
        setModifiedState(true);
    }

    /**
     * Clears the cell at the given row and column.
     *
     * @param row the row of the cell to clear.
     * @param column the column of the cell to clear.
     */
    public void clearCell(int row, int column) {
        if (getCell(row, column).clear()) { // If the cell was cleared (if it had content)
            setModifiedState(true); // Sets the spreadsheet as modified
        }
    }

    /**
     * Copies the cells from the specified range to the clipboard.
     *
     * @param originRange the range to copy.
     */
    public void copy(CellRange originRange) {
        _assignedClipboard.copy(originRange);
    }

    /**
     * Cuts the cells from the specified range to the clipboard.
     *
     * @param originRange the range to cut.
     */
    public void cut(CellRange originRange) {
        _assignedClipboard.cut(originRange);
        setModifiedState(true);
    }

    /**
     * Pastes the cells from the clipboard to the specified range.
     *
     * @param destinationRange the range to paste.
     */
    public void paste(CellRange destinationRange) {
        if (_assignedClipboard.paste(destinationRange)) {
            setModifiedState(true);
        }
    }

    /**
     * Creates a new content from the given content specification.
     *
     * @param contentSpecification the content specification.
     * @return the parsed content.
     * @throws InvalidContentSpecificationException if the content specification is invalid.
     * @throws InvalidFunctionException if the content specification is a function and it is
     *     invalid.
     */
    public Content createContent(String contentSpecification)
            throws InvalidContentSpecificationException, InvalidFunctionException {
        Parser parser =
                new Parser(this); // Creates a new parser able to parse the content specification in
        // the context of this spreadsheet

        try {
            return parser.parseContent(
                    contentSpecification); // Parses the content specification and returns the
            // content
        } catch (UnrecognizedEntryException | FailedCellRangeCreationException e) {
            throw new InvalidContentSpecificationException(e);
        }
    }

    /**
     * Searches for the given String value in the spreadsheet and returns the cells that contain it.
     *
     * @param value the value to search.
     * @return the cells that contain the given value.
     */
    public List<Cell> searchValue(String value) {
        List<Cell> cells = new ArrayList<>();

        for (int row = 1; row <= _rows; row++) {
            for (int column = 1; column <= _columns; column++) {
                Cell cell = getCell(row, column);
                Content cellContent = cell.getContent();

                if (cellContent != null
                        && cellContent
                                .getValue()
                                .toString()
                                .equals(value)) { // if the cell content value is equal to the given
                    // string value
                    cells.add(cell);
                }
            }
        }

        return cells;
    }

    /**
     * Searches for the given function name in the spreadsheet and returns the cells that contain
     * it.
     *
     * @param functionName the function name to search.
     * @return the cells that contain the given function name.
     */
    public List<Cell> searchFunction(String functionName) {
        List<Cell> cells = new ArrayList<>();
        FunctionNameGetterVisitor visitor =
                new FunctionNameGetterVisitor(); // creates a content visitor to get the function
        // name of the content
        for (int row = 1; row <= _rows; row++) {
            for (int column = 1; column <= _columns; column++) {
                Cell cell = getCell(row, column);
                Content cellContent = cell.getContent();

                if (cellContent != null) {
                    cellContent.accept(
                            visitor); // makes the visitor visit the cell content and get the name
                    // of the content (a function name or a "" if it is not a
                    // function)
                    if (visitor.getName()
                            .contains(
                                    functionName)) { // asks the visitor the name of the content and
                        // checks if it contains the given function
                        // name
                        cells.add(cell);
                    }
                }
            }
        }

        return cells;
    }

    /**
     * Creates a new cell range from the given range specification.
     *
     * @param range the range specification.
     * @return the new cell range.
     * @throws FailedCellRangeCreationException if the range specification is invalid.
     */
    public CellRange createRange(String range) throws FailedCellRangeCreationException {
        String[] rangeCoordinates; // for slicing the range String
        int firstRow; // for storing the first row of the range
        int firstColumn; // for storing the first column of the range
        int lastRow; // for storing the last row of the range
        int lastColumn; // for storing the last column of the range

        try {
            if (range == null || range.isBlank()) {
                throw new FailedCellRangeCreationException(String.valueOf(range));
            }
            if (range.indexOf(':') != -1) { // if the range is an interval
                rangeCoordinates = range.split("[:;]", -1); // split it by ':' and ';'
                if (rangeCoordinates.length != 4) {
                    throw new FailedCellRangeCreationException(range);
                }
                firstRow = Integer.parseInt(rangeCoordinates[0]);
                firstColumn = Integer.parseInt(rangeCoordinates[1]);
                lastRow = Integer.parseInt(rangeCoordinates[2]);
                lastColumn = Integer.parseInt(rangeCoordinates[3]);
            } else {
                rangeCoordinates = range.split(";", -1); // split it by ';'
                if (rangeCoordinates.length != 2) {
                    throw new FailedCellRangeCreationException(range);
                }
                firstRow = lastRow = Integer.parseInt(rangeCoordinates[0]);
                firstColumn = lastColumn = Integer.parseInt(rangeCoordinates[1]);
            }

            if (firstRow > lastRow) { // if the first row is greater than the last row swap them
                int temp = firstRow;
                firstRow = lastRow;
                lastRow = temp;
            }

            if (firstColumn
                    > lastColumn) { // if the first column is greater than the last column swap them
                int temp = firstColumn;
                firstColumn = lastColumn;
                lastColumn = temp;
            }

            if (0 < firstRow
                    && firstRow <= _rows
                    && 0 < firstColumn
                    && firstColumn
                            <= _columns // if the first row and column are inside the spreadsheet
                    && 0 < lastRow
                    && lastRow <= _rows
                    && 0 < lastColumn
                    && lastColumn
                            <= _columns) { // if the last row and column are inside the spreadsheet

                if (firstRow == lastRow
                        && firstColumn == lastColumn) { // if the range is singular (only one cell)
                    return new SingularCellRange(firstRow, firstColumn, this);
                } else if (firstRow == lastRow) { // if the range is horizontal
                    return new HorizontalCellRange(firstRow, firstColumn, lastColumn, this);
                } else if (firstColumn == lastColumn) { // if the range is vertical
                    return new VerticalCellRange(firstRow, firstColumn, lastRow, this);
                } else {
                    throw new FailedCellRangeCreationException(
                            range); // if the range is not singular/horizontal/vertical
                }
            } else {
                throw new FailedCellRangeCreationException(range); // if the range is invalid
            }

            // if we try to parse a non numeric String to a int or if we try to acess a non existent
            // range coordinate:
        } catch (NumberFormatException e) {
            throw new FailedCellRangeCreationException(range, e);
        }
    }
}

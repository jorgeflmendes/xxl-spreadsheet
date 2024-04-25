package xxl.core.cell.ranges;

import xxl.core.Spreadsheet;
import xxl.core.cell.Cell;
import xxl.core.clipboard.CutBuffer;
import xxl.core.content.Content;
import xxl.core.observer.Observer;

import java.io.Serializable;
import java.util.List;

/** This class represents a range of cells. */
public abstract class CellRange implements Serializable {
    /** The spreadsheet that contains the ranged cells. */
    private Spreadsheet _refSpreadsheet;

    /** The first row of the range. */
    private int _firstRow;

    /** The first column of the range. */
    private int _firstColumn;

    /** The last row of the range. */
    private int _lastRow;

    /** The last column of the range. */
    private int _lastColumn;

    /**
     * Creates a new CellRange object.
     *
     * @param firstRow The first row of the range.
     * @param firstColumn The first column of the range.
     * @param lastRow The last row of the range.
     * @param lastColumn The last column of the range.
     * @param spreadsheet The spreadsheet that contains the ranged cells.
     */
    public CellRange(int firstRow, int firstColumn, int lastRow, int lastColumn, Spreadsheet spreadsheet) {
        _refSpreadsheet = spreadsheet;
        _firstRow = firstRow;
        _firstColumn = firstColumn;
        _lastRow = lastRow;
        _lastColumn = lastColumn;
    }

    /**
     * Applies the cut buffer to the range.
     *
     * @param cutBuffer The cut buffer to apply.
     */
    public abstract void applyCutBuffer(CutBuffer cutBuffer);

    /**
     * Returns the first row of the range.
     *
     * @return the first row of the range.
     */
    public int getFirstRow() {
        return _firstRow;
    }

    /**
     * Returns the first column of the range.
     *
     * @return the first column of the range.
     */
    public int getFirstColumn() {
        return _firstColumn;
    }

    /**
     * Returns the last row of the range.
     *
     * @return the last row of the range.
     */
    public int getLastRow() {
        return _lastRow;
    }

    /**
     * Returns the last column of the range.
     *
     * @return the last column of the range.
     */
    public int getLastColumn() {
        return _lastColumn;
    }

    /**
     * Returns a String with the argument form of the range.
     *
     * @return a String with the argument form of the range.
     */
    public String argToString() {
        return String.format("%d;%d:%d;%d", _firstRow, _firstColumn, _lastRow, _lastColumn);
    }

    /**
     * Gets the spreadsheet that contains the ranged cells.
     * 
     * @return the spreadsheet that contains the ranged cells.
     */
    public Spreadsheet getRefSpreadsheet() {
        return _refSpreadsheet;
    }

    /**
     * Returns a List of the ranged cells by order.
     *
     * @return a List of the ranged cells.
     */
    public abstract List<Cell> getCells();

    /**
     * Returns a List with copies of the ranged cells by order.
     *
     * @return a List of the ranged cells.
     */
    public abstract List<Cell> getCopiedCells();

    /**
     * Sets the content of the cells of the range.
     *
     * @param content The content to set.
     */
    public abstract void setCellsContent(Content content);

    /**
     * Adds a observer to the cells of the range.
     */
    public abstract void addObserver(Observer observer);

    /**
     * Removes a observer from the cells of the range.
     */
    public abstract void removeObserver(Observer observer);

    /**
     * Returns the size of the range.
     *
     * @return the size of the range.
     */
    public abstract int getSize();

    /**
     * Clears the cells of the range.
     */
    public abstract void clearCells();
}

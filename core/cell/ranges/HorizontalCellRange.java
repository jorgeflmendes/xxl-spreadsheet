package xxl.core.cell.ranges;

import xxl.core.Spreadsheet;
import xxl.core.cell.Cell;
import xxl.core.clipboard.CutBuffer;
import xxl.core.content.Content;
import xxl.core.observer.Observer;

import java.util.ArrayList;
import java.util.List;

/** This class represents a horizontal range of cells. */
public class HorizontalCellRange extends CellRange {
    /**
     * Creates a new HorizontalCellRange object.
     *
     * @param row The row of the range.
     * @param firstColumn The first column of the range.
     * @param lastColumn The last column of the range.
     * @param spreadsheet The spreadsheet that contains the ranged cells.
     */
    public HorizontalCellRange(int row, int firstColumn, int lastColumn, Spreadsheet spreadsheet) {
        // last Row is the same as first Row because it's a horizontal range:
        super(row, firstColumn, row, lastColumn, spreadsheet);
    }

    /**
     * Returns a copy of the List of the ranged cells by order.
     *
     * @return a List of the ranged cells.
     */
    public List<Cell> getCells() {
        List<Cell> rangedCells = new ArrayList<Cell>();
        int firstRow = getFirstRow();
        int lastColumn = getLastColumn();
        Spreadsheet refSpreadsheet = getRefSpreadsheet();

        for (int column = getFirstColumn(); column <= lastColumn; column++) {
            rangedCells.add(refSpreadsheet.getCell(firstRow, column));
        }

        return rangedCells;
    }

    /**
     * Returns a List with copies of the ranged cells by order.
     *
     * @return a List of the ranged cells.
     */
    public List<Cell> getCopiedCells() {
        List<Cell> rangedCells = new ArrayList<Cell>();
        int firstRow = getFirstRow();
        int lastColumn = getLastColumn();
        Spreadsheet refSpreadsheet = getRefSpreadsheet();

        for (int column = getFirstColumn(); column <= lastColumn; column++) {
            rangedCells.add(new Cell(firstRow, column, refSpreadsheet.getCellContent(firstRow, column)));
        }

        return rangedCells;
    }

    /**
     * Clears the ranged cells.
     */
    public void clearCells() {
        int firstRow = getFirstRow();
        int lastColumn = getLastColumn();
        Spreadsheet refSpreadsheet = getRefSpreadsheet();

        for (int column = getFirstColumn(); column <= lastColumn; column++) {
            refSpreadsheet.clearCell(firstRow, column);
        }
    }

    /**
     * Sets the ranged cells content.
     *
     * @param content The content to set.
     */
    public void setCellsContent(Content content) {
        int firstRow = getFirstRow();
        int lastColumn = getLastColumn();
        Spreadsheet refSpreadsheet = getRefSpreadsheet();

        for (int column = getFirstColumn(); column <= lastColumn; column++) {
            refSpreadsheet.insertContent(firstRow, column, content);
        }
    }

      /**
     * Applies a cutbuffer to the ranged cells.
     *
     * @param cutBuffer The cutbuffer to apply.
     */
    public void applyCutBuffer(CutBuffer cutBuffer) {
        List<Cell> cutBuffercells = cutBuffer.getCells();
        Spreadsheet refSpreadsheet = getRefSpreadsheet();
        int cutBufferSize = cutBuffer.getOriginRange().getSize();
        int spreadsheetLastColumn = refSpreadsheet.getColumns();
        int firstRow = getFirstRow();
        int firstColumn = getFirstColumn();
        
        for (int count = 0; count < cutBufferSize && firstColumn + count <= spreadsheetLastColumn; count++) {
            refSpreadsheet.insertContent(firstRow, firstColumn + count, cutBuffercells.get(count).getContent());
        }
    }

    /**
     * Adds an observer to the ranged cells.
     * 
     * @param observer The observer to add.
     */
    public void addObserver(Observer observer) {
        int firstRow = getFirstRow();
        int lastColumn = getLastColumn();
        Spreadsheet refSpreadsheet = getRefSpreadsheet();

        for (int column = getFirstColumn(); column <= lastColumn; column++) {
            refSpreadsheet.getCell(firstRow, column).addObserver(observer);
        }
    }

    /**
     * Removes an observer from the ranged cells.
     * 
     * @param observer The observer to remove.
     */
    public void removeObserver(Observer observer) {
        int firstRow = getFirstRow();
        int lastColumn = getLastColumn();
        Spreadsheet refSpreadsheet = getRefSpreadsheet();

        for (int column = getFirstColumn(); column <= lastColumn; column++) {
            refSpreadsheet.getCell(firstRow, column).removeObserver(observer);
        }
    }

    /**
     * Returns the range size.
     * 
     * @return the range size.
     */
    public int getSize() {
        return getLastColumn() - getFirstColumn() + 1;
    }
}

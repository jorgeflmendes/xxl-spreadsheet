package xxl.core.cell.ranges;

import xxl.core.Spreadsheet;
import xxl.core.cell.Cell;
import xxl.core.clipboard.CutBuffer;
import xxl.core.content.Content;
import xxl.core.observer.Observer;

import java.util.ArrayList;
import java.util.List;

/** This class represents a vertical range of cells. */
public class VerticalCellRange extends CellRange {
    /**
     * Creates a new VerticalCellRange object.
     *
     * @param firstRow The first row of the range.
     * @param column The column of the range.
     * @param lastRow The last row of the range.
     * @param spreadsheet The spreadsheet that contains the ranged cells.
     */
    public VerticalCellRange(int firstRow, int column, int lastRow, Spreadsheet spreadsheet) {
        // last Column is the same as first Column because it's a vertical range
        super(firstRow, column, lastRow, column, spreadsheet);
    }

    /**
     * Returns a List of the ranged cells by order.
     *
     * @return a List of the ranged cells.
     */
    public List<Cell> getCells() {
        List<Cell> rangedCells = new ArrayList<Cell>();
        int firstColumn = getFirstColumn();
        int lastRow = getLastRow();
        Spreadsheet refSpreadsheet = getRefSpreadsheet();

        for (int row = getFirstRow(); row <= lastRow; row++) {
            rangedCells.add(refSpreadsheet.getCell(row, firstColumn));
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
        int firstColumn = getFirstColumn();
        int lastRow = getLastRow();
        Spreadsheet refSpreadsheet = getRefSpreadsheet();

        for (int row = getFirstRow(); row <= lastRow; row++) {
            rangedCells.add(new Cell(row, firstColumn, refSpreadsheet.getCellContent(row, firstColumn)));
        }

        return rangedCells;
    }

    /**
     * Clears the ranged cells.
     */
    public void clearCells() {
        int firstColumn = getFirstColumn();
        int lastRow = getLastRow();
        Spreadsheet refSpreadsheet = getRefSpreadsheet();

        for (int row = getFirstRow(); row <= lastRow; row++) {
            refSpreadsheet.clearCell(row, firstColumn);
        }
    }

    /**
     * Sets the content of the ranged cells.
     *
     * @param content The content to be set.
     */
    public void setCellsContent(Content content) {
        int firstColumn = getFirstColumn();
        int lastRow = getLastRow();
        Spreadsheet refSpreadsheet = getRefSpreadsheet();

        for (int row = getFirstRow(); row <= lastRow; row++) {
            refSpreadsheet.insertContent(row, firstColumn, content);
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
        int spreadsheetLastRow = refSpreadsheet.getRows();
        int firstRow = getFirstRow();
        int firstColumn = getFirstColumn();
        
        for (int count = 0;  count < cutBufferSize && firstRow + count <= spreadsheetLastRow; count++) {
            refSpreadsheet.insertContent(firstRow + count, firstColumn, cutBuffercells.get(count).getContent());
        }
    }

    /**
     * Adds an observer to the ranged cells.
     * 
     * @param observer The observer to be added.
     */
    public void addObserver(Observer observer) {
        Spreadsheet refSpreadsheet = getRefSpreadsheet();
        int firstColumn = getFirstColumn();
        int lastRow = getLastRow();
        
        for (int row = getFirstRow(); row <= lastRow; row++) {
            refSpreadsheet.getCell(row, firstColumn).addObserver(observer);
        }
    }

    /**
     * Removes an observer from the ranged cells.
     * 
     * @param observer The observer to be removed.
     */
    public void removeObserver(Observer observer) {
        Spreadsheet refSpreadsheet = getRefSpreadsheet();
        int firstColumn = getFirstColumn();
        int lastRow = getLastRow();
        
        for (int row = getFirstRow(); row <= lastRow; row++) {
            refSpreadsheet.getCell(row, firstColumn).removeObserver(observer);
        }
    }

    /**
     * Returns the size of the range.
     *
     * @return the size of the range.
     */
    public int getSize() {
        return getLastRow() - getFirstRow() + 1;
    }
}

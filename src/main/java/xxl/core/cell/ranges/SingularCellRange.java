package xxl.core.cell.ranges;

import java.io.Serial;
import java.util.ArrayList;
import java.util.List;
import xxl.core.Spreadsheet;
import xxl.core.cell.Cell;
import xxl.core.clipboard.CutBuffer;
import xxl.core.content.Content;
import xxl.core.observer.Observer;

/** This class represents a singular range of cells. */
public class SingularCellRange extends CellRange {
    @Serial private static final long serialVersionUID = 202310131953L;

    /**
     * Creates a new SingularCellRange object.
     *
     * @param firstRow The first row of the range.
     * @param firstColumn The first column of the range.
     * @param spreadsheet The spreadsheet that contains the ranged cells.
     */
    public SingularCellRange(int row, int column, Spreadsheet spreadsheet) {
        // last Row is the same as first Row and last Column is the same as first Column because
        // it's a singular range
        super(row, column, row, column, spreadsheet);
    }

    /**
     * Returns a List of the ranged cells by order.
     *
     * @return a List of the ranged cells.
     */
    public List<Cell> getCells() {
        List<Cell> rangedCells = new ArrayList<Cell>();
        rangedCells.add(getRefSpreadsheet().getCell(getFirstRow(), getFirstColumn()));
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
        int firstColumn = getFirstColumn();

        rangedCells.add(
                new Cell(
                        firstRow,
                        firstColumn,
                        getRefSpreadsheet().getCellContent(firstRow, firstColumn)));
        return rangedCells;
    }

    /** Clears the ranged cells. */
    public void clearCells() {
        getRefSpreadsheet().clearCell(getFirstRow(), getFirstColumn());
    }

    /**
     * Sets the content of the ranged cells.
     *
     * @param content The content to be set.
     */
    public void setCellsContent(Content content) {
        getRefSpreadsheet().insertContent(getFirstRow(), getFirstColumn(), content);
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
        int spreadsheetLastRow = refSpreadsheet.getRows();
        int firstRow = getFirstRow();
        int firstColumn = getFirstColumn();
        CellRange originRange = cutBuffer.getOriginRange();

        if (originRange.getFirstRow()
                == originRange.getLastRow()) { // if the origin range is horizontal
            for (int count = 0;
                    count < cutBufferSize && firstColumn + count <= spreadsheetLastColumn;
                    count++) {
                refSpreadsheet.insertContent(
                        firstRow, firstColumn + count, cutBuffercells.get(count).getContent());
            }
        } else { // if the origin range is vertical
            for (int count = 0;
                    count < cutBufferSize && firstRow + count <= spreadsheetLastRow;
                    count++) {
                refSpreadsheet.insertContent(
                        firstRow + count, firstColumn, cutBuffercells.get(count).getContent());
            }
        }
    }

    /**
     * Adds an observer to the ranged cells.
     *
     * @param observer The observer to be added.
     */
    public void addObserver(Observer observer) {
        getRefSpreadsheet().getCell(getFirstRow(), getFirstColumn()).addObserver(observer);
    }

    /**
     * Removes an observer from the ranged cells.
     *
     * @param observer The observer to be removed.
     */
    public void removeObserver(Observer observer) {
        getRefSpreadsheet().getCell(getFirstRow(), getFirstColumn()).removeObserver(observer);
    }

    /**
     * Returns the size of the range.
     *
     * @return the size of the range.
     */
    public int getSize() {
        return 1;
    }
}

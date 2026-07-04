package xxl.core.cell;

import java.io.Serial;
import java.io.Serializable;
import xxl.core.content.Content;

/** This class represents a two-dimensional array of cell. */
public final class CellArray implements CellCollection, Serializable {
    @Serial private static final long serialVersionUID = 202310131953L;

    /** The array of cells. */
    private Cell[][] _cells;

    /**
     * Creates a new CellArray object.
     *
     * @param maxRow The maximum number of rows.
     * @param maxColumn The maximum number of columns.
     */
    public CellArray(int maxRow, int maxColumn) {
        _cells = new Cell[maxRow][maxColumn];
    }

    /**
     * Returns the cell at the specified position. If the cell is not initialized yet, it will be
     * initialized.
     *
     * @param row The row of the cell.
     * @param column The column of the cell.
     * @return The cell at the specified position.
     */
    public Cell getCell(int row, int column) {
        if (row < 1 || row > _cells.length || column < 1 || column > _cells[0].length) {
            throw new IndexOutOfBoundsException(
                    "Cell coordinates outside spreadsheet: " + row + ";" + column);
        }
        // the array indices correspond to the cell row/column - 1:
        if (_cells[row - 1][column - 1] == null) {
            return _cells[row - 1][column - 1] =
                    new Cell(row, column); // the cell content will be null
        } else {
            return _cells[row - 1][column - 1];
        }
    }

    /**
     * Returns the content of the cell at the specified position. If the cell is not initialized
     * yet, it will be initialized but the content will be null.
     *
     * @param row The row of the cell.
     * @param column The column of the cell.
     * @return The content of the cell at the specified position.
     */
    public Content getCellContent(int row, int column) {
        return getCell(row, column).getContent();
    }

    /**
     * Sets the content of the cell at the specified position. If the cell is not initialized yet,
     * it will be initialized.
     *
     * @param row The row of the cell.
     * @param column The column of the cell.
     * @param content The content of the cell.
     */
    public void setCellContent(int row, int column, Content content) {
        getCell(row, column).setContent(content);
    }
}

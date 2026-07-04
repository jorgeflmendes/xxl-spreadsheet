package xxl.core.cell;

import java.io.Serializable;
import xxl.core.content.Content;

/**
 * This interface represents a collection of cells. It is used provide a common interface for all
 * implementations of cell collections/holders.
 */
public interface CellCollection extends Serializable {
    /**
     * Returns a cell from the collection.
     *
     * @param row the row of the cell.
     * @param column the column of the cell.
     * @return the cell at the given position.
     */
    Cell getCell(int row, int column);

    /**
     * Sets the content of a cell.
     *
     * @param row the row of the cell.
     * @param column the column of the cell.
     * @param content the content to be set.
     */
    void setCellContent(int row, int column, Content content);

    /**
     * Returns the content of a cell.
     *
     * @param row the row of the cell.
     * @param column the column of the cell.
     * @return the content of the cell at the given position.
     */
    Content getCellContent(int row, int column);
}

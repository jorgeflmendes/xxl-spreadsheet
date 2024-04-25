package xxl.core.clipboard;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import xxl.core.cell.Cell;
import xxl.core.cell.ranges.CellRange;

/** Class representing a cut buffer. */
public class CutBuffer implements Serializable {
    @Serial private static final long serialVersionUID = 202310131953L;

    /** Cells in the cut buffer. */
    private List<Cell> _cutBufferCells = new ArrayList<Cell>();

    /** Origin range of the cells in the cut buffer (to preserve the original orientation). */
    private CellRange _originRange;

    /**
     * Creates a new cut buffer with the specified cells and origin range.
     *
     * @param cells the cells to store in the cut buffer.
     * @param originRange the origin range of the cells.
     */
    public CutBuffer(List<Cell> cells, CellRange originRange) {
        int count = 1;

        if (originRange.getFirstRow() == originRange.getLastRow()) { // if the range is horizontal
            for (Cell cell : cells) {
                _cutBufferCells.add(new Cell(1, count, cell.getContent()));
                count++;
            }
        } else { // if the range is vertical
            for (Cell cell : cells) {
                _cutBufferCells.add(new Cell(count, 1, cell.getContent()));
                count++;
            }
        }

        _originRange = originRange;
    }

    /**
     * Returns the cells in the cut buffer.
     *
     * @return the cells in the cut buffer.
     */
    public List<Cell> getCells() {
        return _cutBufferCells;
    }

    /**
     * Returns the origin range of the cells in the cut buffer.
     *
     * @return the origin range of the cells in the cut buffer.
     */
    public CellRange getOriginRange() {
        return _originRange;
    }
}

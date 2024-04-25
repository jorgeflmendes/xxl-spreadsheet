package xxl.core.clipboard;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import xxl.core.cell.Cell;
import xxl.core.cell.ranges.CellRange;

/** This class represents a clipboard. It's used to copy, cut and paste cells. */
public class Clipboard implements Serializable {
    @Serial private static final long serialVersionUID = 202310131953L;

    /** The clipboard cut buffer. */
    private CutBuffer _cutBuffer;

    /**
     * Copies the cells from the specified range to the cut buffer.
     *
     * @param originRange the range to copy.
     */
    public void copy(CellRange originRange) {
        _cutBuffer = new CutBuffer(originRange.getCells(), originRange);
    }

    /**
     * Cuts the cells from the specified range to the cut buffer.
     *
     * @param originRange the range to cut.
     */
    public void cut(CellRange originRange) {
        copy(originRange); // copy the cells
        originRange.clearCells(); // clear the cells
    }

    /**
     * Pastes the cells from the cutBuffer to the specified range.
     *
     * @param destRange the range to paste.
     */
    public void paste(CellRange destRange) {
        if (_cutBuffer != null) { // if the cut buffer isn't null
            CellRange originRange = _cutBuffer.getOriginRange();
            
            // if the dest. range is singular or has the same size as the cut buffer origin range
            if (destRange.getSize() == 1 || originRange.getSize() == destRange.getSize()) { 
                destRange.applyCutBuffer(_cutBuffer);
            } 
        }
    }

    /**
     * Returns the cells from the cutBuffer.
     *
     * @return the cells from the cutBuffer.
     */
    public List<Cell> getCutBufferCells() {
        if (_cutBuffer != null) {
            return _cutBuffer.getCells(); // return the cells from the cut buffer
        } else {
            return new ArrayList<>(); // return an empty list
        }
    }
}

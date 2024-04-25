package xxl.core.content.function.intervalfunction;

import xxl.core.cell.Cell;
import xxl.core.cell.ranges.CellRange;
import xxl.core.content.Content;
import xxl.core.content.literal.Literal;
import xxl.core.content.literal.StringLiteral;
import xxl.core.exception.IncompatibleTypeException;

import java.io.Serial;
import java.util.List;

/** This class represents a interval function that computes the concat of a range of cells. */
public class ConcatFunction extends IntervalStringFunction {
    @Serial private static final long serialVersionUID = 202310131953L;

    /**
     * Creates a new ConcatFunction with the given argument.
     *
     * @param arg the argument of the function.
     */
    public ConcatFunction(CellRange arg) {
        super(arg, "CONCAT");
    }

    /**
     * Computes the concat of the cells in the argument. This method should be called only
     * when the function arguments changed or the result is not yet computed.
     *
     * @return the concat of the cells in the argument.
     */
    public Literal computeResult() {
        List<Cell> argCells = getArg().getCells();
        String result = "";
        Literal resultLiteral;

        for (Cell cell : argCells) {
            Content content = cell.getContent();
            
            if (content != null) {
                try {
                    result += content.getValue().asString();
                } catch (IncompatibleTypeException e) {
                    continue; // the cell is not a string, so we ignore it
                }
            }
        }

        resultLiteral = new StringLiteral(result);
        setResult(resultLiteral);
        return resultLiteral;
    }
}

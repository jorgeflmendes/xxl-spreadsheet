package xxl.core.content.function.intervalfunction;

import xxl.core.cell.Cell;
import xxl.core.cell.ranges.CellRange;
import xxl.core.content.Content;
import xxl.core.content.literal.Literal;
import xxl.core.content.literal.StringLiteral;
import xxl.core.exception.IncompatibleTypeException;

import java.io.Serial;
import java.util.List;

/** This class represents a interval function that computes the coalesce of a range of cells. */
public class CoalesceFunction extends IntervalStringFunction {
    @Serial private static final long serialVersionUID = 202310131953L;

    /**
     * Creates a new CoalesceFunction with the given argument.
     *
     * @param arg the argument of the function.
     */
    public CoalesceFunction(CellRange arg) {
        super(arg, "COALESCE");
    }

    /**
     * Computes the result of the function (coalesce) and returns it. This method
     * should be called only when the function arguments changed or the result is not
     * yet computed.
     *
     * @return the StringLiteral result of the function
     */
    public Literal computeResult() {
        List<Cell> argCells = getArg().getCells();
        String result = "";
        Literal resultLiteral;

        for (Cell cell : argCells) {
            Content content = cell.getContent();
            
            if (content != null) {
                try {
                    result = content.getValue().asString();
                    break;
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

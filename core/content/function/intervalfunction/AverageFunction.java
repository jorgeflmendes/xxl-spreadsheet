package xxl.core.content.function.intervalfunction;

import xxl.core.cell.Cell;
import xxl.core.cell.ranges.CellRange;
import xxl.core.content.Content;
import xxl.core.content.literal.ErrorLiteral;
import xxl.core.content.literal.IntegerLiteral;
import xxl.core.content.literal.Literal;
import xxl.core.exception.IncompatibleTypeException;

import java.io.Serial;
import java.util.List;

/** This class represents a interval function that computes the average of a range of cells. */
public class AverageFunction extends IntervalIntegerFunction {
    @Serial private static final long serialVersionUID = 202310131953L;

    /**
     * Creates a new AverageFunction with the given argument.
     *
     * @param arg the argument of the function.
     */
    public AverageFunction(CellRange arg) {
        super(arg, "AVERAGE");
    }

    /**
     * Computes the result of the function (average) and returns it. If the arguments are not
     * compatible or are empty, the result is an ErrorLiteral. This method should be called only
     * when the function arguments changed or the result is not yet computed.
     *
     * @return the IntegerLiteral result of the function or an ErrorLiteral if the arguments are not
     *     appropriate.
     */
    public Literal computeResult() {
        List<Cell> argCells = getArg().getCells();
        int result = 0;
        int count = 0;
        Literal resultLiteral;

        for (Cell cell : argCells) {
            Content content = cell.getContent();

            if (content != null) {
                try {
                    result += content.getValue().asInt();
                    count++;
                } catch (IncompatibleTypeException e) {
                    resultLiteral = new ErrorLiteral();
                    setResult(resultLiteral);
                    return resultLiteral;
                }
            } else {
                resultLiteral = new ErrorLiteral();
                setResult(resultLiteral);
                return resultLiteral;
            }
        }

        resultLiteral = new IntegerLiteral(result / count);
        setResult(resultLiteral);
        return resultLiteral;
    }
}

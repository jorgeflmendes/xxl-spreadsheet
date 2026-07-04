package xxl.core.content.function.intervalfunction;

import java.io.Serial;
import xxl.core.cell.ranges.CellRange;
import xxl.core.exception.IncompatibleTypeException;

/** Base class for interval functions that produce integer values. */
abstract class IntervalIntegerFunction extends IntervalFunction {
    @Serial private static final long serialVersionUID = 202310131953L;

    IntervalIntegerFunction(CellRange argument, String functionName) {
        super(argument, functionName);
    }

    @Override
    public int asInt() throws IncompatibleTypeException {
        return getValue().asInt();
    }
}

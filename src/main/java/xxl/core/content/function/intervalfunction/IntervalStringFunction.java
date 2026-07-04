package xxl.core.content.function.intervalfunction;

import java.io.Serial;
import xxl.core.cell.ranges.CellRange;
import xxl.core.exception.IncompatibleTypeException;

/** Base class for interval functions that produce string values. */
abstract class IntervalStringFunction extends IntervalFunction {
    @Serial private static final long serialVersionUID = 202310131953L;

    IntervalStringFunction(CellRange argument, String functionName) {
        super(argument, functionName);
    }

    @Override
    public String asString() throws IncompatibleTypeException {
        return getValue().asString();
    }
}

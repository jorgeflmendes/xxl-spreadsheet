package xxl.core.content.function.binaryfunction;

import xxl.core.content.Content;
import xxl.core.content.literal.ErrorLiteral;
import xxl.core.content.literal.IntegerLiteral;
import xxl.core.content.literal.Literal;
import xxl.core.exception.IncompatibleTypeException;

import java.io.Serial;

/** This class represents a binary function that multiplies two arguments. */
public class MulFunction extends BinaryFunction {
    @Serial private static final long serialVersionUID = 202310131953L;

    /**
     * Creates a new MulFunction with the given arguments.
     *
     * @param firstArg the first argument of the function.
     * @param secoundArg the secound argument of the function.
     */
    public MulFunction(Content firstArg, Content secoundArg) {
        super(firstArg, secoundArg, "MUL");
    }

    /**
     * Computes the result of the function (multiplication) and returns it. If the arguments are not
     * compatible, the result is an ErrorLiteral.
     *
     * @return the IntegerLiteral result of the function or an ErrorLiteral if the arguments are not
     *     compatible.
     */
    public Literal computeResult() {
        try {
            return new IntegerLiteral(getArg(0).asInt() * getArg(1).asInt());
        } catch (IncompatibleTypeException e) {
            return new ErrorLiteral();
        }
    }
}

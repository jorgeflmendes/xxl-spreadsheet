package xxl.core.content.literal;

import java.io.Serial;

/** This class represents a error literal. */
public class ErrorLiteral extends Literal {
    @Serial private static final long serialVersionUID = 202310131953L;

    /**
     * Returns the representation of the ErrorLiteral as a String.
     *
     * @return the value of the literal.
     */
    @Override
    public String toString() {
        return "#VALUE";
    }
}
